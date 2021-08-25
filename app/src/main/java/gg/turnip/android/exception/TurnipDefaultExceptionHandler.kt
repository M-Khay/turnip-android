package gg.turnip.android.exception

import android.os.Process.killProcess
import android.os.Process.myPid
import kotlin.system.exitProcess

class TurnipDefaultExceptionHandler(val defaultHandler: Thread.UncaughtExceptionHandler): Thread.UncaughtExceptionHandler {
    override fun uncaughtException(t: Thread, e: Throwable) {
        try {

        } catch (e: Exception) {

        } finally {
            killProcess(myPid())
            exitProcess(2)
        }
    }
}