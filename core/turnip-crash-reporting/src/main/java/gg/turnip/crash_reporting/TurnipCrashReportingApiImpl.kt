package gg.turnip.crash_reporting

import com.google.firebase.crashlytics.FirebaseCrashlytics

class TurnipCrashReportingApiImpl: TurnipCrashReportingApi {

    override fun setUserId(userId: String) {
        FirebaseCrashlytics.getInstance().setUserId(userId)
    }

    override fun setCustomKey(keyValue: Pair<String, String>) {
        FirebaseCrashlytics.getInstance().setCustomKey(keyValue.first, keyValue.second)
    }
}