package gg.turnip.streamer.ui.overlay.expanded.footer

import android.view.View
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.Observer
import com.bumptech.glide.Glide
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
        view.tv_mic.setTextColor(
            if (viewModel.micOn) ContextCompat.getColor(
                view.context,
                R.color.colorWhite
            ) else ContextCompat.getColor(view.context, R.color.colorTextTitle)
        )
        Glide.with(view.context)
            .load(if (viewModel.micOn) R.drawable.mic_on else R.drawable.mic_off)
            .into(view.mic_icon)


        Glide.with(view.context)
            .load(if (viewModel.cameraOn) R.drawable.videocam_on else R.drawable.videocam_off).fitCenter()
            .into(view.camera_icon)
        view.tv_camera.setTextColor(
            if (viewModel.cameraOn) ContextCompat.getColor(
                view.context,
                R.color.colorWhite
            ) else ContextCompat.getColor(view.context, R.color.colorTextTitle)
        )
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