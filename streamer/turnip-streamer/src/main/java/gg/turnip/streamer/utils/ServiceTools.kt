@file:Suppress("DEPRECATION")

package gg.turnip.streamer.utils


import android.app.ActivityManager
import android.content.Context
import java.lang.String


object ServiceTools {
    private val LOG_TAG = ServiceTools::class.java.name
    fun isServiceRunning(context: Context, serviceClass: Class<*>): Boolean {
        val activityManager =
            context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val services: List<ActivityManager.RunningServiceInfo> =
            activityManager.getRunningServices(Int.MAX_VALUE)
        for (runningServiceInfo in services) {
            Log.e(
                LOG_TAG,
                String.format("Service:%s", runningServiceInfo.service.className)
            )
            if (runningServiceInfo.service.className == serviceClass.name) {
                return true
            }
        }
        return false
    }
}