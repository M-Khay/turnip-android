package gg.turnip.streamer.service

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
import gg.turnip.streamer.StreamManager
import gg.turnip.streamer.StreamerActivity.Companion.RTMP_URL
import gg.turnip.streamer.encoder.video.Resolution
import gg.turnip.streamer.screenCapture.ScreenCaptureManager
import net.ossrs.rtmp.ConnectCheckerRtmp

class StreamService : Service(), ConnectCheckerRtmp {
    companion object {
        const val EXTRA_RESULT_CODE = "SCREEN_CAPTURE_RESULT_CODE"
    }

    enum class Action {
        START_CAPTURE,
        STOP_CAPTURE
    }

    private var screenCaptureManager: ScreenCaptureManager? = null
    private lateinit var mediaProjectionManager: MediaProjectionManager
    private val mainHandler = Handler(Looper.getMainLooper())
    private val streamManager = StreamManager(this)
    private val NOTIFICATION = SystemClock.uptimeMillis().toInt()
    private val NOTIFICATION_CAHNNEL_ID =
        "${NOTIFICATION}_${R.string.channel_name}"

    private var streamRunning = false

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

    private fun startCapture(intent: Intent?) {
        intent?.let {
            val rtmpUrl = it.getStringExtra(RTMP_URL)
            createScreenManager(it)
            streamManager.startStreaming(rtmpUrl, getProjectionDimensions(), screenCaptureManager)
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
//                    sendBroadcast(Intent(ScreenCaptureManager.ScreenCaptureStatusBroadcast.ACTION_CAPTURE_STARTED.action))
                }

                override fun captureStopped() {
//                    sendBroadcast(Intent(ScreenCaptureManager.ScreenCaptureStatusBroadcast.ACTION_CAPTURE_STOPPED.action))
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
        PendingIntent.getService(this, 0, Intent(this, StreamService::class.java).apply {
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
        if (streamRunning) {
            streamRunning = false
            mainHandler.post {
                Toast.makeText(this, "Turnip Streaming stopped", Toast.LENGTH_LONG).show()
            }
            stopForeground(true /*removeNotification*/)
            with(NotificationManagerCompat.from(this)) {
                cancel(NOTIFICATION)
            }
            streamManager.stopStreaming()
            stopSelf()
        }
    }

    override fun onConnectionSuccessRtmp() {
        sendBroadcast(Intent(ScreenCaptureManager.ScreenCaptureStatusBroadcast.ACTION_CAPTURE_STARTED.action))
        streamRunning = true
        mainHandler.post {
            Toast.makeText(this, "Turnip Streaming started", Toast.LENGTH_LONG).show()
        }
    }

    override fun onConnectionFailedRtmp(reason: String) {
        sendBroadcast(Intent(ScreenCaptureManager.ScreenCaptureStatusBroadcast.ACTION_CAPTURE_STOPPED.action))
        mainHandler.post {
            Toast.makeText(this, "RTMP connection Failed", Toast.LENGTH_LONG).show()
        }
        stopCapture()
        Log.e("Turnip Stream", "Streaming failed")
    }

    override fun onNewBitrateRtmp(bitrate: kotlin.Long) {
        //TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
    }

    override fun onDisconnectRtmp() {
        sendBroadcast(Intent(ScreenCaptureManager.ScreenCaptureStatusBroadcast.ACTION_CAPTURE_STOPPED.action))
        stopCapture()
    }

    override fun onAuthErrorRtmp() {
        //TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
    }

    override fun onAuthSuccessRtmp() {
        //TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
    }
}