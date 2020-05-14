package gg.turnip.streamer

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.*
import android.view.View
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import gg.turnip.streamer.screenCapture.PermissionConfirmationDialog
import gg.turnip.streamer.screenCapture.ScreenCaptureBroadcastReceiver
import gg.turnip.streamer.screenCapture.ScreenCaptureManager
import gg.turnip.streamer.ui.OverlayManager
import kotlinx.android.synthetic.main.activity_streamer.*

class StreamerActivity : AppCompatActivity(), ActivityCompat.OnRequestPermissionsResultCallback {
    private var isCapturing = false
    //    private val defaulRtmpUrl = "rtmp://52.38.143.196:1935/turnip_medialive/primary"
//    private val defaulRtmpUrl = "rtmp://13.233.238.200/live/ydtest"
//    private val defaulRtmpUrl = "rtmp://3.6.223.76:1935/live/ydtest"
    private val defaulRtmpUrl = "rtmp://3.7.63.83:1935/live/ydtest"
    private var rtmpUrl = defaulRtmpUrl
    private var screenCaptureData: Pair<Int, Intent>? = null

    private val handler = object : Handler(Looper.getMainLooper()) {
        override fun handleMessage(msg: Message) {
            super.handleMessage(msg)
            when (msg.what) {
                ScreenCaptureBroadcastReceiver.UPDATES.STREAM_STARTED.value -> {
                    isCapturing = true
                    setButtonText()
                    toggleLoader(false)
                }

                ScreenCaptureBroadcastReceiver.UPDATES.STREAM_STOPPED.value -> {
                    isCapturing = false
                    toggleLoader(false)
                    setButtonText()
                }
            }
        }
    }

    private val broadcastReceiver = ScreenCaptureBroadcastReceiver(handler)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_streamer)
        toggleLoader(false)
        stream.setOnClickListener {
            if (isCapturing) {
                ScreenCaptureManager.stopService(this)
            } else {

                rtmpUrl = rtmpUrlInput.text.toString()

                if (shouldAskPermission() && !hasPermissionsGranted(PERMISSIONS)) {
                    requestVideoPermissions()
                } else {
                    ScreenCaptureManager.requestPermission(this, REQUEST_CODE_SCREEN_CAPTURE)
                }
            }
        }
    }

    private fun toggleLoader(show: Boolean) {
        when (show) {
            true -> {
                progressBar.visibility = View.VISIBLE
                stream.isEnabled = false
            }
            false -> {
                progressBar.visibility = View.GONE
                stream.isEnabled = true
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

    override fun onDestroy() {
        super.onDestroy()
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
        when (requestCode) {
            REQUEST_CODE_SCREEN_CAPTURE -> {
                when (resultCode) {
                    Activity.RESULT_OK -> {
                        data?.putExtra(
                            RTMP_URL,
                            if (rtmpUrl.isNotEmpty()) rtmpUrl else defaulRtmpUrl
                        )

                        if (OverlayManager.requireDrawOverlaysPermission(this)) {
                            OverlayManager.requestOverlayPermission(this)
                            data?.let { screenCaptureData = Pair(resultCode, data) }
                        } else {
                            ScreenCaptureManager.startService(this, resultCode, data)
                            finish()
                        }
                    }
                    else -> Toast.makeText(
                        this,
                        "Capture permission denied",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
            OverlayManager.CODE_DRAW_OVER_OTHER_APP_PERMISSION -> {
                    screenCaptureData?.let {
                        toggleLoader(true)
                        finish()
                        ScreenCaptureManager.startService(this, it.first, it.second)
                    }
            }
        }
    }

    /**
     * Gets whether you should show UI with rationale for requesting permissions.
     *
     * @param permissions The permissions your app wants to request.
     * @return Whether you can show permission rationale UI.
     */
    private fun shouldShowRequestPermissionRationale(permissions: Array<String>) =
        permissions.any { ActivityCompat.shouldShowRequestPermissionRationale(this, it) }

    private fun hasPermissionsGranted(permissions: Array<String>) =
        permissions.none {
            ContextCompat.checkSelfPermission(
                this,
                it
            ) != PackageManager.PERMISSION_GRANTED
        }

    /**
     * Requests permissions needed for recording video.
     */
    @RequiresApi(Build.VERSION_CODES.M)
    private fun requestVideoPermissions() {
        if (shouldShowRequestPermissionRationale(PERMISSIONS)) {
            PermissionConfirmationDialog().show(supportFragmentManager, "Permission Dialog")
        } else {
            requestPermissions(PERMISSIONS, REQUEST_CODE_PERMISSION)
        }
    }

    private fun shouldAskPermission(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        var allPermissionsGranted = true
        when (requestCode) {
            REQUEST_CODE_PERMISSION -> {
                if (grantResults.size == PERMISSIONS.size) {
                    for (result in grantResults) {
                        if (result != PackageManager.PERMISSION_GRANTED) {
                            allPermissionsGranted = false
                            AlertDialog.Builder(this)
                                .setTitle("Error")
                                .setMessage("Permissions are required to start streaming.")
                                .setNeutralButton(android.R.string.ok, null)
                                .show()
                            break
                        }
                    }

                    if (allPermissionsGranted) {
                        ScreenCaptureManager.requestPermission(this, REQUEST_CODE_SCREEN_CAPTURE)
                    }
                } else {
                    AlertDialog.Builder(this)
                        .setTitle("Error")
                        .setMessage("All Permissions are not requested. Please restart.")
                        .setNeutralButton(android.R.string.ok, null)
                        .show()
                }
            }
            else -> super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        }
    }

    companion object {
        const val REQUEST_CODE_SCREEN_CAPTURE = 1
        const val REQUEST_CODE_PERMISSION = 2
        const val RTMP_URL = "rtmp_url"
        val PERMISSIONS =
            arrayOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.CAMERA)

        const val STREAM_RUNNING = "gg.turnip.android.stream.running"
        fun launch(activity: Activity) {
            val intent = Intent(activity, StreamerActivity::class.java)
            activity.startActivity(intent)
        }
    }
}
