package gg.turnip.streamer.ui.overlay.expanded.footer

import android.util.Log
import android.view.View
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.Observer
import gg.turnip.streamer.R
import kotlinx.android.synthetic.main.streamer_overlay_expanded_footer_ui.view.*

class OverlayFooterPanel(
    val view: View,
    private val lifecycleOwner: LifecycleOwner,
    val viewModel: OverlayFooterPanelViewModel
) {
    init {
        wireObserver()
        wireListener()
        viewModel.setupInitialValue()
        setupView()
    }

    fun setupView() {
        Log.e("----",viewModel.cameraOn.toString()+"---"+viewModel.micOn)

        view.mic_icon.background =
            view.context.getDrawable(if (viewModel.micOn) R.drawable.mic_on else R.drawable.mic_off)
        view.camera_icon.background =
            view.context.getDrawable(if (viewModel.cameraOn) R.drawable.videocam_on else R.drawable.videocam_off)
        streamButtonView(viewModel.streamOn())
    }

    private fun streamButtonView(streamOn: Boolean) {
        view.stream_icon.background =
            view.context.getDrawable(if (streamOn) R.drawable.stop_stream else R.drawable.overlay_play_icon)
        view.stream_text.text = if (streamOn) "Stop" else "Start"
    }

    private fun wireListener() {
        view.mic_control.setOnClickListener {
            viewModel.toggleMic()
            setupView()
        }
        view.pause_control.setOnClickListener {
            viewModel.toggleCamera()
            setupView()
        }
        view.stop_control.setOnClickListener {
            viewModel.toggleStream()
            setupView()
        }
    }

    private fun wireObserver() {
        viewModel.totalViewers.observe(lifecycleOwner, Observer {
            view.total_viewer_count.text = it.toString()
        })

        viewModel.currentViewers.observe(lifecycleOwner, Observer {
            view.live_count.text = it.toString()
        })

        viewModel.streaming.observe(lifecycleOwner, Observer {
            streamButtonView(it)
        })
    }
}