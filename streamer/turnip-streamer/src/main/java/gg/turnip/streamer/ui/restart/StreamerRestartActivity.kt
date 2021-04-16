package gg.turnip.streamer.ui.restart

import android.app.Activity
import android.content.DialogInterface
import android.content.Intent
import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.WindowManager
import androidx.appcompat.app.AlertDialog
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerActivity
import gg.turnip.streamer.screenCapture.ScreenCaptureManager
import gg.turnip.streamer.service.StreamService.Companion.STREAM_CRASH_MESSAGE
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Constants.Analytics.Property.STREAM_CRASH_EXCEPTION
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.PermissionHelper

class StreamerRestartActivity : AppCompatActivity() {
    companion object {
        val TAG = StreamerRestartActivity::class.java.canonicalName
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_streamer_restart)
        Log.d(TAG, "Inside StreamerRestartActivity")

        AnalyticsApiImpl.track(
            this,
            Constants.Analytics.SHOW_STREAM_CRASH_RETRY_DIALOG,
            Property(
                STREAM_CRASH_EXCEPTION,
                intent.getStringExtra(STREAM_CRASH_MESSAGE) ?: "No exception message"
            )
        )
        val alert = android.app.AlertDialog.Builder(
            this,
            android.R.style.Theme_DeviceDefault_Light_Dialog_Alert
        )
            .setTitle(title)
            .setCancelable(false)
            .setMessage(getString(R.string.restart_stream_msg))
            .setPositiveButton(R.string.restart_stream_reconnect_btn,
                DialogInterface.OnClickListener { dialog, which ->
                    AnalyticsApiImpl.track(this, Constants.Analytics.STREAM_CRASH_RECONNECT)
                    startStream()
                })
            .setNegativeButton(
                android.R.string.no,
                DialogInterface.OnClickListener { dialog, which ->
                    AnalyticsApiImpl.track(this, Constants.Analytics.STREAM_CRASH_CANCEL)
                    finish()
                })
            .create()

        alert.window?.setType(getAlertWindowFlag())
        if (!alert.isShowing) alert.show()
    }

    fun getAlertWindowFlag(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            WindowManager.LayoutParams.TYPE_PHONE
        }


    private fun startStream() {
        ScreenCaptureManager.startService(this, Activity.RESULT_OK, intent)
        finishAndRemoveTask()
    }
}