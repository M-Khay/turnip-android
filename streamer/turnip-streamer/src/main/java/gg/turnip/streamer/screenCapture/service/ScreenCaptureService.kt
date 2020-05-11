package gg.turnip.streamer.screenCapture.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.*
import android.util.Log
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerActivity.Companion.RTMP_URL
import gg.turnip.streamer.encoder.audio.AudioEncoderHandler
import gg.turnip.streamer.encoder.video.Resolution
import gg.turnip.streamer.encoder.video.VideoEncoderHandler
import gg.turnip.streamer.network.RtmpPublisher
import gg.turnip.streamer.recorder.MediaMP4Recorder
import gg.turnip.streamer.screenCapture.ScreenCaptureManager
import java.io.File
import java.lang.Long


class ScreenCaptureService : Service(), RtmpPublisher.RtmpPublisherListener {
    companion object {
        const val EXTRA_RESULT_CODE = "SCREEN_CAPTURE_RESULT_CODE"
    }

    enum class Action {
        START_CAPTURE,
        STOP_CAPTURE
    }

    private var screenCaptureManager: ScreenCaptureManager? = null
    private lateinit var mediaProjectionManager: MediaProjectionManager
    private val publisherThread = HandlerThread("Publishing Thread", Thread.NORM_PRIORITY)
    private val audioEncoderThread = HandlerThread("Audio encoding Thread", Thread.NORM_PRIORITY)
    private val videoEncoderThread = HandlerThread("Video encoding Thread", Thread.NORM_PRIORITY)
    private val mediaRecorderThread = HandlerThread("Media recording Thread", Thread.NORM_PRIORITY)
    private var audioEncoder: AudioEncoderHandler? = null
    private var videoEncoder: VideoEncoderHandler? = null
    private lateinit var mediaRecorder: MediaMP4Recorder

    private val rtmpPublisher: RtmpPublisher by lazy {
        RtmpPublisher(publisherThread.looper, this@ScreenCaptureService, getPath())
    }
    private val NOTIFICATION = SystemClock.uptimeMillis().toInt()
    private val NOTIFICATION_CAHNNEL_ID =
        "${NOTIFICATION}_${R.string.channel_name}"

    private fun getPath(): String? {
        val outputFile = File(
            getExternalFilesDir(
                Environment.DIRECTORY_MOVIES
            ).toString() + "/turnip", "rtmp-Screen-record-" +
                    Long.toHexString(System.currentTimeMillis()) + ".mp4"
        )
        if (!outputFile.parentFile.exists()) {
            outputFile.parentFile.mkdirs()
        }
       return outputFile.absolutePath
    }

    override fun onCreate() {
        super.onCreate()
        mediaProjectionManager =
            getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        prepareNotificationChannel()
        showNotification()
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null//To change body of created functions use File | Settings | File Templates.
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        var result = START_STICKY
        when (intent?.action) {
            Action.START_CAPTURE.name -> startCapture(intent)
            Action.STOP_CAPTURE.name -> {
                stopCapture()
                result = START_NOT_STICKY
            }
        }
        return result
    }

    private fun getProjectionDimensions() = resources.displayMetrics.run {
        val resolution = Resolution.streamResolution(this.widthPixels, this.heightPixels)
        ScreenCaptureManager.ProjectionDimensions(
            resolution.screenWidth,
            resolution.screenHeight,
            this.densityDpi
        )
    }
    /*private fun getUploadSpeed() : Int {
        val cm =
            this.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val nc = cm.getNetworkCapabilities(cm.activeNetworkInfo)
        return nc.linkUpstreamBandwidthKbps
    }*/

    private fun startCapture(intent: Intent?) {
        intent?.let {
            publisherThread.start()
            val rtmpUrl = it.getStringExtra(RTMP_URL)
            createScreenManager(it)
            mediaRecorderThread.start()
            mediaRecorder = MediaMP4Recorder(this, mediaRecorderThread.looper)

            val pst = System.nanoTime() / 1000
            audioEncoderThread.start()
            audioEncoder = AudioEncoderHandler(
                rtmpPublisher,
                pst,
                audioEncoderThread.looper,
                mediaRecorder
            )

            videoEncoderThread.start()
            videoEncoder =
                VideoEncoderHandler(
                    screenCaptureManager,
                    getProjectionDimensions(),
                    rtmpPublisher,
                    pst,
                    videoEncoderThread.looper,
                    mediaRecorder
                )
            rtmpPublisher.connect(rtmpUrl)
        }
    }

    private fun createScreenManager(intent: Intent) {
        screenCaptureManager = ScreenCaptureManager(
            mediaProjectionManager.getMediaProjection(
                intent.getIntExtra(
                    EXTRA_RESULT_CODE,
                    0
                )
                , intent
            ), getProjectionDimensions(), object : ScreenCaptureManager.ScreenCaptureListener {
                override fun captureStarted() {
                    sendBroadcast(Intent(ScreenCaptureManager.ScreenCaptureStatusBroadcast.ACTION_CAPTURE_STARTED.action))
                }

                override fun captureStopped() {
                    sendBroadcast(Intent(ScreenCaptureManager.ScreenCaptureStatusBroadcast.ACTION_CAPTURE_STOPPED.action))
                }
            }
        )
    }

    private fun showNotification() {
        val notification = NotificationCompat.Builder(this, NOTIFICATION_CAHNNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_background)
            .setContentTitle("Turnip Stream")
            .setContentText("Notification to show screen capture service")
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(getPendingIntent())
            .setAutoCancel(false)
            .setOngoing(true)
            .build()

        with(NotificationManagerCompat.from(this)) {
            startForeground(NOTIFICATION, notification)
            notify(NOTIFICATION, notification)
        }
    }

    private fun getPendingIntent() =
        PendingIntent.getService(this, 0, Intent(this, ScreenCaptureService::class.java).apply {
            action = Action.STOP_CAPTURE.name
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

    private fun stopCapture() {
        sendBroadcast(Intent(ScreenCaptureManager.ScreenCaptureStatusBroadcast.ACTION_CAPTURE_STOPPED.action))
        stopForeground(true /*removeNotification*/)
        with(NotificationManagerCompat.from(this)) {
            cancel(NOTIFICATION)
        }
        videoEncoder?.stopEncoding()
        audioEncoder?.stopEncoding()
        mediaRecorder.stopRecording()
        rtmpPublisher?.close()
        stopSelf()
    }

    override fun onConnectionResult(isConnected: Boolean) {
//        val dimensions = getProjectionDimensions()
        if (isConnected) {
            Log.d("Turnip Stream", "Streaming stated")
            videoEncoder?.startEncoding()
            audioEncoder?.startEncoding()

        } else {
            sendBroadcast(Intent(ScreenCaptureManager.ScreenCaptureStatusBroadcast.ACTION_CAPTURE_STOPPED.action))
            Toast.makeText(this, "RTMP connection Failed", Toast.LENGTH_LONG).show()
            stopCapture()
            Log.e("Turnip Stream", "Streaming failed")
        }
    }

    override fun onConnectionLost() {
        sendBroadcast(Intent(ScreenCaptureManager.ScreenCaptureStatusBroadcast.ACTION_CAPTURE_STOPPED.action))
        Toast.makeText(this, "RTMP connection lost", Toast.LENGTH_LONG).show()
        stopCapture()
    }
}