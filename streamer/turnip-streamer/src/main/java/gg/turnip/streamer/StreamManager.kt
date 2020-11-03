package gg.turnip.streamer

import android.Manifest
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaCodec
import android.media.MediaFormat
import android.os.Build
import android.os.HandlerThread
import android.view.Surface
import android.view.WindowManager
import gg.turnip.streamer.camera.TurnipCameraManager
import gg.turnip.streamer.encoder.video.Resolution
import gg.turnip.streamer.encoder2.audio.AudioEncoder
import gg.turnip.streamer.encoder2.audio.GetAacData
import gg.turnip.streamer.encoder2.input.audio.GetMicrophoneData
import gg.turnip.streamer.encoder2.input.audio.MicrophoneManager
import gg.turnip.streamer.encoder2.video.FormatVideoEncoder
import gg.turnip.streamer.encoder2.video.GetVideoData
import gg.turnip.streamer.encoder2.video.VideoEncoder
import gg.turnip.streamer.gles.ImageObjectFilterRender
import gg.turnip.streamer.gles.OffScreenGlThread
import gg.turnip.streamer.gles.SurfaceFilterRender
import gg.turnip.streamer.gles.SurfaceFilterRender.SurfaceReadyCallback
import gg.turnip.streamer.gles.render.NoFilterRender
import gg.turnip.streamer.gles.util.gl.TranslateTo
import gg.turnip.streamer.network.RtmpPublisher
import gg.turnip.streamer.recorder.MediaMP4Recorder
import gg.turnip.streamer.screenCapture.ScreenCaptureManager
import gg.turnip.streamer.ui.streamSetup.streamView.InfoBarBitmapPool
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.Log.Companion.d
import gg.turnip.streamer.utils.PermissionHelper
import net.ossrs.rtmp.ConnectCheckerRtmp
import java.nio.ByteBuffer
import kotlin.math.ceil


class StreamManager(context: Context, private val connectCheckerRtmp: ConnectCheckerRtmp) :
    StreamAction {
    private var streaming = false
    private var context = context
    private val rtmpPublisher = RtmpPublisher(connectCheckerRtmp)
    private var screenCaptureManager: ScreenCaptureManager? = null
    private var recorder: MediaMP4Recorder? = null
    private val recorderThread = HandlerThread("Recording Thread")

    private val microphoneData = GetMicrophoneData { frame -> audioEncoder2.inputPCMData(frame) }
    private val microphoneManager: MicrophoneManager = MicrophoneManager(microphoneData, context)

    private var glInterface: OffScreenGlThread? = OffScreenGlThread(context)
    private var muteCamera: Boolean = false
    private var muteMic: Boolean = false
    private var surfaceFilterRender: SurfaceFilterRender? = null
    private var cameraManager: TurnipCameraManager? = null

    private val blankFilter = NoFilterRender()
    private val shieldModeFilter = ImageObjectFilterRender()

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
    private val videoEncoder2: VideoEncoder = VideoEncoder(videoData)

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
    private val audioEncoder2: AudioEncoder = AudioEncoder(audioData)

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

    private fun prepareEncoder(dimensions: ScreenCaptureManager.ProjectionDimensions): Boolean =
        prepareVideo(
            dimensions.width,
            dimensions.height,
            30,
            Resolution.gtBitrate(dimensions.height, 30),
            0,
            dimensions.density
        ) &&
                prepareAudio(128 * 1024, 44100, true, true, true)

    override fun startStreaming(
        rtmpUrl: String,
        dimensions: ScreenCaptureManager.ProjectionDimensions,
        screenCaptureManager: ScreenCaptureManager?,
        cameraManager: TurnipCameraManager?
    ): Boolean {
        this@StreamManager.screenCaptureManager = screenCaptureManager
        if (prepareEncoder(dimensions)) {
            streaming = true
            videoEncoder2.start()
            audioEncoder2.start()

            glInterface?.apply {
                setFps(videoEncoder2.fps)
                start()
                addMediaCodecSurface(videoEncoder2.inputSurface)
            }
            val surface = glInterface?.surface ?: videoEncoder2.inputSurface
            screenCaptureManager?.capture(surface, videoEncoder2.width, videoEncoder2.height)
            if (!muteCamera) {
                startCamera(cameraManager)
            }

            InfoBarBitmapPool.bitmap?.let {
                Log.d("CustomBanner", "Original Bitmap Width: ${it.width}, Height: ${it.height}")
                Log.d(
                    "CustomBanner : OnGlInterface",
                    "VideoEncoder Width: ${videoEncoder2.width}, Height: ${videoEncoder2.height}"
                )
                Log.d(
                    "CustomBanner : OnGlInterface",
                    "Original Bitnap: ${it.width}, Height: ${it.height}"
                )

                val scaledBitmap = scaleKeepingAspect(it, videoEncoder2.width, it.height)
                Log.d(
                    "CustomBanner : OnGlInterface",
                    "Bitmap Scaled Width: ${scaledBitmap.width}, Height: ${scaledBitmap.height}"
                )
                val imageObjectFilterRender = ImageObjectFilterRender()
                glInterface?.setFilter(2, imageObjectFilterRender)
                imageObjectFilterRender.setImage(it)
                val scale = ceil((1080.toDouble() / it.height.toDouble())).toInt()
                val scale2 = ceil( videoEncoder2.height / ceil(it.height * ceil(videoEncoder2.width.toDouble() / it.width.toDouble()))).toInt()
                val scale3 = it.width / it.height

                Log.d("CustomBanner","Bitmap Width: ${it.width}, Bitmap Height: ${it.height}")
                Log.d("CustomBanner","VideoEncoder Width: ${videoEncoder2.width}, Bitmap Height: ${videoEncoder2.height}")

               val scaleX =  (videoEncoder2.width.toFloat()/ it.width.toFloat())
                imageObjectFilterRender.setDefaultScale(
                    videoEncoder2.width,
                    it.height * (scale2)
                )
                d("Scale Factor","scalex : $scaleX")
//                imageObjectFilterRender.setScale(
//                    scaleX,
//                    scaleX
//                )
                imageObjectFilterRender.setPosition(TranslateTo.BOTTOM)
            }


            /*if (!muteMic)*/ microphoneManager.start()
            if (muteMic) microphoneManager.mute()
//            recordStream()
            rtmpPublisher.connect(rtmpUrl, videoEncoder2.width, videoEncoder2.height, 5)
        }
        return streaming
    }

    private fun scaleKeepingAspect(
        bitmap: Bitmap,
        dstWidth: Int,
        dstHeight: Int
    ): Bitmap {
        var originalBitmap = bitmap
        val scaleX = dstWidth.toFloat() / originalBitmap.width
//    val scaleY = dstHeight.toFloat() / originalBitmap.height
        android.util.Log.d(
            "ImageResolution",
            "bitmap -> width ${originalBitmap.width}, height ${originalBitmap.height} :: screen ->  width $dstWidth, height $dstHeight"
        )
//    val scale = if (scaleX < scaleY) scaleX else scaleY
        val scale = scaleX
        val sclWidth = Math.round(scale * originalBitmap.width)
        val sclHeight = Math.round(scale * originalBitmap.height)
//    var b = originalBitmap.copy(Bitmap.Config.RGB_565, false)
        var b = Bitmap.createScaledBitmap(originalBitmap, sclWidth, sclHeight, false)
        android.util.Log.d(
            "ImageResolution",
            "Scaled Bitmap -> width ${b.width}, height ${b.height} :: screen ->  width $dstWidth, height $dstHeight"
        )
        return b
    }

    override fun shieldMode(enable: Boolean) {
        shieldModeFilter.apply {
            setImage(
                BitmapFactory.decodeResource(
                    context.resources,
                    R.drawable.shield_mode_static_image
                )
            )
            setPosition(TranslateTo.TOP_LEFT)
        }
        glInterface?.setFilter(0, if (enable) shieldModeFilter else blankFilter)
    }

    override fun reconnect(retries: Int?): Boolean {
        resetVideoEncoder()
        retries?.let { rtmpPublisher.setRetries(it) }
        return rtmpPublisher.reconnect()
    }

    override fun closeConnection() {
        rtmpPublisher.close()
    }

    private fun resetVideoEncoder() {
        if (glInterface != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
            glInterface?.removeMediaCodecSurface()
        }
        videoEncoder2.reset()
        if (glInterface != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
            glInterface?.addMediaCodecSurface(videoEncoder2.getInputSurface())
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
        if (microphoneManager.isRunning) microphoneManager.stop(true)
        videoEncoder2.stop()
        audioEncoder2.stop()
        screenCaptureManager?.stopCapture()
        rtmpPublisher.close()
        return recorder?.stopRecording()
    }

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
        glInterface?.setFilter(1, NoFilterRender())
        cameraManager?.stopCamera()
    }

    override fun startCamera(cameraManager: TurnipCameraManager?) {
        muteCamera = false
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
        glInterface?.setFilter(1, surfaceFilterRender)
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

    fun configurationChanged() {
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
    fun reconnect(retries: Int?): Boolean
    fun closeConnection()
}
