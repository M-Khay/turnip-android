package gg.turnip.permission.handler

import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import gg.turnip.auth.util.Prefs

class TurnipPermissionApiImpl : TurnipPermissionApi {

    /**
     * Requests permissions needed for recording video.
     */
    @RequiresApi(Build.VERSION_CODES.M)
    override fun requestPermissions(
        fragment: Fragment, permissions: List<String>,
        REQUEST_CODE_PERMISSION: Int,
        rationaleDialog: (permissions: List<String>) -> Unit
    ) {
        if (shouldShowRequestPermissionRationale(fragment, permissions)) {
            rationaleDialog(permissions)
        } else {
            // this value is set, to check when user has permanently denied permission
            permissions.forEach {
                setPermissionRequestedState(fragment.requireContext(), it)
            }
            fragment.requestPermissions(permissions.toTypedArray(), REQUEST_CODE_PERMISSION)
        }
    }

    override fun requestPermissions(
        fragment: Fragment,
        permissions: List<String>,
        requestCode: Int
    ) {
        // this value is set, to check when user has permanently denied permission
        permissions.forEach {
            setPermissionRequestedState(fragment.requireContext(), it)
        }
        fragment.requestPermissions(permissions.toTypedArray(), requestCode)
    }

    override fun shouldAskPermission(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
    }

    override fun hasPermissionsGranted(context: Context, permissions: List<String>) =
        permissions.none {
            ContextCompat.checkSelfPermission(
                context,
                it
            ) != PackageManager.PERMISSION_GRANTED
        }

    override fun isPermissionPermanentlyDenied(fragment: Fragment, permissions: String): Boolean {
        val prevShouldShowStatus: Boolean =
            getPermissionRequestedState(fragment.requireContext(), permissions)
        val currShouldShowStatus: Boolean =
            shouldShowRequestPermissionRationale(fragment, listOf<String>(permissions))
        return prevShouldShowStatus != currShouldShowStatus
    }

    private fun getPermissionRequestedState(context: Context, permission: String): Boolean {
       return Prefs.getBoolean(permission, false)
    }

    private fun setPermissionRequestedState(context: Context, permission: String) {
        Prefs.putBoolean(permission, true)
    }

    /**
     * Gets whether you should show UI with rationale for requesting permissions.
     *
     * @param permissions The permissions your app wants to request.
     * @return Whether you can show permission rationale UI.
     */
    private fun shouldShowRequestPermissionRationale(
        fragment: Fragment,
        permissions: List<String>
    ) =
        permissions.any { fragment.shouldShowRequestPermissionRationale(it) }
}