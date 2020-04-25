package gg.turnip.streamer

import android.app.Activity
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import gg.turnip.streamer.screenCapture.ScreenCaptureBroadcastReceiver
import gg.turnip.streamer.screenCapture.ScreenCaptureManager
import kotlinx.android.synthetic.main.activity_streamer.*

class StreamerActivity : AppCompatActivity() {
    private var isCapturing = false

    private val handler = object : Handler(Looper.getMainLooper()) {
        override fun handleMessage(msg: Message) {
            super.handleMessage(msg)
            when (msg.what) {
                ScreenCaptureBroadcastReceiver.UPDATES.STREAM_STARTED.value -> {
                    isCapturing = true
                    setButtonText()
                }

                ScreenCaptureBroadcastReceiver.UPDATES.STREAM_STOPPED.value -> {
                    isCapturing = false
                    setButtonText()
                }
            }
        }
    }

    private val broadcastReceiver = ScreenCaptureBroadcastReceiver(handler)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_streamer)
        stream.setOnClickListener {
            if (isCapturing) {
                ScreenCaptureManager.stopService(this)
            } else {
                ScreenCaptureManager.requestPermission(this, REQUEST_CODE_SCREEN_CAPTURE)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        registerReceiver(broadcastReceiver, IntentFilter().apply {
            addAction(ScreenCaptureManager.ScreenCaptureStatusBroadcast.ACTION_CAPTURE_STARTED.action)
            addAction(ScreenCaptureManager.ScreenCaptureStatusBroadcast.ACTION_CAPTURE_STOPPED.action)
        })
        setButtonText()
    }

    override fun onPause() {
        super.onPause()
        unregisterReceiver(broadcastReceiver)
    }

    private fun setButtonText() {
        stream.text = when (isCapturing) {
            true -> getString(R.string.stop_stream)
            else -> getString(R.string.start_stream)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CODE_SCREEN_CAPTURE) {
            when (resultCode) {
                Activity.RESULT_OK -> ScreenCaptureManager.startService(this, resultCode, data)
                else -> Toast.makeText(this, "Capture permission denied", Toast.LENGTH_LONG).show()
            }
        }
    }

    companion object {
        const val REQUEST_CODE_SCREEN_CAPTURE = 1
        const val STREAM_RUNNING = "gg.turnip.android.stream.running"
        fun launch(activity: Activity) {
            val intent = Intent(activity, StreamerActivity::class.java)
            activity.startActivity(intent)
        }
    }
}
