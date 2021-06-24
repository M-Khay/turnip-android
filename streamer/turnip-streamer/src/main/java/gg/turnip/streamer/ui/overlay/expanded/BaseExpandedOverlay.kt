package gg.turnip.streamer.ui.overlay.expanded

import android.content.Context
import android.view.WindowManager
import androidx.lifecycle.LifecycleOwner
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.streamer.encoder.video.Resolution
import gg.turnip.streamer.network.remote.ApiClient
import gg.turnip.streamer.ui.overlay.OverlaySharedViewModel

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
    var is_first_time_overlay_opened = true

    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    protected val realTimeApi = TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)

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

    abstract fun overlayCleanUp()

}