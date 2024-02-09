package gg.turnip.streamer.ui.overlay.expanded

import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.core.view.isVisible
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import com.bumptech.glide.Glide
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.streamer.R
import gg.turnip.streamer.databinding.StreamerPortraitOverlayBinding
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
    private var overlayView: StreamerPortraitOverlayBinding? = null
    private val expandedUIScreenPercentage = 0.73

    private var audioSliderView: AudioSliderView? = null
    private var bitrateSliderView: BitrateSliderView? = null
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
            overlayView?.totalViewerCount?.text = it.toString()
        })

        viewModel.overlayFooterPanelViewModel.currentViewers.observe(lifecycleOwner, Observer {
            overlayView?.liveCount?.text = it.toString()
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
            ivCamera?.apply {
                Glide.with(this.context)
                    .load(if (viewModel.overlayFooterPanelViewModel.cameraOn) R.drawable.videocam_on else R.drawable.videocam_off)
                    .into(this)
            }
            ivMute?.apply {
                Glide.with(this.context)
                    .load(if (viewModel.overlayFooterPanelViewModel.micOn) R.drawable.mic_on else R.drawable.mic_off)
                    .into(this)
            }
            ivScreenShare?.apply {
                Glide.with(this.context)
                    .load(if (viewModel.overlayFooterPanelViewModel.screenShareOn) R.drawable.ic_shield_mode_off else R.drawable.ic_shield_mode_on)
                    .into(this)
            }
            ivBitrate?.apply {
                Glide.with(this.context)
                    .load(if (bitrateSlider?.isVisible == true) R.drawable.ic_bitrate_selected else R.drawable.ic_bitrate_unselected)
                    .into(this)
            }
            ivReconnect?.apply {
                Glide.with(this.context)
                    .load(if (overlayView?.streamReconnectPanel?.isVisible == true) R.drawable.ic_reconnect_selected else R.drawable.ic_reconnect_unselected)
                    .into(this)
            }

        }

    }

    private fun initializeViews() {
        overlayView?.apply {
            if (shouldShowReconnectCoachmark()) {
                root.findViewById<View>(R.id.coachmark_reconnect_stream).visibility = View.VISIBLE
                Handler().postDelayed({
                    root.findViewById<View>(R.id.coachmark_reconnect_stream).visibility = View.GONE
                }, 5000)
            }


            audioSliderView = AudioSliderView(
                audioSlider,
                viewModel.overlayFooterPanelViewModel,
                sharedViewModel
            )

            bitrateSliderView = BitrateSliderView(
                bitrateSlider,
                viewModel.overlayFooterPanelViewModel,
                selectedResolution
            )


            fun hideFrameDropAlert(coolDown: Boolean) {
                adjustBitrateInfo.visibility = View.GONE
                if (coolDown) frameDropCoolDownTime =
                    System.currentTimeMillis() + FRAME_DROP_ALERT_COOLDOWN
            }
            streamReconnectView = StreamReconnectView(
                root,
                viewModel.overlayFooterPanelViewModel,
                ::hideFrameDropAlert,
                sharedViewModel,
                this@ExpandedPortraitOverlay.lifecycleOwner
            )

            ivCamera?.setOnClickListener {
                viewModel.overlayFooterPanelViewModel.toggleCamera()
                configureViews(null)
                hideFrameDropAlert(true)

            }
            ivMute?.setOnClickListener {
                onMicClicked()
                hideFrameDropAlert(true)
            }
            ivScreenShare?.setOnClickListener {
                viewModel.overlayFooterPanelViewModel.toggleScreenShare()
                configureViews(null)
                hideFrameDropAlert(true)
            }
            ivStop?.setOnClickListener {
                viewModel.overlayFooterPanelViewModel.toggleStream()
                hideFrameDropAlert(true)
            }

            ivBitrate.setOnClickListener {
//                toggleBitrateControlBarVisibility()
                configureViews(bitrateSlider)
                hideFrameDropAlert(true)
//                if (showAudioControls) {
//                    onMicClicked()
//                }
            }
            ivReconnect.setOnClickListener {
//                toggleStreamReconnectPanelVisibility()
                configureViews(streamReconnectPanel)
            }

            streamTime.apply {
                sharedViewModel.showElapsedTime(this)
            }


            viewModel.frameDropData?.observe(this@ExpandedPortraitOverlay.lifecycleOwner, Observer { dropRate ->
                if (coachmarkReconnectStream.isVisible.not())
                    adjustBitrateInfo.visibility = if (dropRate > FRAME_DROP_ALERT_THRESHOLD &&
                        System.currentTimeMillis() > frameDropCoolDownTime
                    ) View.VISIBLE else View.GONE
            })

            (content as FrameLayout).apply {
                overlaySidePanel = OverlaySidePanel(overlayView!!.root,this@ExpandedPortraitOverlay)
                chatOverlayPanel = ChatOverlayPanel(this, this@ExpandedPortraitOverlay.lifecycleOwner, chatViewModel)
                subscribersOverlayPanel =
                    SubscribersOverlayPanel(this, this@ExpandedPortraitOverlay.lifecycleOwner, subscriberViewModel)
                donationOverlayPanel =
                    DonationOverlayPanel(this, this@ExpandedPortraitOverlay.lifecycleOwner,donationViewModel)
                effectsOverlayPanel = EffectsOverlayPanel(this, effects)
                roomOverlayPanel = RoomsOverlayPanel(this,this@ExpandedPortraitOverlay.lifecycleOwner, roomViewModel,::removeExpandedUI)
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
            configureViews(overlayView?.audioSlider)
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

    private fun hideBitrateViewIfVisible(view: View) {
        if (view.visibility == View.VISIBLE) toggleBitrateControlBarVisibility()
        configureViews(null)
    }

    private fun toggleBitrateControlBarVisibility() {
        overlayView?.bitrateSlider?.visibility =
            if (overlayView?.bitrateSlider?.isVisible == true) View.GONE else View.VISIBLE
    }

    private fun drawExpandedUI() {
        overlayVisible = true
        listener.repositionBubble()
        val displayMetrics = context.resources.displayMetrics
        if (overlayView == null) {
            overlayView = DataBindingUtil.inflate(LayoutInflater.from(context),R.layout.streamer_portrait_overlay,null,false)

            initializeViews()

            overlayView!!.root.setOnTouchListener(object : View.OnTouchListener {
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
        windowManager.addView(overlayView!!.root, params)
        configureViews(null)
        initAdditionalComponentViewList()
    }

    private fun initAdditionalComponentViewList() {
        overlayView?.let {
            additionalUIComponentList.add(it.bitrateSlider)
            additionalUIComponentList.add(it.streamReconnectPanel)
            additionalUIComponentList.add(it.audioSlider)
        }
    }


    private fun removeExpandedUI() {
        if (overlayVisible) {
            AnalyticsApiImpl.track(
                context,
                Constants.TRACK_CLOSE_STREAM_OVERLAY
            )
            overlayVisible = false
            overlayView?.root.run {
                windowManager.removeView(this)
//                overlayView = null
            }
            removeCoachMarks()

        }
    }

    private fun removeCoachMarks() {
            overlayView?.coachmarkReconnectStream?.visibility = View.GONE
    }

    fun resetViews() {
        bitrateSliderView?.resetView()
    };

}