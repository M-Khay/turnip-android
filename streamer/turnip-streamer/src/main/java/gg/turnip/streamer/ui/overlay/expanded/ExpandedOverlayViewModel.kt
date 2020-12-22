package gg.turnip.streamer.ui.overlay.expanded

import android.content.Context
import androidx.lifecycle.LiveData
import com.squareup.moshi.Moshi
import gg.turnip.realtime.ChannelType
import gg.turnip.realtime.EventType
import gg.turnip.streamer.ui.overlay.expanded.footer.OverlayFooterPanelViewModel
import gg.turnip.streamer.ui.overlay.expanded.panel.chatOverlay.ChatOverlayViewModel
import gg.turnip.streamer.ui.overlay.expanded.panel.donationOverlay.DonationOverlayViewModel
import gg.turnip.streamer.ui.overlay.expanded.panel.subscribersOverlay.SubscribersOverlayViewModel

class ExpandedOverlayViewModel(micOn: Boolean, cameraOn: Boolean, screenShareOn: Boolean,streamOn: () -> Boolean,internalAudioFactor : Int, selectedBitrateFactor : Int) {
    private val moshi = Moshi.Builder().build()
    val chatViewModel: ChatOverlayViewModel = ChatOverlayViewModel(moshi)
    val donationViewModel: DonationOverlayViewModel = DonationOverlayViewModel(moshi)
    val subscriberViewModel: SubscribersOverlayViewModel = SubscribersOverlayViewModel(moshi)
    val overlayFooterPanelViewModel: OverlayFooterPanelViewModel =
        OverlayFooterPanelViewModel(
            moshi,
            micOn,
            cameraOn,
            screenShareOn,
            streamOn,
            internalAudioFactor,
            selectedBitrateFactor
        )

    var currentVideoBitrate : LiveData<Long?>? = null

    var frameDropData : LiveData<Long>? = null


    fun parseJSON(channelType: ChannelType, eventType: EventType, data: String, context: Context) {
        when (eventType) {
            EventType.CHAT -> chatViewModel.parseJSON(data,context)
            EventType.DONATION -> donationViewModel.parseJSON(data)
            EventType.SUBSCRIPTION -> subscriberViewModel.parseJSON(data)
            EventType.STATS -> overlayFooterPanelViewModel.parseJSON(data)
        }
    }
}