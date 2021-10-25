package gg.turnip.streamer

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.drawable.BitmapDrawable
import android.media.*
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.util.DisplayMetrics
import android.view.Surface
import android.view.WindowManager
import android.widget.Toast
import androidx.annotation.RequiresApi
import gg.turnip.analytics.AnalyticsApi
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.android.recorder_api.CallbackListener
import gg.turnip.android.recorder_api.ScreenRecorderApi
import gg.turnip.android.recorder_api.data.RecorderData
import gg.turnip.android.recorder_api.data.TrackData
import gg.turnip.android.recorder_api.data.TrackType
import gg.turnip.platform.App
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.StreamerNavHostFragment.Companion.INTERNAL_AUDIO_FACTOR
import gg.turnip.streamer.StreamerNavHostFragment.Companion.RECORD_AUDIO
import gg.turnip.streamer.StreamerNavHostFragment.Companion.RECORD_BITRATE
import gg.turnip.streamer.StreamerNavHostFragment.Companion.RECORD_FRAME_RATE
import gg.turnip.streamer.StreamerNavHostFragment.Companion.RECORD_INTERNAL_AUDIO
import gg.turnip.streamer.StreamerNavHostFragment.Companion.RECORD_MIC_AUDIO
import gg.turnip.streamer.camera.TurnipCameraManager
import gg.turnip.streamer.donation.DonationBitmapGenerator
import gg.turnip.streamer.donation.DonationEffect
import gg.turnip.streamer.encoder.video.Resolution
import gg.turnip.streamer.encoder2.audio.AudioEncoder
import gg.turnip.streamer.encoder2.audio.GetAacData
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
import kotlinx.coroutines.*
import net.ossrs.rtmp.ConnectCheckerRtmp
import net.ossrs.rtmp.FLVMuxerListener
import java.nio.ByteBuffer
import java.util.concurrent.LinkedBlockingQueue
import kotlin.math.roundToInt


class StreamManager(
    context: Context,
    private val connectCheckerRtmp: ConnectCheckerRtmp,
    val callback: StreamServiceCallback
) :
    StreamAction, RecordAction,
    ImageAnimationObjectFilterRender.ImageAnimationObjectFilterRenderListener, CallbackListener {


    interface StreamServiceCallback {
        fun onRecordingSaved()
        fun recordingSavingProgress(updatedProgress: Int)
    }

    private val coroutineScope = CoroutineScope(Dispatchers.Default + Job())

    private var streaming = false
    private var recording = false
    private var recordingStopped = false
    private var context = context
    private var currentOrientation: Int = 90//getOrientation()

    private val rtmpPublisher = RtmpPublisher(connectCheckerRtmp,
        FLVMuxerListener { droppedVideoFrames ->
            connectCheckerRtmp.onVideoFrameDrop(droppedVideoFrames)
        })

    private var screenCaptureManager: ScreenCaptureManager? = null
//    private var recorder: VideoRecorder? = null

    private var screenRecorder = App.getAPI(ScreenRecorderApi::class.java)

    private val microphoneData = GetMicrophoneData { frame -> audioEncoder2.inputPCMData(frame) }
    private val microphoneManager: MicrophoneManager = MicrophoneManager(microphoneData, context)

    private var glInterface: OffScreenGlThread? = OffScreenGlThread(context)
    var muteCamera: Boolean = false
        private set
    var muteMic: Boolean = false
        private set
    private var attachOverlay: Boolean = false
    private var shieldModeOn: Boolean = false
    private var donationEffectOn: Boolean = false
    private var overlayAttached: Boolean = false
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

    private var screenOrientation = 0

    private var mMediaProjection: MediaProjection? = null
    private var mMediaProjectionCallback: MediaProjectionCallback? = null
    private var WIDTH = 0
    private var HEIGHT: Int = 0

    private var sampleRate = 44100 //hz
    private val audioFormat = AudioFormat.ENCODING_PCM_16BIT
    private var channel = AudioFormat.CHANNEL_IN_STEREO
    private val source = MediaRecorder.AudioSource.MIC
    private val isStereo = false
    private var created = false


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

            screenRecorder?.onNewVideoDataAvailable(
                RecorderData(
                    h264Buffer,
                    info,
                    TrackType.VIDEO
                )
            )
        }

        override fun onVideoFormat(mediaFormat: MediaFormat) {
            screenRecorder?.addVideoTrack(
                TrackData(
                    TrackType.VIDEO,
                    mediaFormat
                )
            )
        }
    }
    private val videoEncoder2: VideoEncoder = VideoEncoder(videoData, context)

    private val audioData = object : GetAacData {
        override fun getAacData(aacBuffer: ByteBuffer, info: MediaCodec.BufferInfo) {
            if (streaming) rtmpPublisher.writeAudio(aacBuffer, info)
//            recorder?.writeData(
//                VideoRecorder.RecorderData(
//                    aacBuffer,
//                    info,
//                    VideoRecorder.TrackType.AUDIO
//                )
//            )
        }

        override fun onAudioFormat(mediaFormat: MediaFormat) {
//            recorder?.addTrack(
//                VideoRecorder.TrackData(
//                    VideoRecorder.TrackType.AUDIO,
//                    mediaFormat
//                )
//            )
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


    private fun prepareVideoEncoderForRecorder(
        dimensions: ScreenCaptureManager.ProjectionDimensions,
        frameRate: Int,
        bitRate: Float
    ): Boolean {


        projectionDimension = dimensions
        return prepareVideo(
            dimensions.width,
            dimensions.height,
            frameRate,
            Resolution.gtBitrate(bitRate),
            0,
            dimensions.density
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

            if (attachOverlay) {
                AnalyticsApiImpl.track(context, Constants.Analytics.ATTACH_CLIENT_OVERLAY)
                attachInfoBar()
            }

            microphoneManager.start()
            if (muteMic) microphoneManager.mute()
            rtmpPublisher.connect(rtmpUrl, videoEncoder2.width, videoEncoder2.height, 10)
        }
        return streaming
    }

    private fun getCurrentStreamMode(): STREAMING_MODE {
        return if (!muteCamera || shieldModeOn || donationEffectOn || overlayAttached) STREAMING_MODE.HEAVY else STREAMING_MODE.LITE
    }

    private fun attachInfoBar() {
        InfoBarBitmapPool.bitmap?.let {
            overlayAttached = true
            enableOrDisableOpenGL()
            val imageObjectFilterRender = ImageObjectFilterRender()
            glInterface?.setFilter(2, imageObjectFilterRender)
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
                    AnalyticsApiImpl.track(context, Constants.Analytics.CUSTOM_OVERLAY_ATTACHED)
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
                    AnalyticsApiImpl.track(context, Constants.Analytics.DEFAULT_OVERLAY_ATTACHED)
                }
            }
            imageObjectFilterRender.setPosition(TranslateTo.BOTTOM)
        } ?: run {
            AnalyticsApiImpl.track(context, Constants.Analytics.OVERLAY_NOT_PRESENT)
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
//        return recorder?.stopRecording()
        return ""

    }

    override fun startRecording(
        dimensions: ScreenCaptureManager.ProjectionDimensions,
        screenCaptureManager: ScreenCaptureManager?,
        intent: Intent?
    ) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            //Set Callback for MediaProjection
            mMediaProjectionCallback = MediaProjectionCallback()
            val mProjectionManager =
                context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager


            //Initialize MediaProjection using data received from Intent
            //Initialize MediaProjection using data received from Intent
            val result = intent?.getIntExtra(StreamService.EXTRA_RESULT_CODE, 0)

            mMediaProjection = mProjectionManager.getMediaProjection(result!!, intent)

            mMediaProjection?.registerCallback(mMediaProjectionCallback, null)

        }
        screenRecorder?.initializeRecorder(context, this, mMediaProjection)
        screenRecorder?.startVideoRecorder()
        this@StreamManager.screenCaptureManager = screenCaptureManager
        val frameRate = intent?.getIntExtra(RECORD_FRAME_RATE, 30) ?: 30
        val bitrate = intent?.getFloatExtra(RECORD_BITRATE, 5f) ?: 5f
        if (prepareVideoEncoderForRecorder(dimensions, frameRate, bitrate)) {
            recording = true
            videoEncoder2.start()
            //Always start assuming it as LITE mode
            screenCaptureManager?.capture(
                videoEncoder2.inputSurface,
                videoEncoder2.width,
                videoEncoder2.height
            )
        }

        val recordAudio = intent?.getBooleanExtra(RECORD_AUDIO, true) ?: true
        val recordInternalAudio = intent?.getBooleanExtra(RECORD_INTERNAL_AUDIO, true) ?: true
        val recordMicAudio = intent?.getBooleanExtra(RECORD_MIC_AUDIO, true) ?: true
        val internalAudioFactor = intent?.getFloatExtra(INTERNAL_AUDIO_FACTOR, 1.0f) ?: 1.0f

        screenRecorder?.startAudioRecorder(
            recordAudio,
            recordInternalAudio,
            recordMicAudio,
            internalAudioFactor
        )

    }


    private fun getPcmBufferSize(): Int {
        val pcmBufSize =
            AudioRecord.getMinBufferSize(sampleRate, channel, AudioFormat.ENCODING_PCM_16BIT)
        return pcmBufSize * 5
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


    override fun stopRecording(): String? {
        Toast.makeText(
            context,
            "Your Recording will be saved shortly check notification's for status update.",
            Toast.LENGTH_LONG
        ).show()

        recording = false
        recordingStopped = true
        videoEncoder2.stop()
        screenCaptureManager?.stopCapture()
        glInterface?.stop()
        destroyMediaProjection()
        screenRecorder?.stopRecorder()
        return "path"
    }

    override fun isRecording() =
        recording

    override fun isRecordingStopped() =
        recordingStopped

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
        glInterface?.setFilter(3, NoFilterRender())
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
        glInterface?.setFilter(3, surfaceFilterRender)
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


    fun setInitialState(streamCamera: Boolean, streamAudio: Boolean, attachOverlay: Boolean = false) {
        muteCamera = !streamCamera
        muteMic = !streamAudio
        this.attachOverlay = attachOverlay
    }

    fun configurationChanged(orientation: Int = getOrientation()) {
        this.currentOrientation = orientation
        surfaceFilterRender?.orientationChanges(getOrientation())
//        when (orientation) {
//            90, 270 -> {
//                resetVideoEncoder()
//            }
//        }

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

    private fun destroyMediaProjection() {
        if (mMediaProjection != null) {
            mMediaProjection?.unregisterCallback(mMediaProjectionCallback)
            mMediaProjection?.stop()
            mMediaProjection = null
        }
    }


    inner class MediaProjectionCallback : MediaProjection.Callback() {
        @RequiresApi(Build.VERSION_CODES.Q)
        override fun onStop() {
            Log.v(TAG, "Recording Stopped")
            destroyMediaProjection()
        }
    }

    override fun onRecordingSaved() {
        callback.onRecordingSaved()
    }

    override fun onRecordingSavingProgress(progress: Int) {
        callback.recordingSavingProgress(progress)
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
    fun isRecordingStopped(): Boolean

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
