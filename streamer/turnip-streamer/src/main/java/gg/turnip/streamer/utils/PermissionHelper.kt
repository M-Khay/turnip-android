package gg.turnip.streamer.utils

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.core.app.ActivityCompat
import androidx.core.app.ActivityCompat.requestPermissions
import androidx.core.content.ContextCompat
import gg.turnip.streamer.BuildConfig

object PermissionHelper {

    const val REQUEST_CODE_SCREEN_CAPTURE = 1
    const val REQUEST_CODE_PERMISSION = 2
    const val REQUEST_CODE_PERMISSION_READ_EXTERNAL_STORAGE = 4
    const val REQUEST_CODE_SELECT_THUMBNAIL_IMAGE = 8
    const val REQUEST_CODE_SELECT_OVERLAY_IMAGE = 16

    val PERMISSIONS: List<String>
        get() = if (BuildConfig.DEBUG) {
            listOf<String>(
                Manifest.permission.CAMERA,
                Manifest.permission.RECORD_AUDIO,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            )
        } else {
            listOf<String>(
                Manifest.permission.CAMERA,
                Manifest.permission.RECORD_AUDIO
            )
        }

    /**
     * Requests permissions needed for recording video.
     */
    @RequiresApi(Build.VERSION_CODES.M)
    fun requestPermissions(
        activity: Activity, permissions: List<String>,
        REQUEST_CODE_PERMISSION : Int,
        rationaleDialog: (permissions: List<String>) -> Unit
    ) {
        if (shouldShowRequestPermissionRationale(activity, permissions)) {
            rationaleDialog(permissions)//PermissionConfirmationDialog().show(supportFragmentManager, "Permission Dialog")
        } else {
            activity.requestPermissions(permissions.toTypedArray(), REQUEST_CODE_PERMISSION)
        }
    }

    fun shouldAskPermission(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
    }

    fun hasPermissionsGranted(context: Context, permissions: List<String>) =
        permissions.none {
            ContextCompat.checkSelfPermission(
                context,
                it
            ) != PackageManager.PERMISSION_GRANTED
        }

    /**
     * Gets whether you should show UI with rationale for requesting permissions.
     *
     * @param permissions The permissions your app wants to request.
     * @return Whether you can show permission rationale UI.
     */
    private fun shouldShowRequestPermissionRationale(activity: Activity, permissions: List<String>) =
        permissions.any { ActivityCompat.shouldShowRequestPermissionRationale(activity, it) }


}