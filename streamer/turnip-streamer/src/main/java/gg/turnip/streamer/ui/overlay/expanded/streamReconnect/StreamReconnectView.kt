package gg.turnip.streamer.ui.overlay.expanded.streamReconnect

import android.view.View
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.Observer
import gg.turnip.streamer.ui.overlay.OverlaySharedViewModel
import gg.turnip.streamer.ui.overlay.expanded.footer.OverlayFooterPanelViewModel
import kotlinx.android.synthetic.main.stream_reconnect_view.view.*

class StreamReconnectView(
    val view: View,
    val viewModel: OverlayFooterPanelViewModel,
    val coolDownFrameAlert: (coolDown: Boolean) -> Unit,
    val overlaySharedViewModel: OverlaySharedViewModel,
    val lifecycleOwner: LifecycleOwner
) {
    var isReconnecting = false

    init {
        initView()
        wireListener()
        wireObserver()
    }

    private fun initView() {
        if (isReconnecting) {
            showLoadingState()
        } else {
            showLiveState()
        }

    }

    private fun showLiveState() {
        view.pbReconnect.visibility = View.GONE
        view.tvReconnect.visibility = View.VISIBLE
        view.reconnectView.isClickable = true
    }

    private fun showLoadingState() {
        view.pbReconnect.visibility = View.VISIBLE
        view.tvReconnect.visibility = View.INVISIBLE
        view.reconnectView.isClickable = false
    }

    private fun wireObserver() {
        overlaySharedViewModel.streamStatus.observe(lifecycleOwner, Observer {
            when (it) {
                OverlaySharedViewModel.StreamStatus.OFFLINE -> {
                    showLoadingState()
                }
                OverlaySharedViewModel.StreamStatus.LIVE -> {
                    isReconnecting = false
                    showLiveState()
                }
            }

        })
    }

    private fun wireListener() {
        view.reconnectView.setOnClickListener {
            viewModel.forceReconnect()
            coolDownFrameAlert(true)
            isReconnecting = true
            showLoadingState()

        }
    }
}