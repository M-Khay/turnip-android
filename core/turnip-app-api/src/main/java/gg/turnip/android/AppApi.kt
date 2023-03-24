package gg.turnip.android

import android.app.Activity
import android.content.Context

interface AppApi {
    fun onLoginStateChanged(context:Activity)
    fun shouldOverrideSelectedTabTo(position:Int)

}