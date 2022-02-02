package gg.turnip.streamer.ui.restart

import android.app.Activity
import android.content.DialogInterface
import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.WindowManager
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerNavHostFragment.Companion.SCREEN_CAPTURE_TYPE
import gg.turnip.streamer.screenCapture.ScreenCaptureManager
import gg.turnip.streamer.service.StreamService
import gg.turnip.streamer.service.StreamService.Companion.STREAM_CRASH_MESSAGE
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Constants.Analytics.Property.STREAM_CRASH_EXCEPTION
import gg.turnip.streamer.utils.Log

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

        val dialogMsg = when (intent.getSerializableExtra(SCREEN_CAPTURE_TYPE)) {
            StreamService.ScreenCaptureType.STREAMING -> getString(R.string.restart_stream_msg)
            StreamService.ScreenCaptureType.RECORDING -> getString(R.string.restart_recorder_msg)
            else -> getString(R.string.restart_stream_msg)
        }

        val dialogCTAText = when (intent.getSerializableExtra(SCREEN_CAPTURE_TYPE)) {
            StreamService.ScreenCaptureType.STREAMING -> R.string.restart_stream_reconnect_btn
            StreamService.ScreenCaptureType.RECORDING -> R.string.restart_recorder_reconnect_btn
            else -> R.string.restart_recorder_reconnect_btn
        }
        val alert = android.app.AlertDialog.Builder(
            this,
            android.R.style.Theme_DeviceDefault_Light_Dialog_Alert
        )
            .setTitle(title)
            .setCancelable(false)
            .setMessage(dialogMsg)
            .setPositiveButton(dialogCTAText,
                DialogInterface.OnClickListener { dialog, which ->
                    AnalyticsApiImpl.track(this, Constants.Analytics.STREAM_CRASH_RECONNECT)
                    restartProcess()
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


    private fun restartProcess() {
        ScreenCaptureManager.startService(this, Activity.RESULT_OK, intent)
        finishAndRemoveTask()
    }
}