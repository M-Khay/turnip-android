package gg.turnip.streamer.ui.overlay.expanded.footer

import android.view.View
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.Observer
import kotlinx.android.synthetic.main.streamer_overlay_expanded_footer_ui.view.*

class OverlayFooterPanel(
    val view: View,
    private val lifecycleOwner: LifecycleOwner,
    val viewModel: OverlayFooterPanelViewModel
) {

    init {
        wireObserver()
        viewModel.initializeValues()
    }

    private fun wireObserver() {
        viewModel.totalViewers.observe(lifecycleOwner, Observer {
            view.total_viewer_count.text = it.toString()
        })

        viewModel.currentViewers.observe(lifecycleOwner, Observer {
            view.live_count.text = it.toString()
        })
    }
}