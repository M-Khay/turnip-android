package gg.turnip.streamer.utils

import android.app.*

import android.content.Context
import android.os.Process.killProcess
import android.os.Process.myPid
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.service.StreamService
import gg.turnip.streamer.utils.Constants.Analytics.STREAM_EXCEPTION_CAUGHT
import kotlin.system.exitProcess


class TurnipUncaughtExceptionHandler(val application: Application, val service: StreamService) :
    Thread.UncaughtExceptionHandler {
    val crashlyticsExceptionHandler: Thread.UncaughtExceptionHandler = Thread.getDefaultUncaughtExceptionHandler()

    override fun uncaughtException(t: Thread, e: Throwable) {
        Log.e("TurnipUncaughtExceptionHandler", "exception caught")

        try {
            AnalyticsApiImpl.track(service, STREAM_EXCEPTION_CAUGHT)
            service.streamCrashed(e.message)
        } finally {
            crashlyticsExceptionHandler?.let {
                Thread.setDefaultUncaughtExceptionHandler(it)
                setCrashlyticsKeys()
                it.uncaughtException(t, e)
            }
        }
    }

    private fun setCrashlyticsKeys() {
        TurnipPlatformApiImpl.getApp()
            .getAPI<TurnipCrashReportingApi>(TurnipCrashReportingApi::class.java)
            ?.setUserId(Prefs.getString(Constants.USER_ID))
        TurnipPlatformApiImpl.getApp()
            .getAPI<TurnipCrashReportingApi>(TurnipCrashReportingApi::class.java)?.setCustomKey(
                Pair(Constants.FIRST_NAME, Prefs.getString(Constants.FIRST_NAME))
            )
        TurnipPlatformApiImpl.getApp()
            .getAPI<TurnipCrashReportingApi>(TurnipCrashReportingApi::class.java)?.setCustomKey(
                Pair(Constants.LAST_NAME, Prefs.getString(Constants.LAST_NAME))
            )
        TurnipPlatformApiImpl.getApp()
            .getAPI<TurnipCrashReportingApi>(TurnipCrashReportingApi::class.java)?.setCustomKey(
                Pair(Constants.EMAIL, Prefs.getString(Constants.EMAIL))
            )
    }
}