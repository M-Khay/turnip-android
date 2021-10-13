package gg.turnip.streamer

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.drawable.BitmapDrawable
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.*
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.HandlerThread
import android.os.StatFs
import android.provider.MediaStore
import android.util.DisplayMetrics
import android.view.Surface
import android.view.WindowManager
import android.widget.Toast
import androidx.annotation.RequiresApi
import gg.turnip.analytics.AnalyticsApi
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.AnalyticsApiImpl.track
import gg.turnip.analytics.Property
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.platform.TurnipPlatformApiImpl.getApp
import gg.turnip.screenRecorder.recorder.MediaMP4Recorder
import gg.turnip.streamer.camera.TurnipCameraManager
import gg.turnip.streamer.donation.DonationBitmapGenerator
import gg.turnip.streamer.donation.DonationEffect
import gg.turnip.streamer.encoder.video.Resolution
import gg.turnip.streamer.encoder2.audio.AudioEncoder
import gg.turnip.streamer.encoder2.audio.GetAacData
import gg.turnip.streamer.encoder2.input.audio.AudioPostProcessEffect
import gg.turnip.streamer.encoder2.input.audio.GetMicrophoneData
import gg.turnip.streamer.encoder2.input.audio.MicrophoneManager
import gg.turnip.streamer.encoder2.video.FormatVideoEncoder
import gg.turnip.streamer.encoder2.video.GetVideoData
import gg.turnip.streamer.encoder2.video.VideoEncoder
import gg.turnip.streamer.gles.ImageAnimationObjectFilterRender
import gg.turnip.streamer.gles.ImageObjectFilterRender
import gg.turnip.streamer.gles.OffScreenGlThread
import gg.turnip.streamer.gles.SurfaceFilterRender
import gg.turnip.streamer.gles.SurfaceFilterRender.SurfaceReadyCallback
import gg.turnip.streamer.gles.render.NoFilterRender
import gg.turnip.streamer.gles.util.gl.TranslateTo
import gg.turnip.streamer.network.RtmpPublisher
import gg.turnip.streamer.screenCapture.ScreenCaptureManager
import gg.turnip.streamer.service.StreamService
import gg.turnip.streamer.ui.streamSetup.streamView.InfoBarBitmapPool
import gg.turnip.streamer.ui.streamSetup.streamView.OverlayBannerType
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Constants.Analytics.Property.RETRY_RESET
import gg.turnip.streamer.utils.Constants.Analytics.STREAM_MANAGER_STOPPING
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.Log.Companion.i
import gg.turnip.streamer.utils.PCMToMp4Convertor
import gg.turnip.streamer.utils.PermissionHelper
import kotlinx.coroutines.*
import net.ossrs.rtmp.ConnectCheckerRtmp
import net.ossrs.rtmp.FLVMuxerListener
import java.io.*
import java.nio.ByteBuffer
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.LinkedBlockingQueue
import kotlin.math.roundToInt


class StreamManager(context: Context, private val connectCheckerRtmp: ConnectCheckerRtmp) :
    StreamAction, RecordAction,
    ImageAnimationObjectFilterRender.ImageAnimationObjectFilterRenderListener {

    private val coroutineScope = CoroutineScope(Dispatchers.Default + Job())

    private var streaming = false
    private var recording = false
    private var context = context
    private var currentOrientation: Int = 90//getOrientation()

    private val rtmpPublisher = RtmpPublisher(connectCheckerRtmp,
        FLVMuxerListener { droppedVideoFrames ->
            connectCheckerRtmp.onVideoFrameDrop(droppedVideoFrames)
        })

    private var screenCaptureManager: ScreenCaptureManager? = null
    private var recorder: MediaMP4Recorder? = null
    private val recorderThread = HandlerThread("Recording Thread")

    private val microphoneData = GetMicrophoneData { frame -> audioEncoder2.inputPCMData(frame) }
    private val microphoneManager: MicrophoneManager = MicrophoneManager(microphoneData, context)

    private var glInterface: OffScreenGlThread? = OffScreenGlThread(context)
    var muteCamera: Boolean = false
        private set
    var muteMic: Boolean = false
        private set
    private var shieldModeOn: Boolean = false
    private var donationEffectOn: Boolean = false
    private var internalAudioPercentage: Int = 100
    private var surfaceFilterRender: SurfaceFilterRender? = null
    private var cameraManager: TurnipCameraManager? = null

    private val blankFilter = NoFilterRender()
    private var shieldModeFilter = ImageObjectFilterRender()
    private var donationFilter = ImageAnimationObjectFilterRender(this)
    private var currentStreamMode: STREAMING_MODE = STREAMING_MODE.LITE

    private val donationQueue = LinkedBlockingQueue<DonationEffect>()
    private var bitmap: Bitmap? = null

    private var projectionDimension: ScreenCaptureManager.ProjectionDimensions? = null

    private var mAudioManager: AudioManager? = null
    private var screenOrientation = 0
    private var mMediaRecorder: MediaRecorder? = null
    protected var internalAudioRecord: AudioRecord? = null
    protected var micAudioRecord: AudioRecord? = null

    private var mMediaProjection: MediaProjection? = null
    private var mVirtualDisplay: VirtualDisplay? = null
    private var mMediaProjectionCallback: MediaProjectionCallback? = null
    private var WIDTH = 0
    private var HEIGHT: Int = 0
    private var FPS: Int = 0
    private var DENSITY_DPI: Int = 0
    private var BITRATE = 0
    private var audioRecSource: String? = null
    private var SAVEPATH: String? = null
    private var INTERNAL_AUDIO_FILE_PATH: String? = null
    public var MIC_AUDIO_FILE_PATH: String? = null

    private var window: WindowManager? = null
    private var saveLocation: String? = null


    private var isRecording = false
    private var useFloatingControls = false
    private var showCameraOverlay = false
    private var showTouches = false
    private val isShakeGestureActive = false
    private var showSysUIDemo = false

    private var sampleRate = 44100 //hz
    private val audioFormat = AudioFormat.ENCODING_PCM_16BIT
    private var channel = AudioFormat.CHANNEL_IN_STEREO
    private val source = MediaRecorder.AudioSource.MIC
    private val isStereo = false
    private var created = false

    var internalAudioFileOutputStream: FileOutputStream? = null
    var micAudioFileOutputStream: FileOutputStream? = null

    private enum class STREAMING_MODE {
        // LITE mode means only screen is streamed no info bar/camera
        LITE,

        // HEAVY mode means either info bar/camera is on while streaming
        HEAVY
    }

    init {
        glInterface = OffScreenGlThread(context).apply {
            init()
        }
    }

    private val videoData = object : GetVideoData {
        override fun onSpsPps(sps: ByteBuffer, pps: ByteBuffer) {
            if (streaming) rtmpPublisher.setSpsPPs(sps, pps)
        }

        override fun onSpsPpsVps(sps: ByteBuffer, pps: ByteBuffer, vps: ByteBuffer?) {
            if (streaming) rtmpPublisher.setSpsPPs(sps, pps)
        }

        override fun getVideoData(h264Buffer: ByteBuffer, info: MediaCodec.BufferInfo) {
            if (streaming) rtmpPublisher.writeVideo(h264Buffer, info)

            recorder?.writeData(
                MediaMP4Recorder.RecorderData(
                    h264Buffer,
                    info,
                    MediaMP4Recorder.TrackType.VIDEO
                )
            )
        }

        override fun onVideoFormat(mediaFormat: MediaFormat) {
            recorder?.addTrack(
                MediaMP4Recorder.TrackData(
                    MediaMP4Recorder.TrackType.VIDEO,
                    mediaFormat
                )
            )
        }
    }
    private val videoEncoder2: VideoEncoder = VideoEncoder(videoData, context)

    private val audioData = object : GetAacData {
        override fun getAacData(aacBuffer: ByteBuffer, info: MediaCodec.BufferInfo) {
            if (streaming) rtmpPublisher.writeAudio(aacBuffer, info)
            recorder?.writeData(
                MediaMP4Recorder.RecorderData(
                    aacBuffer,
                    info,
                    MediaMP4Recorder.TrackType.AUDIO
                )
            )
        }

        override fun onAudioFormat(mediaFormat: MediaFormat) {
            recorder?.addTrack(
                MediaMP4Recorder.TrackData(
                    MediaMP4Recorder.TrackType.AUDIO,
                    mediaFormat
                )
            )
        }
    }
    private val audioEncoder2: AudioEncoder = AudioEncoder(audioData, context)

    private fun prepareAudio(
        bitrate: Int, sampleRate: Int, isStereo: Boolean, echoCanceler: Boolean,
        noiseSuppressor: Boolean
    ): Boolean {
        microphoneManager.createMicrophone(
            screenCaptureManager?.mediaProjection,
            sampleRate,
            isStereo,
            echoCanceler,
            noiseSuppressor
        )
        rtmpPublisher.setIsStereo(isStereo)
        rtmpPublisher.setSampleRate(sampleRate)
        return audioEncoder2.prepareAudioEncoder(
            bitrate, sampleRate, isStereo,
            microphoneManager.maxInputSize
        )
    }

    private fun prepareVideo(
        width: Int,
        height: Int,
        fps: Int,
        bitrate: Int,
        rotation: Int,
        dpi: Int
    ): Boolean {
        val encoderPrepared = videoEncoder2.prepareVideoEncoder(
            width, height, fps, bitrate, rotation, true, 2,
            FormatVideoEncoder.SURFACE, -1, -1
        )

        if (glInterface != null) {
            glInterface = OffScreenGlThread(context).apply {
                init()
                setEncoderSize(videoEncoder2.width, videoEncoder2.height)
//                val dimensions = context.resources.displayMetrics
//                setPreviewSize(dimensions.widthPixels, dimensions.heightPixels)
            }
        }
        return encoderPrepared
    }

    private fun prepareEncoder(dimensions: ScreenCaptureManager.ProjectionDimensions): Boolean {
        projectionDimension = dimensions

        return prepareVideo(
            dimensions.width,
            dimensions.height,
            30,
            Resolution.gtBitrate(dimensions.height, 30),
            0,
            dimensions.density
        ) &&
                prepareAudio(
                    128 * 1024, 44100,
                    isStereo = true,
                    echoCanceler = true,
                    noiseSuppressor = true
                )
    }


    override fun startStreaming(
        rtmpUrl: String,
        dimensions: ScreenCaptureManager.ProjectionDimensions,
        screenCaptureManager: ScreenCaptureManager?,
        cameraManager: TurnipCameraManager?
    ): Boolean {
        this@StreamManager.screenCaptureManager = screenCaptureManager
        if (prepareEncoder(dimensions)) {
            streaming = true
//            recordStream()
            videoEncoder2.start()
            audioEncoder2.start()
            //Always start assuming it as LITE mode
            screenCaptureManager?.capture(
                videoEncoder2.inputSurface,
                videoEncoder2.width,
                videoEncoder2.height
            )
            if (!muteCamera) {
                startCamera(cameraManager)
            }

//            attachInfoBar()

            microphoneManager.start()
            if (muteMic) microphoneManager.mute()
            rtmpPublisher.connect(rtmpUrl, videoEncoder2.width, videoEncoder2.height, 10)
        }
        return streaming
    }

    private fun getCurrentStreamMode(): STREAMING_MODE {
        return if (!muteCamera || shieldModeOn || donationEffectOn) STREAMING_MODE.HEAVY else STREAMING_MODE.LITE
    }

    private fun attachInfoBar() {
        InfoBarBitmapPool.bitmap?.let {
            enableOrDisableOpenGL()
            val imageObjectFilterRender = ImageObjectFilterRender()
            glInterface?.setFilter(1, imageObjectFilterRender)
            when (InfoBarBitmapPool.overlayType) {
                OverlayBannerType.CUSTOM_BANNER -> {
                    val scaledBitmap = scaleKeepingAspect(it, videoEncoder2.width)
                    imageObjectFilterRender.setImage(scaledBitmap)
                    val scaleY =
                        (scaledBitmap.height.toFloat() / videoEncoder2.height.toFloat()) * 100
                    imageObjectFilterRender.setScale(
                        100.toFloat(),
                        scaleY
                    )
                }
                OverlayBannerType.INFO_BAR_BANNER -> {
                    val bitmap = Bitmap.createScaledBitmap(
                        it,
                        videoEncoder2.width,
                        it.height,
                        true
                    )
                    imageObjectFilterRender.setImage(
                        BitmapDrawable(
                            context.resources,
                            bitmap
                        ).bitmap
                    )

                    imageObjectFilterRender.setDefaultScale(
                        videoEncoder2.width,
                        bitmap.height * 12
                    )
                }
            }
            imageObjectFilterRender.setPosition(TranslateTo.BOTTOM)
        }
    }

    private fun enableOrDisableOpenGL() {
        if (currentStreamMode == STREAMING_MODE.LITE && getCurrentStreamMode() == STREAMING_MODE.HEAVY) {
            currentStreamMode = getCurrentStreamMode()
            screenCaptureManager?.freeOutputSurface()
            videoEncoder2.reset()
            glInterface?.apply {
                setFps(videoEncoder2.fps)
                start()
                addMediaCodecSurface(videoEncoder2.inputSurface)
            }

            glInterface?.surface?.let { screenCaptureManager?.changeOutputSurface(it) }
        } else if (currentStreamMode == STREAMING_MODE.HEAVY && getCurrentStreamMode() == STREAMING_MODE.LITE) {
            currentStreamMode = getCurrentStreamMode()
            screenCaptureManager?.freeOutputSurface()
            glInterface?.removeMediaCodecSurface()
            videoEncoder2.reset()
            screenCaptureManager?.changeOutputSurface(videoEncoder2.inputSurface)
            glInterface?.stop()
        }
    }

    private fun scaleKeepingAspect(
        bitmap: Bitmap,
        dstWidth: Int
    ): Bitmap {
        val scaleX = dstWidth.toFloat() / bitmap.width
        val scale = scaleX
        val sclWidth = (scale * bitmap.width).roundToInt()
        val sclHeight = (scale * bitmap.height).roundToInt()
        return Bitmap.createScaledBitmap(bitmap, sclWidth, sclHeight, false)
    }

    override fun shieldMode(enable: Boolean) {
        shieldModeOn = enable
        enableOrDisableOpenGL()

        if (enable) {
            bitmap = BitmapFactory.decodeResource(
                context.resources,
                R.drawable.shield_mode_static_image
            )

            shieldModeFilter.apply {
                setImage(bitmap)
                setPosition(TranslateTo.TOP_LEFT)
            }
        } else {
            bitmap?.recycle()
            bitmap = null
        }

        glInterface?.setFilter(1, if (enable) shieldModeFilter else blankFilter)
    }

    fun applyDonation(donationEffect: DonationEffect) {
        if (!shieldModeOn) {
            donationQueue.add(donationEffect)
            if (!donationEffectOn) {
                showDonationEffect()
            }
        }
    }

    private fun showDonationEffect() {
        //enable openGL if not already enabled
        donationEffectOn = true
        enableOrDisableOpenGL()
        if (donationQueue.isNotEmpty()) {
            applyDonationEffect(donationQueue.remove())
        }
    }

    private fun applyDonationEffect(donationEffect: DonationEffect) {
        coroutineScope.launch {
            //TODO: keep orientation in mind while getting donation image
            val bitmap = DonationBitmapGenerator(context, donationEffect).donationBitmap(
                videoEncoder2.width,
                videoEncoder2.height
            )
            donationFilter.apply {
                resetAnimationTimer()
                setImage(bitmap)
                setDefaultScale(videoEncoder2.width, videoEncoder2.height)
                setPosition(TranslateTo.BOTTOM_RIGHT_DONATION)
            }
            glInterface?.setFilter(0, donationFilter)
        }
    }

    override fun animationStarted() {
//        TODO("Not yet implemented")
        TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)
            ?.track(context, Constants.Analytics.DONATION_EFFECT_START)
    }

    override fun animationCompleted() {
        // When shield mode is on don't show donation effect as we are using limited filters for open GL
        if (donationQueue.isNotEmpty() && !shieldModeOn) {
            glInterface?.setFilter(0, blankFilter)
            TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)
                ?.track(context, Constants.Analytics.DONATION_EFFECT_COMPLETE)
            applyDonationEffect(donationQueue.remove())
        } else if (donationEffectOn) {
            donationEffectOn = false
            glInterface?.setFilter(0, blankFilter)
            donationQueue.clear()
            enableOrDisableOpenGL()
            TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)
                ?.track(context, Constants.Analytics.DONATION_EFFECT_END)
        }
    }

    override fun reconnect(retries: Int?, reason: String?): Boolean {
        resetVideoEncoder()
        retries?.let { rtmpPublisher.setRetries(it) }
        reason?.let {
            AnalyticsApiImpl.track(context,
                Constants.Analytics.STREAM_RETRY,
                listOf<Property>(Property(
                    Constants.Analytics.Property.REASON, reason
                ),
                    Property(RETRY_RESET, "${retries?.also { true } ?: false}")
                ))
        }
        return rtmpPublisher.reconnect()
    }

    override fun closeConnection() {
        rtmpPublisher.close()
    }

    override fun changeInternalAudioPercentage(percentage: Int) {
        microphoneManager.internalAudioPercentage = percentage
    }

    fun getInternalAudioPercentage(): Int = microphoneManager.internalAudioPercentage

    private fun resetVideoEncoder() {
        when (getCurrentStreamMode()) {
            STREAMING_MODE.HEAVY -> glInterface?.removeMediaCodecSurface()
            STREAMING_MODE.LITE -> screenCaptureManager?.freeOutputSurface()
        }
        videoEncoder2.reset()

        when (getCurrentStreamMode()) {
            STREAMING_MODE.HEAVY -> glInterface?.addMediaCodecSurface(videoEncoder2.getInputSurface())
            STREAMING_MODE.LITE -> screenCaptureManager?.changeOutputSurface(videoEncoder2.inputSurface)
        }
    }

    private fun recordStream() {
        if (BuildConfig.DEBUG && PermissionHelper.hasPermissionsGranted(
                context,
                listOf(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            )
        ) {
            recorderThread.start()

            recorder = MediaMP4Recorder(
                connectCheckerRtmp as Context,
                recorderThread.looper
            ).apply { startRecording() }
        }
    }

    @Override
    override fun stopStreaming(): String? {
        streaming = false
        TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)
            ?.track(context, STREAM_MANAGER_STOPPING)
        if (microphoneManager.isRunning) microphoneManager.stop(true)
        videoEncoder2.stop()
        audioEncoder2.stop()
        screenCaptureManager?.stopCapture()
        glInterface?.stop()
        rtmpPublisher.close()
        return recorder?.stopRecording()
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    override fun startRecording(
        dimensions: ScreenCaptureManager.ProjectionDimensions,
        screenCaptureManager: ScreenCaptureManager?,
        intent: Intent?
    ) {

//        this@StreamManager.screenCaptureManager = screenCaptureManager
//        if (prepareEncoder(dimensions)) {
//            recording = true
//            recordStream()
//            audioEncoder2.start()
//            videoEncoder2.start()
//
//            microphoneManager.start()
//            screenCaptureManager?.capture(
//                videoEncoder2.inputSurface,
//                videoEncoder2.width,
//                videoEncoder2.height
//            )
//        }

//        recording = true
//        mAudioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
//
//
//        mAudioManager?.generateAudioSessionId()
//        //Get values from Default SharedPreferences
//        //screenOrientation = intent.getIntExtra(Const.SCREEN_ORIENTATION, 0);
//        screenOrientation =
//            (context.getSystemService(Context.WINDOW_SERVICE) as WindowManager).defaultDisplay.rotation
//
//
//        //Initialize MediaRecorder class and initialize it with preferred configuration
//        mMediaRecorder = MediaRecorder()
//
//        mMediaRecorder!!.setOnErrorListener { mr: MediaRecorder?, what: Int, extra: Int ->
//            Log.e(TAG, "Screencam Error: $what, Extra: $extra")
//            Toast.makeText(
//                context,
//                "Recording Failed",
//                Toast.LENGTH_SHORT
//            ).show()
//            destroyMediaProjection()
//        }
//        mMediaRecorder?.setOnInfoListener { mr: MediaRecorder?, what: Int, extra: Int ->
//            Log.d(
//                TAG,
//                "Screencam Info: $what, Extra: $extra"
//            )
//        }
//        getValues()
//        initRecorder()

        //Set Callback for MediaProjection

        //Set Callback for MediaProjection
        mMediaProjectionCallback = MediaProjectionCallback()
        val mProjectionManager =
            context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager


        //Initialize MediaProjection using data received from Intent

        //Initialize MediaProjection using data received from Intent
        val result = intent?.getIntExtra(StreamService.EXTRA_RESULT_CODE, 0)

        mMediaProjection = mProjectionManager.getMediaProjection(result!!, intent)

        mMediaProjection?.registerCallback(mMediaProjectionCallback, null)
        recorderThread.start()

//        val contentResolver = context.contentResolver
//        val fileName = "Mixed-Audio-record-" +
//                java.lang.Long.toHexString(System.currentTimeMillis()) + ".pcm"
//        val contentValuesInternalAudio = ContentValues().apply {
//            put(
//                MediaStore.MediaColumns.DISPLAY_NAME, fileName
//            )
//            put(
//                MediaStore.MediaColumns.RELATIVE_PATH,
//                Environment.DIRECTORY_DCIM + File.separator + "turnipppp"
//            )
//        }
//        val uriMicAudio =
//            contentResolver.insert(
//                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
//                contentValuesInternalAudio
//            )
////            val pfd = contentResolver.openFile(uriInternalAudio!!, "wrt", null)
//
//        val micAudioFileLocation = getImageFilePath(uriMicAudio!!)
//
//        MIC_AUDIO_FILE_PATH = micAudioFileLocation

//        val uriMi: Uri? = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
//        uriMicAudio?.let {
//            contentResolver.openOutputStream(it)
//        }

        

        recorder = MediaMP4Recorder(
            connectCheckerRtmp as Context,
            recorderThread.looper
        ).apply { startRecording() }
        this@StreamManager.screenCaptureManager = screenCaptureManager
//        microphoneManager.createMicrophone(
//            screenCaptureManager?.mediaProjection,
//            sampleRate,
//            isStereo,
//            true,
//            true
//        )
//        microphoneManager.start()
        if (prepareEncoder(dimensions)) {
            recording = true
//            recordStream()
            videoEncoder2.start()
            //Always start assuming it as LITE mode
            screenCaptureManager?.capture(
                videoEncoder2.inputSurface,
                videoEncoder2.width,
                videoEncoder2.height
            )
        }


        createInternalMicrophone(mMediaProjection!!, sampleRate, isStereo)
//
        createMicRecorder()
//
        val micAudioRecordThread = Thread {
            val contentResolver = context.contentResolver
            val fileName = "Mic-Audio-record-" +
                    java.lang.Long.toHexString(System.currentTimeMillis())
            val contentValuesInternalAudio = ContentValues().apply {
                put(
                    MediaStore.MediaColumns.DISPLAY_NAME, fileName
                )
                put(
                    MediaStore.MediaColumns.RELATIVE_PATH,
                    Environment.DIRECTORY_MUSIC + File.separator + "turnipppp"
                )
                put(
                    MediaStore.MediaColumns.MIME_TYPE, MediaFormat.MIMETYPE_AUDIO_RAW

                )
            }
            val uriMicAudio =
                contentResolver.insert(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    contentValuesInternalAudio
                )
//            val pfd = contentResolver.openFile(uriInternalAudio!!, "wrt", null)

            val micAudioFileLocation = getImageFilePath(uriMicAudio!!)

            MIC_AUDIO_FILE_PATH = micAudioFileLocation

            val file = File(MIC_AUDIO_FILE_PATH)
            micAudioFileOutputStream = file.outputStream()
            val BUFFER_SIZE = 2 * AudioRecord.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_IN_STEREO,
                AudioFormat.ENCODING_PCM_16BIT
            );
            val buffer = ByteArray(BUFFER_SIZE)
            micAudioRecord?.startRecording()

            while (recording) {
                synchronized(micAudioFileOutputStream!!) {
                    val read = micAudioRecord?.read(buffer, 0, buffer.size)
                    micAudioFileOutputStream?.write(buffer, 0, read!!)
                }

            }
            micAudioRecord?.stop()
            micAudioRecord?.release()
            if (file != null) {
                micAudioFileOutputStream?.close()

            }
        }
        micAudioRecordThread.start()
//
//
        val internalAudioThread = Thread {
            val contentResolver = context.contentResolver
            val fileName = "Internal-Audio-record-" +
                    java.lang.Long.toHexString(System.currentTimeMillis())
            val contentValuesInternalAudio = ContentValues().apply {
                put(
                    MediaStore.MediaColumns.DISPLAY_NAME, fileName
                )
                put(
                    MediaStore.MediaColumns.RELATIVE_PATH,
                    Environment.DIRECTORY_MUSIC + File.separator + "turnipppp"
                )
                put(
                    MediaStore.MediaColumns.MIME_TYPE, MediaFormat.MIMETYPE_AUDIO_RAW

                )
            }
            val uriInternalAudio =
                contentResolver.insert(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    contentValuesInternalAudio
                )
//            val pfd = contentResolver.openFile(uriInternalAudio!!, "wrt", null)

//            INTERNAL_AUDIO_FILE_PATH = "/storage/emulated/0/DCIM/turnipppp/" + fileName
            INTERNAL_AUDIO_FILE_PATH = getImageFilePath(uriInternalAudio!!)

            val file = File(INTERNAL_AUDIO_FILE_PATH)
            internalAudioFileOutputStream = file.outputStream()
            val BUFFER_SIZE = 2 * AudioRecord.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_IN_STEREO,
                AudioFormat.ENCODING_PCM_16BIT
            );
            val buffer = ByteArray(BUFFER_SIZE)
            internalAudioRecord?.startRecording()


            while (recording) {
                synchronized(internalAudioFileOutputStream!!) {
                    val read = internalAudioRecord?.read(buffer, 0, buffer.size)
                    internalAudioFileOutputStream?.write(buffer, 0, read!!)
                }

            }
            internalAudioRecord?.stop()
            internalAudioRecord?.release()
            if (file != null) {
                internalAudioFileOutputStream?.close()

            }
        }
        internalAudioThread.start()
//

        /* Create a new virtual display with the actual default display
         * and pass it on to MediaRecorder to start recording */

        /* Create a new virtual display with the actual default display
         * and pass it on to MediaRecorder to start recording */
//        mVirtualDisplay = createVirtualDisplay()
//        try {
//            mMediaRecorder?.start()
//            isRecording = true
//
//
//        } catch (e: Exception) {
//            isRecording = false
//            mMediaProjection?.stop()
//        }


    }


    private fun createVirtualDisplay(): VirtualDisplay? {
        return mMediaProjection!!.createVirtualDisplay(
            "MainActivity",
            WIDTH, HEIGHT, DENSITY_DPI,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            mMediaRecorder!!.surface, null /*Callbacks*/, null /*Handler*/
        )
    }

    private fun initRecorder() {
        var mustRecAudio = false
        try {
//            val audioBitRate: String = "192"
//            val audioSamplingRate: String = getBestSampleRate().toString() + ""
//            val audioChannel: String = "2"
//            mMediaRecorder!!.setAudioSource(MediaRecorder.AudioSource.VOICE_COMMUNICATION)
//            mMediaRecorder!!.setAudioEncodingBitRate(AudioFormat.ENCODING_PCM_16BIT)
//            mMediaRecorder!!.setAudioSamplingRate(audioSamplingRate.toInt())
//            mMediaRecorder!!.setAudioChannels(audioChannel.toInt())
//            mustRecAudio = true
//            Log.d(
//                TAG, "bit rate: $audioBitRate sampling: $audioSamplingRate channel$audioChannel"
//            )
            mMediaRecorder!!.setVideoEncodingBitRate(BITRATE)
            mMediaRecorder!!.setVideoSize(
                WIDTH, HEIGHT
            )
            mMediaRecorder?.setVideoSource(MediaRecorder.VideoSource.SURFACE)
            mMediaRecorder!!.setVideoEncoder(getBestVideoEncoder())


            mMediaRecorder!!.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
//            if (mustRecAudio) mMediaRecorder!!.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
//            mMediaRecorder!!.setMaxFileSize(getFreeSpaceInBytes())

            mMediaRecorder?.setOutputFile(SAVEPATH)
            mMediaRecorder!!.setVideoFrameRate(FPS)
            mMediaRecorder!!.prepare()
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    private fun getBestVideoEncoder(): Int {
        var VideoCodec = MediaRecorder.VideoEncoder.DEFAULT
        if (getMediaCodecFor(MediaFormat.MIMETYPE_VIDEO_HEVC)) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                VideoCodec = MediaRecorder.VideoEncoder.HEVC
            }
        } else if (getMediaCodecFor(MediaFormat.MIMETYPE_VIDEO_AVC)) VideoCodec =
            MediaRecorder.VideoEncoder.H264
        return VideoCodec
    }


    private fun createInternalMicrophone(
        mediaProjection: MediaProjection,
        sampleRate: Int,
        isStereo: Boolean
    ) {
        //TODO: Check user preference, if selected and Android 10+ then record internal audio
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                createInternalMicrophone(
                    AudioPlaybackCaptureConfiguration.Builder(mediaProjection)
                        .addMatchingUsage(AudioAttributes.USAGE_GAME)
                        .addMatchingUsage(AudioAttributes.USAGE_MEDIA)
                        .addMatchingUsage(AudioAttributes.USAGE_UNKNOWN)
                        .addMatchingUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                        .addMatchingUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION_SIGNALLING)
                        .build(), sampleRate, isStereo
                )
            } catch (e: UnsupportedOperationException) {
                e.printStackTrace()
                track(context, Constants.Analytics.UNABLE_TO_INITIALIZE_INTERNAL_AUDIO)
                getApp().getAPI(TurnipCrashReportingApi::class.java)!!.logException(e)
            }
        }
    }

    fun createInternalMicrophone(
        config: AudioPlaybackCaptureConfiguration?,
        sampleRate: Int,
        isStereo: Boolean
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            this.sampleRate = sampleRate
            if (isStereo) channel = AudioFormat.CHANNEL_IN_MONO
            internalAudioRecord = AudioRecord.Builder()
                .setAudioPlaybackCaptureConfig(config!!)
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(audioFormat)
                        .setSampleRate(sampleRate)
                        .setChannelMask(channel)
                        .build()
                )
                .setBufferSizeInBytes(getPcmBufferSize())
                .build()
            val chl = if (isStereo) "Stereo" else "Mono"
            i(TAG, "Internal microphone created, " + sampleRate + "hz, " + chl)
            val audioPostProcessEffect = AudioPostProcessEffect(internalAudioRecord?.audioSessionId ?: 0)
            audioPostProcessEffect.enableEchoCanceler()
            audioPostProcessEffect.enableNoiseSuppressor()
            audioPostProcessEffect.enableAutoGainControl()
            created = true
        } /*else createMicrophone(sampleRate, isStereo, false, false);*/
    }

    fun createMicRecorder() {
        micAudioRecord = AudioRecord(
            MediaRecorder.AudioSource.MIC, sampleRate, channel, audioFormat,
            getPcmBufferSize()
        )
        val audioPostProcessEffect = AudioPostProcessEffect(micAudioRecord?.audioSessionId ?: 0)
        audioPostProcessEffect.enableEchoCanceler()
        audioPostProcessEffect.enableNoiseSuppressor()
        audioPostProcessEffect.enableAutoGainControl()
    }

    private fun getPcmBufferSize(): Int {
        val pcmBufSize =
            AudioRecord.getMinBufferSize(sampleRate, channel, AudioFormat.ENCODING_PCM_16BIT)
        return pcmBufSize * 5
    }

    private fun getFreeSpaceInBytes(): Long {
        val FSStats = StatFs(saveLocation)
        val bytesAvailable = FSStats.availableBytes // * FSStats.getBlockCountLong();
        Log.d(TAG, "Free space in GB: " + bytesAvailable / (1000 * 1000 * 1000))
        return bytesAvailable
    }

    private fun getMediaCodecFor(format: String): Boolean {
        val list = MediaCodecList(MediaCodecList.REGULAR_CODECS)
        val mediaFormat = MediaFormat.createVideoFormat(
            format,
            WIDTH,
            HEIGHT
        )
        val encoder = list.findEncoderForFormat(mediaFormat)
        if (encoder == null) {
            android.util.Log.d("Null Encoder: ", format)
            return false
        }
        android.util.Log.d("Encoder", encoder)
        return !encoder.startsWith("OMX.google")
    }

    //Get user's choices for user choosable settings
    fun getValues() {
        val res: String? = getResolution()
        setWidthHeight(res)
        FPS = "30".toInt()
        BITRATE = "7130317".toInt()
        audioRecSource = "0"

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {


            val contentResolver = context.contentResolver

            val contentValues = ContentValues().apply {

                put(
                    MediaStore.MediaColumns.DISPLAY_NAME, "Screen-record-" +
                            java.lang.Long.toHexString(System.currentTimeMillis()) + ".mp4"
                )
                put(
                    MediaStore.MediaColumns.RELATIVE_PATH,
                    Environment.DIRECTORY_DCIM + File.separator + "turnipppp"
                )
            }
            val uri =
                contentResolver.insert(
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                    contentValues
                )
            contentResolver.openFile(uri!!, "wrt", null)
            saveLocation = getImageFilePath(uri!!)


        } else {
            saveLocation =
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM + File.separator + "tunripppp")
                    .toString()

            val outputFile = File(
                saveLocation, "Screen-record-" +
                        java.lang.Long.toHexString(System.currentTimeMillis()) + ".mp4"
            )

            if (outputFile.parentFile.exists().not()) {
                outputFile.parentFile.mkdirs()
            }
        }
        useFloatingControls = false
        showSysUIDemo = false
        showCameraOverlay = false
        showTouches = false
        val saveFileName: String? = getFileSaveName()
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            SAVEPATH = saveLocation
        } else {
            SAVEPATH = saveLocation + File.separator + saveFileName + ".mp4"
        }
    }

    fun getImageFilePath(uri: Uri): String? {
        var path: String? = null
        var cursor: Cursor? = context.contentResolver.query(uri, null, null, null, null)
        if (cursor != null) {
            cursor.moveToFirst()
            path = cursor.getString(cursor.getColumnIndex(MediaStore.Images.Media.DATA))
            cursor.close()
        }
        return path
    }

    private fun getFileSaveName(): String? {
        var filename: String = "yyyyMMdd_HHmmss"

        //Required to handle preference change
        filename = filename.replace("hh", "HH")
        val prefix: String = "recording"
        val today = Calendar.getInstance().time
        val formatter = SimpleDateFormat(filename)
        return prefix + "_" + formatter.format(today)
    }

    //Get the device resolution in pixels
    private fun getResolution(): String? {
        val metrics = DisplayMetrics()
        window = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        window?.defaultDisplay?.getRealMetrics(metrics)
        DENSITY_DPI = metrics.densityDpi
        var width = metrics.widthPixels
        width = Integer.parseInt(width.toString())
        val aspectRatio: Float = getAspectRatio(metrics)
        val height: Int = calculateClosestHeight(width, aspectRatio)
        //String res = width + "x" + (int) (width * getAspectRatio(metrics));
        val res = width.toString() + "x" + height
        android.util.Log.d(
            TAG, "resolution service: " + "[Width: "
                    + width + ", Height: " + width * aspectRatio + ", aspect ratio: " + aspectRatio + "]"
        )
        return res
    }

    private fun getAspectRatio(metrics: DisplayMetrics): Float {
        val screen_width = metrics.widthPixels.toFloat()
        val screen_height = metrics.heightPixels.toFloat()
        val aspectRatio: Float
        aspectRatio = if (screen_width > screen_height) {
            screen_width / screen_height
        } else {
            screen_height / screen_width
        }
        return aspectRatio
    }

    private fun setWidthHeight(res: String?) {
        val widthHeight = res?.split("x".toRegex())?.toTypedArray()
        val orientationPrefs: String = "auto"
        widthHeight?.let {
            when (orientationPrefs) {
                "auto" -> if (screenOrientation == 0 || screenOrientation == 2) {
                    WIDTH = widthHeight.get(0).toInt()
                    HEIGHT = widthHeight.get(1).toInt()
                } else {
                    HEIGHT = widthHeight[0].toInt()
                    WIDTH = widthHeight[1].toInt()
                }
                "portrait" -> {
                    WIDTH = widthHeight[0].toInt()
                    HEIGHT = widthHeight[1].toInt()
                }
                "landscape" -> {
                    HEIGHT = widthHeight[0].toInt()
                    WIDTH = widthHeight[1].toInt()
                }
            }
        }
    }

    private fun calculateClosestHeight(width: Int, aspectRatio: Float): Int {
        var calculatedHeight = (width * aspectRatio).toInt()
        if (calculatedHeight / 16 != 0) {
            val quotient = calculatedHeight / 16
            calculatedHeight = 16 * quotient
        }
        return calculatedHeight
    }


    fun getBestSampleRate(): Int {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val sampleRateString = am.getProperty(AudioManager.PROPERTY_OUTPUT_SAMPLE_RATE)
        val samplingRate = sampleRateString?.toInt() ?: 44100
        android.util.Log.d(TAG, "Sampling rate: $samplingRate")
        return 44100
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    override fun stopRecording(): String? {

        Log.d(TAG, "Stop Recording called")

        recording = false

//        microphoneManager.stop(true)


        videoEncoder2.stop()
        Log.d(TAG, "Video Encoder stopped successfully")
//        audioEncoder2.stop()
//        val path = recorder?.stopRecording()
        screenCaptureManager?.stopCapture()
        glInterface?.stop()

        synchronized(internalAudioFileOutputStream!!) {
            Log.d(TAG, "ConvertAndSaveMp4File called")
            convertAndSaveMp4file()
            Log.d(TAG, "ConvertAndSaveMp4File Successful")
        }
        return "path"
    }

    override fun isRecording() =
        recording

    override fun muteMic() {
        muteMic = true
        microphoneManager.mute()
//        if (microphoneManager.isRunning) microphoneManager.stop()
    }

    override fun startMic() {
        muteMic = false
        /*if (!microphoneManager.isRunning) {
            microphoneManager.restartRecorder()
        }*/
        microphoneManager.unMute()
    }

    override fun muteCamera() {
        muteCamera = true
        glInterface?.setFilter(2, NoFilterRender())
        cameraManager?.stopCamera()
        enableOrDisableOpenGL()
    }

    override fun startCamera(cameraManager: TurnipCameraManager?) {
        muteCamera = false
        enableOrDisableOpenGL()
        this.cameraManager = cameraManager
        surfaceFilterRender = SurfaceFilterRender(SurfaceReadyCallback { sfr ->
            if (sfr != null) {
                Log.e("--", "ready")

                cameraManager?.streamCamera(sfr.surface)
                configurationChanged()
                /*  val mediaPlayer: MediaPlayer = MediaPlayer.create(context, R.raw.big_bunny_240p)
                  mediaPlayer.setSurface(sfr.surface)
                  mediaPlayer.start()*/
            }
        })
        glInterface?.setFilter(2, surfaceFilterRender)
        val scale = context.resources.displayMetrics.density

        /*val screenWidthAtFullScale = videoEncoder2.width / 0.8
        val screenHeightAtFullScale = videoEncoder2.height / 0.8
        val scaleX = 800 / screenWidthAtFullScale
        val scaleY = 600 / screenHeightAtFullScale
        val scale = scaleX.coerceAtMost(scaleY)*/
        val cameraHeight = (90 * scale + 0.5f).toInt()
        val cameraWidth = (160 * scale + 0.5f).toInt()

        //Video is 360x240 so select a percent to keep aspect ratio (50% x 33.3% screen)
        surfaceFilterRender?.setScale(29.41f, 28.5f)
        surfaceFilterRender?.setPosition(if (InfoBarBitmapPool.bitmap != null) TranslateTo.BOTTOM_LEFT_WITH_INFO_BAR else TranslateTo.BOTTOM_LEFT)
    }


    fun setInitialState(streamCamera: Boolean, streamAudio: Boolean) {
        muteCamera = !streamCamera
        muteMic = !streamAudio
    }

    fun configurationChanged(orientation: Int = getOrientation()) {
        this.currentOrientation = orientation
        surfaceFilterRender?.orientationChanges(getOrientation())
    }

    private fun getOrientation(): Int =
        when ((context.getSystemService(Context.WINDOW_SERVICE) as WindowManager).defaultDisplay.rotation) {
            Surface.ROTATION_0 -> 0
            Surface.ROTATION_90 -> 90
            Surface.ROTATION_180 -> 180
            Surface.ROTATION_270 -> 270
            else -> 0
        }

    fun changeVideoBitrateOnFly(newBitrate: Int) {
        videoEncoder2.setVideoBitrateOnFly(newBitrate)
    }

    fun getCurrentVideoBitrate(): Int = videoEncoder2.bitRate

    fun forceReconnect() {
        connectCheckerRtmp.onForceReconnect()
        reconnect(null, "Force Reconnect")
//        rtmpPublisher.forceReconnect()
    }

    fun managerDestroy() {
        coroutineScope.cancel()
    }

    companion object {
        const val TAG = "StreamManager"

    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun convertAndSaveMp4file() {
        internalAudioFileOutputStream?.close()

        internalAudioFileOutputStream = null
//        cloneMediaUsingMuxer(convertedFilePath)
        destroyMediaProjection()
        Log.d(TAG, "Stop recording processing called")
        SAVEPATH = recorder?.stopRecordingProcessing()
        Log.d(TAG, "Stop recording processing successfull")
//        mergeTwop4Files(convertedFilePath, SAVEPATH!!)


//        val micAudioFilePath = extractAudioFromVidoe(SAVEPATH!!)
        Log.d(TAG, "MergePcmFile caled")
        val finalMergedFile = mergePcmFiles()
        Log.d(TAG, "MergePcmFile Successful")

        Log.d(TAG, "PCMToMp4convertor called")

        val contentResolver = context.contentResolver

        val contentValues = ContentValues().apply {

            put(
                MediaStore.MediaColumns.DISPLAY_NAME, "Merged-Audio-FILE" +
                        java.lang.Long.toHexString(System.currentTimeMillis())
            )
            put(
                MediaStore.MediaColumns.RELATIVE_PATH,
                Environment.DIRECTORY_DCIM + File.separator + "turnipppp"
            )
        }
        val uri =
            contentResolver.insert(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                contentValues
            )
//        contentResolver.openFile(uri!!, "wrt", null)
        val dstMediaPath = getImageFilePath(uri!!)

        val convertedFilePath = PCMToMp4Convertor().convertFile(finalMergedFile, dstMediaPath)
        Log.d(TAG, "PCMToMp4convertor successful")

        Log.d(TAG, "Muxing called")
        muxing(convertedFilePath)
        Log.d(TAG, "Muxing successful")
    }

    private fun mergePcmFiles(): String {
        val micInputfile: File = File(MIC_AUDIO_FILE_PATH)
        var micInputStream: FileInputStream? = null

        try {
            micInputStream = FileInputStream(micInputfile)
        } catch (e: FileNotFoundException) {
            e.printStackTrace()
        }

        val interalAudioFile: File = File(INTERNAL_AUDIO_FILE_PATH)
        var internalAudioStream: FileInputStream? = null

        try {
            internalAudioStream = FileInputStream(interalAudioFile)
        } catch (e: FileNotFoundException) {
            e.printStackTrace()
        }


        val contentResolver = context.contentResolver
        val fileName = "Final-Audio-record-" +
                java.lang.Long.toHexString(System.currentTimeMillis()) + ".pcm"
        val contentValuesInternalAudio = ContentValues().apply {
            put(
                MediaStore.MediaColumns.DISPLAY_NAME, fileName
            )
            put(
                MediaStore.MediaColumns.RELATIVE_PATH,
                Environment.DIRECTORY_DCIM + File.separator + "turnipppp"
            )
        }
        val finalFileUri = contentResolver.insert(
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            contentValuesInternalAudio
        )

        val finalFileLocation = getImageFilePath(finalFileUri!!)

        val Final_AUDIO_FILE = finalFileLocation

        val file = File(Final_AUDIO_FILE)
       val  finalAudioOutputStream = file.outputStream()
        var micBytesRead: Int? = 0
        var internalBytesRead: Int? = 0
        val micBuffer = ByteArray(1024 * 1024)
        val internalBuffer = ByteArray(1024 * 1024)
        var outputBuffer = ByteArray(2048 * 2048)

        while (true) {
            micBytesRead = micInputStream?.read(micBuffer, 0, micBuffer.size)
            internalBytesRead = internalAudioStream?.read(internalBuffer, 0, internalBuffer.size)

            if (internalBytesRead != null && micBytesRead != null) {
                if (micBytesRead < 0 || internalBytesRead < 0) {
                    break
                }
            }
            outputBuffer = gg.turnip.streamer.gles.util.PCMUtil.mixBuffers(micBuffer, internalBuffer, 1.0)

            finalAudioOutputStream?.write(outputBuffer)
        }

        finalAudioOutputStream?.close()

        micInputStream?.close()
        internalAudioStream?.close()

        return Final_AUDIO_FILE!!
    }

    private fun extractAudioFromVidoe(inputfilePath: String): String {

        val contentResolver = context.contentResolver
        val fileName = "Mic-Audio-PCM-" +
                java.lang.Long.toHexString(System.currentTimeMillis()) + ".pcm"
        val contentValuesInternalAudio = ContentValues().apply {
            put(
                MediaStore.MediaColumns.DISPLAY_NAME, fileName
            )
            put(
                MediaStore.MediaColumns.RELATIVE_PATH,
                Environment.DIRECTORY_DCIM + File.separator + "turnipppp"
            )
        }
        val uriInternalAudio =
            contentResolver.insert(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                contentValuesInternalAudio
            )

        val internalAudioFileLocation = getImageFilePath(uriInternalAudio!!)
        val micAudioFilePath = internalAudioFileLocation

        try {
            val outputStream: OutputStream = FileOutputStream(micAudioFilePath)
            val extractor = MediaExtractor()
            extractor.setDataSource(inputfilePath)
            var mediaCodec: MediaCodec? = null
            for (index in 0 until extractor.trackCount) {
                val format = extractor.getTrackFormat(index)
                val mime = format.getString(MediaFormat.KEY_MIME)
                if (mime.startsWith("audio/")) {
                    extractor.selectTrack(index)
                    mediaCodec = MediaCodec.createDecoderByType(mime)
                    mediaCodec.configure(format, null, null, 0)
                    break
                }
            }
            if (mediaCodec == null) {
                Log.e("Converter", "Can't find audio info")
                return ""
            }
            mediaCodec.start()
            val info: MediaCodec.BufferInfo = MediaCodec.BufferInfo()
            val inputBuffers = mediaCodec.inputBuffers
            var outputBuffers = mediaCodec.outputBuffers
            var isEOS = false
            while (true) {
                if (!isEOS) {
                    val inputIndex = mediaCodec.dequeueInputBuffer(10000)
                    if (inputIndex >= 0) {
                        val buffer = inputBuffers[inputIndex]
                        val sampleSize = extractor.readSampleData(buffer, 0)
                        if (sampleSize < 0) {
                            Log.d(TAG, "InputBuffer BUFFER_FLAG_END_OF_STREAM")
                            mediaCodec.queueInputBuffer(
                                inputIndex,
                                0,
                                0,
                                0,
                                MediaCodec.BUFFER_FLAG_END_OF_STREAM
                            )
                            isEOS = true
                        } else {
                            mediaCodec.queueInputBuffer(
                                inputIndex,
                                0,
                                sampleSize,
                                extractor.sampleTime,
                                0
                            )
                            extractor.advance()
                        }
                    }
                }
                val outputIndex = mediaCodec.dequeueOutputBuffer(info, 10000)
                when (outputIndex) {
                    MediaCodec.INFO_OUTPUT_BUFFERS_CHANGED -> {
                        Log.d(TAG, "INFO_OUTPUT_BUFFERS_CHANGED")
                        outputBuffers = mediaCodec.outputBuffers
                    }
                    MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> Log.d(
                        TAG,
                        "New format " + mediaCodec.outputFormat
                    )
                    MediaCodec.INFO_TRY_AGAIN_LATER -> Log.d(
                        TAG,
                        "dequeueOutputBuffer timed out!"
                    )
                    else -> {
                        val buffer = outputBuffers[outputIndex]
                        /*
                    // I tried this line of code but it gives the same result.
                    byte[] chunk = new byte[info.size-info.offset];
                    int position = buffer.position();
                    buffer.get(chunk);
                    buffer.position(position);
                    outputStream.write(chunk,0,info.size-info.offset);
                    */
                        val chunk = ByteArray(info.size - info.offset)
                        buffer[chunk]
                        buffer.clear()
                        if (chunk.size > 0) {
                            outputStream.write(chunk, 0, info.size - info.offset)
                        }
                        mediaCodec.releaseOutputBuffer(outputIndex, true)
                    }
                }
                if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM !== 0) {
                    Log.d(TAG, "OutputBuffer BUFFER_FLAG_END_OF_STREAM")
                    break
                }
            }
            outputStream.flush()
            outputStream.close()
            mediaCodec.stop()
            mediaCodec.release()
            extractor.release()
        } catch (exception: java.lang.Exception) {
            exception.printStackTrace()


        }

        return micAudioFilePath!!
    }


    //Stop and destroy all the objects used for screen recording
    @RequiresApi(Build.VERSION_CODES.Q)
    private fun destroyMediaProjection() {

        mAudioManager?.setParameters("screenRecordAudioSource=0")
        try {
//            mMediaRecorder?.stop()
            android.util.Log.i(TAG, "MediaProjection Stopped")
        } catch (e: RuntimeException) {
        } finally {
//            mMediaRecorder?.reset()
//            mVirtualDisplay?.release()
//            mMediaRecorder!!.release()
//            internalAudioRecord?.release()
            if (mMediaProjection != null) {
                mMediaProjection?.unregisterCallback(mMediaProjectionCallback)
                mMediaProjection?.stop()
                mMediaProjection = null
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun muxing(audioFilePath: String) {
        try {
            val contentResolver = context.contentResolver
            val contentValues = ContentValues().apply {
                put(
                    MediaStore.MediaColumns.DISPLAY_NAME, "Final-record-FILE" +
                            java.lang.Long.toHexString(System.currentTimeMillis()) + ".mp4"
                )
                put(
                    MediaStore.MediaColumns.RELATIVE_PATH,
                    Environment.DIRECTORY_DCIM + File.separator + "TURNIP Final"
                )
            }
            val uri =
                contentResolver.insert(
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                    contentValues
                )
            val afdd: FileDescriptor? =
                contentResolver.openFile(uri!!, "wrt", null)?.fileDescriptor
            val dstMediaPath = getImageFilePath(uri!!)

            val videoExtractor = MediaExtractor()
            videoExtractor.setDataSource(SAVEPATH!!)

//            val videoAudioExtractor = MediaExtractor()
//            videoAudioExtractor.setDataSource(SAVEPATH!!)

            val audioExtractor = MediaExtractor()
            audioExtractor.setDataSource(audioFilePath)

            Log.d(TAG, "Video Extractor Track Count " + videoExtractor.trackCount)
//            Log.d(TAG, "VideoAudio Extractor Track Count " + videoAudioExtractor.trackCount)
            Log.d(TAG, "Audio Extractor Track Count " + audioExtractor.trackCount)

            val muxer = MediaMuxer(dstMediaPath!!, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)

            videoExtractor.trackCount

            videoExtractor.selectTrack(0)
            var videoFormat = videoExtractor.getTrackFormat(0)
            var videoTrack = muxer.addTrack(videoFormat)


//            videoAudioExtractor.selectTrack(1)
//            var videoAudioFormat = videoExtractor.getTrackFormat(1)
//            val videoAudioTrack = muxer.addTrack(videoAudioFormat)

            audioExtractor.selectTrack(0)
            val audioFormat = audioExtractor.getTrackFormat(0)
            val audioTrack = muxer.addTrack(audioFormat)

//            Log.d(TAG, "Video Format $videoFormat")
            Log.d(TAG, "Audio Format $audioFormat")

            var sawEOS = false
            var frameCount = 0
            val offset = 100
            val sampleSize = 1024 * 1024

            val videoBuf = ByteBuffer.allocate(sampleSize)
            val videoAudioBuf = ByteBuffer.allocate(sampleSize)
            val audioBuf = ByteBuffer.allocate(sampleSize)

            val videoBufferInfo: MediaCodec.BufferInfo = MediaCodec.BufferInfo()
            val videoAudioBufferInfo: MediaCodec.BufferInfo = MediaCodec.BufferInfo()
            val audioBufferInfo: MediaCodec.BufferInfo = MediaCodec.BufferInfo()
            var mixedAudioBufferInfo: MediaCodec.BufferInfo = MediaCodec.BufferInfo()

            videoExtractor.seekTo(0, MediaExtractor.SEEK_TO_CLOSEST_SYNC)
//            videoAudioExtractor.seekTo(0, MediaExtractor.SEEK_TO_CLOSEST_SYNC)
            audioExtractor.seekTo(0, MediaExtractor.SEEK_TO_CLOSEST_SYNC)

            muxer.start()

            while (!sawEOS) {
                videoBufferInfo.offset = offset
                videoBufferInfo.size = videoExtractor.readSampleData(videoBuf, offset)
                if (videoBufferInfo.size < 0 || audioBufferInfo.size < 0) {
                    Log.d(TAG, "saw input EOS.")
                    sawEOS = true
                    videoBufferInfo.size = 0
                } else {
                    videoBufferInfo.presentationTimeUs = videoExtractor.sampleTime
                    videoBufferInfo.flags = videoExtractor.sampleFlags
                    muxer.writeSampleData(videoTrack, videoBuf, videoBufferInfo)
                    videoExtractor.advance()
                    frameCount++
                    Log.d(
                        TAG,
                        "Frame (" + frameCount + ") Video PresentationTimeUs:" + videoBufferInfo.presentationTimeUs + " Flags:" + videoBufferInfo.flags + " Size(KB) " + videoBufferInfo.size / 1024
                    )
                    Log.d(
                        TAG,
                        "Frame (" + frameCount + ") Audio PresentationTimeUs:" + audioBufferInfo.presentationTimeUs + " Flags:" + audioBufferInfo.flags + " Size(KB) " + audioBufferInfo.size / 1024
                    )
                }
            }
            Toast.makeText(context, "frame:$frameCount", Toast.LENGTH_SHORT).show()


//            var sawEOS3 = false
//            var frameCount3 = 0
//            while (!sawEOS3) {
//                frameCount3++
//                videoAudioBufferInfo.offset = offset
//
//                videoAudioBufferInfo.size = videoAudioExtractor.readSampleData(videoAudioBuf, offset)
//                if ( videoAudioBufferInfo.size < 0) {
//                    Log.d(TAG, "saw input EOS.")
//                    sawEOS3 = true
//                    videoAudioBufferInfo.size = 0
//                } else {
//                    videoAudioBufferInfo.presentationTimeUs = videoAudioExtractor.sampleTime
//                    videoAudioBufferInfo.flags = videoAudioExtractor.sampleFlags
//
//
//                    muxer.writeSampleData(videoAudioTrack,videoAudioBuf, videoAudioBufferInfo)
//                    videoAudioExtractor.advance()
//                    Log.d(
//                        TAG,
//                        "Frame (" + frameCount + ") Video PresentationTimeUs:" + videoBufferInfo.presentationTimeUs + " Flags:" + videoBufferInfo.flags + " Size(KB) " + videoBufferInfo.size / 1024
//                    )
//                    Log.d(
//                        TAG,
//                        "Frame (" + frameCount + ") Audio PresentationTimeUs:" + audioBufferInfo.presentationTimeUs + " Flags:" + audioBufferInfo.flags + " Size(KB) " + audioBufferInfo.size / 1024
//                    )
//                }
//            }

            var sawEOS2 = false
            var frameCount2 = 0
            while (!sawEOS2) {
                frameCount2++
                audioBufferInfo.offset = offset

                audioBufferInfo.size = audioExtractor.readSampleData(audioBuf, offset)
                if (audioBufferInfo.size < 0) {
                    Log.d(TAG, "saw input EOS.")
                    sawEOS2 = true
                    audioBufferInfo.size = 0
                } else {
                    audioBufferInfo.presentationTimeUs = audioExtractor.sampleTime
                    audioBufferInfo.flags = audioExtractor.sampleFlags

//                    mixedAudioBufferInfo = audioBufferInfo
//                    val audioByteArray = ByteArray(audioBuf.remaining())
//                    audioBuf.get(audioByteArray)


//                    val videoAudioByteArray = ByteArray(videoAudioBuf.remaining())
//                    videoAudioBuf.get(videoAudioByteArray)

//                    val mixedAudioData = PCMUtil.mixBuffers(
//                        audioBuf.array(),
//                        videoAudioBuf.array(),
//                        1.0
//                    )
//                    mixedAudioBufferInfo = audioBufferInfo
//                    mixedAudioBufferInfo.offset = Math.min(
//                        audioBufferInfo.offset,
//                        videoAudioBufferInfo.offset
//                    )
//                    audioBufferInfo.size = audioBufferInfo.size + videoAudioBufferInfo.size
//                    mixedAudioBufferInfo.presentationTimeUs = audioExtractor.sampleTime
//                    mixedAudioBufferInfo.flags = audioExtractor.sampleFlags
//

                    muxer.writeSampleData(
                        audioTrack,
                        audioBuf,
                        audioBufferInfo
                    )
//                    muxer.writeSampleData(audioTrack,audioBuf, audioBufferInfo)
                    audioExtractor.advance()
//                    videoAudioExtractor.advance()
                    Log.d(
                        TAG,
                        "Frame (" + frameCount + ") Video PresentationTimeUs:" + videoBufferInfo.presentationTimeUs + " Flags:" + videoBufferInfo.flags + " Size(KB) " + videoBufferInfo.size / 1024
                    )
                    Log.d(
                        TAG,
                        "Frame (" + frameCount + ") Audio PresentationTimeUs:" + audioBufferInfo.presentationTimeUs + " Flags:" + audioBufferInfo.flags + " Size(KB) " + audioBufferInfo.size / 1024
                    )
                }
            }
            Toast.makeText(
                context,
                "Recording Saved successfully @ Internal Storage/DCIM/Turnip Final",
                Toast.LENGTH_LONG
            ).show()

            muxer.stop()
            muxer.release()
        } catch (e: IOException) {
            Log.d(TAG, "Mixer Error 1 " + e.message)
        } catch (e: java.lang.Exception) {
            Log.d(TAG, "Mixer Error 2 " + e.message)
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    @Throws(IOException::class)
    private fun cloneMediaUsingMuxer(filePath: String) {
        // Set up MediaExtractor to read from the source.
        val videoExtractor = MediaExtractor()
        videoExtractor.setDataSource(SAVEPATH!!)
        val soundExtractor = MediaExtractor()
        soundExtractor.setDataSource(filePath)


        //PATH
        //extractor.setDataSource();
        val trackCount = soundExtractor.trackCount
        val trackCount2 = videoExtractor.trackCount

        //assertEquals("wrong number of tracks", expectedTrackCount, trackCount);
        // Set up MediaMuxer for the destination.
        val contentResolver = context.contentResolver

        val contentValues = ContentValues().apply {

            put(
                MediaStore.MediaColumns.DISPLAY_NAME, "Final-record-FILE" +
                        java.lang.Long.toHexString(System.currentTimeMillis()) + ".mp4"
            )
            put(
                MediaStore.MediaColumns.RELATIVE_PATH,
                Environment.DIRECTORY_DCIM + File.separator + "TURNIP Final"
            )
        }
        val uri =
            contentResolver.insert(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                contentValues
            )
//        contentResolver.openFile(uri!!, "wrt", null)
        val dstMediaPath = getImageFilePath(uri!!)
        val muxer: MediaMuxer =
            MediaMuxer(dstMediaPath!!, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        // Set up the tracks.
        val indexMap = HashMap<Int, Int>(trackCount)
        for (i in 0 until trackCount) {
            soundExtractor.selectTrack(i)
            val SoundFormat = soundExtractor.getTrackFormat(i)
            val dstIndex = muxer.addTrack(SoundFormat)
            indexMap[i] = dstIndex
        }
        val indexMap2 = HashMap<Int, Int>(trackCount2)
        for (i in 0 until trackCount2) {
            videoExtractor.selectTrack(i)
            val videoFormat = videoExtractor.getTrackFormat(i)
            val dstIndex2 = muxer.addTrack(videoFormat)
            indexMap[i] = dstIndex2
        }


        // Copy the samples from MediaExtractor to MediaMuxer.
        var sawEOS = false
        val bufferSize: Int = 4096;

        var frameCount = 0
        val offset = 100
        val dstBuf = ByteBuffer.allocate(bufferSize)
        val bufferInfo: MediaCodec.BufferInfo = MediaCodec.BufferInfo()
        val bufferInfo2: MediaCodec.BufferInfo = MediaCodec.BufferInfo()
        muxer.start()
        while (!sawEOS) {
            bufferInfo.offset = offset
            bufferInfo.size = soundExtractor.readSampleData(dstBuf, offset)
            bufferInfo2.offset = offset
            videoExtractor
            bufferInfo2.size = videoExtractor.readSampleData(dstBuf, offset)
            if (bufferInfo.size < 0) {
                sawEOS = true
                bufferInfo.size = 0
                bufferInfo2.size = 0
            } else if (bufferInfo2.size < 0) {
                sawEOS = true
                bufferInfo.size = 0
                bufferInfo2.size = 0
            } else {
                bufferInfo.presentationTimeUs = soundExtractor.sampleTime
                bufferInfo2.presentationTimeUs = videoExtractor.sampleTime
                //bufferInfo.flags = extractor.getSampleFlags();
                val trackIndex = soundExtractor.sampleTrackIndex
                val trackIndex2 = videoExtractor.sampleTrackIndex
                muxer.writeSampleData(
                    indexMap[trackIndex]!!, dstBuf,
                    bufferInfo
                )
                soundExtractor.advance()
                videoExtractor.advance()
                frameCount++
            }
        }
        Toast.makeText(context, "f:$frameCount", Toast.LENGTH_SHORT).show()
        muxer.stop()
        muxer.release()
    }

    inner class MediaProjectionCallback : MediaProjection.Callback() {
        @RequiresApi(Build.VERSION_CODES.Q)
        override fun onStop() {
            Log.v(TAG, "Recording Stopped")
            destroyMediaProjection()
        }
    }

}

interface RecordAction {
    fun startRecording(
        dimensions: ScreenCaptureManager.ProjectionDimensions,
        screenCaptureManager: ScreenCaptureManager?,
        intent: Intent?
    )


    fun stopRecording(): String?
    fun isRecording(): Boolean
//    fun muteMic()
//    fun changeInternalAudioPercentage(percentage: Int)


}

interface StreamAction {
    fun startStreaming(
        rtmpUrl: String,
        dimensions: ScreenCaptureManager.ProjectionDimensions,
        screenCaptureManager: ScreenCaptureManager?,
        cameraManager: TurnipCameraManager?
    ): Boolean

    fun stopStreaming(): String?
    fun muteMic()
    fun startMic()
    fun shieldMode(enabled: Boolean)
    fun muteCamera()
    fun startCamera(cameraManager: TurnipCameraManager?)
    fun reconnect(retries: Int?, reason: String? = null): Boolean
    fun closeConnection()
    fun changeInternalAudioPercentage(percentage: Int)
}
