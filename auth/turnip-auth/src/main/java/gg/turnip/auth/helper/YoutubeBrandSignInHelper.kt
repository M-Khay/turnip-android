package gg.turnip.auth.helper

import android.app.Activity
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.app.ActivityCompat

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
        //Open CustomTab with chrome if present otherwise with any other supporting app.
        activity?.let { activity ->
            val supportingAppPackage = Util.getInstalledAppPackageSupportingCustomTab(activity)

            supportingAppPackage?.let {
                customTabsIntent.intent.setPackage(it)
                ActivityCompat.startActivityForResult(
                    this.activity!!,
                    customTabsIntent.intent,
                    CHROME_CUSTOM_TAB_REQUEST_CODE,
                    customTabsIntent.startAnimationBundle
                )
            } ?: // If no package was found, show a Toast message.
            Util.showToast(
                "Please download Google Chrome web browser application.",
                activity
            )
        }

    }


    companion object {
        private const val TAG = "YoutubeBrandSignInHelper"
        private var sInstance: YoutubeBrandSignInHelper? = null
        val CHROME_CUSTOM_TAB_REQUEST_CODE = 1111


        val instance: YoutubeBrandSignInHelper
            get() {
                if (sInstance == null) {
                    sInstance = YoutubeBrandSignInHelper()
                }
                return sInstance!!
            }

    }

}