package gg.turnip.streamer.ui.overlay.expanded.panel.chatOverlay

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.squareup.moshi.Moshi
import gg.turnip.streamer.ui.overlay.expanded.panel.OverlayViewModel

class ChatOverlayViewModel(moshi: Moshi) : OverlayViewModel {
    private val chatModelList = mutableListOf<ChatOverlayModel>()

    val chatEvents: LiveData<List<ChatOverlayModel>>
        get() = _chatEvents
    private val _chatEvents = MutableLiveData<List<ChatOverlayModel>>()

    private val adapter = moshi.adapter(ChatEntity::class.java)

    override fun setupInitialValue() {
        _chatEvents.postValue(chatModelList)
    }

    override fun parseJSON(data: String) {
        val entity = adapter.fromJson(data)
        entity?.let {
            chatModelList.add(
                0,
                ChatOverlayModel(
                    it.user.profilePicUrl,
                    it.user.name,
                    it.payload.message.text,
                    it.platform
                )
            )
            _chatEvents.postValue(chatModelList)
        }
    }
}