package gg.turnip.streamer.utils

import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.core.app.ActivityCompat
import androidx.core.app.ActivityCompat.requestPermissions
import androidx.core.content.ContextCompat

object PermissionHelper {

    const val REQUEST_CODE_SCREEN_CAPTURE = 1
    const val REQUEST_CODE_PERMISSION = 2

    /**
     * Requests permissions needed for recording video.
     */
    @RequiresApi(Build.VERSION_CODES.M)
    fun requestPermissions(
        activity: Activity, permissions: List<String>,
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