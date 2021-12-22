package gg.turnip.streamer.service

import android.app.*
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.Intent.FILL_IN_DATA
import android.content.res.Configuration
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.OrientationEventListener
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import gg.turnip.analytics.AnalyticsApi
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.performance.monitoring.TurnipPerformanceMonitoringApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.*
import gg.turnip.streamer.StreamerNavHostFragment.Companion.CHANNEL_ID
import gg.turnip.streamer.StreamerNavHostFragment.Companion.RECORDING_RESOLUTION
import gg.turnip.streamer.StreamerNavHostFragment.Companion.RECORD_BITRATE
import gg.turnip.streamer.StreamerNavHostFragment.Companion.RECORD_FRAME_RATE
import gg.turnip.streamer.StreamerNavHostFragment.Companion.SCREEN_CAPTURE_TYPE
import gg.turnip.streamer.StreamerNavHostFragment.Companion.STARTING_ACTIVITY
import gg.turnip.streamer.StreamerNavHostFragment.Companion.STREAM_ACTIVE
import gg.turnip.streamer.StreamerNavHostFragment.Companion.STREAM_AUDIO
import gg.turnip.streamer.StreamerNavHostFragment.Companion.STREAM_BITRATE
import gg.turnip.streamer.StreamerNavHostFragment.Companion.STREAM_CAMERA
import gg.turnip.streamer.StreamerNavHostFragment.Companion.STREAM_ID
import gg.turnip.streamer.StreamerNavHostFragment.Companion.STREAM_INTERNAL_AUDIO_PERCENTAGE
import gg.turnip.streamer.StreamerNavHostFragment.Companion.STREAM_OVERLAY
import gg.turnip.streamer.StreamerNavHostFragment.Companion.STREAM_QUALITY
import gg.turnip.streamer.StreamerNavHostFragment.Companion.STREAM_TIMER
import gg.turnip.streamer.camera.TurnipCameraManager
import gg.turnip.streamer.camera.ui.AutoFitTextureView
import gg.turnip.streamer.donation.DonationEffect
import gg.turnip.streamer.encoder.video.Resolution
import gg.turnip.streamer.network.data.ClientRTMPPublish
import gg.turnip.streamer.network.data.ClientRTMPPublishDone
import gg.turnip.streamer.network.data.ClientRTMPUpdate
import gg.turnip.streamer.network.remote.ApiClient
import gg.turnip.streamer.network.remote.ApiConstant
import gg.turnip.streamer.network.remote.ResponseHandler
import gg.turnip.streamer.screenCapture.ScreenCaptureManager
import gg.turnip.streamer.ui.overlay.OverlayManager
import gg.turnip.streamer.ui.overlay.expanded.panel.chatOverlay.ChatReplyOverlayModel
import gg.turnip.streamer.ui.overlay.expanded.bitrateSlider.DEFAULT_SELECTED_BITRATE_FACTOR
import gg.turnip.streamer.ui.restart.StreamerRestartActivity
import gg.turnip.streamer.ui.streamSetup.streamView.InfoBarBitmapPool
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Constants.Analytics.END_STREAM_DIALOG
import gg.turnip.streamer.utils.Constants.Analytics.Property.REASON
import gg.turnip.streamer.utils.Constants.Analytics.Property.STREAM_RUNNING
import gg.turnip.streamer.utils.Constants.Analytics.STREAM_NOTIFICATION_CHANGE_CANCELING
import gg.turnip.streamer.utils.Constants.Analytics.STREAM_NOTIFICATION_CHANGE_ENDING
import gg.turnip.streamer.utils.Constants.Analytics.STREAM_NOTIFICATION_CHANGE_LIVE
import gg.turnip.streamer.utils.Constants.Analytics.STREAM_RETRY_DIALOG_RECONNECT
import gg.turnip.streamer.utils.Constants.Analytics.STREAM_RETRY_DIALOG_SHOWN
import gg.turnip.streamer.utils.Constants.Analytics.STREAM_RETRY_DIALOG_STOP
import gg.turnip.streamer.utils.Constants.Analytics.STREAM_SERVICE_CREATED
import gg.turnip.streamer.utils.Constants.Analytics.STREAM_SERVICE_DESTROYED
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.Prefs
import gg.turnip.streamer.utils.TurnipUncaughtExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import net.ossrs.rtmp.ConnectCheckerRtmp

const val DEFAULT_INTERNAL_AUDIO_PERCENTAGE = 100
const val FRAME_DROP_ALERT_THRESHOLD = 20
const val FRAME_DROP_WARNING_TOAST_INTERVAL = 5 * 60 * 1000

class StreamService : LifecycleService(), ConnectCheckerRtmp {
    companion object {
        const val EXTRA_RESULT_CODE = "SCREEN_CAPTURE_RESULT_CODE"
        const val STREAM_CRASHED = "STREAM_CRASHED"
        const val STREAM_CRASH_MESSAGE = "STREAM_CRASH_MESSAGE"
        val TAG = StreamService::class.java.name
        var streamRunning = false
        var recordingRunning = false
        var endStreamDone = false

    }

    enum class Action {
        START_CAPTURE,
        STOP_CAPTURE,
        STOP_CAPTURE_BEFORE_LIVE,
        STOP_SERVICE,
        NOTIFICATION_ACTION_FOR_STREAMING,
        NOTIFICATION_ACTION_FOR_RECORDING
    }

    enum class ScreenCaptureType() {
        RECORDING,
        STREAMING
    }

    private val job = Job()
    private val coroutineScope = CoroutineScope(job + Dispatchers.Main)
    private lateinit var repository: ApiClient

    private var screenCaptureManager: ScreenCaptureManager? = null
    private lateinit var mediaProjectionManager: MediaProjectionManager
    private val mainHandler = Handler(Looper.getMainLooper())
    private val streamManager = StreamManager(this, this)
    private val NOTIFICATION = SystemClock.uptimeMillis().toInt()
    private val RECRODER_NOTIFICATION_ID = SystemClock.uptimeMillis().toInt()
    private val NOTIFICATION_CAHNNEL_ID =
        "${NOTIFICATION}_${R.string.channel_name}"


    private var overlayManager: OverlayManager? = null
    private var cameraManager: TurnipCameraManager? = null
    private var captureIntentData: Intent? = null
    private var alertDialog: AlertDialog? = null
    private var retryDialog: AlertDialog? = null
    private var notificationBuilder: NotificationCompat.Builder? = null

    private var currentVideoStreamBitrate: MutableLiveData<Long?> = MutableLiveData(null)
    private var frameDropData: MutableLiveData<Long> = MutableLiveData(0)

    //don't show bad internet toast for first 1 minute
    private var frameDropWarningTimestamp: Long =
        System.currentTimeMillis() + 20 * 1000 - FRAME_DROP_WARNING_TOAST_INTERVAL
    private val handler: Thread.UncaughtExceptionHandler =
        Thread.getDefaultUncaughtExceptionHandler()

    private val rtmpUpdateCallback = Runnable {
        rtmpUpdateCall()
    }

    private var publishUpdates = false

    override fun onCreate() {
        repository = ApiClient(application.applicationContext)
        prepareNotificationChannel()
//        showNotification()

        Thread.setDefaultUncaughtExceptionHandler(
            TurnipUncaughtExceptionHandler(
                application,
                this
            )
        )
        super.onCreate()
        Log.d(TAG, "in service onCreate")
        TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)
            ?.track(this, STREAM_SERVICE_CREATED)
        mediaProjectionManager =
            getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        wireObserver()
    }


    private fun setupOverlayManager(screenCaptureType: ScreenCaptureType) {
        overlayManager = OverlayManager(
            this,
            this,
            object :
                OverlayManager.OverlayListener {
                override fun startStream() {
                    startCapture(captureIntentData)
//                    startScreenRecorder(captureIntentData)

                }

                override fun stopStreamAndService() {
                    stopCapture(true)
                }

                override fun stopInactiveStreamAndService() {
                    stopCapture(false)
                }

                override fun isStreaming(): Boolean {
                    return streamRunning
                }

                override fun muteMic() {
                    streamManager.muteMic()
                }

                override fun startMic() {
                    streamManager.startMic()
                }

                override fun muteCamera() {
                    streamManager.muteCamera()
                }

                override fun startCamera() {
                    streamManager.startCamera(cameraManager)
                }

                override fun startScreenShare() {
                    streamManager.shieldMode(false)
                }

                override fun stopScreenShare() {
                    streamManager.shieldMode(true)
                }

                override fun stopService() {
                    this@StreamService.stopService(true)
                }

                override fun stopServiceBeforeGoingLive() {
                    this@StreamService.stopServiceBeforeLive(false)
                }

                override fun onInternalAudioPercentageChange(percentage: Int) {
                    streamManager.changeInternalAudioPercentage(percentage)
                }

                override fun getSelectedResolution(): Resolution.ResolutionValue {
                    return Resolution.getResolutionValueForStreamQuality(
                        captureIntentData?.getStringExtra(
                            STREAM_QUALITY
                        )
                    )
                }

                override fun onNewBitrateSelected(newBitrate: Int) {
                    streamManager.changeVideoBitrateOnFly(newBitrate)
                }

                override fun getCurrentStreamVideoBitrate() = currentVideoStreamBitrate

                override fun getFrameDropData() = frameDropData

                override fun sendChatReply(chatReplyOverlayModel: ChatReplyOverlayModel) {
                    sendReplyInChat(chatReplyOverlayModel)
                }
                override fun showStopStreamDialog() {
                    stopStreamConfirmationDialog()
                }

                override fun showStopRecordingDialog() {
                    stopRecordingConfirmationDialog()
                }

                override fun forceReconnect() {
                    streamManager.forceReconnect()
                }

                override fun embedDonationEffect(donationEffect: DonationEffect) {
                    streamManager.applyDonation(donationEffect)
                }

                override fun startRecording() {
                    showRecordingOngoignNotification()
                    startScreenRecorder(captureIntentData)
                }

                override fun stopRecording() {
                    showRecordingSavingNotification()
                    stopRecordingAndProcessing()
                }

                override fun isRecording(): Boolean {
                    return streamManager.isRecording()
                }

                override fun isRecordingStopped(): Boolean {
                    return streamManager.isRecordingStopped()
                }
            },
            internalAudioPercentage = DEFAULT_INTERNAL_AUDIO_PERCENTAGE,
            selectedBitrateFactor = DEFAULT_SELECTED_BITRATE_FACTOR,
            repository = this.repository
        ).apply {

            when (screenCaptureType) {
                ScreenCaptureType.RECORDING -> {
                    setupBubbleViewForRecording(R.layout.streamer_overlay_recording_ui)
                }
                ScreenCaptureType.STREAMING -> {
                    setUpBubbleViewLiveStreaming(R.layout.streamer_overlay_streaming_ui)

                }
            }

            textureView?.let { view ->
                cameraManager =
                    TurnipCameraManager(this@StreamService, view as AutoFitTextureView, true)
//                cameraManager?.startCamera()
            }
        }
    }

    private fun wireObserver() {
        frameDropData.observe(this, Observer {
            if (it > FRAME_DROP_ALERT_THRESHOLD && System.currentTimeMillis() - frameDropWarningTimestamp > FRAME_DROP_WARNING_TOAST_INTERVAL) {
                showFrameDropWarning()
            }
        })
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        var result = Service.START_REDELIVER_INTENT
        showNotification(intent)
        when (intent?.action) {
            Action.START_CAPTURE.name -> {


                captureIntentData = intent
                val screenCaptureType = captureIntentData?.let {
                    it.getSerializableExtra(SCREEN_CAPTURE_TYPE) as ScreenCaptureType
                }
                setupOverlayManager(screenCaptureType ?: ScreenCaptureType.STREAMING)
                overlayManager?.setupOverlayExpandedView()
                captureIntentData?.getStringExtra(CHANNEL_ID)
                    ?.let { overlayManager?.subscribeEvents(it) }
//                overlayManager?.setActionViewsInitState(
//                    captureIntentData?.getBooleanExtra(STREAM_CAMERA, true) ?: true,
//                    captureIntentData?.getBooleanExtra(STREAM_AUDIO, true) ?: true,
//                    true //  initially ScreenShare view should be only enabled if stream is running.
//                )

                if (captureIntentData?.getBooleanExtra(STREAM_CAMERA, false) != false) {
                    cameraManager?.startCamera()
                }

                setupOrientationListener()
                endStreamDone = false

                if (captureIntentData?.getBooleanExtra(STREAM_CRASHED, false) == true) {
                    AnalyticsApiImpl.track(this, Constants.Analytics.STREAM_CRASH_RECONNECTING)
                    overlayManager?.restartStream(captureIntentData?.getLongExtra(STREAM_TIMER, 0))
                    captureIntentData?.apply {
                        getIntExtra(
                            STREAM_INTERNAL_AUDIO_PERCENTAGE,
                            DEFAULT_INTERNAL_AUDIO_PERCENTAGE
                        )
                            ?.let { overlayManager?.updateInternalAudioPercentage(it) }
                        getIntExtra(
                            STREAM_BITRATE,
                            Resolution.gtBitrate(getProjectionDimensions().height, 30)
                        )?.let { overlayManager?.updateBitrateFactor(it) }
                    }
                } else {
                    overlayManager?.setupTurnipToastInfoView(OverlayManager.ToastInfoViewType.DND)
                }
            }
            Action.STOP_CAPTURE.name -> {
                AnalyticsApiImpl.track(
                    applicationContext,
                    Constants.TRACK_CLICK_STOP,
                    Property(Constants.initiatedFrom, "Stream Ongoing End Button")
                )
                stopCapture(true)
                result = START_NOT_STICKY
            }

            Action.STOP_CAPTURE_BEFORE_LIVE.name -> {
                AnalyticsApiImpl.track(
                    applicationContext,
                    Constants.TRACK_CLICK_STOP,
                    Property(Constants.initiatedFrom, "Stream Ongoing End Button")
                )
                stopCapture(false)
                result = START_NOT_STICKY
            }
            Action.NOTIFICATION_ACTION_FOR_STREAMING.name -> when (streamRunning) {
                true -> {
                    AnalyticsApiImpl.track(
                        applicationContext,
                        Constants.TRACK_CLICK_STOP,
                        Property(Constants.initiatedFrom, Constants.notification)
                    )
                    stopStreamConfirmationDialog()
                }
                else -> if (overlayManager?.isBubbleVisible() == true) {
                    overlayManager?.toggleStreamPlay()
                } else {
                    AnalyticsApiImpl.track(
                        applicationContext,
                        Constants.TRACK_CLICK_STOP,
                        Property(Constants.initiatedFrom, Constants.notification)
                    )
                    stopServiceNotification(true)
                    launchApp(true)
                }
            }

        }
        Log.d(TAG, "in service onStartCommand")
        return result
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        cameraManager?.configurationChange()
        streamManager.configurationChanged(newConfig.orientation)
        overlayManager?.configurationChange(newConfig.orientation)
    }

    private fun setupOrientationListener() {
        val mOrientationListener: OrientationEventListener = object : OrientationEventListener(
            applicationContext
        ) {
            override fun onOrientationChanged(orientation: Int) {
                cameraManager?.configurationChange()
                streamManager.configurationChanged()
                //overlayManager?.configurationChange(orientation)
            }
        }

        if (mOrientationListener.canDetectOrientation()) {
            mOrientationListener.enable()
        }
    }

    fun stopService(isStreamEnd: Boolean) {
        Log.d(TAG, "Stop service")
        endStream(isStreamEnd)
        rtmpPublishDoneCall()
        mainHandler.removeCallbacks(rtmpUpdateCallback)
    }

    private fun stopServiceBeforeLive(isStreamEnd: Boolean) {
        Log.d(TAG, "Stop service before live")
        cancelStream(isStreamEnd)
    }

    private fun stopServiceNotification(isStreamEnd: Boolean) {
        stopForeground(true /*removeNotification*/)
        with(NotificationManagerCompat.from(this)) {
            cancel(NOTIFICATION)
        }
        endStreamDone = true

        stopSelf()
    }

    private fun launchApp(isStreamEnd: Boolean) {
        Thread.setDefaultUncaughtExceptionHandler(handler)
        val className = captureIntentData?.getSerializableExtra(STARTING_ACTIVITY) as Class<*>?
        className?.let {
            val i = Intent(this, it)
            i.putExtra(Constants.IS_STREAM_END, isStreamEnd)
            i.putExtra(STREAM_ID,captureIntentData?.getStringExtra(STREAM_ID))
            i.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
            AnalyticsApiImpl.track(applicationContext, Constants.TRACK_END_STREAM)
            AnalyticsApiImpl.trackOnFirebase(applicationContext,Constants.FA_END_STREAM,null)
            this.startActivity(i)
        }
    }


    private fun getProjectionDimensions() = resources.displayMetrics.run {
        val resolution = Resolution.streamResolution(
            this.widthPixels, this.heightPixels, captureIntentData?.getStringExtra(
                STREAM_QUALITY
            )
        )
        Log.d(
            "Dimension",
            "Stream width: ${resolution.screenWidth} and height: ${resolution.screenHeight}"
        )
        ScreenCaptureManager.ProjectionDimensions(
            resolution.screenWidth,
            resolution.screenHeight,
            this.densityDpi
        )
    }

    private fun getProjectionDimensionsForRecording() = resources.displayMetrics.run {
        val resolution = Resolution.streamResolution(
            this.widthPixels, this.heightPixels, captureIntentData?.getStringExtra(
                RECORDING_RESOLUTION
            )
        )

//        Log.d(
//            "Dimension",
//            "Stream width: ${resolution.screenWidth} and height: ${resolution.screenHeight}"
//        )

        val heightFactor = (this.widthPixels * 16).toFloat() / (this.heightPixels * 9).toFloat()
        val newHeight = this.heightPixels * heightFactor
        // height : width closed to 16:9
        // density  = height / resolution.
//        val densityDpi = newHeight/ resolution.screenHeight

        if(this.widthPixels>this.heightPixels){
            return@run   ScreenCaptureManager.ProjectionDimensions(
                resolution.screenWidth,
                resolution.screenHeight,
                this.densityDpi
            )
        }
        ScreenCaptureManager.ProjectionDimensions(
            this.widthPixels,
            newHeight.toInt(),
            this.densityDpi
        )
    }

    private fun getScreenDimensions() = resources.displayMetrics.run {
        Log.d("Dimension", "Screen width: ${this.widthPixels} and height: ${this.heightPixels}")

        ScreenCaptureManager.ProjectionDimensions(
            this.widthPixels,
            this.heightPixels,
            this.densityDpi
        )
    }

    private fun startLoggingStreamPerformance() {
        try {
            TurnipPlatformApiImpl.getApp()
                .getAPI<TurnipPerformanceMonitoringApi>(TurnipPerformanceMonitoringApi::class.java)
                ?.run {
                    createTrace(TurnipPerformanceMonitoringApi.STREAM_TRACE)
                    addAttribute(
                        TurnipPerformanceMonitoringApi.STREAM_TRACE,
                        "User_Id",
                        Prefs.getString(Constants.USER_ID)
                    )
                    startTrace(TurnipPerformanceMonitoringApi.STREAM_TRACE)
                }
        } catch (e: Exception) {
            TurnipPlatformApiImpl.getApp()
                .getAPI<TurnipCrashReportingApi>(TurnipCrashReportingApi::class.java)
                ?.logException(e)
        }
    }

    private fun stopLoggingStreamPerformance() {
        try {
            TurnipPlatformApiImpl.getApp()
                .getAPI<TurnipPerformanceMonitoringApi>(TurnipPerformanceMonitoringApi::class.java)
                ?.stopTrace(TurnipPerformanceMonitoringApi.STREAM_TRACE)
        } catch (e: Exception) {
            TurnipPlatformApiImpl.getApp()
                .getAPI<TurnipCrashReportingApi>(TurnipCrashReportingApi::class.java)
                ?.logException(e)
        }
    }


    private fun startScreenRecorder(intent: Intent?) {
        intent?.let {
            recordingRunning = true
            initialiseManagers(it)
            streamManager.startRecording(
                getProjectionDimensionsForRecording(), screenCaptureManager, cameraManager,
                (it.getFloatExtra(RECORD_BITRATE, 5f) ?: 5f).toInt(),
                it.getIntExtra(RECORD_FRAME_RATE, 30) ?: 30
            )
        }

    }

    private fun initialiseManagers(intent: Intent) {
        createScreenManager(intent)

        when (intent.getSerializableExtra(SCREEN_CAPTURE_TYPE)) {
            ScreenCaptureType.STREAMING -> {


                streamManager.setInitialState(
                    InitialStreamConfig(
                        intent.getBooleanExtra(
                            STREAM_CAMERA,
                            true
                        ),
                        intent.getBooleanExtra(STREAM_AUDIO, true)
                    )
                )
                overlayManager?.setActionViewsInitState(
                    intent.getBooleanExtra(STREAM_CAMERA, true) ?: true,
                    intent.getBooleanExtra(STREAM_AUDIO, true) ?: true,
                    true // initially screen share should be started with enabled state.
                )
            }

            ScreenCaptureType.RECORDING -> {
                val audioOn = intent.getBooleanExtra(StreamerNavHostFragment.RECORD_AUDIO, true)

                streamManager.setRecorderInitialState(
                    InitialRecorderConfig(
                        intent.getBooleanExtra(
                            STREAM_CAMERA,
                            false
                        ),
                        audioOn,
                        audioOn && intent.getBooleanExtra(
                            StreamerNavHostFragment.RECORD_MIC_AUDIO,
                            true
                        ),
                        audioOn && intent.getBooleanExtra(
                            StreamerNavHostFragment.RECORD_INTERNAL_AUDIO,
                            true
                        ),
                        intent.getFloatExtra(StreamerNavHostFragment.INTERNAL_AUDIO_FACTOR, 1.0f)
                    )
                )
            }
        }
    }

    private fun startCapture(intent: Intent?) {
        intent?.let {
            val rtmpUrl = it.getRTMUrl()
            initialiseManagers(it)

            if (rtmpUrl != null) {
//                startLoggingStreamPerformance()
                if (!streamManager.startStreaming(
                        rtmpUrl,
                        getProjectionDimensions(),
                        screenCaptureManager,
                        cameraManager
                    )
                ) {
                    stopCapture(streamRunning)
                }
            } else {
                Log.e("Stream Service", "rtmpUrl is null")
                stopCapture(streamRunning)
            }
        }
    }

    private fun createScreenManager(intent: Intent) {
        try {
            screenCaptureManager = ScreenCaptureManager(
                mediaProjectionManager.getMediaProjection(
                    intent.getIntExtra(
                        EXTRA_RESULT_CODE,
                        0
                    ), intent
                ), getScreenDimensions(), object : ScreenCaptureManager.ScreenCaptureListener {
                    override fun captureStarted() {
                        //  sendBroadcast(Intent(ScreenCaptureManager.ScreenCaptureStatusBroadcast.ACTION_CAPTURE_STARTED.action))
                    }

                    override fun captureStopped() {
                        //    sendBroadcast(Intent(ScreenCaptureManager.ScreenCaptureStatusBroadcast.ACTION_CAPTURE_STOPPED.action))
                    }
                }
            )
        } catch (e: IllegalStateException) {
            // Happens when screen capture is already in progress pre Q, just catching the exception should work.
            Log.e(TAG, e.localizedMessage ?: "", e)
        }
    }

    private fun showNotification(intent :Intent?) {
        val screenCaptureType =
            intent?.getSerializableExtra(SCREEN_CAPTURE_TYPE)?.let {
                it as ScreenCaptureType
            }

        when(screenCaptureType){
            ScreenCaptureType.STREAMING->{
                notificationBuilder = NotificationCompat.Builder(this, NOTIFICATION_CAHNNEL_ID)
                notificationBuilder?.let {
                    val notification = it
                        .setSmallIcon(R.drawable.ic_turnip_small)
                        .setContentTitle("All set for an awesome live stream?")
                        .setContentText("Tap here to go live")
                        .setPriority(NotificationCompat.PRIORITY_LOW)
                        .setContentIntent(getPendingIntentForStreamingNotification())
                        .setAutoCancel(false)
                        .setOngoing(true)
                        .build()

                    with(NotificationManagerCompat.from(this)) {
                        startForeground(NOTIFICATION, notification)
                        notify(NOTIFICATION, notification)
                    }
                }
            }
            ScreenCaptureType.RECORDING->{
                notificationBuilder = NotificationCompat.Builder(this, NOTIFICATION_CAHNNEL_ID)
                notificationBuilder?.let {
                    val notification = it
                        .setSmallIcon(R.drawable.ic_turnip_small)
                        .setContentTitle("Your recording is in progress")
                        .setContentText("Screen Recording")
                        .setPriority(NotificationCompat.PRIORITY_LOW)
                        .setContentIntent(getPendingIntentForRecordingNotification())
                        .setAutoCancel(false)
                        .setOngoing(true)
                        .build()

                    with(NotificationManagerCompat.from(this)) {
                        startForeground(NOTIFICATION, notification)
                        notify(NOTIFICATION, notification)
                    }
                }
            }
        }

    }

    private fun showRecordingSavingNotification() {
        notificationBuilder = NotificationCompat.Builder(this, NOTIFICATION_CAHNNEL_ID)
        notificationBuilder?.let {
            val notification = it
                .setSmallIcon(R.drawable.ic_turnip_small)
                .setContentTitle("Your Recording is being saved @ InternalStorage/DCIM/Turnip/ folder. ")
                .setContentText("Screen Recording")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(getPendingIntentForStreamingNotification())
                .setAutoCancel(false)
                .setOngoing(true)
                .build()

            with(NotificationManagerCompat.from(this)) {
                startForeground(NOTIFICATION, notification)
                notify(RECRODER_NOTIFICATION_ID, notification)
            }


        }
    }

    private fun showRecordingOngoignNotification() {
        notificationBuilder = NotificationCompat.Builder(this, NOTIFICATION_CAHNNEL_ID)
        notificationBuilder?.let {
            val notification = it
                .setSmallIcon(R.drawable.ic_turnip_small)
                .setContentTitle("Your recording is in progress")
                .setContentText("Screen Recording")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(getPendingIntentForRecordingNotification())
                .setAutoCancel(false)
                .setOngoing(true)
                .build()

            with(NotificationManagerCompat.from(this)) {
                startForeground(NOTIFICATION, notification)
                notify(RECRODER_NOTIFICATION_ID, notification)
            }


        }
    }

    private fun stopStreamConfirmationDialog() {
        if (alertDialog == null) alertDialog = AlertDialog.Builder(this)
            .setTitle(this.getString(R.string.stop_streaming))
            .setMessage(this.getString(R.string.stop_streaming_desc))
            .setPositiveButton(android.R.string.yes,
                DialogInterface.OnClickListener { dialog, which ->
                    overlayManager?.toggleStreamPlay()
                    stopCapture(streamRunning)
                }) // A null listener allows the button to dismiss the dialog and take no further action.
            .setNegativeButton(android.R.string.no, null)
            .create()
        alertDialog?.apply {
            window?.setType(OverlayManager.getAlertWindowFlag())
            if (!isShowing) {
                TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)
                    ?.track(
                        this@StreamService,
                        END_STREAM_DIALOG,
                        Property(
                            Constants.Analytics.Property.IS_STREAMING,
                            streamRunning.toString()
                        )
                    )
                show()
            }
        }
    }

    private fun stopRecordingConfirmationDialog() {
        if (alertDialog == null) alertDialog = AlertDialog.Builder(this)
            .setTitle("Stop Recording")
            .setMessage("Do you want to stop streaming")
            .setPositiveButton(android.R.string.yes,
                DialogInterface.OnClickListener { dialog, which ->
                    overlayManager?.finallStopRecording()
//                    stopCapture(streamRunning)
                }) // A null listener allows the button to dismiss the dialog and take no further action.
            .setNegativeButton(android.R.string.no, DialogInterface.OnClickListener { dialog, which->
                overlayManager?.removeSpinner()
            })
            .create()
        alertDialog?.apply {
            window?.setType(OverlayManager.getAlertWindowFlag())
            if (!isShowing) {
                TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)
                    ?.track(
                        this@StreamService,
                        END_STREAM_DIALOG,
                        Property(
                            Constants.Analytics.Property.IS_STREAMING,
                            streamRunning.toString()
                        )
                    )
                show()
            }
        }
    }

    private fun showRetryDialog() {
        TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)
            ?.track(this, Constants.Analytics.STREAM_RETRY_DIALOG_TO_BE_SHOWN)
        if (retryDialog == null) retryDialog = AlertDialog.Builder(this)
            .setMessage(this.getString(R.string.stream_retry_dialog_description))
            .setCancelable(false)
            .setPositiveButton(this.getString(R.string.stream_retry_dialog_retry_button),
                DialogInterface.OnClickListener { dialog, which ->
                    TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)
                        ?.track(
                            this, STREAM_RETRY_DIALOG_RECONNECT, Property(
                                STREAM_RUNNING,
                                "$streamRunning"
                            )
                        )
                    if (streamRunning)
                        streamManager.reconnect(10)
                })
            .setNegativeButton(
                this.getString(R.string.stream_retry_dialog_stop_button),
                DialogInterface.OnClickListener { dialog, which ->
                    TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)
                        ?.track(this, STREAM_RETRY_DIALOG_STOP)
                    overlayManager?.toggleStreamPlay()
                    stopCapture(streamRunning)
                })
            .create()
        retryDialog!!.window!!.setType(OverlayManager.getAlertWindowFlag())
        if (!retryDialog!!.isShowing) {
            retryDialog!!.show()
            TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)
                ?.track(this, STREAM_RETRY_DIALOG_SHOWN)
        }
    }

    private fun getPendingIntentForStreamingNotification() =

        PendingIntent.getService(this, 0, Intent(this, StreamService::class.java).apply {
            action = Action.NOTIFICATION_ACTION_FOR_STREAMING.name
        }, PendingIntent.FLAG_UPDATE_CURRENT)

    private fun getPendingIntentForRecordingNotification() =

        PendingIntent.getService(this, 0, Intent(this, StreamService::class.java).apply {
            action = Action.NOTIFICATION_ACTION_FOR_RECORDING.name
        }, PendingIntent.FLAG_UPDATE_CURRENT)

    private fun prepareNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = getString(R.string.channel_name)
            val descriptionText = getString(R.string.channel_description)
            val importance = NotificationManager.IMPORTANCE_LOW
            val channel = NotificationChannel(NOTIFICATION_CAHNNEL_ID, name, importance).apply {
                description = descriptionText
            }
            // Register the channel with the system
            val notificationManager: NotificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun stopRecordingAndProcessing() {
        recordingRunning = false
        sendBroadcast(Intent(ScreenCaptureManager.ScreenCaptureStatusBroadcast.ACTION_CAPTURE_STOPPED.action))
        mainHandler.post {
            Toast.makeText(
                this,
                "Recording saved successfully. You can view your recorded file from Turnip app.",
                Toast.LENGTH_LONG
            ).show()
        }
        val recordPath = streamManager.stopRecording()
        overlayManager?.removeView()
        stopServiceNotification(true)
    }

    private fun stopCapturingAndProcessing() {
//        stopLoggingStreamPerformance()
        sendBroadcast(Intent(ScreenCaptureManager.ScreenCaptureStatusBroadcast.ACTION_CAPTURE_STOPPED.action))
        mainHandler.post {
//            Toast.makeText(this, "Turnip Streaming stopped", Toast.LENGTH_SHORT).show()
            overlayManager?.streamStopped()

        }
        streamRunning = false
        val recordPath = stopStreaming()
        if (streamRunning && recordPath?.isNotEmpty() == true) {
            mainHandler.post {
                Toast.makeText(this, "Stored @$recordPath", Toast.LENGTH_LONG).show()
            }
        }
        InfoBarBitmapPool.bitmap = null
        overlayManager?.removeView()
        cameraManager?.stopCamera()
        endStreamDone = true

    }

    fun streamCrashed(crashMessage: String?) {
        val activeStream = streamRunning
        stopCapturingAndProcessing()

        val i = Intent(this, StreamerRestartActivity::class.java)
        captureIntentData?.apply {
            //retaining camera and mic state
            putExtra(STREAM_AUDIO, !streamManager?.muteMic)
            putExtra(STREAM_CAMERA, !streamManager?.muteCamera)
            putExtra(STREAM_TIMER, overlayManager?.getStreamStartTime())
            putExtra(STREAM_INTERNAL_AUDIO_PERCENTAGE, streamManager?.getInternalAudioPercentage())
            putExtra(STREAM_BITRATE, streamManager?.getCurrentVideoBitrate())
            putExtra(STREAM_ACTIVE, activeStream)
            i.fillIn(this, FILL_IN_DATA)
        }
        i.putExtra(STREAM_CRASHED, true)
        i.putExtra(STREAM_CRASH_MESSAGE, crashMessage ?: "No exception message")
        i.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
        this.startActivity(i)

        stopServiceNotification(true)
    }

    private fun stopCapture(isStreamEnd: Boolean) {
        Log.d(TAG, "Stop capture")
        stopCapturingAndProcessing()
        launchApp(isStreamEnd)

        if (isStreamEnd) {
            updateNotificationToInformCapturingStopped()
            stopService(true)
        } else {
            updateNotificationToInformCapturingCancel()
            stopServiceBeforeLive(false)
        }

    }

    private fun stopStreaming(): String? = streamManager.stopStreaming()

    private fun updateNotificationToInformCapturingStopped() {
        notificationBuilder?.let {
            TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)
                ?.track(this, STREAM_NOTIFICATION_CHANGE_ENDING)
            it.setContentTitle("Screen Sharing Stopped")
                .setContentText("Please wait while we try ending the stream")

            with(NotificationManagerCompat.from(this)) {
                notify(NOTIFICATION, it.build())
            }
        }
    }

    private fun updateNotificationToInformCapturingCancel() {
        notificationBuilder?.let {
            TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)
                ?.track(this, STREAM_NOTIFICATION_CHANGE_CANCELING)
            it.setContentTitle("Screen Sharing Stopped")
                .setContentText("Please wait while we try cancelling the stream")

            with(NotificationManagerCompat.from(this)) {
                notify(NOTIFICATION, it.build())
            }
        }
    }

    private fun updateNotificationToInformStreamLive() {
        notificationBuilder?.let {
            TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)
                ?.track(this, STREAM_NOTIFICATION_CHANGE_LIVE)
            it.setContentTitle("You are currently live")
                .setContentText("Tap here to stop streaming")

            with(NotificationManagerCompat.from(this)) {
                notify(NOTIFICATION, it.build())
            }
        }
    }

    private fun endStream(isStreamEnd: Boolean) {
        coroutineScope.launch(ApiConstant.context) {
            try {
                captureIntentData?.getStringExtra(STREAM_ID)?.let {
                    TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)?.track(
                        this@StreamService,
                        Constants.Analytics.END_STREAM_API_CALL,
                        Property(
                            Constants.Analytics.Property.STREAM_ID,
                            captureIntentData?.getStringExtra(STREAM_ID) ?: "Not Present"
                        )
                    )
                    ResponseHandler(repository.endStream(it)).handleResponse(this@StreamService)
                    stopServiceNotification(isStreamEnd)
                } ?: stopServiceNotification(isStreamEnd)
            } catch (e: java.lang.Exception) {
                e.printStackTrace()
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(
                        e,
                        "API :api/v1/streams/{streamId}/end"
                    )

            }
        }
    }

    private fun cancelStream(isStreamEnd: Boolean) {
        coroutineScope.launch(ApiConstant.context) {
            try {
                captureIntentData?.getStringExtra(STREAM_ID)?.let {
                    ResponseHandler(repository.cancelStream(it)).handleResponse(this@StreamService)
                    stopServiceNotification(isStreamEnd)
                } ?: stopServiceNotification(isStreamEnd)
            } catch (e: java.lang.Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : api/v1/streams/{streamId}/cancel")

            }
        }
    }

    override fun onForceReconnect() {
        if (streamRunning || captureIntentData?.getBooleanExtra(STREAM_ACTIVE, false) == true) {
            overlayManager?.streamOffline()
            AnalyticsApiImpl.track(this, Constants.Analytics.STREAM_FORCE_RECONNECT)
        }
    }

    override fun onConnectionSuccessRtmp() {
        Log.d(TAG, "onConnectionSuccessRtmp | Streaming: $streamRunning")
        sendBroadcast(Intent(ScreenCaptureManager.ScreenCaptureStatusBroadcast.ACTION_CAPTURE_STARTED.action))

        publishUpdates = true
        rtmpPublishCall()
        if (!streamRunning) {
            // start update publish when the stream start first time
            mainHandler.postDelayed(rtmpUpdateCallback, 30000)
        }

        streamRunning = true
        updateNotificationToInformStreamLive()
        TurnipPlatformApiImpl.getApp()
            .getAPI<TurnipCrashReportingApi>(TurnipCrashReportingApi::class.java)?.setCustomKey(
                Pair(Constants.STREAM_LIVE, streamRunning.toString())
            )
        mainHandler.post {
            overlayManager?.streamStarted()
            logStreamLive()
            AnalyticsApiImpl.setScreen(
                applicationContext,
                Constants.STREAMING,
                Constants.PROP_STREAMING
            )
            AnalyticsApiImpl.track(this, Constants.Analytics.STREAM_CONNECTED)
            AnalyticsApiImpl.trackOnFirebase(this,Constants.FA_STREAM_CONNECTED,null)

            //Toast.makeText(this, "Turnip Streaming started", Toast.LENGTH_LONG).show()
        }

        if (captureIntentData?.getBooleanExtra(STREAM_CRASHED, false) == true) {
            AnalyticsApiImpl.track(this, Constants.Analytics.STREAM_CRASH_RECONNECTED)
        }
    }

    var mStreamLive = false

    private fun logStreamLive() {
        if (mStreamLive.not()) {
            AnalyticsApiImpl.track(
                applicationContext,
                Constants.TRACK_START_STREAM,
                Property(Constants.initiatedFrom, Constants.notification)
            )
            AnalyticsApiImpl.trackOnFirebase(applicationContext, Constants.FA_START_STREAM, null)
            mStreamLive = true
        }
    }

    override fun onConnectionFailedRtmp(reason: String) {
        Log.d(TAG, "onConnectionFailedRtmp | Streaming: $streamRunning | reason: $reason")
        takeIf { publishUpdates }?.let { rtmpPublishDoneCall() }
        publishUpdates = false
        mainHandler.postDelayed({
            if (streamRunning || captureIntentData?.getBooleanExtra(STREAM_ACTIVE, false) == true) {
                overlayManager?.streamOffline()

                if (!streamManager.reconnect(null, reason)) {
                    showRetryDialog()
                }
            } else {
                AnalyticsApiImpl.track(
                    this, Constants.Analytics.STREAM_FAILED, Property(
                        REASON, reason
                    )
                )
//                sendBroadcast(Intent(ScreenCaptureManager.ScreenCaptureStatusBroadcast.ACTION_CAPTURE_STOPPED.action))
//                mainHandler.post {
//                    Toast.makeText(this, "RTMP connection Failed", Toast.LENGTH_LONG).show()
//                }
                stopCapture(streamRunning)
            }
        }, 2000)
        Log.e("Turnip Stream", "Streaming failed")
    }

    override fun onNewBitrateRtmp(bitrate: Long, isVideo: Boolean) {
        Log.d("NewBitRateBeing ::  ", "$bitrate")
        if (isVideo)
            currentVideoStreamBitrate.postValue(bitrate)
    }

    override fun onDisconnectRtmp() {
        Log.d(TAG, "onDisconnectRtmp | Streaming: $streamRunning")
    }

    override fun onAuthErrorRtmp() {
        //TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
    }

    override fun onAuthSuccessRtmp() {
        //TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
    }


    override fun onVideoFrameDrop(framesDropped: Long) {
        Log.d(TAG, "onVideoFrameDrop: $framesDropped")
        if (framesDropped > FRAME_DROP_ALERT_THRESHOLD)
            frameDropData.postValue(framesDropped)
    }

    private fun showFrameDropWarning() {
        android.util.Log.d(TAG, "showFrameDropWarning: ")
        frameDropWarningTimestamp = System.currentTimeMillis()
        Toast.makeText(this, getString(R.string.frame_drop_warning), Toast.LENGTH_LONG).show()
    }
    private fun sendReplyInChat(chatReplyOverlayModel : ChatReplyOverlayModel) {
        coroutineScope.launch(ApiConstant.context) {
            captureIntentData?.getStringExtra(STREAM_ID)?.let {
                repository.replyInChat(it, chatReplyOverlayModel)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)
            ?.track(this, STREAM_SERVICE_DESTROYED)
        streamManager?.managerDestroy()
    }

    private fun rtmpPublishCall() {
        coroutineScope.launch(ApiConstant.context) {
            captureIntentData?.run {
                getBooleanExtra(StreamerNavHostFragment.CLIENT_STREAM, false).let { clientStream ->
                    if (clientStream) {
                        getStringExtra(StreamerNavHostFragment.STREAM_KEY)?.let { key ->
                            ResponseHandler(repository.rtmpPublish(ClientRTMPPublish(key))).handleResponse(
                                this@StreamService
                            )
                        }
                    }
                }
            }
        }
    }

    private fun rtmpPublishDoneCall() {
        coroutineScope.launch(ApiConstant.context) {
            captureIntentData?.run {
                getBooleanExtra(StreamerNavHostFragment.CLIENT_STREAM, false).let { clientStream ->
                    if (clientStream) {
                        getStringExtra(StreamerNavHostFragment.STREAM_KEY)?.let { key ->
                            try {
                                ResponseHandler(repository.rtmpPublishDone(ClientRTMPPublishDone(key))).handleResponse(
                                    this@StreamService
                                )
                            } catch (e: Exception) {
                            }
                        }
                    }
                }
            }
        }
    }

    private fun rtmpUpdateCall() {
        coroutineScope.launch(ApiConstant.context) {
            captureIntentData?.run {
                getBooleanExtra(StreamerNavHostFragment.CLIENT_STREAM, false).let { clientStream ->
                    if (clientStream) {
                        getStringExtra(StreamerNavHostFragment.STREAM_KEY)?.let { key ->
                            try {
                                ResponseHandler(repository.rtmpUpdate(ClientRTMPUpdate(key))).handleResponse(
                                    this@StreamService
                                )
                            } catch (e: Exception) {
                            }
                            mainHandler.postDelayed(rtmpUpdateCallback, 30000)
                        }
                    }
                }
            }
        }
    }
}