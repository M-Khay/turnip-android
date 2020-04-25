package gg.turnip.streamer.screenCapture

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Handler

class ScreenCaptureBroadcastReceiver(private val handler: Handler) : BroadcastReceiver() {

    enum class UPDATES(val value: Int) {
        STREAM_STARTED(1001),
        STREAM_STOPPED(1002)
    }

    override fun onReceive(context: Context?, intent: Intent?) {
        when (intent?.action) {
            ScreenCaptureManager.ScreenCaptureStatusBroadcast.ACTION_CAPTURE_STARTED.action -> handler.sendMessage(
                handler.obtainMessage(UPDATES.STREAM_STARTED.value)
            )

            ScreenCaptureManager.ScreenCaptureStatusBroadcast.ACTION_CAPTURE_STOPPED.action -> handler.sendMessage(
                handler.obtainMessage(UPDATES.STREAM_STOPPED.value)
            )
        }
    }
}