package gg.turnip.auth.helper

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.browser.customtabs.CustomTabsService
import gg.turnip.auth.util.Constants
import gg.turnip.auth.util.Prefs


object Util {

    fun getInstalledAppPackageSupportingCustomTab(context: Context): String? {
        val pm = context.packageManager
        val activityIntent = Intent()
            .setAction(Intent.ACTION_VIEW)
            .addCategory(Intent.CATEGORY_BROWSABLE)
            .setData(Uri.fromParts("http", "", null))

        val resolvedActivityList =
            pm.queryIntentActivities(activityIntent, PackageManager.MATCH_ALL)
        var otherPackageForCustomTab: String? = null
        var chromePackageForCustomTab: String? = null
        for (info in resolvedActivityList) {
            val serviceIntent = Intent()
            serviceIntent.action = CustomTabsService.ACTION_CUSTOM_TABS_CONNECTION
            serviceIntent.setPackage(info.activityInfo.packageName)
            // Check if this package also resolves the Custom Tabs service.
            if (pm.resolveService(serviceIntent, 0) != null) {
                if (info.activityInfo.packageName == "com.android.chrome")
                    chromePackageForCustomTab = info.activityInfo.packageName
                otherPackageForCustomTab = info.activityInfo.packageName
            }
        }
        return chromePackageForCustomTab ?: otherPackageForCustomTab
    }


    fun showToast(message: String, context: Context) {
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
    }

    private fun getIntentForOnboarding(context: Context): Intent {
        return Intent(context, Class.forName("gg.turnip.android.ui.onBoarding.UserOnBoardingActivity")).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        }
    }

    public fun launchOnboarding(context: Context) {
        if (Prefs.getBoolean(Constants.FEATURE_ZAPS) == true) {
            context.startActivity(getIntentForOnboarding(context))
        }
    }


}

