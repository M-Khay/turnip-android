package gg.turnip.streamer.utils

import android.Manifest
import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.fragment.app.Fragment
import gg.turnip.permission.handler.TurnipPermissionApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.BuildConfig

object PermissionHelper {

    const val REQUEST_CODE_SCREEN_CAPTURE_FOR_STREAMING = 1
    const val REQUEST_CODE_PERMISSION = 2
    const val REQUEST_CODE_PERMISSION_READ_EXTERNAL_STORAGE = 4
    const val REQUEST_CODE_SELECT_THUMBNAIL_IMAGE = 8
    const val REQUEST_CODE_SELECT_OVERLAY_IMAGE = 16
    const val REQUEST_CODE_PERMISSION_READ_CONTACTS = 32
    const val REQUEST_CODE_PERMISSION_POST_NOTIFICATION = 34
    const val REQUEST_CODE_AUDIO = 32
    const val REQUEST_CODE_SCREEN_CAPTURE_FOR_RECORDING = 64

    val PERMISSIONS: List<String>
        get() = if (BuildConfig.DEBUG) {
            listOf(
                Manifest.permission.CAMERA,
                Manifest.permission.RECORD_AUDIO,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            )
        } else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                listOf(
                    Manifest.permission.CAMERA,
                    Manifest.permission.READ_MEDIA_VIDEO,
                    Manifest.permission.READ_MEDIA_IMAGES,
                    Manifest.permission.READ_MEDIA_AUDIO,
                    Manifest.permission.RECORD_AUDIO
                )
            } else {
                listOf(
                    Manifest.permission.CAMERA,
                    Manifest.permission.RECORD_AUDIO
                )
            }
        }

    val RECORDER_PERMISSIONS: List<String>
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                listOf(
                    Manifest.permission.CAMERA,
                    Manifest.permission.RECORD_AUDIO,
                    Manifest.permission.READ_MEDIA_VIDEO,
                    Manifest.permission.READ_MEDIA_IMAGES,
                    Manifest.permission.READ_MEDIA_AUDIO
                )
            } else {
                listOf(
                    Manifest.permission.CAMERA,
                    Manifest.permission.RECORD_AUDIO,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE,
                )
            }


    /**
     * Requests permissions needed for recording video.
     */
    @RequiresApi(Build.VERSION_CODES.M)
    fun requestPermissions(
        fragment: Fragment, permissions: List<String>,
        REQUEST_CODE_PERMISSION: Int,
        rationaleDialog: (permissions: List<String>) -> Unit
    ) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipPermissionApi::class.java)
            ?.requestPermissions(fragment, permissions, REQUEST_CODE_PERMISSION, rationaleDialog)
    }

    @RequiresApi(Build.VERSION_CODES.M)
    fun requestPermissionsWithoutRationale(
        fragment: Fragment, permissions: List<String>,
        REQUEST_CODE_PERMISSION: Int
    ) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipPermissionApi::class.java)
            ?.requestPermissions(fragment, permissions, REQUEST_CODE_PERMISSION)
    }

    fun shouldAskPermission(): Boolean {
        return TurnipPlatformApiImpl.getApp().getAPI(TurnipPermissionApi::class.java)
            ?.shouldAskPermission() ?: false
    }

    fun hasPermissionsGranted(context: Context, permissions: List<String>): Boolean =
        TurnipPlatformApiImpl.getApp().getAPI(TurnipPermissionApi::class.java)
            ?.hasPermissionsGranted(context, permissions) ?: false

    fun isPermissionPermanentlyDenied(fragment: Fragment, permission: String): Boolean =
        TurnipPlatformApiImpl.getApp().getAPI(TurnipPermissionApi::class.java)
            ?.isPermissionPermanentlyDenied(fragment, permission) ?: false

    fun requestPermissions(fragment: Fragment, permissions: List<String>, requestCode: Int) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipPermissionApi::class.java)
            ?.requestPermissions(fragment, permissions, requestCode);
    }
}