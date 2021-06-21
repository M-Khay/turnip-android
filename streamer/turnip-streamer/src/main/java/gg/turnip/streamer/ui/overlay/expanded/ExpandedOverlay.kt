package gg.turnip.streamer.ui.overlay.expanded

import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.view.*
import android.view.WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
import android.widget.Chronometer
import android.widget.FrameLayout
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.*
import gg.turnip.streamer.R
import gg.turnip.streamer.donation.DonationEffect
import gg.turnip.streamer.encoder.video.Resolution
import gg.turnip.streamer.service.FRAME_DROP_ALERT_THRESHOLD
import gg.turnip.streamer.ui.overlay.OverlaySharedViewModel
import gg.turnip.streamer.ui.overlay.expanded.footer.OverlayFooterPanel
import gg.turnip.streamer.ui.overlay.expanded.panel.OverlayPanel
import gg.turnip.streamer.ui.overlay.expanded.panel.chatOverlay.ChatOverlayPanel
import gg.turnip.streamer.ui.overlay.expanded.panel.donationOverlay.DonationEntity
import gg.turnip.streamer.ui.overlay.expanded.panel.donationOverlay.DonationOverlayPanel
import gg.turnip.streamer.ui.overlay.expanded.panel.effectsOverlay.EffectsOverlayModel
import gg.turnip.streamer.ui.overlay.expanded.panel.effectsOverlay.EffectsOverlayPanel
import gg.turnip.streamer.ui.overlay.expanded.panel.subscribersOverlay.SubscribersOverlayPanel
import gg.turnip.streamer.ui.streamSetup.streamView.Font
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Log
import kotlinx.android.synthetic.main.streamer_overlay_expanded_footer_ui.view.*
import kotlinx.android.synthetic.main.streamer_overlay_expanded_ui.view.*
import kotlinx.android.synthetic.main.streamer_overlay_expanded_ui.view.ui_view
import kotlin.collections.ArrayList


const val FRAME_DROP_ALERT_COOLDOWN = 60 * 1000

class ExpandedOverlay(
    context: Context,
    lifecycleOwner: LifecycleOwner,
    private val listener: ExpandedOverlayListener,
    sharedViewModel: OverlaySharedViewModel,
    micOn: Boolean,
    cameraOn: Boolean,
    screenShareOn: Boolean,
    internalAudioFactor: Int,
    selectedBitrateFactor: Int,
    selectedResolution: Resolution.ResolutionValue?,
    streamOn: () -> Boolean
) :
    BaseExpandedOverlay(context, lifecycleOwner, sharedViewModel, micOn, cameraOn, screenShareOn, internalAudioFactor, selectedBitrateFactor, selectedResolution, streamOn) {

    interface ExpandedOverlayListener {
        fun repositionBubble()
        fun applyDonationEffect(donationEffect: DonationEffect)
    }

    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

    private var TAG: String = ExpandedOverlay::class.java.simpleName
    private var overlayVisible: Boolean = false
    private var overlayView: View? = null
    private var overlayUIView: View? = null
    private val expandedUIScreenPercentage = 0.73
    private var overlaySidePanel: OverlaySidePanel? = null
    private var chatOverlayPanel: ChatOverlayPanel? = null
    private var subscribersOverlayPanel: SubscribersOverlayPanel? = null
    private var donationOverlayPanel: DonationOverlayPanel? = null
    private var effectsOverlayPanel: EffectsOverlayPanel? = null
    private var effects = ArrayList<EffectsOverlayModel>()
    private var footerPanel: OverlayFooterPanel? = null
    private var frameDropCoolDownTime: Long = 0
    init {
        realTimeApi?.connect()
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
                it.getContentIfNotHandled()?.let { percentage ->
                    sharedViewModel.setInternalAudioPercentage(percentage)
                }
            })

        viewModel.overlayFooterPanelViewModel.getSelectedBitrate().observe(lifecycleOwner,
            Observer {
                sharedViewModel.setSelectedBitrate(it)
            })

        //TODO: Remove after testing
        viewModel.chatViewModel.chatEvents.observe(lifecycleOwner, Observer {
            listener.applyDonationEffect(getDonationEffect())
        })

        viewModel.donationViewModel.donationEvent.observe(lifecycleOwner, Observer { donation ->
            listener.applyDonationEffect(prepareDonationEffect(donation))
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
        viewModel.currentVideoBitrate = currentVideoBitrate
        viewModel.frameDropData = frameDropData
        if (!overlayVisible) {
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

    override fun overlayCleanUp() {
        viewModel.cleanUp()
    }

    fun isOverlayShown() = overlayVisible

    fun subscribeEvents(channelId: String) {
        //TODO: change channel as it will be something related to stream id or user id
        val subscribe = Subscribe(
            channelId ?: "",
            listOf<EventType>(
                EventType.CHAT,
                EventType.DONATION,
                EventType.SUBSCRIPTION,
                EventType.STATS
            )
        )
        realTimeApi?.subscribe(subscribe, object : TurnipRealTimeEventListener {
            override fun onEvent(channelType: ChannelType, eventType: EventType, data: String) {
                Log.d(
                    "Pusher Event",
                    "channel: ${channelType.channelName}  event: ${eventType.eventName} data: $data"
                )
                viewModel.parseJSON(channelType, eventType, data, context)
            }
        })
    }

    fun setActionViewsInitState(streamCamera: Boolean, streamAudio: Boolean, screenShare: Boolean) {
        viewModel.overlayFooterPanelViewModel.setActionViewsInitState(
            streamCamera,
            streamAudio,
            screenShare
        )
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

    private fun initializeViews(overlayView: View?) {
        overlayView?.run {

            if(is_first_time_overlay_opened) {
                coachmark_reconnect_stream.visibility = View.VISIBLE
            }
            fun hideFrameDropAlert(coolDown: Boolean) {
                adjust_bitrate_info.visibility = View.GONE
                if (coolDown) frameDropCoolDownTime =
                    System.currentTimeMillis() + FRAME_DROP_ALERT_COOLDOWN
            }

            findViewById<View>(R.id.footer)?.run {
                footerPanel =
                    OverlayFooterPanel(
                        this,
                        lifecycleOwner,
                        viewModel.overlayFooterPanelViewModel,
                        selectedResolution,
                        ::hideFrameDropAlert,
                        sharedViewModel
                    )
            }

            findViewById<View>(R.id.side_panel)?.run {
                overlaySidePanel = OverlaySidePanel(this, this@ExpandedOverlay)
            }

            findViewById<FrameLayout>(R.id.content)?.apply {

                chatOverlayPanel = ChatOverlayPanel(this, lifecycleOwner, viewModel.chatViewModel)
                subscribersOverlayPanel =
                    SubscribersOverlayPanel(this, lifecycleOwner, viewModel.subscriberViewModel)
                donationOverlayPanel =
                    DonationOverlayPanel(this, lifecycleOwner, viewModel.donationViewModel)
                effectsOverlayPanel = EffectsOverlayPanel(this, effects)
                //  removeView(this)
                addView(chatOverlayPanel!!.getView())
            }


            viewModel.frameDropData?.observe(lifecycleOwner, Observer { dropRate ->
                adjust_bitrate_info.visibility =
                    if (dropRate > FRAME_DROP_ALERT_THRESHOLD && System.currentTimeMillis() > frameDropCoolDownTime) View.VISIBLE else View.GONE
            })
        }
        overlayView?.apply {
            findViewById<Chronometer>(R.id.streamTime).apply {
                sharedViewModel.showElapsedTime(this)
            }
        }
    }

    //TODO: update this with DonationEntity in parameter and preparing DonationEffect based on it
    private fun getDonationEffect(): DonationEffect = DonationEffect(
        R.drawable.donation_asset,
        Font.RUBIK_MEDIUM,
        "Xeno Gamer just donated $200",
        10f,
        Color.WHITE,
        20f,
        100f
    )

    private fun prepareDonationEffect(donation: DonationEntity): DonationEffect = DonationEffect(
        R.drawable.donation_asset,
        Font.RUBIK_MEDIUM,
        "${donation.user?.name} just donated ${donation.payload?.donation?.currency}${donation.payload?.donation?.amountText}",
        10f,
        Color.WHITE,
        20f,
        100f
    )

    private fun drawExpandedUI() {
        overlayVisible = true
        listener.repositionBubble()
        val displayMetrics = context.resources.displayMetrics
        val overlayWidth = (displayMetrics.widthPixels * expandedUIScreenPercentage).toInt()
        if (overlayView == null) {
            overlayView =
                LayoutInflater.from(context).inflate(R.layout.streamer_overlay_expanded_ui, null)
            initializeViews(overlayView)


            overlayUIView = overlayView?.ui_view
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

            val listOfOverlays = ArrayList<OverlayPanel>()
            chatOverlayPanel?.let { listOfOverlays.add(it) }
            subscribersOverlayPanel?.let { listOfOverlays.add(it) }
            effectsOverlayPanel?.let { listOfOverlays.add(it) }
            donationOverlayPanel?.let { listOfOverlays.add(it) }
            overlaySidePanel?.pushOverlayPanelObject(listOfOverlays)
        }

        var flag: Int = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            flag = WindowManager.LayoutParams.TYPE_PHONE;
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            flag,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
            PixelFormat.TRANSLUCENT
        )

        //Specify the view position
        params.gravity =
            Gravity.TOP or Gravity.RIGHT //Initially view will be added to top-left corner

        params.x = 0
        params.y = 0
        windowManager.addView(overlayView, params)
        footerPanel?.setupView()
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
            is_first_time_overlay_opened = false
        }
    }


    fun resetViews() {
        footerPanel?.resetBitrateSliderView()
    }
}