package gg.turnip.streamer.ui.overlay

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.app.NotificationManager
import android.app.NotificationManager.*
import android.content.Context
import android.content.Context.NOTIFICATION_SERVICE
import android.content.Context.WINDOW_SERVICE
import android.content.DialogInterface
import android.content.Intent
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.graphics.Rect
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.SystemClock
import android.provider.Settings
import android.view.*
import android.view.WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
import android.view.animation.AnimationUtils
import android.widget.*
import androidx.annotation.RequiresApi
import androidx.cardview.widget.CardView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.turnip_audio.AudioSpeakerListener
import com.example.turnip_audio.TurnipAudioApi
import com.example.turnip_audio.data.SpeakerData
import com.facebook.appevents.AppEventsConstants
import com.squareup.moshi.Moshi
import gg.turnip.analytics.AnalyticsApi
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.android.recorder_api.Status
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.*
import gg.turnip.streamer.R
import gg.turnip.streamer.camera.TurnipCameraManager
import gg.turnip.streamer.donation.DonationEffect
import gg.turnip.streamer.encoder.video.Resolution
import gg.turnip.streamer.network.remote.ApiClient
import gg.turnip.streamer.service.StreamService
import gg.turnip.streamer.ui.overlay.expanded.ExpandedOverlay
import gg.turnip.streamer.ui.overlay.expanded.ExpandedOverlayViewModel
import gg.turnip.streamer.ui.overlay.expanded.ExpandedPortraitOverlay
import gg.turnip.streamer.ui.overlay.expanded.RecorderExpandedOverlay
import gg.turnip.streamer.ui.overlay.expanded.footer.OverlayFooterPanelViewModel
import gg.turnip.streamer.ui.overlay.expanded.panel.chatOverlay.ChatOverlayViewModel
import gg.turnip.streamer.ui.overlay.expanded.panel.chatOverlay.ChatReplyOverlayModel
import gg.turnip.streamer.ui.overlay.expanded.panel.donationOverlay.DonationOverlayViewModel
import gg.turnip.streamer.ui.overlay.expanded.panel.roomsOverlay.RoomsOverlayViewModel
import gg.turnip.streamer.ui.overlay.expanded.panel.subscribersOverlay.SubscribersOverlayViewModel
import gg.turnip.streamer.utils.Config
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Constants.Analytics.BUBBLE_NOT_VISIBLE
import gg.turnip.streamer.utils.Constants.Analytics.REMOVING_BUBBLE
import gg.turnip.streamer.utils.Constants.Analytics.SHOWING_BUBBLE
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.Prefs
import gg.turnip.streamer.utils.ui.InfoTooltip
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import java.util.*
import kotlinx.coroutines.*

class OverlayManager(
    val context: Context,
    val lifecycleOwner: LifecycleOwner,
    val listener: OverlayListener? = null,
    private var cameraOn: Boolean = true,
    private var micOn: Boolean = true,
    private var screenShareOn: Boolean = true,
    private var internalAudioPercentage: Int,
    private var selectedBitrateFactor: Int,
    private val repository: ApiClient
) : View.OnClickListener, ExpandedOverlay.ExpandedOverlayListener,
    ExpandedPortraitOverlay.ExpandedPortraitOverlayListener,
TurnipCameraManager.TurnipCameraManagerStateListener{

    companion object {
        const val TAG = "OverlayManager"
        const val CODE_DRAW_OVER_OTHER_APP_PERMISSION = 2084
        fun requireDrawOverlaysPermission(context: Context): Boolean =
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(context)

        fun requestOverlayPermission(fragment: Fragment) {
            //If the draw over permission is not available open the settings screen
            //to grant the permission.
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + fragment.requireActivity().packageName)
            )
            fragment.startActivityForResult(
                intent,
                CODE_DRAW_OVER_OTHER_APP_PERMISSION
            )
        }


         fun requestAdditionalOverlayPermission(fragment: Fragment){

             if ("xiaomi" == Build.MANUFACTURER.toLowerCase(Locale.ROOT)) {
                 val intent = Intent("miui.intent.action.APP_PERM_EDITOR")
                 intent.setClassName(
                     "com.miui.securitycenter",
                     "com.miui.permcenter.permissions.PermissionsEditorActivity"
                 )
                 intent.putExtra("extra_pkgname", fragment.requireContext().packageName)
                 fragment.startActivity(intent)
             }
        }




        fun getAlertWindowFlag(): Int =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                WindowManager.LayoutParams.TYPE_PHONE
            }
    }

    interface OverlayListener : RecordingListener {
        fun startStream()
        fun stopStreamAndService()
        fun stopInactiveStreamAndService()
        fun isStreaming(): Boolean
        fun muteMic()
        fun startMic()
        fun muteCamera()
        fun startCamera()
        fun startScreenShare()
        fun stopScreenShare()
        fun stopService()
        fun stopServiceBeforeGoingLive()
        fun onInternalAudioPercentageChange(percentage: Int)
        fun getSelectedResolution(): Resolution.ResolutionValue
        fun onNewBitrateSelected(newBitrate: Int)
        fun getCurrentStreamVideoBitrate(): LiveData<Long?>
        fun sendChatReply(chatReplyOverlayModel: ChatReplyOverlayModel)
        fun getFrameDropData(): LiveData<Long>
        fun showStopStreamDialog()
        fun forceReconnect()
        fun embedDonationEffect(donationEffect: DonationEffect)
    }

    interface RecordingListener {
        fun startRecording()
        fun stopRecording()
        fun isRecording(): Boolean
        fun isRecordingStopped(): Boolean
        fun showStopRecordingDialog()
        fun muteRecorder()
        fun unMuteRecorder()
        fun pauseRecorder()
        fun resumeRecorder()
        fun recordingState() : Status
    }

    private val viewModel = OverlaySharedViewModel()
    private var floatingView: View? = null
    private var dismissBubbleView: View? = null
    private var vibrateOn: Boolean = false
    private var progressBar: View? = null
    private var camera_view_container: CardView? = null
    private var toolTipView: View? = null
    private var live: View? = null
    private var play: View? = null
    private var audio: View? = null
    private var recordingBubbleView: FrameLayout? = null
    private var logo: ImageView? = null
    private var cameraControl: View? = null
    private var micControl: View? = null
    private var streamControl: View? = null
    private var speakerContainer : LinearLayout? = null
    var speakerSeparatorView : View? = null
    var speakerNameTV : TextView? = null
    var memberCountTV : TextView? = null
    private val windowManager = context.getSystemService(WINDOW_SERVICE) as WindowManager

    private var alertDialog: AlertDialog? = null
    private var shouldUpdateUI: Boolean = false

    var textureView: TextureView? = null

    private var turnipToastInfoView: View? = null

    private var expandedOverlay: ExpandedOverlay? = null
    private var expandedPortraitOverlay: ExpandedPortraitOverlay? = null
    private var recorderExpandedOverlay: RecorderExpandedOverlay? = null
    private var dndEnabledByApp: Boolean = false
    private fun bubbleViewInitialParams(flag: Int) = WindowManager.LayoutParams(
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.WRAP_CONTENT,
        flag,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
        PixelFormat.TRANSLUCENT
    ).apply {
        gravity =
            Gravity.TOP or Gravity.LEFT //Initially view will be added to top-left corner
        x = 0
        y = 200

    }
    protected val realTimeApi = TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)

    private val moshi = Moshi.Builder().build()

    val overlayFooterPanelViewModel: OverlayFooterPanelViewModel =
        OverlayFooterPanelViewModel(
            moshi,
            micOn,
            cameraOn,
            screenShareOn,
            {listener?.isStreaming() ?: false},
            internalAudioPercentage,
            selectedBitrateFactor
        )

    val chatViewModel: ChatOverlayViewModel = ChatOverlayViewModel(moshi)
    val donationViewModel: DonationOverlayViewModel = DonationOverlayViewModel(repository, moshi)
    val subscriberViewModel: SubscribersOverlayViewModel = SubscribersOverlayViewModel(moshi)
    val roomViewModel : RoomsOverlayViewModel = RoomsOverlayViewModel()

    val expandedOverlayViewModel = ExpandedOverlayViewModel(
        micOn,
        cameraOn,
        screenShareOn,
        {listener?.isStreaming() ?: false},
        internalAudioPercentage,
        selectedBitrateFactor,
        repository,
        overlayFooterPanelViewModel
    )

    private val coroutineScope = CoroutineScope(Dispatchers.Default+ Job())

    init {
        realTimeApi?.connect()
        viewModel.setInternalAudioPercentage(internalAudioPercentage)
    }


    fun cleanUp() {
        coroutineScope.cancel()
    }

    private val speakerListener = object : AudioSpeakerListener {
        override fun onAudioSpeakerSourceAdded(liveData: MutableLiveData<SpeakerData>) {
            GlobalScope.launch(Dispatchers.Main) {
                android.util.Log.d(TAG, "onAudioSpeakerSourceAdded: $liveData")
                speakerContainer?.visibility = View.VISIBLE
                observeExternalSpeakerInfo(liveData)
            }
        }

        override fun onAudioSpeakerRemoved(speakerData: MutableLiveData<SpeakerData>?) {
            GlobalScope.launch(Dispatchers.Main) {
                android.util.Log.d(TAG, "onAudioSpeakerSourceAdded: $speakerData")
                speakerData?.removeObserver(speakerObserver)
                speakerContainer?.visibility = View.GONE
                setSpeakerDefaultState()
            }
        }
    }

    private val speakerObserver = Observer<SpeakerData?> {
        if (it == null) {
            setSpeakerDefaultState()
            return@Observer
        }
        if (it.volume < 20) {
            logo?.alpha = 0.7f
            speakerNameTV?.alpha = 0.7f
        } else {
            logo?.alpha = 1f
            speakerNameTV?.alpha = 1f
        }

        val name: String? = it.name
        if (name.isNullOrEmpty().not()) {
            if (speakerNameTV?.text != name) {
                speakerNameTV?.text = name
            }
            speakerSeparatorView?.visibility = View.VISIBLE
        } else {
            speakerSeparatorView?.visibility = View.GONE
        }
        val profilePic: String? = it.displayPic

        logo?.let { iv ->
            if (iv.tag != profilePic) {
                if (profilePic.isNullOrEmpty()) {
                    setSpeakerDefaultState()
                } else {
                    Glide.with(context).load(profilePic)
                        .error(
                            Glide.with(context).load(R.drawable.turnip_bubble_logo)
                                .transform(CenterCrop(), RoundedCorners(48))
                        )
                        .transform(CenterCrop(), RoundedCorners(48))
                        .into(iv)
                    iv.tag = profilePic
                }

            }
        }

        memberCountTV?.text = it.memberCount.toString()

    }

    private fun setSpeakerDefaultState() {
        logo?.let {
            it.setImageResource(R.drawable.turnip_bubble_logo)
            it.tag = ""
            it.alpha = 1f
        }
        speakerNameTV?.text= ""
        speakerSeparatorView?.visibility = View.GONE
        speakerNameTV?.alpha = 1f

    }

    private fun turnipToastInfoViewParams(flag: Int) = WindowManager.LayoutParams(
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.WRAP_CONTENT,
        flag,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or FLAG_NOT_TOUCHABLE,
        PixelFormat.TRANSLUCENT
    ).apply {
        gravity =
            Gravity.CENTER_HORIZONTAL or Gravity.BOTTOM
        x = 0
        y = 160
    }

    private fun dismissViewInitialParams(flag: Int) = WindowManager.LayoutParams(
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.WRAP_CONTENT,
        flag,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
        PixelFormat.TRANSLUCENT
    ).apply {
        gravity =
            Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL //Initially view will be added to bottom - center corner
        x = 0
        y = 250
    }

    fun setActionViewsInitState(streamCamera: Boolean, streamAudio: Boolean, screenShare: Boolean) {
        micOn = streamAudio
        cameraOn = streamCamera
        screenShareOn = screenShare
        initializeViewState()
        expandedOverlay?.setActionViewsInitState(streamCamera, streamAudio, screenShare)
        expandedPortraitOverlay?.setActionViewsInitState(streamCamera, streamAudio, screenShare)
    }

    fun subscribeEvents(channelId: String) {
        subscribePusherEvents(channelId)

    }

    fun subscribePusherEvents(channelId: String) {
        //TODO: change channel as it will be something related to stream id or user id
        val subscribe = Subscribe(
            channelId ?: "",
            listOf<EventType>(
                EventType.CHAT,
                EventType.DONATION,
                EventType.SUBSCRIPTION,
                EventType.STATS,
                EventType.RECONNECT
            )
        )
        realTimeApi?.subscribe(subscribe, object : TurnipRealTimeEventListener {
            override fun onEvent(channelType: ChannelType, eventType: EventType, data: String) {
                Log.d(
                    "Pusher Event",
                    "channel: ${channelType.channelName}  event: ${eventType.eventName} data: $data"
                )
                parseJSON(channelType, eventType, data,context)
            }
        })
    }

    fun parseJSON(channelType: ChannelType, eventType: EventType, data: String, context: Context) {
        coroutineScope.launch(Dispatchers.Default) {
            when (eventType) {
                EventType.CHAT -> chatViewModel.parseJSON(data,context)
                EventType.DONATION -> donationViewModel.parseJSON(data, context)
                EventType.SUBSCRIPTION -> subscriberViewModel.parseJSON(data)
                EventType.STATS -> overlayFooterPanelViewModel.parseJSON(data)
                EventType.RECONNECT -> {
                    expandedOverlayViewModel._forceReconnect.postValue(true)
                    TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)
                        ?.track(context, Constants.Analytics.FORCE_RECONNECT_PUSHER_EVENT)
                }
            }
        }
    }


    fun configurationChange(orientation: Int) {
        shouldUpdateUI = true
        if (orientation == Configuration.ORIENTATION_PORTRAIT) {
            expandedOverlay?.removeView()
            recorderExpandedOverlay?.removeOverlay()
            recorderExpandedOverlay?.removeOverlayWrapper()
        } else if (orientation == Configuration.ORIENTATION_LANDSCAPE) {
            expandedPortraitOverlay?.removeView()
            recorderExpandedOverlay?.removeOverlay()
            recorderExpandedOverlay?.removeOverlayWrapper()
        }
    }

    fun toggleAudioIndicatorForRecordingBubble(auidoOn: Boolean) {
        // when not recording bubble ignore... find better way to handle
        if (recordingBubbleView == null) {
            return
        }
        val params = recordingBubbleView?.layoutParams as FrameLayout.LayoutParams
        val DpPixel = if (auidoOn) Config.changeDPtoPixels(2f, context) else 0
        params.setMargins(DpPixel, DpPixel, DpPixel, DpPixel)
        params.gravity = Gravity.NO_GRAVITY

        recordingBubbleView?.layoutParams = params
    }
    //4.
    private fun wireObserver() {
        viewModel.controllerEvent.observe(lifecycleOwner, Observer {
            when (it) {
                OverlayFooterPanelViewModel.Controller.MUTE_MICE -> {
                    AnalyticsApiImpl.track(context, Constants.TRACK_STREAM_MIC_OFF)
                    listener?.muteMic()
                    micOn = false
                    audio?.visibility = View.GONE

                    toggleAudioIndicatorForRecordingBubble(false)
                }
                OverlayFooterPanelViewModel.Controller.UNMUTE_MICE -> {
                    AnalyticsApiImpl.track(context, Constants.TRACK_STREAM_MIC_ON)
                    listener?.startMic()
                    micOn = true
                    audio?.visibility = View.VISIBLE

                    toggleAudioIndicatorForRecordingBubble(true)
                }

                OverlayFooterPanelViewModel.Controller.CAMERA_ON -> {
                    AnalyticsApiImpl.track(context, Constants.TRACK_STREAM_CAMERA_ON)
                    listener?.startCamera()
                    cameraOn = true
                    logo?.visibility = View.GONE
                    resizeBubbleWhenCameraChange(true)
                }
                OverlayFooterPanelViewModel.Controller.CAMERA_OFF -> {
                    AnalyticsApiImpl.track(context, Constants.TRACK_STREAM_CAMERA_OFF)
                    listener?.muteCamera()
                    cameraOn = false
                    logo?.visibility = View.VISIBLE
                    resizeBubbleWhenCameraChange(false)
                }
                OverlayFooterPanelViewModel.Controller.SCREENSHARE_ON -> {
                    AnalyticsApiImpl.track(context, Constants.TRACK_STREAM_SCREENSHARE_ON)
                    screenShareOn = true
                    listener?.startScreenShare()
                    hideTurnipToastInfoView()
                }
                OverlayFooterPanelViewModel.Controller.SCREENSHARE_OFF -> {
                    AnalyticsApiImpl.track(context, Constants.TRACK_STREAM_SCREENSHARE_OFF)
                    listener?.stopScreenShare()
                    screenShareOn = false
                    setupTurnipToastInfoView(ToastInfoViewType.SHIELD_MODE)
                }

                OverlayFooterPanelViewModel.Controller.START_STREAM -> {
                    listener?.startStream()
                    connectingStream()
                }
                OverlayFooterPanelViewModel.Controller.STOP_STREAM -> {
                    AnalyticsApiImpl.track(
                        context,
                        Constants.TRACK_CLICK_STOP,
                        Property(Constants.initiatedFrom, Constants.bubble)
                    )

                    stopConfirmationDialog()
                }
                OverlayFooterPanelViewModel.Controller.FORCE_RECONNECT -> {
                    listener?.forceReconnect()
                }
                OverlayFooterPanelViewModel.Controller.RECORDER_STOP -> {
                    listener?.showStopRecordingDialog()
                }
                OverlayFooterPanelViewModel.Controller.RECORDER_MUTE_MIC -> {
                    listener?.muteRecorder()
                }
                OverlayFooterPanelViewModel.Controller.RECORDER_UNMUTE_MIC -> {
                    listener?.unMuteRecorder()
                }
                OverlayFooterPanelViewModel.Controller.RECORDER_PAUSE -> {
                    listener?.pauseRecorder()
                    (live as ImageView)?.run {
                        setImageResource(R.drawable.grey_round_indicator_icon_8dp)
                    }
                }
                OverlayFooterPanelViewModel.Controller.RECORDER_RESUME -> {
                    listener?.resumeRecorder()
                    (live as ImageView)?.run {
                        setImageResource(R.drawable.red_round_indicator_icon_8dp)
                    }
                }
            }
        })
        viewModel.getInternalAudioObservable().observe(lifecycleOwner, Observer {
            Log.e(
                "Internal Audio",
                "Updating internal Audio ${this::class.java.canonicalName} to ${it}"
            )
            internalAudioPercentage = it
            listener?.onInternalAudioPercentageChange(it)
        })
        viewModel.selectedBitrate.observe(lifecycleOwner, Observer {
            selectedBitrateFactor = it
            listener?.onNewBitrateSelected(it)
        })

        viewModel.chatReplyEvents.observe(lifecycleOwner, Observer {
            listener?.sendChatReply(it)
        })
    }

    fun isBubbleVisible() = floatingView != null

    fun updateInternalAudioPercentage(internalAudioPercentage: Int) {
        this.internalAudioPercentage = internalAudioPercentage
        this.expandedOverlay?.updateInternalAudioPercentage(this.internalAudioPercentage)
        this.expandedPortraitOverlay?.updateInternalAudioPercentage(this.internalAudioPercentage)
    }

    fun updateBitrateFactor(bitrate: Int) {
        this.selectedBitrateFactor = bitrate
        this.expandedOverlay?.updateBitrateFactor(this.selectedBitrateFactor)
        this.expandedPortraitOverlay?.updateBitrateFactor(this.selectedBitrateFactor)
    }

    fun setupOverlayExpandedView(screenCaptureType: StreamService.ScreenCaptureType) {
        when(screenCaptureType) {
            StreamService.ScreenCaptureType.STREAMING -> {
                expandedOverlay = ExpandedOverlay(
                    context,
                    lifecycleOwner,
                    this,
                    viewModel,
                    chatViewModel,
                    donationViewModel,
                    subscriberViewModel,
                    roomViewModel,
                    expandedOverlayViewModel,
                    micOn,
                    cameraOn,
                    screenShareOn,
                    internalAudioPercentage,
                    selectedBitrateFactor,
                    listener?.getSelectedResolution(),
                    repository

                ) {
                    listener?.isStreaming() ?: false
                }
                expandedPortraitOverlay = ExpandedPortraitOverlay(
                    context,
                    lifecycleOwner,
                    this,
                    viewModel,
                    chatViewModel,
                    donationViewModel,
                    subscriberViewModel,
                    roomViewModel,
                    expandedOverlayViewModel,
                    micOn,
                    cameraOn,
                    screenShareOn,
                    internalAudioPercentage,
                    selectedBitrateFactor,
                    listener?.getSelectedResolution(),
                    repository
                ) {
                    listener?.isStreaming() ?: false
                }

            }

            StreamService.ScreenCaptureType.RECORDING -> {
                recorderExpandedOverlay = RecorderExpandedOverlay(context, lifecycleOwner,viewModel, listener)
            }
        }
    }

    fun setUpBubbleViewLiveStreaming(layoutId: Int) {
        TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)
            ?.track(context, SHOWING_BUBBLE)
        floatingView = LayoutInflater.from(context).inflate(layoutId, null)
        textureView = floatingView?.findViewById(R.id.camera_preview) as TextureView
        camera_view_container = floatingView?.findViewById(R.id.camera_view_container) as CardView
        progressBar = floatingView?.findViewById(R.id.progress_bar)
        live = floatingView?.findViewById(R.id.live)
        toolTipView = floatingView?.findViewById(R.id.toolTipView)
        audio = floatingView?.findViewById(R.id.audio_icon)
        logo = floatingView?.findViewById(R.id.turnip_logo)
        speakerContainer = floatingView?.findViewById(R.id.speaker_container)
        play = floatingView?.findViewById(R.id.play_button)
        //Add the view to the window.

        live?.startAnimation(
            AnimationUtils.loadAnimation(
                context,
                R.anim.overlay_live_background_anim
            )
        )

        var LAYOUT_FLAG: Int? = null
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            LAYOUT_FLAG = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            LAYOUT_FLAG = WindowManager.LayoutParams.TYPE_PHONE
        }
        val params = bubbleViewInitialParams(LAYOUT_FLAG)
       /* streamControl = floatingView?.findViewById<View>(R.id.stream_control)
            ?.apply { setOnClickListener(this@OverlayManager) }
        micControl = floatingView?.findViewById<View>(R.id.mic_control)
            ?.apply { setOnClickListener(this@OverlayManager) }
        cameraControl = floatingView?.findViewById<View>(R.id.camera_control)
            ?.apply { setOnClickListener(this@OverlayManager) }
*/
        windowManager.addView(floatingView, params)

        //setting up dismiss bubble UI
        dismissBubbleView =
            LayoutInflater.from(context).inflate(R.layout.bubble_dismiss_layout, null)
        val dismissBubbleParams = dismissViewInitialParams(LAYOUT_FLAG)
        windowManager.addView(dismissBubbleView, dismissBubbleParams)
        dismissBubbleView?.visibility = View.GONE


        /*  val cameraViewParams = cameraViewContainer?.layoutParams as ViewGroup.MarginLayoutParams
          cameraViewParams.setMargins(10,10 , 100, 10)
          cameraViewContainer?.layoutParams = cameraViewParams*/


        showBubbleToolTip(textureView!!)

        listenForExternalSpeakerDetail()

        floatingView?.let {
            validatePusher()

            it.setOnTouchListener(object : View.OnTouchListener {
                    private var initialX = 0
                    private var initialY = 0
                    private var initialTouchX = 0f
                    private var initialTouchY = 0f

                @SuppressLint("ClickableViewAccessibility")
                override fun onTouch(v: View?, event: MotionEvent?): Boolean {
                    when (event!!.action) {
                        MotionEvent.ACTION_DOWN -> {
                            //remember the initial position.
                            initialX = params.x
                            initialY = params.y
                            //get the touch location
                            initialTouchX = event.rawX
                            initialTouchY = event.rawY
                            dismissBubbleView?.visibility = View.GONE

                            return true
                        }
                        MotionEvent.ACTION_UP -> {
                            val Xdiff = (event.rawX - initialTouchX).toInt()
                            val Ydiff = (event.rawY - initialTouchY).toInt()

                            //The check for Xdiff <10 && YDiff< 10 because sometime elements moves a little while clicking.
                            //So that is click event.
                            if (Xdiff < 10 && Ydiff < 10) {
                                validatePusher()
                                listener?.run {
                                    if (isStreaming()) {
                                        val orientation: Int =
                                            context.resources.configuration.orientation
                                        AnalyticsApiImpl.track(
                                            context,
                                            Constants.TRACK_OPEN_STREAM_OVERLAY
                                        )
                                        if (orientation == Configuration.ORIENTATION_LANDSCAPE) { // In landscape
                                            shouldUpdateUI = expandedOverlay?.toggleOverlayView(
                                                micOn,
                                                cameraOn,
                                                screenShareOn,
                                                shouldUpdateUI,
                                                listener.getCurrentStreamVideoBitrate(),
                                                listener.getFrameDropData()

                                            ) ?: false
                                        } else {
                                            shouldUpdateUI =
                                                expandedPortraitOverlay?.toggleOverlayView(
                                                    micOn,
                                                    cameraOn,
                                                    screenShareOn,
                                                    shouldUpdateUI,
                                                    listener.getCurrentStreamVideoBitrate(),
                                                    listener.getFrameDropData()
                                                ) ?: false
                                        }
                                    } else if (!isStarting()) {
                                        startStream()
                                        connectingStream()
                                        hideTurnipToastInfoView()
                                        initStreamTime()
                                    }
                                }

                            } else {
                                //stop everything

                                if (!listener!!.isStreaming() && isViewOverlapping(
                                        dismissBubbleView!!,
                                        v!!
                                    )
                                ) stopConfirmationDialog(
                                    context.getString(R.string.cancel_streaming),
                                    context.getString(R.string.cancel_streaming_desc)
                                )


                            }
                            dismissBubbleView?.visibility = View.GONE
                        }
                        MotionEvent.ACTION_MOVE -> {
                            //Calculate the X and Y coordinates of the view.
                            params.x = initialX + (event.rawX - initialTouchX).toInt()
                            params.y = initialY + (event.rawY - initialTouchY).toInt()
                            //Update the layout with new X & Y coordinate
                            if (!listener!!.isStreaming()) dismissBubbleView?.visibility =
                                View.VISIBLE

                            if (!listener!!.isStreaming() && isViewOverlapping(
                                    dismissBubbleView!!,
                                    v!!
                                )
                            ) {
                                if (!vibrateOn) {
                                    vibrateOn = true
                                    Config.doVibrate(context)
                                }
                            } else vibrateOn = false


                            windowManager.updateViewLayout(it, params)
                            return true
                        }

                    }
                    return false
                }
            })
        }

        initializeViewState()
        wireObserver()

        AnalyticsApiImpl.setScreen(
            context, Constants.STREAMING, Constants.PROP_START_STREAMING
        )
    }

    fun setupBubbleViewForRecording(layoutId: Int) {
        floatingView = LayoutInflater.from(context).inflate(layoutId, null)
        live = floatingView?.findViewById(R.id.live)
        play = floatingView?.findViewById(R.id.play_button_icon)
        live?.startAnimation(
            AnimationUtils.loadAnimation(
                context,
                R.anim.overlay_live_background_anim
            )
        )
        recordingBubbleView = floatingView?.findViewById<FrameLayout>(R.id.bubbleFrameLayout)
//        recordingProgressBar = floatingView?.findViewById(R.id.progress_bar)

        streamControl = floatingView?.findViewById<View>(R.id.stream_control)
            ?.apply {
                setOnClickListener {
                    toggleRecordingPlay()
//                    if(listener?.isRecording() == true)
//                        recordingProgressBar?.visibility = View.VISIBLE

                }
            }

        var LAYOUT_FLAG: Int? = null
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            LAYOUT_FLAG = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            LAYOUT_FLAG = WindowManager.LayoutParams.TYPE_PHONE
        }
        val params = bubbleViewInitialParams(LAYOUT_FLAG)
        windowManager.addView(floatingView, params)

        dismissBubbleView =
            LayoutInflater.from(context).inflate(R.layout.bubble_dismiss_layout, null)
        val dismissBubbleParams = dismissViewInitialParams(LAYOUT_FLAG)
        windowManager.addView(dismissBubbleView, dismissBubbleParams)
        dismissBubbleView?.visibility = View.GONE

        floatingView?.let {
            it.setOnTouchListener(object : View.OnTouchListener {
                private var initialX = 0
                private var initialY = 0
                private var initialTouchX = 0f
                private var initialTouchY = 0f

                @SuppressLint("ClickableViewAccessibility")
                override fun onTouch(v: View?, event: MotionEvent?): Boolean {
                    when (event!!.action) {
                        MotionEvent.ACTION_DOWN -> {
                            //remember the initial position.
                            initialX = params.x
                            initialY = params.y
                            //get the touch location
                            initialTouchX = event.rawX
                            initialTouchY = event.rawY

                            return true
                        }
                        MotionEvent.ACTION_UP -> {
                            val Xdiff = (event.rawX - initialTouchX).toInt()
                            val Ydiff = (event.rawY - initialTouchY).toInt()

                            //The check for Xdiff <10 && YDiff< 10 because sometime elements moves a little while clicking.
                            //So that is click event.
                            if (Xdiff < 10 && Ydiff < 10) {
                                // TODO: if recording in progress then show control block at specific positions
                                    it.height



                                if (listener?.isRecordingStopped() == false) {
                                    /*streamControl?.background = if (listener?.isRecording()) {
                                        context.getDrawable(R.drawable.start_stream)
                                    } else {
                                        live?.visibility = View.VISIBLE
                                        play?.setBackgroundResource(R.drawable.stop_stream)
                                        context.getDrawable(R.drawable.stop_stream)
                                    }*/

                                    if (listener?.isRecording()) {
                                        Log.d("REcorder", "Current recorder state ${listener?.recordingState().name}")
                                        recorderExpandedOverlay?.toggleOverlayView(
                                            RecorderExpandedOverlay.InitialState(
                                                mic = false,
                                                recordingState = if (listener?.recordingState() == Status.PAUSED)
                                                    RecorderExpandedOverlay.RecordingState.PAUSE
                                                else RecorderExpandedOverlay.RecordingState.RECORDING,
                                                0,
                                                Pair(
                                                    initialX + (event.rawX - initialTouchX),
                                                    initialY + (event.rawY - initialTouchY)
                                                ),
                                                Pair(it.measuredWidth, it.measuredHeight)
                                            ))

//                                        listener.showStopRecordingDialog()
                                    } else {
                                        listener?.startRecording()
                                        live?.visibility = View.VISIBLE
                                        play?.visibility = View.GONE
                                    }
                                }


//                                  toggleRecordingPlay()
                            } else {
                                    //stop everything

                                    if (!listener!!.isRecording() && isViewOverlapping(
                                            dismissBubbleView!!,
                                            v!!
                                        )
                                    ) stopConfirmationDialog(
                                        context.getString(R.string.cancel_recording),
                                        context.getString(R.string.cancel_recording_desc)
                                    )

                            }
                            dismissBubbleView?.visibility = View.GONE

                        }
                        MotionEvent.ACTION_MOVE -> {
                            //Calculate the X and Y coordinates of the view.
                            params.x = initialX + (event.rawX - initialTouchX).toInt()
                            params.y = initialY + (event.rawY - initialTouchY).toInt()
                            //Update the layout with new X & Y coordinate
                            Log.d("Bubble Position", "x: ${params.x} y: ${params.y}")

                            if (!listener!!.isRecording()) dismissBubbleView?.visibility =
                                View.VISIBLE

                            if (!listener!!.isRecording() && isViewOverlapping(
                                    dismissBubbleView!!,
                                    v!!
                                )
                            ) {
                                if (!vibrateOn) {
                                    vibrateOn = true
                                    Config.doVibrate(context)
                                }
                            } else vibrateOn = false

                            windowManager.updateViewLayout(it, params)
                            /*recorderExpandedOverlay?.updateOverlayPosition(
                                Pair(params.x, params.y),
                                Pair(it.measuredWidth, it.measuredHeight)
                            )*/
                            return true
                        }

                    }
                    return false
                }
            })
        }
        wireObserver()
    }

    private fun listenForExternalSpeakerDetail() {
        memberCountTV = floatingView?.findViewById(R.id.member_count)
        speakerNameTV = floatingView?.findViewById(R.id.speaker_name)
        speakerSeparatorView = floatingView?.findViewById(R.id.separator)
        TurnipPlatformApiImpl.getApp().getAPI(TurnipAudioApi::class.java)
            ?.registerAudioSpeakerListener(speakerListener)
    }

    fun observeExternalSpeakerInfo(liveData: MutableLiveData<SpeakerData>) {
        liveData.observe(
            lifecycleOwner, speakerObserver
        )
    }

    enum class ToastInfoViewType {
        DND,
        SHIELD_MODE
    }

    fun setupTurnipToastInfoView(toastInfoViewType: ToastInfoViewType) {
        when (toastInfoViewType) {
            ToastInfoViewType.DND -> {
                turnipToastInfoView =
                    LayoutInflater.from(context).inflate(R.layout.dnd_overlay_view, null)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    setupDNDView()// Only support DND mode for Android API >= 28
                }
            }
            ToastInfoViewType.SHIELD_MODE -> {
                turnipToastInfoView =
                    LayoutInflater.from(context).inflate(R.layout.shield_mode_overlay_view, null)
            }

        }
        val LAYOUT_FLAG = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        } else {
            WindowManager.LayoutParams.TYPE_PHONE;
        }
        val params = turnipToastInfoViewParams(LAYOUT_FLAG)
        windowManager.addView(turnipToastInfoView, params)
    }

    @RequiresApi(Build.VERSION_CODES.P)
    fun setupDNDView() {
        turnipToastInfoView?.let {
            val actionSwitch = turnipToastInfoView!!.findViewById<TextView>(R.id.actionSwitch)
            var dndPermissionRequested = false
            val notificationManager =
                context.getSystemService(NOTIFICATION_SERVICE) as NotificationManager

            if (listOf<Int>(
                    INTERRUPTION_FILTER_PRIORITY,
                    INTERRUPTION_FILTER_NONE,
                    INTERRUPTION_FILTER_ALARMS,
                    INTERRUPTION_FILTER_UNKNOWN
                ).contains(notificationManager.currentInterruptionFilter)
            ) {
                AnalyticsApiImpl.track(
                    context,
                    Constants.TRACK_DND_ENABLE,
                    Property(Constants.DID_APP_ENABLE_DND, "false")
                )
                hideTurnipToastInfoView()
            }
            actionSwitch?.setOnClickListener {
                AnalyticsApiImpl.track(
                    context,
                    Constants.TRACK_DND_ENABLE,
                    Property(Constants.DID_APP_ENABLE_DND, "true")
                )

                if (checkDNDPermissionAccess(notificationManager)) {
                    dndEnabledByApp = true
                    notificationManager.setInterruptionFilter(INTERRUPTION_FILTER_PRIORITY)
                    val policy =
                        Policy(Policy.PRIORITY_CATEGORY_MEDIA, 0, 0)
                    notificationManager.notificationPolicy = policy
                    hideTurnipToastInfoView()
                    Toast.makeText(
                        context,
                        context.resources.getString(R.string.dnd_mode_label_on),
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    dndPermissionRequested = true
                    requestDNDPermission()
                    Handler().postDelayed({
                        hideTurnipToastInfoView()
                    }, 15000)
                }
            }
            Handler().postDelayed({
                if (!dndPermissionRequested)
                    hideTurnipToastInfoView()
            }, 5000)

        }
    }


    private fun hideTurnipToastInfoView() {
        turnipToastInfoView?.visibility = View.GONE
    }

    private fun showTurnipToastInfoView() {
        turnipToastInfoView?.visibility = View.VISIBLE
    }

    private fun isViewOverlapping(firstView: View, secondView: View): Boolean {
        val firstPosition = IntArray(2)
        val secondPosition = IntArray(2)

        firstView.getLocationOnScreen(firstPosition)
        secondView.getLocationOnScreen(secondPosition)

        val rectFirstView = Rect(
            firstPosition[0],
            firstPosition[1],
            firstPosition[0] + firstView.measuredWidth,
            firstPosition[1] + firstView.measuredHeight
        )
        val rectSecondView = Rect(
            secondPosition[0],
            secondPosition[1],
            secondPosition[0] + secondView.measuredWidth,
            secondPosition[1] + secondView.measuredHeight
        )
        return rectFirstView.intersect(rectSecondView)
    }

    private fun initializeViewState() {
        audio?.visibility = if (micOn) View.VISIBLE else View.GONE

        logo?.visibility = if (cameraOn) View.GONE else View.VISIBLE
        resizeBubbleWhenCameraChange(cameraOn)
    }

    private fun resizeBubbleWhenCameraChange(cameraOn: Boolean) {
        var height = 40F
        var width = 40F
        if (cameraOn) {
            height = 48F
            width = 48F
        }
        camera_view_container?.apply {
            val params: ViewGroup.LayoutParams =
                this.layoutParams as ViewGroup.LayoutParams
            params.height = Config.changeDPtoPixels(
                height,
                context = this.context
            )
            params.width = Config.changeDPtoPixels(
                width,
                context = this.context
            )
            this.layoutParams = params
        }
    }

    private fun showToolTipView(toShow: Boolean) {
        if (toShow) toolTipView?.visibility = View.VISIBLE else toolTipView?.visibility =
            View.GONE
    }

    private fun showBubbleToolTip(view: View) {
        // tootip view needs to removed after the popup
        if (Prefs.getString(Constants.TOOLTIP_TEXT) != context.getString(R.string.camera_bubble_tooltip_text)) Handler().postDelayed(
            {
                val infoTooltip =
                    InfoTooltip(context.getString(R.string.camera_bubble_tooltip_text)).create(
                        context,
                        lifecycleOwner
                    )
                showToolTipView(true)
                Prefs.putString(
                    Constants.TOOLTIP_TEXT,
                    context.getString(R.string.camera_bubble_tooltip_text)
                )
                infoTooltip.showAlignRight(view)
                infoTooltip.setOnBalloonDismissListener {
                    showToolTipView(false)
                }
            },
            200
        )
        else Handler().postDelayed({ //after 4 sec tooltip view should be removed
            showToolTipView(false)
        }, 4000)

    }

    override fun repositionBubble() {
        //reposition bubble view
        /* floatingView?.apply {
             windowManager.updateViewLayout(this, bubbleViewInitialParams())
         }*/
    }

    private fun toggleCamera() {
        cameraControl?.background = if (cameraOn) {
            listener?.muteCamera()
            cameraOn = false
            context.getDrawable(R.drawable.videocam_off)
        } else {
            listener?.startCamera()
            cameraOn = true
            context.getDrawable(R.drawable.videocam_on)
        }
    }

    private fun toggleMic() {
        micControl?.background = if (micOn) {
            listener?.muteMic()
            micOn = false
            context.getDrawable(R.drawable.mic_off)
        } else {
            listener?.startMic()
            micOn = true
            context.getDrawable(R.drawable.mic_on)
        }
    }

    fun stopStream() {
        endStream()
        streamControl?.background = context.getDrawable(R.drawable.start_stream)

    }

    fun startStream() {
        AnalyticsApiImpl.track(
            context,
            Constants.TRACK_START_STREAM,
            Property(Constants.initiatedFrom, Constants.bubble)
        )
        AnalyticsApiImpl.trackOnFirebase(context, Constants.FA_START_STREAM, null)
        AnalyticsApiImpl.trackOnFacebook(context, AppEventsConstants.EVENT_NAME_INITIATED_CHECKOUT)
        listener?.startStream()
        connectingStream()
        streamControl?.background = context.getDrawable(R.drawable.stop_stream)
    }

    /*fun toggleStreamPlay() {
        streamControl?.background = if (listener?.isStreaming() == true) {
            endStream()
            context.getDrawable(R.drawable.start_stream)
        } else {
            AnalyticsApiImpl.track(
                context,
                Constants.TRACK_START_STREAM,
                Property(Constants.initiatedFrom, Constants.bubble)
            )
            AnalyticsApiImpl.trackOnFirebase(context,Constants.FA_START_STREAM,null)
            AnalyticsApiImpl.trackOnFacebook(context, AppEventsConstants.EVENT_NAME_INITIATED_CHECKOUT)
            listener?.startStream()
            connectingStream()
            context.getDrawable(R.drawable.stop_stream)
        }
    }*/

    fun toggleRecordingPlay() {
        if (listener?.isRecordingStopped() == false) {
            streamControl?.background = if (listener?.isRecording()) {
                context.getDrawable(R.drawable.start_stream)
            } else {
                live?.visibility = View.VISIBLE
                play?.setBackgroundResource(R.drawable.stop_stream)
                context.getDrawable(R.drawable.stop_stream)
            }

            if (listener?.isRecording()) {
                listener.showStopRecordingDialog()
            } else {
                listener?.startRecording()
            }
        }
    }

    fun removeSpinner(){
//        recordingProgressBar?.visibility = View.GONE

    }
    fun finallStopRecording(){
        listener?.stopRecording()
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.camera_control -> toggleCamera()
            R.id.mic_control -> toggleMic()
            R.id.play_button -> toggleRecordingPlay()
        }
    }

    private fun connectingStream() {
        viewModel.setStreamStatus(OverlaySharedViewModel.StreamStatus.CONNECTING)
        play?.visibility = View.GONE
        progressBar?.visibility = View.VISIBLE
    }

    private fun isStarting(): Boolean {
        return play?.visibility == View.GONE && progressBar?.visibility == View.VISIBLE
    }

    fun streamStarted() {
        progressBar?.visibility = View.GONE
        play?.visibility = View.GONE
        live?.background = context.getDrawable(R.drawable.overlay_live_background)
        live?.visibility = View.VISIBLE
        viewModel.setStreamStatus(OverlaySharedViewModel.StreamStatus.LIVE)
    }

    fun streamOffline() {
        viewModel.setStreamStatus(OverlaySharedViewModel.StreamStatus.OFFLINE)
        if (progressBar?.isVisible == false) {
            AnalyticsApiImpl.track(context, Constants.Analytics.STREAM_DISCONNECTED)
        }
        progressBar?.visibility = View.VISIBLE
        play?.visibility = View.GONE
        live?.background = context.getDrawable(R.drawable.overlay_offline_background)
        live?.visibility = View.VISIBLE
    }

    fun streamStopped() {
        progressBar?.visibility = View.GONE
        live?.visibility = View.GONE
        play?.visibility = View.VISIBLE
        viewModel.setStreamStatus(OverlaySharedViewModel.StreamStatus.OFFLINE)
        disabledDND()
    }

    fun recordingStopped() {
//        recordingProgressBar?.visibility = View.VISIBLE
    }

    fun removeView() {
        floatingView?.run {
            TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)
                ?.track(context, REMOVING_BUBBLE)
            windowManager.removeView(this)
            floatingView = null
        } ?: TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)?.track(
            context,
            BUBBLE_NOT_VISIBLE
        )
        expandedOverlay?.run {
            removeView()
        }
        expandedPortraitOverlay?.run {
            removeView()
        }
        cleanUp()
        turnipToastInfoView?.run {
            windowManager.removeView(this)
            turnipToastInfoView = null
        }
    }


    private fun stopConfirmationDialog() {
        listener?.showStopStreamDialog()
        /*if (alertDialog == null) {
            alertDialog = AlertDialog.Builder(context)
                .setTitle(context.getString(R.string.stop_streaming))
                .setMessage(context.getString(R.string.stop_streaming_desc))
                .setPositiveButton(android.R.string.yes,
                    DialogInterface.OnClickListener { dialog, which ->
                        endStream()
                    }) // A null listener allows the button to dismiss the dialog and take no further action.
                .setNegativeButton(android.R.string.no, null)
                .create()
        }

        alertDialog!!.window!!.setType(getAlertWindowFlag())
        alertDialog!!.show()*/
    }

    private fun stopConfirmationDialog(title: String, desc: String) {

        //before going ive we are using it
        alertDialog = AlertDialog.Builder(context)
            .setTitle(title)
            .setMessage(desc)
            .setPositiveButton(android.R.string.yes,
                DialogInterface.OnClickListener { dialog, which ->
                    endStreamBeforeGoingLive()
                }) // A null listener allows the button to dismiss the dialog and take no further action.
            .setNegativeButton(android.R.string.no, null)
            .create()

        alertDialog!!.window!!.setType(getAlertWindowFlag())
        alertDialog!!.show()
    }


    @RequiresApi(Build.VERSION_CODES.M)
    private fun checkDNDPermissionAccess(notificationManager: NotificationManager): Boolean {
        return notificationManager.isNotificationPolicyAccessGranted
    }

    @RequiresApi(Build.VERSION_CODES.P)
    private fun requestDNDPermission() {
        // Settings.ACTION_NOTIFICATION_POLICY_ACCESS_DETAIL_SETTINGS is annotated with @SystemApi.
        // It is not safe to use forever and may have also been changed by some OEM.
        try {
            val intent = Intent(
                "android.settings.NOTIFICATION_POLICY_ACCESS_DETAIL_SETTINGS",
                Uri.parse("package:" + context.packageName)
            )
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            context.startActivity(intent)
        } catch (exception: Exception) {
            Log.d("Error", exception.message!!)
            // Should work for all devices with Android Version > 6.0
            val intent = Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            context.startActivity(intent)
        }
    }

    private fun disabledDND() {
        if (dndEnabledByApp && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val notificationManager =
                context.getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.setInterruptionFilter(INTERRUPTION_FILTER_ALL)
        }
    }

    fun endStreamBeforeGoingLive() {
        listener?.stopInactiveStreamAndService()
        expandedOverlay?.removeView()
        expandedOverlay?.resetViews()
        expandedPortraitOverlay?.removeView()
        expandedPortraitOverlay?.resetViews()

        TurnipPlatformApiImpl.getApp().getAPI(TurnipAudioApi::class.java)
            ?.removeAudioSpeakerListener(speakerListener)
        //  listener?.stopServiceBeforeGoingLive()
    }

    fun endStream() {
//        listener?.stopStreamAndService()
        expandedOverlay?.removeView()
        expandedOverlay?.resetViews()
        expandedPortraitOverlay?.removeView()
        expandedPortraitOverlay?.resetViews()
        hideTurnipToastInfoView()
//        listener?.stopService()
    }

    fun restartStream(startTime: Long?) {
        listener?.startStream()
        connectingStream()
        startTime?.let { viewModel.streamStartTime = it }
    }


    fun initStreamTime() {
//        val format = SimpleDateFormat("hh:mm:ss aa")
        val currentTime = SystemClock.elapsedRealtime()
        viewModel.streamStartTime = currentTime
    }

    fun getStreamStartTime(): Long = viewModel.streamStartTime

    override fun applyDonationEffect(donationEffect: DonationEffect) {
        listener?.embedDonationEffect(donationEffect)
    }

    private fun validatePusher() {
        realTimeApi?.connectIfNotConnected()
    }

    override fun onCameraAccessSuccessful() {
        // Nothing exclusive needs to be done currently
    }

    override fun onCameraAccessFailed(exception: Exception) {
        Toast.makeText(context,"Oopps!! Something went while trying to open camera, Please try again.",Toast.LENGTH_SHORT).show()
        cameraOn = false
        cameraControl?.background =  context.getDrawable(R.drawable.videocam_off)

    }
}