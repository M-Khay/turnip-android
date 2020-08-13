package gg.turnip.auth.helper

import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.app.ActivityCompat
import androidx.fragment.app.FragmentActivity

class YoutubeBrandSignInHelper {
    private var activity: Activity? = null


    fun initialize(activity: Activity?, url: String) {
        this.activity = activity
        launchUrl(url)
    }

    private val builder = CustomTabsIntent.Builder()
    private val customTabsIntent = builder.build()!!


    private fun launchUrl(url: String) {
        customTabsIntent.intent.data = Uri.parse(url)
        //need check here if chrome is present or not
        val pm: PackageManager = activity!!.packageManager
        try {
            pm.getPackageInfo("com.android.chrome", PackageManager.GET_ACTIVITIES)
            customTabsIntent.intent.setPackage("com.android.chrome")
        } catch (e: PackageManager.NameNotFoundException) {
        }

        ActivityCompat.startActivityForResult(
            activity!!,
            customTabsIntent.intent,
            CHROME_CUSTOM_TAB_REQUEST_CODE,
            customTabsIntent.startAnimationBundle
        )

    }


    companion object {
        private const val TAG = "YoutubeBrandSignInHelper"
        private var sInstance: YoutubeBrandSignInHelper? = null
        val CHROME_CUSTOM_TAB_REQUEST_CODE = 1111


        val instance: YoutubeBrandSignInHelper?
            get() {
                if (sInstance == null) {
                    sInstance = YoutubeBrandSignInHelper()
                }
                return sInstance
            }

    }

}