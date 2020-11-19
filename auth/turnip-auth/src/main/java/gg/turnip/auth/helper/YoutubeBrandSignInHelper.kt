package gg.turnip.auth.helper

import android.app.Activity
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment

class YoutubeBrandSignInHelper {
    private var activity: Activity? = null
    private var fragment: Fragment? = null


    fun initialize(fragment: Fragment?, url: String) {
        this.fragment = fragment
        launchUrl(url)
    }

    private val builder = CustomTabsIntent.Builder()
    private val customTabsIntent = builder.build()!!


    private fun launchUrl(url: String) {
        customTabsIntent.intent.data = Uri.parse(url)
        //Open CustomTab with chrome if present otherwise with any other supporting app.
        fragment?.let { fragment ->
            val supportingAppPackage = Util.getInstalledAppPackageSupportingCustomTab(fragment.requireContext())

            supportingAppPackage?.let {
                customTabsIntent.intent.setPackage(it)
                fragment.startActivityForResult(
                    customTabsIntent.intent,
                    CHROME_CUSTOM_TAB_REQUEST_CODE,
                    customTabsIntent.startAnimationBundle
                )
            } ?: // If no package was found, show a Toast message.
            Util.showToast(
                "Please download Google Chrome web browser application.",
                fragment.requireContext()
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