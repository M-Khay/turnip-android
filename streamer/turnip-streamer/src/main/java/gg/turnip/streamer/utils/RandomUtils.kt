package gg.turnip.streamer.utils

import android.content.Context
import android.content.Intent
import android.content.res.Resources
import android.net.Uri
import android.util.TypedValue
import kotlin.math.max


object RandomUtils {

    fun launchURLinChrome(url: String?, context: Context) {
        url?.let {
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(sanitiseURL(url)))
            context.startActivity(browserIntent)
        }
    }

    private fun sanitiseURL(url: String): String {
        if (!url.startsWith("http://") && !url.startsWith("https://"))  {
            return "http://$url"
        }
        return url
    }

    fun getHrMinForTimestamp(time : Long) : Pair<String,String>{
        val min = time / 60000
        val hr = min/60
        return Pair(hr.toString(),(max(min%60,1)).toString())
}

fun dpToPx(dp: Float, context: Context): Int = TypedValue.applyDimension(
    TypedValue.COMPLEX_UNIT_DIP,
    dp,
    context.resources.displayMetrics
).toInt()

fun spToPx(sp: Float, context: Context): Int = TypedValue.applyDimension(
    TypedValue.COMPLEX_UNIT_SP,
    sp,
    context.resources.displayMetrics
).toInt()

fun dpToSp(dp: Float, context: Context): Int =
    (dpToPx(dp, context) / context.resources.displayMetrics.scaledDensity).toInt()

    fun getScreenWidth(): Int {
        return Resources.getSystem().displayMetrics.widthPixels
    }

    fun getScreenHeight(): Int {
        return Resources.getSystem().displayMetrics.heightPixels
    }
}