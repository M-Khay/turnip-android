package gg.turnip.streamer.ui.overlay.expanded.panel.chatOverlay

import android.content.Context
import androidx.annotation.VisibleForTesting
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.squareup.moshi.Moshi
import gg.turnip.streamer.ui.overlay.expanded.panel.OverlayViewModel
import gg.turnip.streamer.utils.Config
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Prefs

class ChatOverlayViewModel(moshi: Moshi) : OverlayViewModel {
    private val chatModelList = mutableListOf<ChatOverlayModel>()


    val chatReplyEvents: LiveData<ChatReplyOverlayModel>
        get() = _chatReplyEvents
    private val _chatReplyEvents = MutableLiveData<ChatReplyOverlayModel>()

    val chatEvents: LiveData<List<ChatOverlayModel>>
        get() = _chatEvents
    private val _chatEvents = MutableLiveData<List<ChatOverlayModel>>()

    private val adapter = moshi.adapter(ChatEntity::class.java)


    var showChatPopup: Boolean = true

    fun toggleShowChatPopup() {
        showChatPopup = !showChatPopup
    }

    override fun setupInitialValue() {
        _chatEvents.postValue(chatModelList)
    }

    override suspend fun parseJSON(data: String) {
        TODO("Not yet implemented")
    }

    override suspend fun parseJSON(data: String, context: Context) {
        val entity = getEntity(data)
        entity?.let {
            chatModelList.add(
                0,
                ChatOverlayModel(
                    it.user?.profilePicUrl ?: "",
                    it.user?.name ?: "",
                    it.payload?.message?.text ?: "",
                    it.platform ?: ""
                )
            )
            _chatEvents.postValue(chatModelList)
            showChatToast(it.user?.name ?: "", it.payload?.message?.text ?: "", context)
            //TODO: Temporarily show donation effect
        }
    }

    @VisibleForTesting
    fun getEntity(data: String): ChatEntity? = adapter.fromJson(data)

    private fun showChatToast(username: String, text: String, context: Context) {
        if (showChatPopup)
            Config.showCustomToastWhileStreaming("$username: $text", context)
    }

    fun sendChatReply(comment: String) {
        val name =
            Prefs.getString(Constants.FIRST_NAME, "") + Prefs.getString(Constants.LAST_NAME, "")
        val profilePicUrl = Prefs.getString(Constants.PROFILE_PIC, "")
        chatModelList.add(
            0,
            ChatOverlayModel(
                profilePicUrl ?: "",
                name,
                comment,
                ChatOverlayAdapter.ChatPlatform.TURNIP.value
            )
        )
        _chatEvents.postValue(chatModelList)
        _chatReplyEvents.postValue(ChatReplyOverlayModel(comment))
    }
}