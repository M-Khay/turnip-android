package gg.turnip.streamer.ui.overlay.expanded

import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.view.*
import android.widget.Chronometer
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import com.bumptech.glide.Glide
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.realtime.ChannelType
import gg.turnip.realtime.EventType
import gg.turnip.realtime.Subscribe
import gg.turnip.realtime.TurnipRealTimeEventListener
import gg.turnip.streamer.R
import gg.turnip.streamer.donation.DonationEffect
import gg.turnip.streamer.encoder.video.Resolution
import gg.turnip.streamer.network.remote.ApiClient
import gg.turnip.streamer.service.FRAME_DROP_ALERT_THRESHOLD
import gg.turnip.streamer.ui.overlay.OverlaySharedViewModel
import gg.turnip.streamer.ui.overlay.expanded.audioSlider.AudioSliderView
import gg.turnip.streamer.ui.overlay.expanded.bitrateSlider.BitrateSliderView
import gg.turnip.streamer.ui.overlay.expanded.footer.OverlayFooterPanelViewModel
import gg.turnip.streamer.ui.overlay.expanded.panel.OverlayPanel
import gg.turnip.streamer.ui.overlay.expanded.panel.chatOverlay.ChatOverlayPanel
import gg.turnip.streamer.ui.overlay.expanded.panel.chatOverlay.ChatOverlayViewModel
import gg.turnip.streamer.ui.overlay.expanded.panel.donationOverlay.DonationOverlayModel
import gg.turnip.streamer.ui.overlay.expanded.panel.donationOverlay.DonationOverlayPanel
import gg.turnip.streamer.ui.overlay.expanded.panel.donationOverlay.DonationOverlayViewModel
import gg.turnip.streamer.ui.overlay.expanded.panel.effectsOverlay.EffectsOverlayModel
import gg.turnip.streamer.ui.overlay.expanded.panel.effectsOverlay.EffectsOverlayPanel
import gg.turnip.streamer.ui.overlay.expanded.panel.roomsOverlay.RoomsOverlayPanel
import gg.turnip.streamer.ui.overlay.expanded.panel.roomsOverlay.RoomsOverlayViewModel
import gg.turnip.streamer.ui.overlay.expanded.panel.subscribersOverlay.SubscribersOverlayPanel
import gg.turnip.streamer.ui.overlay.expanded.panel.subscribersOverlay.SubscribersOverlayViewModel
import gg.turnip.streamer.ui.overlay.expanded.streamReconnect.StreamReconnectView
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Log
import kotlinx.android.synthetic.main.streamer_overlay_expanded_footer_ui.view.*
import kotlinx.android.synthetic.main.streamer_overlay_expanded_ui.view.*
import kotlinx.android.synthetic.main.streamer_overlay_expended_potrait_ui.view.*
import kotlinx.android.synthetic.main.streamer_overlay_expended_potrait_ui.view.adjust_bitrate_info
import kotlinx.android.synthetic.main.streamer_overlay_expended_potrait_ui.view.audio_slider
import kotlinx.android.synthetic.main.streamer_overlay_expended_potrait_ui.view.bitrate_slider
import kotlinx.android.synthetic.main.streamer_overlay_expended_potrait_ui.view.coachmark_reconnect_stream
import kotlinx.android.synthetic.main.streamer_overlay_expended_potrait_ui.view.stream_reconnect_panel


class ExpandedPortraitOverlay(
    context: Context,
    lifecycleOwner: LifecycleOwner,
    private val listener: ExpandedPortraitOverlayListener,
    sharedViewModel: OverlaySharedViewModel,
    val chatViewModel : ChatOverlayViewModel,
    val donationViewModel : DonationOverlayViewModel,
    val subscriberViewModel : SubscribersOverlayViewModel,
    val roomViewModel : RoomsOverlayViewModel,
    val expandedOverlayViewModel : ExpandedOverlayViewModel,
    micOn: Boolean,
    cameraOn: Boolean,
    screenShareOn: Boolean,
    internalAudioFactor: Int,
    selectedBitrateFactor: Int,
    selectedResolution: Resolution.ResolutionValue?,
    repository: ApiClient,
    streamOn: () -> Boolean
) :
    BaseExpandedOverlay(
        context,
        lifecycleOwner,
        sharedViewModel,
        micOn,
        cameraOn,
        screenShareOn,
        internalAudioFactor,
        selectedBitrateFactor,
        selectedResolution,
        streamOn,
        repository,
        expandedOverlayViewModel
    ) {

    interface ExpandedPortraitOverlayListener {
        fun repositionBubble()
        fun applyDonationEffect(donationEffect: DonationEffect)
    }

    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

    private var TAG: String = ExpandedPortraitOverlay::class.java.simpleName
    private var overlayVisible: Boolean = false
    private var overlayView: View? = null
    private val expandedUIScreenPercentage = 0.73

    private var audioSlider: AudioSliderView? = null
    private var bitrateSlider: BitrateSliderView? = null
    private var streamReconnectView: StreamReconnectView? = null

    private var showAudioControls = false
    private var frameDropCoolDownTime: Long = System.currentTimeMillis() + INITIAL_FRAME_DROP_ALERT_COOLDOWN

    private val additionalUIComponentList = mutableListOf<View>()

    private var overlaySidePanel: OverlaySidePanel? = null
    private var chatOverlayPanel: ChatOverlayPanel? = null
    private var subscribersOverlayPanel: SubscribersOverlayPanel? = null
    private var donationOverlayPanel: DonationOverlayPanel? = null
    private var effectsOverlayPanel: EffectsOverlayPanel? = null
    private var roomOverlayPanel: RoomsOverlayPanel? = null
    private var effects = ArrayList<EffectsOverlayModel>()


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
                Log.e(
                    "Internal Audio EO",
                    "Audio ${this::class.java.canonicalName} to ${it.content}"
                )
                it.getContentIfNotHandled()?.let { percentage ->
                    sharedViewModel.setInternalAudioPercentage(percentage)
                }
            })

        viewModel.overlayFooterPanelViewModel.getSelectedBitrate().observe(lifecycleOwner,
            Observer {
                sharedViewModel.setSelectedBitrate(it)
            })

        viewModel.overlayFooterPanelViewModel.controllerEvent.observe(lifecycleOwner, Observer {
            configureViews(null)
        })

        viewModel.overlayFooterPanelViewModel.totalViewers.observe(lifecycleOwner, Observer {
            overlayView?.findViewById<TextView>(R.id.total_viewer_count)?.text = it.toString()
        })

        viewModel.overlayFooterPanelViewModel.currentViewers.observe(lifecycleOwner, Observer {
            overlayView?.findViewById<TextView>(R.id.live_count)?.text = it.toString()
        })

        chatViewModel.chatReplyEvents.observe(lifecycleOwner, Observer {
            sharedViewModel.sendChatReply(it)
        })

        donationViewModel.donationEvent.observe(lifecycleOwner, Observer { donation ->
            donation?.let { listener.applyDonationEffect(it) }
        })

        viewModel.forceReconnect.observe(lifecycleOwner, Observer {
            if (it) {
                sharedViewModel.handleEvent(OverlayFooterPanelViewModel.Controller.FORCE_RECONNECT)
            }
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
        configureViews(null)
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

    // pass the view to be made visible on click of respective viewId.
    // Otherwise pass null, null
    private fun configureViews(additionalView: View?) {
        additionalView?.let {
            toggleViewVisibility(additionalView)
        }
        hideAllUIComponentsExceptFor(additionalView)

        overlayView?.apply {
            findViewById<ImageView>(R.id.ivCamera)?.apply {
                Glide.with(this.context)
                    .load(if (viewModel.overlayFooterPanelViewModel.cameraOn) R.drawable.videocam_on else R.drawable.videocam_off)
                    .into(this)
            }
            findViewById<ImageView>(R.id.ivMute)?.apply {
                Glide.with(this.context)
                    .load(if (viewModel.overlayFooterPanelViewModel.micOn) R.drawable.mic_on else R.drawable.mic_off)
                    .into(this)
            }
            findViewById<ImageView>(R.id.ivScreenShare)?.apply {
                Glide.with(this.context)
                    .load(if (viewModel.overlayFooterPanelViewModel.screenShareOn) R.drawable.ic_shield_mode_off else R.drawable.ic_shield_mode_on)
                    .into(this)
            }
            findViewById<ImageView>(R.id.ivBitrate)?.apply {
                Glide.with(this.context)
                    .load(if (overlayView?.bitrate_slider?.isVisible == true) R.drawable.ic_bitrate_selected else R.drawable.ic_bitrate_unselected)
                    .into(this)
            }
            findViewById<ImageView>(R.id.ivReconnect)?.apply {
                Glide.with(this.context)
                    .load(if (overlayView?.stream_reconnect_panel?.isVisible == true) R.drawable.ic_reconnect_selected else R.drawable.ic_reconnect_unselected)
                    .into(this)
            }

        }

    }

    private fun initializeViews(overlayView: View?) {
        overlayView?.apply {
            if (shouldShowReconnectCoachmark()) {
                coachmark_reconnect_stream.visibility = View.VISIBLE
                Handler().postDelayed({
                    coachmark_reconnect_stream.visibility = View.GONE
                }, 5000)
            }


            audioSlider = AudioSliderView(
                overlayView,
                viewModel.overlayFooterPanelViewModel,
                sharedViewModel
            )

            bitrateSlider = BitrateSliderView(
                overlayView,
                viewModel.overlayFooterPanelViewModel,
                selectedResolution
            )


            fun hideFrameDropAlert(coolDown: Boolean) {
                adjust_bitrate_info.visibility = View.GONE
                if (coolDown) frameDropCoolDownTime =
                    System.currentTimeMillis() + FRAME_DROP_ALERT_COOLDOWN
            }
            streamReconnectView = StreamReconnectView(
                overlayView,
                viewModel.overlayFooterPanelViewModel,
                ::hideFrameDropAlert,
                sharedViewModel,
                lifecycleOwner
            )

            findViewById<ImageView>(R.id.ivCamera)?.setOnClickListener {
                viewModel.overlayFooterPanelViewModel.toggleCamera()
                configureViews(null)
                hideFrameDropAlert(true)

            }
            findViewById<ImageView>(R.id.ivMute)?.setOnClickListener {
                onMicClicked()
//                hideBitrateViewIfVisible(bitrate_slider)
                hideFrameDropAlert(true)
            }
            findViewById<ImageView>(R.id.ivScreenShare)?.setOnClickListener {
                viewModel.overlayFooterPanelViewModel.toggleScreenShare()
                configureViews(null)
                hideFrameDropAlert(true)
            }
            findViewById<ImageView>(R.id.ivStop)?.setOnClickListener {
                viewModel.overlayFooterPanelViewModel.toggleStream()
                hideFrameDropAlert(true)
            }

            findViewById<ImageView>(R.id.ivBitrate).setOnClickListener {
//                toggleBitrateControlBarVisibility()
                configureViews(overlayView.bitrate_slider)
                hideFrameDropAlert(true)
//                if (showAudioControls) {
//                    onMicClicked()
//                }
            }
            findViewById<ImageView>(R.id.ivReconnect).setOnClickListener {
//                toggleStreamReconnectPanelVisibility()
                configureViews(overlayView.stream_reconnect_panel)
            }

            findViewById<Chronometer>(R.id.streamTime).apply {
                sharedViewModel.showElapsedTime(this)
            }


            viewModel.frameDropData?.observe(lifecycleOwner, Observer { dropRate ->
                if (coachmark_reconnect_stream.isVisible.not())
                    adjust_bitrate_info.visibility = if (dropRate > FRAME_DROP_ALERT_THRESHOLD &&
                        System.currentTimeMillis() > frameDropCoolDownTime
                    ) View.VISIBLE else View.GONE
            })

            findViewById<FrameLayout>(R.id.content)?.apply {
                overlaySidePanel = OverlaySidePanel(overlayView,this@ExpandedPortraitOverlay)
                chatOverlayPanel = ChatOverlayPanel(this, lifecycleOwner, chatViewModel)
                subscribersOverlayPanel =
                    SubscribersOverlayPanel(this, lifecycleOwner, subscriberViewModel)
                donationOverlayPanel =
                    DonationOverlayPanel(this, lifecycleOwner,donationViewModel)
                effectsOverlayPanel = EffectsOverlayPanel(this, effects)
                roomOverlayPanel = RoomsOverlayPanel(this,lifecycleOwner, roomViewModel,::removeExpandedUI)
                //  removeView(this)
                addView(chatOverlayPanel!!.getView())
            }


            val listOfOverlays = ArrayList<OverlayPanel>()
            chatOverlayPanel?.let { listOfOverlays.add(it) }
            subscribersOverlayPanel?.let { listOfOverlays.add(it) }
            effectsOverlayPanel?.let { listOfOverlays.add(it) }
            donationOverlayPanel?.let { listOfOverlays.add(it) }
            roomOverlayPanel?.let { listOfOverlays.add(it) }
            overlaySidePanel?.pushOverlayPanelObject(listOfOverlays)



        }
    }

    private fun showReconnectCoachmark() {
    }

    private fun onMicClicked() {
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.P) {
            showAudioControls = !showAudioControls
//            setAudioControlBarVisibility()
            configureViews(overlayView?.audio_slider)
        } else {
            viewModel.overlayFooterPanelViewModel.toggleMic()
            configureViews(null)
        }
    }

    private fun hideIfVisible(view: View) {
        if (view.visibility == View.VISIBLE) view.visibility = View.GONE
    }


    private fun hideAllUIComponentsExceptFor(view: View?) {
        additionalUIComponentList.forEach {
            if (it.id != view?.id) {
                hideIfVisible(it)
            }
        }
    }

    private fun toggleViewVisibility(view: View) {
        view.visibility = if (view.isVisible) View.GONE else View.VISIBLE
    }


    private fun setAudioControlBarVisibility() {
        overlayView?.audio_slider?.visibility = if (showAudioControls) View.VISIBLE else View.GONE
    }

    private fun hideBitrateViewIfVisible(view: View) {
        if (view.visibility == View.VISIBLE) toggleBitrateControlBarVisibility()
        configureViews(null)
    }

    private fun toggleBitrateControlBarVisibility() {
        overlayView?.bitrate_slider?.visibility =
            if (overlayView!!.bitrate_slider.isVisible) View.GONE else View.VISIBLE
    }

    private fun toggleStreamReconnectPanelVisibility() {
        overlayView?.coachmark_reconnect_stream?.visibility = View.GONE

        overlayView?.stream_reconnect_panel?.visibility =
            if (overlayView?.stream_reconnect_panel?.isVisible == true) View.GONE else View.VISIBLE
    }

    private fun drawExpandedUI() {
        overlayVisible = true
        listener.repositionBubble()
        val displayMetrics = context.resources.displayMetrics
        val overlayWidth = (displayMetrics.widthPixels * expandedUIScreenPercentage).toInt()
        if (overlayView == null) {
            overlayView =
                LayoutInflater.from(context)
                    .inflate(R.layout.streamer_portrait_overlay, null)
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
        }

        var flag: Int = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY or WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            flag = WindowManager.LayoutParams.TYPE_PHONE;
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            flag, WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
            PixelFormat.TRANSLUCENT
        )

        //Specify the view position
        params.gravity =
            Gravity.TOP  //Initially view will be added to top-left corner

        params.x = 0
        params.y = 0
        windowManager.addView(overlayView, params)
        configureViews(null)
        initAdditionalComponentViewList()
    }

    private fun initAdditionalComponentViewList() {
        overlayView?.let {
            additionalUIComponentList.add(it.bitrate_slider)
            additionalUIComponentList.add(it.stream_reconnect_panel)
            additionalUIComponentList.add(it.audio_slider)
        }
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
//                overlayView = null
            }
            removeCoachMarks()

        }
    }

    private fun removeCoachMarks() {
            overlayView?.coachmark_reconnect_stream?.visibility = View.GONE
    }

    fun resetViews() {
        bitrateSlider?.resetView()
    };

}