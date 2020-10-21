package gg.turnip.streamer.ui.restart

import android.app.Activity
import android.content.DialogInterface
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerActivity
import gg.turnip.streamer.screenCapture.ScreenCaptureManager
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

        android.app.AlertDialog.Builder(
            this,
            android.R.style.Theme_DeviceDefault_Light_Dialog_Alert
        )
            .setTitle(title)
            .setMessage("Stream Crashed unexpectedly. Would you like to restart?")
            .setPositiveButton(android.R.string.yes,
                DialogInterface.OnClickListener { dialog, which ->

                    startStream()
                   /* ScreenCaptureManager.requestPermission(
                        this,
                        PermissionHelper.REQUEST_CODE_SCREEN_CAPTURE
                    )*/
                })
            .setNegativeButton(
                android.R.string.no,
                DialogInterface.OnClickListener { dialog, which ->
                    finish()
                })
            .create().show()
    }

    private fun startStream() {
        ScreenCaptureManager.startService(this, Activity.RESULT_OK, intent)
        finishAndRemoveTask()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            PermissionHelper.REQUEST_CODE_SCREEN_CAPTURE -> {
                when (resultCode) {
                    Activity.RESULT_OK -> {
                        val intent = data
                        intent?.apply {
                            putExtra(
                                StreamerActivity.RTMP_URL, ""
                            )
                            putExtra(StreamerActivity.CHANNEL_ID, "")
                            putExtra(StreamerActivity.STREAM_QUALITY, "")
                            putExtra(StreamerActivity.STREAM_ID, "")
                            putExtra(StreamerActivity.STREAM_CAMERA, "")
                            putExtra(StreamerActivity.STREAM_AUDIO, "")
                        }
                        ScreenCaptureManager.startService(this, Activity.RESULT_OK, intent)
                        finishAndRemoveTask()
                    }
                }
            }
        }
    }
}