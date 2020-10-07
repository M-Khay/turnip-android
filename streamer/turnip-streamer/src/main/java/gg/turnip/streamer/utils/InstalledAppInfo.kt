package gg.turnip.streamer.utils

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import gg.turnip.streamer.ui.streamSetup.gameSelect.StreamInstalledApp
import java.util.*
import kotlin.Comparator
import kotlin.collections.ArrayList


object InstalledAppInfo {
    @SuppressLint("WrongConstant")
    fun getInstalledGames(context: Context): ArrayList<StreamInstalledApp> {
        var appInfoList = ArrayList<StreamInstalledApp>()

        val packs = context.packageManager
            .getInstalledPackages(PackageManager.COMPONENT_ENABLED_STATE_DEFAULT)
        val size = packs.size
        for (i in 0 until size) {
            val p = packs[i]
            if (p.packageName == context.packageName || !packageIsGame(
                    context,
                    p.packageName
                )
            ) continue // current app shouldn't be shown in list
            if (p.applicationInfo.flags and (ApplicationInfo.FLAG_UPDATED_SYSTEM_APP or ApplicationInfo.FLAG_SYSTEM) > 0) {
                //system installed apps
                continue
            } else {
                // It is installed by the user
                val app = StreamInstalledApp(
                    p.applicationInfo.loadLabel(context.packageManager).toString(),
                    p.packageName,
                    p.applicationInfo.loadIcon(context.packageManager)
                )
                appInfoList.add(app)

            }
        }
        Collections.sort(appInfoList,
            Comparator<StreamInstalledApp> { o1, o2 -> o2?.name?.let { o1?.name?.compareTo(it) }!! })
        return appInfoList
    }

    @SuppressLint("WrongConstant")
    fun getAllInstalledApps(context: Context): ArrayList<StreamInstalledApp> {
        var appInfoList = ArrayList<StreamInstalledApp>()

        val packs = context.packageManager
            .getInstalledPackages(PackageManager.COMPONENT_ENABLED_STATE_DEFAULT)
        val size = packs.size
        for (i in 0 until size) {
            val p = packs[i]
            if (p.packageName == context.packageName /*|| !packageIsGame(
                    context,
                    p.packageName
                )*/
            ) continue // current app shouldn't be shown in list
            if (p.applicationInfo.flags and (ApplicationInfo.FLAG_UPDATED_SYSTEM_APP or ApplicationInfo.FLAG_SYSTEM) > 0) {
                //system installed apps
                continue
            } else {
                // It is installed by the user
                val app = StreamInstalledApp(
                    p.applicationInfo.loadLabel(context.packageManager).toString(),
                    p.packageName,
                    p.applicationInfo.loadIcon(context.packageManager)
                )
                appInfoList.add(app)

            }
        }
        Collections.sort(appInfoList,
            Comparator<StreamInstalledApp> { o1, o2 -> o2?.name?.let { o1?.name?.compareTo(it) }!! })
        return appInfoList
    }

    fun packageIsGame(context: Context, packageName: String): Boolean {
        return try {
            val info: ApplicationInfo = context.packageManager.getApplicationInfo(packageName, 0)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                info.category == ApplicationInfo.CATEGORY_GAME
            } else {
                // We are suppressing deprecation since there are no other options in this API Level
                @Suppress("DEPRECATION")
                (info.flags and ApplicationInfo.FLAG_IS_GAME) == ApplicationInfo.FLAG_IS_GAME
            }
        } catch (e: PackageManager.NameNotFoundException) {
            Log.e("Util", "Package info not found for name: " + packageName, e)
            // Or throw an exception if you want
            false
        }
    }

    fun isAppAlreadyInstalled(context: Context, packageName: String): Boolean {
        val pm: PackageManager = context.packageManager
        try {
            pm.getPackageInfo(packageName, PackageManager.GET_ACTIVITIES)
            return true
        } catch (e: PackageManager.NameNotFoundException) {
        }
        return false

        //   val appInfoList = getInstalledApps(context)
        //    return appInfoList.any { x -> x.packageName.equals(packageName) }
    }

    fun getInstallGameInfo(context: Context, packageName: String): List<StreamInstalledApp> {
        val appInfoList = getInstalledGames(context)
        return appInfoList.filter { x -> x.packageName.equals(packageName) }
    }

}