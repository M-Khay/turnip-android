package gg.turnip.auth.helper

import android.app.Activity
import android.content.pm.PackageManager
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
        //Open CustomTab with chrome if present.
        try {
            customTabsIntent.intent.setPackage("com.android.chrome")
            ActivityCompat.startActivityForResult(
                activity!!,
                customTabsIntent.intent,
                CHROME_CUSTOM_TAB_REQUEST_CODE,
                customTabsIntent.startAnimationBundle
            )
        } catch (e: Exception) {
            val packageResolveInfo = Util.getInstalledAppPackageSupportingCustomTab(activity!!)
            packageResolveInfo?.let {
                customTabsIntent.intent.setPackage(it.activityInfo.packageName)
                ActivityCompat.startActivityForResult(
                    activity!!,
                    customTabsIntent.intent,
                    CHROME_CUSTOM_TAB_REQUEST_CODE,
                    customTabsIntent.startAnimationBundle
                )
            }
            // Show a Toast message.
            Util.showToast(
                "Please download a web browser application like Chrome, Firefox etc...",
                activity!!
            )
        }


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