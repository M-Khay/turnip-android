package gg.turnip.api

import android.app.Activity

interface StreamerApi {
    fun launch(activity: Activity)
    fun isStreamRunning() : Boolean
}