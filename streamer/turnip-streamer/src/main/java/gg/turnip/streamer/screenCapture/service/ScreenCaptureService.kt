package gg.turnip.streamer.screenCapture.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerActivity
import gg.turnip.streamer.StreamerActivity.Companion.STREAM_RUNNING
import gg.turnip.streamer.screenCapture.ScreenCaptureManager

class ScreenCaptureService : Service() {
    companion object {
        const val EXTRA_RESULT_CODE = "SCREEN_CAPTURE_RESULT_CODE"
    }

    enum class Action {
        START_CAPTURE,
        STOP_CAPTURE
    }

    private var screenCaptureManager: ScreenCaptureManager? = null
    private lateinit var mediaProjectionManager: MediaProjectionManager
    private val NOTIFICATION = SystemClock.uptimeMillis().toInt()
    private val NOTIFICATION_CAHNNEL_ID =
        "${NOTIFICATION}_${R.string.channel_name}"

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

    private fun startCapture(intent: Intent?) {
        fun getProjectionDimensions() = resources.displayMetrics.run {
            ScreenCaptureManager.ProjectionDimensions(
                this.widthPixels,
                this.heightPixels,
                this.densityDpi
            )
        }
        intent?.let {
            screenCaptureManager = ScreenCaptureManager(
                mediaProjectionManager.getMediaProjection(
                    it.getIntExtra(
                        EXTRA_RESULT_CODE,
                        0
                    )
                    , it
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

        //TODO: only for testing
        sendBroadcast(Intent(ScreenCaptureManager.ScreenCaptureStatusBroadcast.ACTION_CAPTURE_STARTED.action))

        //TODO: Generate MediaCodec or SurfaceTexture and get surface
//        screenCaptureManager?.capture()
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
        screenCaptureManager?.stopCapture()
        stopForeground(true /*removeNotification*/)
        with(NotificationManagerCompat.from(this)) {
            cancel(NOTIFICATION)
        }
        stopSelf()
    }
}