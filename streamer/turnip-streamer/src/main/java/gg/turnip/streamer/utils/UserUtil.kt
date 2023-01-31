package gg.turnip.streamer.utils

import android.content.Context
import android.telephony.TelephonyManager

object UserUtil {
    val TAG = UserUtil.javaClass.name
    fun getUserCountry(context: Context): String {
        detectNetworkCountry(context)?.let {
            return it
        }

        detectSIMCountry(context)?.let {
            return it
        }

        val userCountryFromFirebase = StreamerRemoteConfig.getString(KEY_USER_COUNTRY)
        userCountryFromFirebase?.let {
            return it
        }
        return "" // return empty string.
    }


    private fun detectSIMCountry(context: Context): String? {
        try {
            val telephonyManager =
                context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
            Log.d(TAG, "detectSIMCountry: ${telephonyManager.simCountryIso}")
            return telephonyManager.simCountryIso
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return null
    }

    private fun detectNetworkCountry(context: Context): String? {
        try {
            val telephonyManager =
                context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
            Log.d(TAG, "detectNetworkCountry: ${telephonyManager.networkCountryIso}")
            return telephonyManager.networkCountryIso
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return null
    }

    // return country flag as Unicode
     fun getCountryFlag(code: String?) = code
        ?.uppercase()
        ?.split("")
        ?.filter { it.isNotBlank() }
        ?.map { it.codePointAt(0) + 0x1F1A5 }
        ?.joinToString("") { String(Character.toChars(it)) }


}

