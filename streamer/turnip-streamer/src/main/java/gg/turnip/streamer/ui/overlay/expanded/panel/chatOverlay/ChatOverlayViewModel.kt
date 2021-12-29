package gg.turnip.streamer.ui.overlay.expanded.panel.chatOverlay

import android.content.Context
import android.os.Build
import androidx.annotation.VisibleForTesting
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.squareup.moshi.Moshi
import gg.turnip.streamer.data.TurnipToastModel
import gg.turnip.streamer.ui.overlay.expanded.panel.OverlayViewModel
import gg.turnip.streamer.utils.Config
import gg.turnip.streamer.utils.ToastUtil

class ChatOverlayViewModel(moshi: Moshi) : OverlayViewModel {
    private val chatModelList = mutableListOf<ChatOverlayModel>()

    private  val toastUtil  = ToastUtil()

    val chatReplyEvents: LiveData<ChatReplyOverlayModel>
        get() = _chatReplyEvents
    private val _chatReplyEvents = MutableLiveData<ChatReplyOverlayModel>()

    var isUserFirstReply = true

    val chatEvents: LiveData<List<ChatOverlayModel>>
        get() = _chatEvents
    private val _chatEvents = MutableLiveData<List<ChatOverlayModel>>()

    private val adapter = moshi.adapter(ChatEntity::class.java)


    var showChatPopup: Boolean = true

    fun toggleShowChatPopup(context: Context) {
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
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
                Config.showCustomToastWhileStreaming("$username: $text", context)
            } else {
               toastUtil.showTurnipToastForChats(
                    context,
                    TurnipToastModel("$username: $text")
                )

            }
    }

    fun sendChatReply(comment: String) {
        isUserFirstReply = false
        _chatReplyEvents.postValue(ChatReplyOverlayModel(comment))
    }

}