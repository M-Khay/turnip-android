package gg.turnip.api

import android.app.Activity
import android.content.Intent

interface StreamerApi {
    fun launch(activity: Activity)
    fun isStreamRunning() : Boolean
    fun isStreamerFlow(intent: Intent) : Boolean
    fun onLoginStateChanged()
    fun onUserLogout()

}