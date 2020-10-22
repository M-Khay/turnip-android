package gg.turnip.streamer.utils

import android.app.*

import android.content.Context
import android.os.Process.killProcess
import android.os.Process.myPid
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.streamer.service.StreamService
import gg.turnip.streamer.utils.Constants.Analytics.STREAM_EXCEPTION_CAUGHT
import kotlin.system.exitProcess


class TurnipUncaughtExceptionHandler(val application: Application, val service: StreamService) :
    Thread.UncaughtExceptionHandler {
    override fun uncaughtException(t: Thread, e: Throwable) {
        Log.e("TurnipUncaughtExceptionHandler", "exception caught")

        AnalyticsApiImpl.track(service, STREAM_EXCEPTION_CAUGHT)
        service.streamCrashed()
        killProcess(myPid())
        exitProcess(2)
        Thread.getDefaultUncaughtExceptionHandler().uncaughtException(t, e)
    }
}