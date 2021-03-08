package gg.turnip.crash_reporting

import java.lang.Exception

interface TurnipCrashReportingApi {
    fun setUserId(userId: String)
    fun setCustomKey(keyValue: Pair<String, String>)
    fun logException(e: Exception)
    fun logExceptionWithMessage(e: Exception, errorMessage : String )
}