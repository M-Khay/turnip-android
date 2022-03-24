package com.rooms.util

import android.Manifest
import androidx.fragment.app.Fragment
import android.content.Context
import android.os.Build
import gg.turnip.streamer.screenCapture.PermissionConfirmationDialog
import gg.turnip.streamer.utils.PermissionHelper

object RoomPermissionUtil {

    fun checkFileReadWritePermission(context:Context): Boolean {
        return (PermissionHelper.shouldAskPermission() && !PermissionHelper.hasPermissionsGranted(
            context,
            listOf(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            )
        ))
    }

     fun requestFileReadWritePermission( fragment: Fragment, permissionMessage: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PermissionHelper.requestPermissions(
               fragment,
                listOf(Manifest.permission.WRITE_EXTERNAL_STORAGE),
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