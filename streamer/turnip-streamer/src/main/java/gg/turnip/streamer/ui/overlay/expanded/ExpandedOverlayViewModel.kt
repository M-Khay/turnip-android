package gg.turnip.streamer.ui.overlay.expanded

import com.squareup.moshi.Moshi
import gg.turnip.realtime.ChannelType
import gg.turnip.realtime.EventType
import gg.turnip.streamer.ui.overlay.expanded.panel.chatOverlay.ChatOverlayViewModel

class ExpandedOverlayViewModel {
    private val moshi = Moshi.Builder().build()
    private val chatViewModel: ChatOverlayViewModel = ChatOverlayViewModel(moshi)

    fun parseJSON(channelType: ChannelType, eventType: EventType, data: String) {
        when (eventType) {
            EventType.CHAT -> chatViewModel.parseJSON(data)
        }

    }

}