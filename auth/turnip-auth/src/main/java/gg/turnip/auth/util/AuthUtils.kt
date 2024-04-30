package gg.turnip.auth.util

import android.util.Log

object AuthUtils {
    fun isUserTokenPresent() : Boolean=
        Prefs.contains(Constants.ACCESS_TOKEN) && Prefs.getString(Constants.ACCESS_TOKEN)
            .isNotEmpty()

    fun getAccessToken() = Prefs.getString(Constants.ACCESS_TOKEN)

    fun clearAccessToken() {
        Log.d(TAG, "clearAccessToken: ")
        Prefs.remove(Constants.ACCESS_TOKEN)
        Prefs.remove(Constants.PRIMARY_CLUB_TOKEN)
    }

    fun saveAccessToken(accessToken: String) {
        Log.d(TAG, "saveAccessToken: $accessToken")
        Prefs.putStringSynchronously(Constants.ACCESS_TOKEN,accessToken)
    }


    fun isUserLoggedIn() =
        Prefs.contains(Constants.ACCESS_TOKEN) && Prefs.getString(Constants.ACCESS_TOKEN)
            .isNotEmpty() && Prefs.contains(Constants.PRIMARY_CLUB_TOKEN) && Prefs.getString(
            Constants.PRIMARY_CLUB_TOKEN
        )
            .isNotEmpty()
}