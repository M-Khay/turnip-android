package com.example.turnip_media_creator.util

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import java.util.*

object Config {
    fun getVersionAndBuildNumber(activity: Context): Pair<String, String> {

        try {
            val pInfo: PackageInfo = activity.packageManager.getPackageInfo(activity.packageName, 0)
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                Pair(pInfo.versionName.toString(), pInfo.longVersionCode.toString())
            } else {
                Pair(pInfo.versionName.toString(), pInfo.versionCode.toString())
            }
        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()
        }
        return Pair("", "")
    }

    fun getUniqueDeviceId(context: Context): String =  Settings.Secure.getString(
        context.contentResolver,
        Settings.Secure.ANDROID_ID
    )

    fun getDeviceLocale(): String{
        return "${Locale.getDefault().language}-${Locale.getDefault().country}"
    }

}