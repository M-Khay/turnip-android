package gg.turnip.streamer.ui.overlay.expanded.streamReconnect

import android.view.View
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.Observer
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.overlay.OverlaySharedViewModel
import gg.turnip.streamer.ui.overlay.expanded.footer.OverlayFooterPanelViewModel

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
        view.findViewById<View>(R.id.pbReconnect).visibility = View.GONE
        view.findViewById<View>(R.id.tvReconnect).visibility = View.VISIBLE
        view.findViewById<View>(R.id.reconnectView).isClickable = true
    }

    private fun showLoadingState() {
        view.findViewById<View>(R.id.pbReconnect).visibility = View.VISIBLE
        view.findViewById<View>(R.id.tvReconnect).visibility = View.INVISIBLE
        view.findViewById<View>(R.id.reconnectView).isClickable = false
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

                else -> {}
            }

        })
    }

    private fun wireListener() {
        view.findViewById<View>(R.id.reconnectView).setOnClickListener {
            viewModel.forceReconnect()
            coolDownFrameAlert(true)
            isReconnecting = true
            showLoadingState()

        }
    }
}