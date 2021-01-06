package gg.turnip.streamer.ui.overlay.expanded

import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.view.*
import android.widget.Chronometer
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.core.view.isVisible
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import com.bumptech.glide.Glide
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.streamer.R
import gg.turnip.streamer.encoder.video.Resolution
import gg.turnip.streamer.service.FRAME_DROP_ALERT_THRESHOLD
import gg.turnip.streamer.ui.overlay.OverlaySharedViewModel
import gg.turnip.streamer.ui.overlay.expanded.audioSlider.AudioSliderView
import gg.turnip.streamer.ui.overlay.expanded.bitrateSlider.BitrateSliderView
import gg.turnip.streamer.ui.overlay.expanded.panel.OverlayPanel
import gg.turnip.streamer.utils.Constants
import kotlinx.android.synthetic.main.overlay_portrait_expended_layout.view.adjust_bitrate_info
import kotlinx.android.synthetic.main.overlay_portrait_expended_layout.view.bitrate_slider
import kotlinx.android.synthetic.main.streamer_overlay_expanded_footer_ui.view.audio_slider
import kotlinx.android.synthetic.main.streamer_overlay_expanded_ui.view.*


class ExpandedPortraitOverlay(
    val context: Context,
    private val lifecycleOwner: LifecycleOwner,
    private val listener: ExpandedPortraitOverlayListener,
    private val sharedViewModel: OverlaySharedViewModel,
    micOn: Boolean,
    cameraOn: Boolean,
    screenShareOn: Boolean,
    internalAudioFactor: Int,
    selectedBitrateFactor: Int,
    private val selectedResolution: Resolution.ResolutionValue?,
    streamOn: () -> Boolean
) :
    OverlaySidePanel.OverlaySidePanelClickListener {

    interface ExpandedPortraitOverlayListener {
        fun repositionBubble()
    }

    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val viewModel = ExpandedOverlayViewModel(
        micOn,
        cameraOn,
        screenShareOn,
        streamOn,
        internalAudioFactor,
        selectedBitrateFactor
    )

    private var TAG: String = ExpandedPortraitOverlay::class.java.simpleName
    private var overlayVisible: Boolean = false
    private var overlayView: View? = null
    private val expandedUIScreenPercentage = 0.73

    private var audioSlider: AudioSliderView? = null
    private var bitrateSlider: BitrateSliderView? = null
    private var bitrateView: VideoBitrateView? = null

    private var showAudioControls = false
    private var frameDropCoolDownTime : Long = 0

    init {

        wireObserver()

    }

    private fun wireObserver() {
        viewModel.overlayFooterPanelViewModel.controllerEvent.observe(lifecycleOwner, Observer {
            sharedViewModel.handleEvent(it)
        })
        sharedViewModel.streamStatus.observe(lifecycleOwner, Observer {
            viewModel.overlayFooterPanelViewModel.streamStatusUpdated(it)
        })

        viewModel.overlayFooterPanelViewModel.getInternalAudioPercentage().observe(lifecycleOwner,
            Observer {
                sharedViewModel.setInternalAudioPercentage(it)
            })

        viewModel.overlayFooterPanelViewModel.getSelectedBitrate().observe(lifecycleOwner,
            Observer {
                sharedViewModel.setSelectedBitrate(it)
            })

        viewModel.overlayFooterPanelViewModel.controllerEvent.observe(lifecycleOwner, Observer {
            configureViews(overlayView)
        })
    }

    fun toggleOverlayView(
        _micOn: Boolean,
        _cameraOn: Boolean,
        _screenShareOn: Boolean,
        updateWithCarriedData: Boolean,
        currentVideoBitrate: LiveData<Long?>,
        frameDropData: LiveData<Long>
    ): Boolean {

        if (!overlayVisible) {
            viewModel.currentVideoBitrate = currentVideoBitrate
            viewModel.frameDropData = frameDropData

            if (updateWithCarriedData) {
                viewModel.overlayFooterPanelViewModel.cameraOn = _cameraOn
                viewModel.overlayFooterPanelViewModel.micOn = _micOn
                viewModel.overlayFooterPanelViewModel.screenShareOn = _screenShareOn
            }
            drawExpandedUI()
        } else
            removeExpandedUI()

        return false
    }

    fun removeView(): Pair<Boolean, Boolean> {
        removeExpandedUI()
        return Pair(
            viewModel.overlayFooterPanelViewModel.micOn,
            viewModel.overlayFooterPanelViewModel.cameraOn
        )
    }


    fun setActionViewsInitState(streamCamera: Boolean, streamAudio: Boolean, screenShare: Boolean) {
        viewModel.overlayFooterPanelViewModel.setActionViewsInitState(
            streamCamera,
            streamAudio,
            screenShare
        )
        configureViews(overlayView)
    }

    override fun changePanelView(panel: OverlayPanel?) {
        //  panel.hashCode()
        panel?.let {
            overlayView?.let { view ->
                (view.content as FrameLayout).apply {
                    removeAllViews()
                    addView(it.getView())
                    //   invalidate()
                }
            }
        }
    }

    private fun configureViews(overlayView: View?) {
        overlayView?.apply {
            findViewById<ImageView>(R.id.ivCamera)?.apply {
                Glide.with(overlayView.context)
                    .load(if (viewModel.overlayFooterPanelViewModel.cameraOn) R.drawable.videocam_on else R.drawable.videocam_off)
                    .into(this)
            }
            findViewById<ImageView>(R.id.ivMute)?.apply {
                Glide.with(overlayView.context)
                    .load(if (viewModel.overlayFooterPanelViewModel.micOn) R.drawable.mic_on else R.drawable.mic_off)
                    .into(this)
            }
            findViewById<ImageView>(R.id.ivScreenShare)?.apply {
                Glide.with(overlayView.context)
                    .load(if (viewModel.overlayFooterPanelViewModel.screenShareOn) R.drawable.ic_shield_mode_off else R.drawable.ic_shield_mode_on)
                    .into(this)
            }
            findViewById<ImageView>(R.id.ivBitrate)?.apply {
                Glide.with(overlayView.context)
                    .load(if (overlayView.bitrate_slider.isVisible) R.drawable.ic_bitrate_selected else R.drawable.ic_bitrate_unselected)
                    .into(this)
            }


        }

    }

    private fun initializeViews(overlayView: View?) {
        overlayView?.apply {

            audioSlider = AudioSliderView(overlayView, viewModel.overlayFooterPanelViewModel)

            bitrateSlider = BitrateSliderView(
                overlayView,
                viewModel.overlayFooterPanelViewModel,
                selectedResolution
            )

            fun hideFrameDropAlert(coolDown: Boolean) {
                adjust_bitrate_info.visibility = View.GONE
                if (coolDown) frameDropCoolDownTime = System.currentTimeMillis() + FRAME_DROP_ALERT_COOLDOWN
            }

            findViewById<ImageView>(R.id.ivCamera)?.setOnClickListener {
                viewModel.overlayFooterPanelViewModel.toggleCamera()
                configureViews(this)
                hideFrameDropAlert(true)

            }
            findViewById<ImageView>(R.id.ivMute)?.setOnClickListener {
                onMicClicked()
                hideBitrateViewIfVisible(bitrate_slider)
                hideFrameDropAlert(true)
            }
            findViewById<ImageView>(R.id.ivScreenShare)?.setOnClickListener {
                viewModel.overlayFooterPanelViewModel.toggleScreenShare()
                configureViews(this)
                hideFrameDropAlert(true)
            }
            findViewById<ImageView>(R.id.ivStop)?.setOnClickListener {
                viewModel.overlayFooterPanelViewModel.toggleStream()
                hideFrameDropAlert(true)
            }

            findViewById<ImageView>(R.id.ivBitrate).setOnClickListener {
                toggleBitrateControlBarVisibility()
                configureViews(this)
                hideFrameDropAlert(true)
                if (showAudioControls) {
                    onMicClicked()
                }
            }

            findViewById<Chronometer>(R.id.streamTime).apply {
                sharedViewModel.showElapsedTime(this)
            }

            findViewById<View>(R.id.bitrateStat)?.run {
                bitrateView = VideoBitrateView(this, viewModel.currentVideoBitrate, lifecycleOwner)
            }

            viewModel.frameDropData?.observe(lifecycleOwner, Observer { dropRate ->
                adjust_bitrate_info.visibility = if (dropRate > FRAME_DROP_ALERT_THRESHOLD &&
                    System.currentTimeMillis() > frameDropCoolDownTime) View.VISIBLE else View.GONE
            })


        }
    }

    private fun onMicClicked() {
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.P) {
            showAudioControls = !showAudioControls
            setAudioControlBarVisibility()
        } else {
            viewModel.overlayFooterPanelViewModel.toggleMic()
            configureViews(overlayView)
        }
    }

    private fun setAudioControlBarVisibility() {
        overlayView?.audio_slider?.visibility = if (showAudioControls) View.VISIBLE else View.GONE
    }

    private fun hideBitrateViewIfVisible(view : View) {
        if (view.visibility == View.VISIBLE) toggleBitrateControlBarVisibility()
        configureViews(overlayView)
    }

    private fun toggleBitrateControlBarVisibility() {
        overlayView?.bitrate_slider?.visibility =
            if (overlayView!!.bitrate_slider.isVisible) View.GONE else View.VISIBLE
    }

    private fun drawExpandedUI() {
        overlayVisible = true
        listener.repositionBubble()
        val displayMetrics = context.resources.displayMetrics
        val overlayWidth = (displayMetrics.widthPixels * expandedUIScreenPercentage).toInt()
        overlayView =
            LayoutInflater.from(context).inflate(R.layout.overlay_portrait_expended_layout, null)
        initializeViews(overlayView)

        overlayView?.setOnTouchListener(object : View.OnTouchListener {
            override fun onTouch(v: View?, event: MotionEvent?): Boolean {
                event?.let {
                    if (it.action == MotionEvent.ACTION_UP) {
                        removeExpandedUI()
                    }
                }
                return true
            }
        })

        var flag: Int = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            flag = WindowManager.LayoutParams.TYPE_PHONE;
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            flag,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
            PixelFormat.TRANSLUCENT
        )

        //Specify the view position
        params.gravity =
            Gravity.TOP  //Initially view will be added to top-left corner

        params.x = 0
        params.y = 0
        windowManager.addView(overlayView, params)
        configureViews(overlayView)
    }

    private fun removeExpandedUI() {
        if (overlayVisible) {
            AnalyticsApiImpl.track(
                context,
                Constants.TRACK_CLOSE_STREAM_OVERLAY
            )
            overlayVisible = false
            overlayView?.run {
                windowManager.removeView(this)
                overlayView = null
            }
        }
    }

    fun resetViews(){
        bitrateSlider?.resetView()
    }
}