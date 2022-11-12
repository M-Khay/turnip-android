package gg.turnip.android.util

import android.net.ConnectivityManager
import android.net.LinkProperties
import android.os.Build
import androidx.annotation.RequiresApi
import java.net.Inet4Address
import java.net.InetAddress

object Util {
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
}