package gg.turnip.analytics

import android.content.Context

interface AnalyticsApi {
    fun register(context: Context)

    fun setScreen(context: Context,category:String,name: String)

    fun setAlias(context: Context,newId: String)

    fun setIdentify(context: Context,newId: String)

    fun track(context: Context,name: String)
}