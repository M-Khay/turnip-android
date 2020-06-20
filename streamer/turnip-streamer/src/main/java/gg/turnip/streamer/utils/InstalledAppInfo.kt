package gg.turnip.streamer.utils

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.util.Log
import android.widget.Toast
import gg.turnip.streamer.ui.streamSetup.gameSelect.Games
import gg.turnip.streamer.ui.streamSetup.gameSelect.StreamInstalledApp
import gg.turnip.streamer.ui.streamSetup.gameSelect.StreamerGamesListResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

object InstalledAppInfo {
    @SuppressLint("WrongConstant")
    fun getInstalledApps(context: Context): ArrayList<StreamInstalledApp> {
        var appInfoList = ArrayList<StreamInstalledApp>()

        val packs = context.packageManager
            .getInstalledPackages(PackageManager.COMPONENT_ENABLED_STATE_DEFAULT)
        val size = packs.size
        for (i in 0 until size) {
            val p = packs[i]
            if(p.packageName == context.packageName) continue // current app should be shown in list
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
        return appInfoList
    }

}