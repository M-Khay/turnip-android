package com.turnipstyle.util

import android.R.attr
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import kotlin.math.roundToInt
import android.R.attr.path
import android.content.res.Configuration
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.turnip_app_style.R
import java.util.regex.Matcher
import java.util.regex.Pattern
import android.app.Activity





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

    fun showAppUpdateAnnouncement(timestamp: Long, intervalInMinutes : Int): Boolean {
        return System.currentTimeMillis() - intervalInMinutes * 60 * 1000 > timestamp
    }

    fun getMinutesFromSeconds(time: Float): String {
        val minutes: Int = (time / 60).toInt()
        val remainingSeconds: Int = (time % 60).toInt()
        return if (remainingSeconds > 9) "$minutes:$remainingSeconds" else "$minutes:0$remainingSeconds"
    }


    fun getYoutubeVideoIDFromURL(youTubeUrl: String?): String {
        if (youTubeUrl.isNullOrEmpty().not()) {
            val pattern = "(?<=youtu.be/|watch\\?v=|/videos/|embed\\/)[^#\\&\\?]*"
            val compiledPattern: Pattern = Pattern.compile(pattern)
            val matcher: Matcher = compiledPattern.matcher(youTubeUrl)
            return if (matcher.find()) {
                matcher.group()
            } else {
                ""
            }
        }
        return ""
    }

    fun isLandscapeMode(fragment : Fragment): Boolean {
        val currentOrientation = fragment.resources.configuration.orientation
        return currentOrientation == Configuration.ORIENTATION_LANDSCAPE
    }

    fun showErrorToast(context: Context) {
        Toast.makeText(context,context.getString(R.string.error), Toast.LENGTH_SHORT).show()
    }


    fun hideKeyboard(context: Context,view: View) {
        val inputMethodManager =
            context.getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager
        inputMethodManager.hideSoftInputFromWindow(view.windowToken, 0)
    }


}