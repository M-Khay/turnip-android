package com.turnipstyle.util

import android.R.attr
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import kotlin.math.roundToInt
import android.R.attr.path


object RandomUtils {

    const val PACKAGE = "gg.turnip.android"
    const val APP_UPDATE_CHECK_TIMESTAMP = "app_update_check_timestamp"

    fun openPlayStore(context: Context) {
        try {
            context.startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("market://details?id=$PACKAGE")
                )
            )
        } catch (e: ActivityNotFoundException) {
            context.startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=$PACKAGE")
                )
            )
        }
    }

    fun showAppUpdateAnnouncement(timestamp: Long): Boolean {
        return System.currentTimeMillis() - 24 * 60 * 60 * 1000 > timestamp
    }

    fun getMinutesFromSeconds(time: Float): String {
        val minutes: Int = (time / 60).toInt()
        val remainingSeconds: Int = (time % 60).toInt()
        return if (remainingSeconds > 9) "$minutes:$remainingSeconds" else "$minutes:0$remainingSeconds"
    }

    fun getYoutubeVideoIDFromURL(url: String?): String {
        if (url.isNullOrEmpty().not()) {

            val paths: List<String> = url!!.split("/")
            val pathSize = paths.size
            if (pathSize > 1) {
                return paths[pathSize - 1]
            }
            val paths2: List<String> = url.split("=")
            val pathSize2 = paths2.size
            if (pathSize2 > 1) {
                return paths2[pathSize2 - 1]
            }
        }

        return ""

    }
}