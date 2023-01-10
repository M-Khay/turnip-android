package gg.turnip.android.util

import gg.turnip.auth.util.Constants
import gg.turnip.auth.util.Prefs

object OnboardingUtils {
    private var hasRetrivedUserName: Boolean = false
    private var hasRetrivedOnboardedState: Boolean = false

    fun saveUserOnboardedState(userOnboarded: Boolean) =
        Prefs.putBoolean(Constants.USER_ONBOARDED, userOnboarded)

    fun saveUserOnboardedName(userName: String) = Prefs.putString(Constants.ENTERED_NAME, userName)

    fun getUserOnboardedNameOnlyOnce(): String? {
        if (hasRetrivedUserName.not()) {
            hasRetrivedUserName = true
            return Prefs.getString(Constants.ENTERED_NAME, "")
        }
        return null
    }


    fun getUserOnboardedName(): String? {
        return Prefs.getString(Constants.ENTERED_NAME, "")
    }

    fun saveUserPhoneNumber(phoneNumber: String) =
        Prefs.putString(Constants.USER_PHONE_NUMER, phoneNumber)

    fun getUserPhoneNumber() = Prefs.getString(Constants.USER_PHONE_NUMER, "")

    fun hasRetrivedUserName() = hasRetrivedUserName

    fun saveUserOnboardedHandle(userHandle: String) =
        Prefs.putString(Constants.ENTERED_HANDLE, userHandle)

    fun getUserOnboardedHandle(userHandle: String) = Prefs.getString(Constants.ENTERED_HANDLE, "")

    fun getHasUserOnboarded()=  Prefs.getBoolean(Constants.USER_ONBOARDED)

    fun clearOnboardingUtils(){
        Prefs.remove(Constants.ACCESS_TOKEN)
        Prefs.remove(Constants.ENTERED_NAME)
        hasRetrivedUserName= false
        hasRetrivedOnboardedState = false

    }


}