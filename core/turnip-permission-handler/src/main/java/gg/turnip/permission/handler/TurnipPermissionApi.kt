package gg.turnip.permission.handler

import android.content.Context
import androidx.fragment.app.Fragment

interface TurnipPermissionApi {
    fun requestPermissions(
        fragment: Fragment, permissions: List<String>,
        REQUEST_CODE_PERMISSION : Int,
        rationaleDialog: (permissions: List<String>) -> Unit
    )

    fun shouldAskPermission(): Boolean

    fun hasPermissionsGranted(context: Context, permissions: List<String>): Boolean
    fun isPermissionPermanentlyDenied(fragment: Fragment, permissions: String): Boolean

    fun requestPermissions(fragment: Fragment, permissions: List<String>, requestCode : Int)
}