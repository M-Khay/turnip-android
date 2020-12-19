package gg.turnip.streamer

import android.app.Activity
import android.app.AlertDialog
import android.content.ContextWrapper
import android.content.DialogInterface
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.*
import android.provider.MediaStore
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.Observer
import com.google.android.material.snackbar.Snackbar
import gg.turnip.app.update.AppUpdateApi
import gg.turnip.app.update.DownloadState
import gg.turnip.app.update.UpdateType
import gg.turnip.auth.helper.YoutubeBrandSignInHelper
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.screenCapture.ScreenCaptureBroadcastReceiver
import gg.turnip.streamer.screenCapture.ScreenCaptureManager
import gg.turnip.streamer.service.StreamService
import gg.turnip.streamer.ui.overlay.OverlayManager
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamerError.ErrorParam
import gg.turnip.streamer.ui.streamSetup.gameStreamDescription.StreamerGoogleAuthParam
import gg.turnip.streamer.ui.streamSetup.gameStreamDescription.StreamerSetupGameDescriptionViewModel
import gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container.infobar.StreamerAddOverlayWidgetViewModel
import gg.turnip.streamer.utils.*
import gg.turnip.streamer.utils.PermissionHelper.REQUEST_CODE_PERMISSION
import gg.turnip.streamer.utils.PermissionHelper.REQUEST_CODE_PERMISSION_READ_EXTERNAL_STORAGE
import gg.turnip.streamer.utils.PermissionHelper.REQUEST_CODE_SCREEN_CAPTURE
import gg.turnip.streamer.utils.PermissionHelper.REQUEST_CODE_SELECT_OVERLAY_IMAGE
import gg.turnip.streamer.utils.PermissionHelper.REQUEST_CODE_SELECT_THUMBNAIL_IMAGE
import kotlinx.android.synthetic.main.content_main.*
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream


class StreamerActivity : AppCompatActivity(), ActivityCompat.OnRequestPermissionsResultCallback {
    private var isCapturing = false
    private val viewModel: StreamerSharedViewModel by viewModels()
    private val APP_UPDATE_REQUEST_CODE = 3
    private var appUpdateType: UpdateType = UpdateType.APP_STORE
    private val inAppUpdateCallback = fun(state: DownloadState, updateType: UpdateType) {
        appUpdateType = updateType

        if (appUpdateType == UpdateType.NON_BLOCKING && state == DownloadState.DOWNLOADED) {

            AlertDialog.Builder(this, R.style.AlertDialogTheme)
//                .setTitle(this.getString(R.string.stop_streaming))
                .setMessage("Turnip just downloaded an update.")
                .setPositiveButton("Reload",
                    DialogInterface.OnClickListener { dialog, which ->
                        TurnipPlatformApiImpl.getApp()
                            .getAPI<AppUpdateApi>(AppUpdateApi::class.java)?.run {
                                restartApp()
                                unRegisterFlexibleUpdateListener()
                            }
                    }) // A null listener allows the button to dismiss the dialog and take no further action.
                .setNegativeButton(android.R.string.no, null)
                .create()
                .show()
        }
    }
    private var updateChecked = false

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

    private fun checkForUpdate() {
        if (!BuildConfig.DEBUG && (!updateChecked || appUpdateType == UpdateType.BLOCKING)) {
            TurnipPlatformApiImpl.getApp()
                .getAPI<AppUpdateApi>(AppUpdateApi::class.java)
                ?.checkForUpdate(
                    this,
                    APP_UPDATE_REQUEST_CODE,
                    Prefs.getInt(Constants.UPDATE_VERSION_CODE),
                    inAppUpdateCallback
                )
        }
    }

    private fun showSnackBar(
        message: String,
        actionText: String,
        clickListener: View.OnClickListener
    ) {
        root?.let {
            Snackbar.make(it, message, Snackbar.LENGTH_INDEFINITE)
                .setAction(actionText, clickListener).show()
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        val code = intent?.data?.getQueryParameter("code")
        if (code != null) {
            Log.e("Code", code)
            viewModel.googleAuth(StreamerGoogleAuthParam(code), this)
            viewModel.googleAuthToken.postValue(code)
            viewModel.selectedStreamingPlatform.add(StreamerSharedViewModel.StreamingPlatform.YOUTUBE)
            viewModel.isChromeCustomTabClosed.postValue(true)

        } else {
            val error = intent?.data?.getQueryParameter("error")
            viewModel.isChromeCustomTabClosed.postValue(false)
            if (error != null) Config.showErrorBottomSheet(
                ErrorParam(
                    "Youtube Error",
                    error!!,
                    "OK",
                    null
                ), this
            )
        }
    }

    private val broadcastReceiver = ScreenCaptureBroadcastReceiver(handler)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_streamer)
        viewModel.speedCheck()
        wireObserver()
    }

    private fun wireObserver() {
        viewModel.stopStreamService.observe(this, Observer {
            it?.apply {
                if (this) {
                    if (StreamService.streamRunning) ScreenCaptureManager.stopService(this@StreamerActivity) else ScreenCaptureManager.stopServiceBeforeLive(
                        this@StreamerActivity
                    )
                }
            }
        })

        viewModel.showLoader.observe(this, Observer {

            if (this.lifecycle
                    .currentState == Lifecycle.State.RESUMED
            ) {
                if (!it) if (viewModel.rtmpUrl != null) {
                    val intent = viewModel.dataIntentForScreenCapture
                    intent?.apply {
                        putExtra(
                            RTMP_URL,
                            viewModel.rtmpUrl
                        )
                        putExtra(CHANNEL_ID, viewModel.channelId)
                        putExtra(STREAM_QUALITY, viewModel.getQuality()?.quality ?: "1080")
                        putExtra(STREAM_ID, viewModel.getStreamId())
                        putExtra(STREAM_CAMERA, viewModel.streamCamera)
                        putExtra(STREAM_AUDIO, viewModel.streamAudio)
                    }


                    ScreenCaptureManager.startService(this, Activity.RESULT_OK, intent)
                    //adding selected game package nam in shared pref
                    Prefs.putString(
                        Constants.SELECTED_PACKAGE_NAME,
                        viewModel.selectedGamePackageName.value.toString()
                    )
                    if (packageManager.getLaunchIntentForPackage(viewModel.selectedGamePackageName.value.toString()) != null) startActivity(
                        packageManager.getLaunchIntentForPackage(viewModel.selectedGamePackageName.value.toString())
                    )
                    finishAndRemoveTask()
                }

            }
        })

    }

    override fun onResume() {
        super.onResume()
        checkForUpdate()
        registerReceiver(broadcastReceiver, IntentFilter().apply {
            addAction(ScreenCaptureManager.ScreenCaptureStatusBroadcast.ACTION_CAPTURE_STARTED.action)
            addAction(ScreenCaptureManager.ScreenCaptureStatusBroadcast.ACTION_CAPTURE_STOPPED.action)
        })
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(broadcastReceiver)
        TurnipPlatformApiImpl.getApp()
            .getAPI<AppUpdateApi>(AppUpdateApi::class.java)?.unRegisterFlexibleUpdateListener()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            REQUEST_CODE_SCREEN_CAPTURE -> {
                when (resultCode) {
                    Activity.RESULT_OK -> {
                        viewModel.fetchStreamDetails(this)
                        viewModel.dataIntentForScreenCapture = data!!
                    }
                    else -> Config.showErrorBottomSheet(
                        ErrorParam("Error", "Capture permission denied", "OK", null), this
                    ) /*Toast.makeText(
                        this,
                       ,
                        Toast.LENGTH_LONG
                    ).show()*/
                }
            }
            OverlayManager.CODE_DRAW_OVER_OTHER_APP_PERMISSION -> {
                viewModel.overlayPermission(true)
            }

            YoutubeBrandSignInHelper.CHROME_CUSTOM_TAB_REQUEST_CODE -> {//check if chrome custom tab is closed without selecting any acc
                viewModel.isChromeCustomTabClosed.postValue(false)
            }

            APP_UPDATE_REQUEST_CODE -> TurnipPlatformApiImpl.getApp()
                .getAPI<AppUpdateApi>(AppUpdateApi::class.java)
                ?.handleUpdateResponse(
                    this,
                    APP_UPDATE_REQUEST_CODE,
                    resultCode,
                    inAppUpdateCallback
                ) { versionCode ->
                    updateChecked = true
                    Prefs.putInt(Constants.UPDATE_VERSION_CODE, versionCode)
                }
            REQUEST_CODE_SELECT_THUMBNAIL_IMAGE -> {
                val selectedImage: Uri? = data?.data
                val gameDescriptionViewModel: StreamerSetupGameDescriptionViewModel by viewModels()
                gameDescriptionViewModel._selectedImageURI.value = selectedImage
            }
            REQUEST_CODE_SELECT_OVERLAY_IMAGE -> {
                val selectedImage: Uri? = data?.data
                selectedImage?.let {
                    val customOverlayFile = ImageUtil.saveCustomOverlayBitmapFromUri(this,it)

                    val streamerAddOverlayWidgetViewModel: StreamerAddOverlayWidgetViewModel by viewModels()
                    streamerAddOverlayWidgetViewModel._selectedImageURI.value =
                        customOverlayFile.toUri()
                }

            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        var allPermissionsGranted = true

        when (requestCode) {
            REQUEST_CODE_PERMISSION -> {
                if (grantResults.size == viewModel.permissionRequested.size) {
                    for (result in grantResults) {
                        if (result != PackageManager.PERMISSION_GRANTED) {
                            allPermissionsGranted = false
                            break
                        }
                    }

                    viewModel.allPermissionsGranted(allPermissionsGranted)
                } /*else {
                    AlertDialog.Builder(this)
                        .setTitle("Error")
                        .setMessage("All Permissions are not requested. Please restart.")
                        .setNeutralButton(android.R.string.ok, null)
                        .show()
                }*/
            }
            REQUEST_CODE_PERMISSION_READ_EXTERNAL_STORAGE -> {
                val gameDescriptionViewModel: StreamerSetupGameDescriptionViewModel by viewModels()
                gameDescriptionViewModel._readInternalStorageGranted.value = true
            }
            else -> super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        }
    }

    companion object {
        const val RTMP_URL = "rtmp_url"
        const val CHANNEL_ID = "channel_id"
        const val STREAM_ID = "stream_id"
        const val STREAM_QUALITY = "stream_quality"
        const val STREAM_CAMERA = "stream_camera"
        const val STREAM_AUDIO = "stream_audio"

        const val STREAM_RUNNING = "gg.turnip.android.stream.running"
        fun launch(activity: Activity) {
            val intent = Intent(activity, StreamerActivity::class.java)
            activity.startActivity(intent)
        }
    }

}
