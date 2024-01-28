package gg.turnip.android.exception

import android.os.Process.killProcess
import android.os.Process.myPid
import android.util.Log
import com.google.firebase.crashlytics.FirebaseCrashlytics
import kotlin.system.exitProcess


class TurnipDefaultExceptionHandler(val defaultHandler: Thread.UncaughtExceptionHandler): Thread.UncaughtExceptionHandler {
    override fun uncaughtException(t: Thread, e: Throwable) {
        try {
            FirebaseCrashlytics.getInstance().recordException(e)
            Log.e("TurnipDefaultException", "uncaughtException: try",e )
        } catch (e: Exception) {
            Log.e("TurnipDefaultException", "uncaughtException: ",e )
        } finally {
            killProcess(myPid())
            exitProcess(2)
        }
    }
}