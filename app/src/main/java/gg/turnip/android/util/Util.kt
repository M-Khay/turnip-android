package gg.turnip.android.util

import android.app.Activity
import android.content.Context
import android.net.ConnectivityManager
import android.net.LinkProperties
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.core.os.ConfigurationCompat
import com.appsflyer.deeplink.DeepLinkResult
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.android.R
import gg.turnip.auth.util.Prefs
import gg.turnip.streamer.utils.Constants
import java.net.Inet4Address
import java.net.InetAddress
import java.util.Locale

object Util {

    var openLink : String? = null

    @RequiresApi(Build.VERSION_CODES.M)
    fun getDeviceIpAddress(connectivityManager: ConnectivityManager): String? {
        val linkProperties: LinkProperties? =
            connectivityManager.getLinkProperties(connectivityManager.getActiveNetwork())
        var inetAddress: InetAddress
        linkProperties?.let {
            for (linkAddress in linkProperties.linkAddresses) {
                inetAddress = linkAddress.address
                if (inetAddress is Inet4Address
                    && !inetAddress.isLoopbackAddress
                    && inetAddress.isSiteLocalAddress
                ) {
                    return inetAddress.hostAddress
                }
            }
        }
        return null
    }

    fun chooseRandomColor(context: Context, name : String?) : Int {
        val array = arrayOf( R.color.purple_2,
            R.color.turnipSkyBlue,
            R.color.new_zap_orange,
            R.color.new_zap_purple,
            R.color.new_zap_green)

        return context.resources.getColor(array[(name?.length ?: 0) % array.size])
    }

    fun getDeepLinkValue(deepLinkResult: DeepLinkResult) : String?=
        deepLinkResult.deepLink.getStringValue("deep_link_sub1") ?: deepLinkResult.deepLink.getStringValue("deep_link_value")



}