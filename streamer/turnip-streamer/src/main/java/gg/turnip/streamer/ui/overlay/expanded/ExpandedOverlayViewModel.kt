package gg.turnip.streamer.ui.overlay.expanded

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.squareup.moshi.Moshi
import gg.turnip.analytics.AnalyticsApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.ChannelType
import gg.turnip.realtime.EventType
import gg.turnip.streamer.network.remote.ApiClient
import gg.turnip.streamer.ui.overlay.expanded.footer.OverlayFooterPanelViewModel
import gg.turnip.streamer.ui.overlay.expanded.panel.chatOverlay.ChatOverlayViewModel
import gg.turnip.streamer.ui.overlay.expanded.panel.donationOverlay.DonationOverlayViewModel
import gg.turnip.streamer.ui.overlay.expanded.panel.roomsOverlay.RoomsOverlayViewModel
import gg.turnip.streamer.ui.overlay.expanded.panel.subscribersOverlay.SubscribersOverlayViewModel
import gg.turnip.streamer.utils.Constants
import kotlinx.coroutines.*

class ExpandedOverlayViewModel(micOn: Boolean, cameraOn: Boolean, screenShareOn: Boolean,streamOn: () -> Boolean,internalAudioFactor : Int, selectedBitrateFactor : Int, repository: ApiClient,
val overlayFooterPanelViewModel : OverlayFooterPanelViewModel) {


    var currentVideoBitrate : LiveData<Long?>? = null

    var frameDropData : LiveData<Long>? = null

    val forceReconnect: LiveData<Boolean>
        get() = _forceReconnect

    val _forceReconnect = MutableLiveData<Boolean>()


    fun updateState(stateEventExpanded: ExpandedOverlayUpdateStateEvent) {
        when(stateEventExpanded) {
            is ExpandedOverlayUpdateStateEvent.UpdateInternalAudioFactorExpanded -> {
                overlayFooterPanelViewModel.setInternalSoundFactor(stateEventExpanded.percentage)
            }
            is ExpandedOverlayUpdateStateEvent.UpdateSelectorBitrateFactorExpanded -> {
                overlayFooterPanelViewModel.setNewSelectedBitRate(stateEventExpanded.bitrate)
            }
        }
    }

}

sealed class ExpandedOverlayUpdateStateEvent {
    data class UpdateInternalAudioFactorExpanded(val percentage: Int) : ExpandedOverlayUpdateStateEvent()
    data class UpdateSelectorBitrateFactorExpanded(val bitrate: Int) : ExpandedOverlayUpdateStateEvent()
}