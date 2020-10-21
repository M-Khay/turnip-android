package gg.turnip.streamer.utils

import android.app.*

import android.content.Context

import android.content.Intent
import android.os.Process.killProcess
import android.os.Process.myPid
import gg.turnip.streamer.StreamerActivity
import gg.turnip.streamer.service.StreamService
import gg.turnip.streamer.ui.restart.StreamerRestartActivity
import kotlin.system.exitProcess


class TurnipUncaughtExceptionHandler(val application: Application, val activity: Context) : Thread.UncaughtExceptionHandler {
//    private val application = activity.application

    override fun uncaughtException(t: Thread, e: Throwable) {
        Log.e("TurnipUncaughtExceptionHandler", "exception caught")
        val intent = Intent(activity, StreamerRestartActivity::class.java)
        intent.putExtra("crash", true)
//        intent.addFlags(
//            Intent.FLAG_ACTIVITY_CLEAR_TOP
//                    or Intent.FLAG_ACTIVITY_CLEAR_TASK
//                    or Intent.FLAG_ACTIVITY_NEW_TASK
//        )
//        activity.startActivity(intent)
        /*val pendingIntent = PendingIntent.getActivity(
            application.baseContext,
            0,
            intent,
            PendingIntent.FLAG_ONE_SHOT
        )
        val alarmManager = application.baseContext
            .getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.set(AlarmManager.RTC, System.currentTimeMillis() + 500, pendingIntent)*/
//        activity.finish()
        (activity as StreamService).streamCrashed()
//        (activity as StreamService).stopCapture(true)
        killProcess(myPid())
        exitProcess(2)
        Thread.getDefaultUncaughtExceptionHandler().uncaughtException(t, e)
    }
}