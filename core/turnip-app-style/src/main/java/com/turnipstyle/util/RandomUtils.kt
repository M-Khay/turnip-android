package com.turnipstyle.util

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.turnip_app_style.R
import java.util.*
import java.util.regex.Matcher
import java.util.regex.Pattern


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

    fun isInternetAvailable(context: Context): Boolean {
        var result = false
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val networkCapabilities = connectivityManager.activeNetwork ?: return false
            val actNw =
                connectivityManager.getNetworkCapabilities(networkCapabilities) ?: return false
            result = when {
                actNw.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
                actNw.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
                actNw.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true
                else -> false
            }
        } else {
            connectivityManager.run {
                connectivityManager.activeNetworkInfo?.run {
                    result = when (type) {
                        ConnectivityManager.TYPE_WIFI -> true
                        ConnectivityManager.TYPE_MOBILE -> true
                        ConnectivityManager.TYPE_ETHERNET -> true
                        else -> false
                    }

                }
            }
        }

        return result
    }

    fun getProfileIdFromDeeplink(it: String): Any {
        val values = it.split("/")
        if (values.isNotEmpty()) {
         return values[values.size-1]
        }
        return it
    }
    fun getVersionAndBuildNumber(activity: Context): Pair<String, String> {

        try {
            val pInfo: PackageInfo = activity.packageManager.getPackageInfo(activity.packageName, 0)
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                Pair(pInfo.versionName.toString(), pInfo.longVersionCode.toString())
            } else {
                Pair(pInfo.versionName.toString(), pInfo.versionCode.toString())
            }
        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()
        }
        return Pair("", "")
    }

    fun getUniqueDeviceId(context: Context): String =  Settings.Secure.getString(
        context.contentResolver,
        Settings.Secure.ANDROID_ID
    )


    fun getDeviceLocale(): String{
        return "${Locale.getDefault().language}-${Locale.getDefault().country}"
    }


    fun View.clickWithDebounce(debounceTime: Long = 600L, action: () -> Unit) {
        this.setOnClickListener(object : View.OnClickListener {
            private var lastClickTime: Long = 0

            override fun onClick(v: View) {
                if (SystemClock.elapsedRealtime() - lastClickTime < debounceTime) return
                else action()

                lastClickTime = SystemClock.elapsedRealtime()
            }
        })
    }


}