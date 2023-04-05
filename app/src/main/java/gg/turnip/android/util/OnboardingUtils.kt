package gg.turnip.android.util

import androidx.fragment.app.FragmentManager
import gg.turnip.android.ui.onBoarding.SyncContactListFragment
import gg.turnip.android.ui.onBoarding.dialogbox.MandatorySyncContactsFragment
import gg.turnip.auth.util.AuthUtils
import gg.turnip.auth.util.Constants
import gg.turnip.auth.util.Constants.HAS_SHOWN_CONTACT_SYNC_PAGE
import gg.turnip.auth.util.Prefs

object OnboardingUtils {

    private var hasRetrievedUserName: Boolean = false
    private var hasRetrievedUserHandle: Boolean = false
    private var hasRetrievedOnboardedState: Boolean = false
    private var hasRetrievedUserProfileImage: Boolean = false
    private var hasRetrievedGraduationInfo: Boolean = false
    private var hasRetrievedBirthdayInfo: Boolean = false

    fun saveUserOnboardedState(userOnboarded: Boolean) =
        Prefs.putBoolean(Constants.USER_ONBOARDED, userOnboarded)

    fun getHasUserOnboarded() =
        AuthUtils.isUserTokenPresent() && Prefs.getBoolean(Constants.USER_ONBOARDED, true)
    fun saveUserPhoneNumber(phoneNumber: String) =
        Prefs.putString(Constants.USER_PHONE_NUMER, phoneNumber)

    fun getUserPhoneNumber() = Prefs.getString(Constants.USER_PHONE_NUMER, "")

    fun saveHasVerifiedPhoneNumber() {
        Prefs.putBoolean(Constants.HAS_VERIFIED_PHONE_NUMBER, true)
    }

    fun hasVerifiedPhoneNumber() =
        Prefs.getBoolean(Constants.HAS_VERIFIED_PHONE_NUMBER, false)


    fun saveUserOnboardedName(userName: String) = Prefs.putString(Constants.ENTERED_NAME, userName)

    fun getUserOnboardedNameOnlyOnce(): String? {
        if (hasRetrievedUserName.not()) {
            hasRetrievedUserName = true
            return Prefs.getString(Constants.ENTERED_NAME, "")
        }
        return null
    }

    fun getUserOnboardedName(): String? {
        return Prefs.getString(Constants.ENTERED_NAME, "")
    }

    fun saveUserOnboardedHandle(userHandle: String) =
        Prefs.putString(Constants.ENTERED_HANDLE, userHandle)


    fun getUserOnboardedHandleOnlyOnce(): String? {
        if (hasRetrievedUserHandle.not()) {
            hasRetrievedUserHandle = true
            return Prefs.getString(Constants.ENTERED_HANDLE, "")
        }
        return null
    }

    fun getUserOnboardedHandle(): String? {
        return Prefs.getString(Constants.ENTERED_HANDLE, "")
    }


    fun saveUserAddedProfilePic(profilePic: String) = Prefs.putString(Constants.ADDED_ONBOARDING_PROFILE_PIC, profilePic)

    fun getUserAddedProfilePicOnlyOnce(): String? {
        if (hasRetrievedUserProfileImage.not()) {
            hasRetrievedUserProfileImage = true
            return Prefs.getString(Constants.ADDED_ONBOARDING_PROFILE_PIC, "")
        }
        return null
    }

    fun getUserAddedProfilePic(): String? {
        return Prefs.getString(Constants.ADDED_ONBOARDING_PROFILE_PIC, "")
    }


    fun saveUserAddedGraduationInfo(graduationInfo: String) = Prefs.putString(Constants.ADDED_GRADUATION_INFO, graduationInfo)

    fun getUserAddedGraduationInfoOnlyOnce(): String? {
        if (hasRetrievedGraduationInfo.not()) {
            hasRetrievedGraduationInfo = true
            return Prefs.getString(Constants.ADDED_GRADUATION_INFO, "")
        }
        return null
    }

    fun getUserAddedGraduationInfo(): String? {
        return Prefs.getString(Constants.ADDED_GRADUATION_INFO, "")
    }

    fun saveUserAddedBirthdayInfo(birthdayInfo: String) = Prefs.putString(Constants.ADDED_BIRTHDAY_INFO, birthdayInfo)

    fun getUserAddedBirthdayInfoOnlyOnce(): String? {
        if (hasRetrievedBirthdayInfo.not()) {
            hasRetrievedBirthdayInfo = true
            return Prefs.getString(Constants.ADDED_BIRTHDAY_INFO, "")
        }
        return null
    }

    fun getUserAddedBirthdayInfo(): String? {
        return Prefs.getString(Constants.ADDED_BIRTHDAY_INFO, "")
    }


    fun hasShownContactSyncPage() = Prefs.getBoolean(HAS_SHOWN_CONTACT_SYNC_PAGE, false)

    fun setHasShownContactSyncPage(value: Boolean) {
        Prefs.putBoolean(HAS_SHOWN_CONTACT_SYNC_PAGE, value)
    }


    fun isShowingContactSyncPage(fragmentManager: FragmentManager): Boolean {
        if (fragmentManager.findFragmentByTag(SyncContactListFragment.TAG)?.isVisible == true
            || fragmentManager.findFragmentByTag(SyncContactListFragment.TAG)?.isAdded == true
            || fragmentManager.findFragmentByTag(MandatorySyncContactsFragment.TAG)?.isVisible == true
            || fragmentManager.findFragmentByTag(MandatorySyncContactsFragment.TAG)?.isAdded == true
        ) {
            return true
        }
        return false
    }

    fun clearOnboardingUtils() {
        Prefs.remove(Constants.ACCESS_TOKEN)
        Prefs.remove(Constants.ENTERED_NAME)
        Prefs.remove(Constants.ENTERED_HANDLE)
        Prefs.remove(Constants.ONBOARDING_STAGE)
        Prefs.remove(Constants.HAS_VERIFIED_PHONE_NUMBER)
        hasRetrievedUserName = false
        hasRetrievedOnboardedState = false
    }



}