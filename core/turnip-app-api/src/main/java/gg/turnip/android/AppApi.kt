package gg.turnip.android

import android.app.Activity
import android.content.Context

interface AppApi {
    fun onUserLogoutSuccess(context:Activity)
    fun shouldOverrideSelectedTabTo(position:Int)

}