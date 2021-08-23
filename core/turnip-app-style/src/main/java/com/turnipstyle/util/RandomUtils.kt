package com.turnipstyle.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

object RandomUtils {

    const val PACKAGE = "gg.turnip.android"
    const val APP_UPDATE_CHECK_TIMESTAMP = "app_update_check_timestamp"

     fun openPlayStore(context : Context) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$PACKAGE")))
        } catch (e: ActivityNotFoundException) {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$PACKAGE")))
        }
    }

    fun showAppUpdateAnnouncement( timestamp : Long) : Boolean {
        return System.currentTimeMillis() - 24*60*60*1000 > timestamp
    }
}