package gg.turnip.streamer.ui.overlay.expanded

import android.content.Context
import android.graphics.PixelFormat
import android.util.Log
import android.view.*
import android.widget.FrameLayout
import android.widget.RelativeLayout
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.Observer
import gg.turnip.realtime.*
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.overlay.OverlayManager
import gg.turnip.streamer.ui.overlay.OverlaySharedViewModel
import gg.turnip.streamer.ui.overlay.expanded.footer.OverlayFooterPanel
import gg.turnip.streamer.ui.overlay.expanded.footer.OverlayFooterPanelViewModel
import gg.turnip.streamer.ui.overlay.expanded.panel.OverlayPanel
import gg.turnip.streamer.ui.overlay.expanded.panel.chatOverlay.ChatOverlayModel
import gg.turnip.streamer.ui.overlay.expanded.panel.chatOverlay.ChatOverlayPanel
import gg.turnip.streamer.ui.overlay.expanded.panel.donationOverlay.DonationOverlayModel
import gg.turnip.streamer.ui.overlay.expanded.panel.donationOverlay.DonationOverlayPanel
import gg.turnip.streamer.ui.overlay.expanded.panel.effectsOverlay.EffectsOverlayModel
import gg.turnip.streamer.ui.overlay.expanded.panel.effectsOverlay.EffectsOverlayPanel
import gg.turnip.streamer.ui.overlay.expanded.panel.subscribersOverlay.SubscribersOverlayModel
import gg.turnip.streamer.ui.overlay.expanded.panel.subscribersOverlay.SubscribersOverlayPanel
import kotlinx.android.synthetic.main.streamer_overlay_expanded_ui.view.*

class ExpandedOverlay(
    val context: Context,
    private val lifecycleOwner: LifecycleOwner,
    private val listener: ExpandedOverlayListener,
    private val sharedViewModel: OverlaySharedViewModel,
    micOn: Boolean,
    cameraOn: Boolean,
    streamOn: () -> Boolean
) :
    OverlaySidePanel.OverlaySidePanelClickListener {

    interface ExpandedOverlayListener {
        fun repositionBubble()
    }

    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val viewModel = ExpandedOverlayViewModel(micOn, cameraOn, streamOn)
    private val realTimeApi = TurnipRealTimeApiImpl()

    private var TAG: String = ExpandedOverlay::class.java.simpleName
    private var overlayVisible: Boolean = false
    private var overlayView: View? = null
    private val expandedUIScreenPercentage = 0.73
    private var overlaySidePanel: OverlaySidePanel? = null
    private var chatOverlayPanel: ChatOverlayPanel? = null
    private var subscribersOverlayPanel: SubscribersOverlayPanel? = null
    private var donationOverlayPanel: DonationOverlayPanel? = null
    private var effectsOverlayPanel: EffectsOverlayPanel? = null
    private var chats = ArrayList<ChatOverlayModel>()
    private var subscribers = ArrayList<SubscribersOverlayModel>()
    private var donations = ArrayList<DonationOverlayModel>()
    private var effects = ArrayList<EffectsOverlayModel>()
    private var footerPanel: OverlayFooterPanel? = null


    init {
        initializePanels()
        realTimeApi.connect()
        wireObserver()
    }

    private fun wireObserver() {
        viewModel.overlayFooterPanelViewModel.controllerEvent.observe(lifecycleOwner, Observer {
            sharedViewModel.handleEvent(it)
        })
        sharedViewModel.streamStatus.observe(lifecycleOwner, Observer {
            viewModel.overlayFooterPanelViewModel.streamStatusUpdated(it)
        })
    }

    fun toggleOverlayView() {
        if (!overlayVisible)
            drawExpandedUI()
        else
            removeExpandedUI()
    }

    fun removeView() {
        removeExpandedUI()
    }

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
        realTimeApi.subscribe(subscribe, object : TurnipRealTimeEventListener {
            override fun onEvent(channelType: ChannelType, eventType: EventType, data: String) {
                Log.d(
                    "Pusher Event",
                    "channel: ${channelType.channelName}  event: ${eventType.eventName} data: $data"
                )
                viewModel.parseJSON(channelType, eventType, data)
            }
        })
    }

    fun setInitialCameraAndAudioState(streamCamera: Boolean, streamAudio: Boolean) {
        viewModel.overlayFooterPanelViewModel.setInitialCameraAndAudioState(streamCamera, streamAudio)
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

    private fun initializeSampleChatData() {
        /**
         * Sample Chat overlay data
         * */
        chats.add(
            ChatOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Hey shout out for me"
            )
        )
        chats.add(
            ChatOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Rana"
            )
        )
        chats.add(
            ChatOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Rana"
            )
        )
        chats.add(
            ChatOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Rana"
            )
        )
        chats.add(
            ChatOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Rana"
            )
        )
        chats.add(
            ChatOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Rana"
            )
        )
        chats.add(
            ChatOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Rana"
            )
        )
        chats.add(
            ChatOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Rana"
            )
        )
        chats.add(
            ChatOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Rana"
            )
        )
        chats.add(
            ChatOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Rana"
            )
        )
        chats.add(
            ChatOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Rana"
            )
        )
    }

    private fun initializeSampleDonationsData() {
        /**
         * Sample Chat overlay data
         * */
        donations.add(
            DonationOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Hey shout out for me",
                "50000"
            )
        )
        donations.add(
            DonationOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Hey shout out for me",
                "50000"
            )
        )
        donations.add(
            DonationOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Hey shout out for me",
                "50000"
            )
        )
        donations.add(
            DonationOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Hey shout out for me",
                "50000"
            )
        )
        donations.add(
            DonationOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Hey shout out for me",
                "50000"
            )
        )
        donations.add(
            DonationOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Hey shout out for me",
                "50000"
            )
        )
        donations.add(
            DonationOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Hey shout out for me",
                "50000"
            )
        )
        donations.add(
            DonationOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Hey shout out for me",
                "50000"
            )
        )
        donations.add(
            DonationOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Hey shout out for me",
                "50000"
            )
        )
        donations.add(
            DonationOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Hey shout out for me",
                "50000"
            )
        )
        donations.add(
            DonationOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Hey shout out for me",
                "50000"
            )
        )
        donations.add(
            DonationOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Hey shout out for me",
                "50000"
            )
        )
        donations.add(
            DonationOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Hey shout out for me",
                "50000"
            )
        )
        donations.add(
            DonationOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Hey shout out for me",
                "50000"
            )
        )
        donations.add(
            DonationOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Hey shout out for me",
                "50000"
            )
        )
        donations.add(
            DonationOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Hey shout out for me",
                "50000"
            )
        )
    }

    private fun initializeSampleEffectsData() {
        /**
         * Sample Chat overlay data
         * */
        effects.add(
            EffectsOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg"
            )
        )
        effects.add(
            EffectsOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg"
            )
        )
        effects.add(
            EffectsOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg"
            )
        )
        effects.add(
            EffectsOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg"
            )
        )
        effects.add(
            EffectsOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg"
            )
        )
        effects.add(
            EffectsOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg"
            )
        )
        effects.add(
            EffectsOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg"
            )
        )
        effects.add(
            EffectsOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg"
            )
        )
        effects.add(
            EffectsOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg"
            )
        )
        effects.add(
            EffectsOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg"
            )
        )
        effects.add(
            EffectsOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg"
            )
        )
        effects.add(
            EffectsOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg"
            )
        )
        effects.add(
            EffectsOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg"
            )
        )
        effects.add(
            EffectsOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg"
            )
        )
        effects.add(
            EffectsOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg"
            )
        )
        effects.add(
            EffectsOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg"
            )
        )
        effects.add(
            EffectsOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg"
            )
        )
        effects.add(
            EffectsOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg"
            )
        )
        effects.add(
            EffectsOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg"
            )
        )
        effects.add(
            EffectsOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg"
            )
        )
        effects.add(
            EffectsOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg"
            )
        )
        effects.add(
            EffectsOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg"
            )
        )
    }

    private fun initializeSampleSubscribersData() {
        /**
         * Sample Chat overlay data
         * */
        subscribers.add(
            SubscribersOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Hey shout out for me"
            )
        )
        subscribers.add(
            SubscribersOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Hey shout out for me"
            )
        )
        subscribers.add(
            SubscribersOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Hey shout out for me"
            )
        )
        subscribers.add(
            SubscribersOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Hey shout out for me"
            )
        )
        subscribers.add(
            SubscribersOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Hey shout out for me"
            )
        )
        subscribers.add(
            SubscribersOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Hey shout out for me"
            )
        )
        subscribers.add(
            SubscribersOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Hey shout out for me"
            )
        )
        subscribers.add(
            SubscribersOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Hey shout out for me"
            )
        )
        subscribers.add(
            SubscribersOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Hey shout out for me"
            )
        )
        subscribers.add(
            SubscribersOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Hey shout out for me"
            )
        )
        subscribers.add(
            SubscribersOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Hey shout out for me"
            )
        )
        subscribers.add(
            SubscribersOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Hey shout out for me"
            )
        )
        subscribers.add(
            SubscribersOverlayModel(
                "https://image.freepik.com/free-vector/young-man-wear-masks-use-alcohol-antiseptic-gel-clean-hands-prevent-germs_213307-148.jpg",
                "Vikas",
                "Hey shout out for me"
            )
        )
    }

    private fun initializePanels() {
        //TODO: create all side panel objects here and push then to this class
        //  overlaySidePanel!!.pushOverlayPanelObject()

        //meed to remove these when live data will be implemented
        //   initializeSampleChatData()
        // initializeSampleSubscribersData()
        initializeSampleDonationsData()
        initializeSampleEffectsData()
    }

    private fun initializeViews(overlayView: View?) {
        overlayView?.run {
            findViewById<View>(R.id.footer)?.run {
                footerPanel =
                    OverlayFooterPanel(this, lifecycleOwner, viewModel.overlayFooterPanelViewModel)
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
        }
    }

    private fun drawExpandedUI() {
        overlayVisible = true
        listener.repositionBubble()
        val displayMetrics = context.resources.displayMetrics
        val overlayWidth = (displayMetrics.widthPixels * expandedUIScreenPercentage).toInt()
        overlayView =
            LayoutInflater.from(context).inflate(R.layout.streamer_overlay_expanded_ui, null)
        initializeViews(overlayView)

        val listOfOverlays = ArrayList<OverlayPanel>()
        chatOverlayPanel?.let { listOfOverlays.add(it) }
        subscribersOverlayPanel?.let { listOfOverlays.add(it) }
        effectsOverlayPanel?.let { listOfOverlays.add(it) }
        donationOverlayPanel?.let { listOfOverlays.add(it) }
        overlaySidePanel?.pushOverlayPanelObject(listOfOverlays)

        val params = WindowManager.LayoutParams(
            overlayWidth,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )

        //Specify the view position
        params.gravity =
            Gravity.TOP or Gravity.RIGHT //Initially view will be added to top-left corner

        params.x = 0
        params.y = 0
        windowManager.addView(overlayView, params)
    }

    private fun removeExpandedUI() {
        overlayVisible = false
        overlayView?.run {
            windowManager.removeView(this)
            overlayView = null
        }
    }
}