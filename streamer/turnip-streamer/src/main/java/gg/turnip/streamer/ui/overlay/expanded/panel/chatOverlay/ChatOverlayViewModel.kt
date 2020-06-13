package gg.turnip.streamer.ui.overlay.expanded.panel.chatOverlay

import com.squareup.moshi.Moshi
import gg.turnip.streamer.ui.overlay.expanded.panel.OverlayViewModel

class ChatOverlayViewModel(moshi: Moshi) : OverlayViewModel {
    val chatModelList = mutableListOf<ChatOverlayModel>()

    private val adapter = moshi.adapter(ChatEntity::class.java)

    override fun parseJSON(data: String) {
        val entity = adapter.fromJson(data)
        entity?.let {
            chatModelList.add(
                ChatOverlayModel(
                    entity.user.profilePicUrl
                    , entity.user.name, entity.payload.message.text
                )
            )
        }
    }
}