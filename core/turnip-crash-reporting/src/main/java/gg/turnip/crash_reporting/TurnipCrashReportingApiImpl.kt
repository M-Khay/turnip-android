package gg.turnip.crash_reporting

import com.google.firebase.crashlytics.FirebaseCrashlytics
import java.lang.Exception

class TurnipCrashReportingApiImpl: TurnipCrashReportingApi {

    override fun setUserId(userId: String) {
        FirebaseCrashlytics.getInstance().setUserId(userId)
    }

    override fun setCustomKey(keyValue: Pair<String, String>) {
        FirebaseCrashlytics.getInstance().setCustomKey(keyValue.first, keyValue.second)
    }

    override fun logException(e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
    }

    override fun logExceptionWithMessage(e: Exception, errorMessage: String) {
        FirebaseCrashlytics.getInstance().log(errorMessage)
        FirebaseCrashlytics.getInstance().recordException(e)
    }
}