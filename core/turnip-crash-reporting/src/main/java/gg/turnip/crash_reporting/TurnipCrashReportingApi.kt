package gg.turnip.crash_reporting

interface TurnipCrashReportingApi {
    fun setUserId(userId: String)
    fun setCustomKey(keyValue: Pair<String, String>)
}