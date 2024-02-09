package gg.turnip.streamer.ui.overlay.expanded.footer

import android.os.Build
import android.view.View
import android.widget.ImageView
import android.widget.TextView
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

    private val additionalUIComponentList = mutableListOf<View>()

    init {
        wireObserver()
        wireListener()
        viewModel.setupInitialValue()
        audioSlider = AudioSliderView(view, viewModel, sharedViewModel)
        bitrateSlider = BitrateSliderView(view, viewModel, selectedResolution)
        streamReconnectView = StreamReconnectView(
            view,
            viewModel,
            coolDownFrameAlert,
            sharedViewModel,
            lifecycleOwner
        )
        initView()
        setupView(null)
    }

    private fun initView() {
        additionalUIComponentList.add(view.findViewById(R.id.bitrate_slider))
        additionalUIComponentList.add(view.findViewById(R.id.stream_reconnect_panel))
        additionalUIComponentList.add(view.findViewById(R.id.audio_slider))
    }

    // pass the view to be made visible on click of respective viewId.
    // Otherwise pass null, null
    fun setupView(additionalView: View?) {
        additionalView?.let {
            toggleViewVisibility(additionalView)
        }
        hideAllUIComponentsExceptFor(additionalView)

        Glide.with(view.context)
            .load(if (viewModel.micOn) R.drawable.mic_on else R.drawable.mic_off)
            .into(view.findViewById(R.id.mic_icon))

        Glide.with(view.context)
            .load(if (viewModel.cameraOn) R.drawable.videocam_on else R.drawable.videocam_off)
            .fitCenter()
            .into(view.findViewById(R.id.camera_icon))

        Glide.with(view.context)
            .load(if (viewModel.screenShareOn) R.drawable.ic_shield_mode_off else R.drawable.ic_shield_mode_on)
            .fitCenter()
            .into(view.findViewById(R.id.screenshare_icon))

        Glide.with(view.context)
            .load(if (view.findViewById<View>(R.id.bitrate_slider).isVisible) R.drawable.ic_bitrate_selected else R.drawable.ic_bitrate_unselected)
            .into(view.findViewById(R.id.bitrate_icon))

        Glide.with(view.context)
            .load(if (view.findViewById<View>(R.id.stream_reconnect_panel).isVisible) R.drawable.ic_reconnect_selected else R.drawable.ic_reconnect_unselected)
            .into(view.findViewById(R.id.ivReconnect))


        // screen cast option
        streamButtonView(viewModel.streamOn())
        audioSlider?.updateAudioPercentage()
    }

    private fun hideAllUIComponentsExceptFor(view: View?) {
        additionalUIComponentList.forEach {
            if (it.id != view?.id) {
                hideIfVisible(it)
            }
        }
    }

//    private fun toggleUIComponentForView(view: View, viewId: Int?) {
//        when (viewId) {
//            view.ivReconnect.id -> {
//                toggleStreamReconnectPanelVisibility()
//            }
//            view.bitrate_icon.id -> {
//                toggleBitrateControlBarVisibility()
//            }
//            view.audio_slider.id -> {
//                toggleAudioControlBarVisibility()
//            }
//            else -> {
//                // do nothing.
//            }
//        }
//    }

    private fun streamButtonView(streamOn: Boolean) {
        view.findViewById<ImageView>(R.id.stream_icon).background =
            view.context.getDrawable(if (streamOn) R.drawable.stop_stream else R.drawable.overlay_play_icon)
    }

    private fun wireListener() {
        view.findViewById<View>(R.id.mic_icon).setOnClickListener {
            coolDownFrameAlert(true)
            onMicClicked()
        }
        view.findViewById<View>(R.id.camera_icon).setOnClickListener {
            coolDownFrameAlert(true)
            viewModel.toggleCamera()
            setupView(null)
        }
        view.findViewById<View>(R.id.screenshare_icon).setOnClickListener {
            viewModel.toggleScreenShare()
            // stop camera and mic
            setupView(null)
            coolDownFrameAlert(true)
        }

        view.findViewById<View>(R.id.ivReconnect).setOnClickListener {
            setupView(view.findViewById<View>(R.id.stream_reconnect_panel))
        }

        view.findViewById<View>(R.id.bitrate_icon).setOnClickListener {
            setupView(view.findViewById<View>(R.id.bitrate_slider))
            coolDownFrameAlert(true)
//            if (showAudioControls) {
//                onMicClicked()
//            }
        }
        view.findViewById<View>(R.id.stream_icon).setOnClickListener {
            viewModel.toggleStream()
            setupView(null)
            coolDownFrameAlert(true)
        }
    }

    private fun onMicClicked() {
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.P) {
            setupView(view.findViewById<View>(R.id.audio_slider))
        } else {
            viewModel.toggleMic()
            setupView(null)
        }
    }

    private fun toggleAudioControlBarVisibility() {
        view.findViewById<View>(R.id.audio_slider).visibility = if (view.findViewById<View>(R.id.audio_slider).isVisible) View.GONE else View.VISIBLE
    }

    private fun toggleBitrateControlBarVisibility() {
        view.findViewById<View>(R.id.bitrate_slider).visibility =
            if (view.findViewById<View>(R.id.bitrate_slider).isVisible) View.GONE else View.VISIBLE
    }

    private fun toggleStreamReconnectPanelVisibility() {
        view.findViewById<View>(R.id.coachmark_reconnect_stream).visibility = View.GONE
        view.findViewById<View>(R.id.stream_reconnect_panel).visibility =
            if (view.findViewById<View>(R.id.stream_reconnect_panel).isVisible) View.GONE else View.VISIBLE
    }


    private fun hideIfVisible(view: View) {
        if (view.visibility == View.VISIBLE) view.visibility = View.GONE
    }


    private fun toggleViewVisibility(view: View) {
        view.visibility = if (view.isVisible) View.GONE else View.VISIBLE
    }


    private fun wireObserver() {
        viewModel.totalViewers.observe(lifecycleOwner, Observer {
            view.findViewById<TextView>(R.id.total_viewer_count).text = it.toString()
        })

        viewModel.currentViewers.observe(lifecycleOwner, Observer {
            view.findViewById<TextView>(R.id.live_count).text = it.toString()
        })

        viewModel.streaming.observe(lifecycleOwner, Observer {
            streamButtonView(it)
        })

        viewModel.controllerEvent.observe(lifecycleOwner, Observer {
            setupView(null)
        })
    }

    fun resetBitrateSliderView() {
        bitrateSlider?.resetView()
    }

    fun updateAudioSliderView() {
        audioSlider?.updateAudioPercentage()
    }
}