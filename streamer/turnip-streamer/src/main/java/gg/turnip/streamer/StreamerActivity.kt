package gg.turnip.streamer

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.*
import android.util.Log
import android.widget.Toast
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import gg.turnip.auth.helper.GoogleSingleSignInHelper
import gg.turnip.streamer.screenCapture.PermissionConfirmationDialog
import gg.turnip.streamer.screenCapture.ScreenCaptureBroadcastReceiver
import gg.turnip.streamer.screenCapture.ScreenCaptureManager
import gg.turnip.streamer.ui.overlay.OverlayManager

class StreamerActivity : AppCompatActivity(), ActivityCompat.OnRequestPermissionsResultCallback {
    private var isCapturing = false
    private var screenCaptureData: Pair<Int, Intent>? = null
    private val viewModel: StreamerSharedViewModel by viewModels()

    private val handler = object : Handler(Looper.getMainLooper()) {
        override fun handleMessage(msg: Message) {
            super.handleMessage(msg)
            when (msg.what) {
                ScreenCaptureBroadcastReceiver.UPDATES.STREAM_STARTED.value -> {
                    viewModel.isStreaming(true)
                }

                ScreenCaptureBroadcastReceiver.UPDATES.STREAM_STOPPED.value -> {
                    isCapturing = false
                }
            }
        }
    }

    private val broadcastReceiver = ScreenCaptureBroadcastReceiver(handler)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_streamer)
        viewModel.startStream.observe(this, Observer {
            if (it) {
                startStream()
            }
        })
    }

    private fun startStream() {
        if (viewModel.checkIsStreaming()) {
            ScreenCaptureManager.stopService(this)
        } else {
            if (shouldAskPermission() && !hasPermissionsGranted(PERMISSIONS)) {
                requestVideoPermissions(PERMISSIONS)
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
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(broadcastReceiver)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            REQUEST_CODE_SCREEN_CAPTURE -> {
                when (resultCode) {
                    Activity.RESULT_OK -> {
                        data?.putExtra(
                            RTMP_URL,
                            viewModel.rtmpUrl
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
                    finish()
                    ScreenCaptureManager.startService(this, it.first, it.second)
                }
            }
            GoogleSingleSignInHelper.RC_SIGN_IN -> {
                GoogleSingleSignInHelper.instance?.onActivityResult(requestCode, resultCode, data)
                Log.e("signInResult", data.toString())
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
    fun requestVideoPermissions(permissions: Array<String>) {
        if (shouldShowRequestPermissionRationale(permissions)) {
            PermissionConfirmationDialog().show(supportFragmentManager, "Permission Dialog")
        } else {
            requestPermissions(permissions, REQUEST_CODE_PERMISSION)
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

        //TODO: remove this as it is temporary for camera preview in stream screen
        if (grantResults.size < PERMISSIONS.size) {
            return
        }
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
            arrayOf(
                Manifest.permission.RECORD_AUDIO,
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
                Manifest.permission.CAMERA
            )

        const val STREAM_RUNNING = "gg.turnip.android.stream.running"
        fun launch(activity: Activity) {
            val intent = Intent(activity, StreamerActivity::class.java)
            activity.startActivity(intent)
        }
    }
}
