package gg.turnip.streamer.utils

object AuthUtils {

    fun isUserTokenPresent() =
        Prefs.contains(Constants.ACCESS_TOKEN) && Prefs.getString(Constants.ACCESS_TOKEN)
            .isNotEmpty()

    fun getAccessToken() = Prefs.getString(Constants.ACCESS_TOKEN)
    fun clearAccessToken() = Prefs.remove(Constants.ACCESS_TOKEN)
}