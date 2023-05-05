package com.rooms.util

import android.Manifest
import androidx.fragment.app.Fragment
import android.content.Context
import android.os.Build
import gg.turnip.permission.util.PermissionsUtil
import gg.turnip.streamer.screenCapture.PermissionConfirmationDialog
import gg.turnip.streamer.utils.PermissionHelper

object RoomPermissionUtil {

    fun checkFileReadWritePermission(context:Context): Boolean {
        return (PermissionHelper.shouldAskPermission() && !PermissionHelper.hasPermissionsGranted(
            context,
            PermissionsUtil.getStoragePermissionsNeededList()
        ))
    }

     fun requestFileReadWritePermission( fragment: Fragment, permissionMessage: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PermissionHelper.requestPermissions(
               fragment,
                PermissionsUtil.getStoragePermissionsNeededList(),
                PermissionHelper.REQUEST_CODE_PERMISSION_READ_EXTERNAL_STORAGE
            ) {
                PermissionConfirmationDialog.getInstance(
                    permissionMessage,
                    it
                ).show(
                   fragment.childFragmentManager,
                    "Permission Dialog"
                )
            }
        }
    }
}