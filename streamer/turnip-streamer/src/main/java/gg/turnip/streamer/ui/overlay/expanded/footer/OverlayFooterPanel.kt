package gg.turnip.streamer.ui.overlay.expanded.footer

import android.os.Build
import android.view.View
import androidx.core.view.isVisible
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.Observer
import com.bumptech.glide.Glide
import gg.turnip.streamer.R
import gg.turnip.streamer.encoder.video.Resolution
import gg.turnip.streamer.ui.overlay.OverlaySharedViewModel
import gg.turnip.streamer.ui.overlay.expanded.audioSlider.AudioSliderView
import gg.turnip.streamer.ui.overlay.expanded.bitrateSlider.BitrateSliderView
import gg.turnip.streamer.ui.overlay.expanded.streamReconnect.StreamReconnectView
import kotlinx.android.synthetic.main.streamer_overlay_expanded_footer_ui.view.*

class OverlayFooterPanel(
    val view: View,
    private val lifecycleOwner: LifecycleOwner,
    val viewModel: OverlayFooterPanelViewModel,
    val selectedResolution: Resolution.ResolutionValue?,
    val coolDownFrameAlert: (coolDown: Boolean) -> Unit,
    val sharedViewModel: OverlaySharedViewModel
) {
    private var audioSlider: AudioSliderView? = null
    private var bitrateSlider: BitrateSliderView? = null
    private var streamReconnectView: StreamReconnectView? = null

    private var showAudioControls = false

    init {
        wireObserver()
        wireListener()
        viewModel.setupInitialValue()
        audioSlider = AudioSliderView(view, viewModel,sharedViewModel)
        bitrateSlider = BitrateSliderView(view, viewModel, selectedResolution)
        streamReconnectView = StreamReconnectView(
            view,
            viewModel,
            coolDownFrameAlert,
            sharedViewModel,
            lifecycleOwner
        )
        setupView()
    }

    fun setupView() {

        Glide.with(view.context)
            .load(if (viewModel.micOn) R.drawable.mic_on else R.drawable.mic_off)
            .into(view.mic_icon)

        Glide.with(view.context)
            .load(if (viewModel.cameraOn) R.drawable.videocam_on else R.drawable.videocam_off)
            .fitCenter()
            .into(view.camera_icon)

        Glide.with(view.context)
            .load(if (viewModel.screenShareOn) R.drawable.ic_shield_mode_off else R.drawable.ic_shield_mode_on)
            .fitCenter()
            .into(view.screenshare_icon)

        Glide.with(view.context)
            .load(if (view.bitrate_slider.isVisible) R.drawable.ic_bitrate_selected else R.drawable.ic_bitrate_unselected)
            .into(view.bitrate_icon)

        Glide.with(view.context)
            .load(if (view.stream_reconnect_panel.isVisible) R.drawable.ic_reconnect_selected else R.drawable.ic_reconnect_unselected)
            .into(view.ivReconnect)

        // screen cast option
        streamButtonView(viewModel.streamOn())
        audioSlider?.updateAudioPercentage()
    }

    private fun streamButtonView(streamOn: Boolean) {
        view.stream_icon.background =
            view.context.getDrawable(if (streamOn) R.drawable.stop_stream else R.drawable.overlay_play_icon)
    }

    private fun wireListener() {
        view.mic_icon.setOnClickListener {
            coolDownFrameAlert(true)
            onMicClicked()
            hideIfVisible(view.bitrate_slider)
        }
        view.camera_icon.setOnClickListener {
            coolDownFrameAlert(true)
            viewModel.toggleCamera()
            setupView()
        }
        view.screenshare_icon.setOnClickListener {
            viewModel.toggleScreenShare()
            // stop camera and mic
            setupView()
            coolDownFrameAlert(true)
        }

        view.ivReconnect.setOnClickListener {
            // show bit rate view.
            toggleStreamReconnectPanelVisibility()
            setupView()
        }

        view.bitrate_icon.setOnClickListener {
            // show bit rate view.
            toggleBitrateControlBarVisibility()
            setupView()
            coolDownFrameAlert(true)
            if (showAudioControls) {
                onMicClicked()
            }
        }
        view.stream_icon.setOnClickListener {
            viewModel.toggleStream()
            setupView()
            coolDownFrameAlert(true)
        }
    }

    private fun onMicClicked() {
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.P) {
            showAudioControls = !showAudioControls
            setAudioControlBarVisibility()
        } else {
            viewModel.toggleMic()
            setupView()
        }
    }

    private fun setAudioControlBarVisibility() {
        view.audio_slider.visibility = if (showAudioControls) View.VISIBLE else View.GONE
    }

    private fun toggleBitrateControlBarVisibility() {
        view.bitrate_slider.visibility =
            if (view.bitrate_slider.isVisible) View.GONE else View.VISIBLE
    }

    private fun toggleStreamReconnectPanelVisibility() {
        view.coachmark_reconnect_stream.visibility = View.GONE

            view.stream_reconnect_panel.visibility =
                if (view.stream_reconnect_panel.isVisible) View.GONE else View.VISIBLE
    }


    private fun hideIfVisible(view: View) {
        if (view.visibility == View.VISIBLE) view.visibility = View.GONE
        setupView()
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

        viewModel.controllerEvent.observe(lifecycleOwner, Observer {
            setupView()
        })
    }

    fun resetBitrateSliderView() {
        bitrateSlider?.resetView()
    }

    fun updateAudioSliderView() {
        audioSlider?.updateAudioPercentage()
    }
}