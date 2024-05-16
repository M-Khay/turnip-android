package gg.turnip.permission.util

import android.Manifest
import android.os.Build

object PermissionsUtil {

    fun getStoragePermissionsNeededList() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
        listOf( Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_MEDIA_VIDEO) else listOf(
        Manifest.permission.WRITE_EXTERNAL_STORAGE)

    fun getStoragePermissionsListForProfilePicUpload() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
        listOf( Manifest.permission.READ_MEDIA_IMAGES) else listOf(
        Manifest.permission.WRITE_EXTERNAL_STORAGE)

    fun getCameraStoragePermissions() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
        listOf( Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_MEDIA_VIDEO,  Manifest.permission.CAMERA) else listOf(
        Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.CAMERA)

}