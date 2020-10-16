package gg.turnip.android.`attribution-partner`

import android.app.Activity
import android.content.Context

interface AttributionApi {

    fun initialize(context : Context)

    fun startSession(activity : Activity)
}

