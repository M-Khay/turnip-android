package gg.turnip.auth.util

object AuthUtils {
    fun isUserTokenPresent() =
        Prefs.contains(Constants.ACCESS_TOKEN) && Prefs.getString(Constants.ACCESS_TOKEN)
            .isNotEmpty()

    fun getAccessToken() = Prefs.getString(Constants.ACCESS_TOKEN)

    fun clearAccessToken() = Prefs.remove(Constants.ACCESS_TOKEN)

    fun saveAccessToken(accessToken: String) = Prefs.putString(Constants.ACCESS_TOKEN,accessToken)

    fun saveUserOnboardedState(userOnboarded: Boolean) = Prefs.putBoolean(Constants.USER_ONBOARDED,userOnboarded)

    fun isUserOnboardedState() = Prefs.getBoolean(Constants.USER_ONBOARDED)

    fun isUserLoggedIn() =
        Prefs.contains(Constants.ACCESS_TOKEN) && Prefs.getString(Constants.ACCESS_TOKEN)
            .isNotEmpty() && Prefs.contains(Constants.PRIMARY_CLUB_TOKEN) && Prefs.getString(
            Constants.PRIMARY_CLUB_TOKEN
        )
            .isNotEmpty()
}