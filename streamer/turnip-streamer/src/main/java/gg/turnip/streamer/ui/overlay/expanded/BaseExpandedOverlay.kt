package gg.turnip.streamer.ui.overlay.expanded

import android.content.Context
import android.view.WindowManager
import androidx.lifecycle.LifecycleOwner
import gg.turnip.realtime.ChannelType
import gg.turnip.realtime.EventType
import gg.turnip.streamer.encoder.video.Resolution
import gg.turnip.streamer.network.remote.ApiClient
import gg.turnip.streamer.ui.overlay.OverlaySharedViewModel
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Prefs

abstract class BaseExpandedOverlay(
    val context: Context,
    protected val lifecycleOwner: LifecycleOwner,
    protected val sharedViewModel: OverlaySharedViewModel,
    micOn: Boolean,
    cameraOn: Boolean,
    screenShareOn: Boolean,
    internalAudioFactor: Int,
    selectedBitrateFactor: Int,
    protected val selectedResolution: Resolution.ResolutionValue?,
    streamOn: () -> Boolean,
    repository: ApiClient
) : OverlaySidePanel.OverlaySidePanelClickListener {

    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

    val viewModel = ExpandedOverlayViewModel(
        micOn,
        cameraOn,
        screenShareOn,
        streamOn,
        internalAudioFactor,
        selectedBitrateFactor,
        repository
    )

    fun updateInternalAudioPercentage(percentage: Int) {
        viewModel.updateState(
            ExpandedOverlayUpdateStateEvent.UpdateInternalAudioFactorExpanded(
                percentage
            )
        )
    }

    fun updateBitrateFactor(bitrate: Int) {
        viewModel.updateState(
            ExpandedOverlayUpdateStateEvent.UpdateSelectorBitrateFactorExpanded(
                bitrate
            )
        )
    }

    fun shouldShowReconnectCoachmark(): Boolean {
        val show = Prefs.getBoolean(Constants.RECONNECT_STREAM_COACHMARK, true)
        Prefs.putBoolean(Constants.RECONNECT_STREAM_COACHMARK, false)
        return show
    }

    fun parseJson(channelType: ChannelType, eventType: EventType, data: String) {
        viewModel.parseJSON(channelType, eventType, data, this.context)
    }

    abstract fun overlayCleanUp()

}