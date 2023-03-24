package gg.turnip.android.util

import androidx.fragment.app.FragmentManager
import gg.turnip.android.ui.onBoarding.SyncContactListFragment
import gg.turnip.android.ui.onBoarding.dialogbox.MandatorySyncContactsFragment
import gg.turnip.android.util.OnboardingUtils.OnboardingStage.*
import gg.turnip.auth.util.AuthUtils
import gg.turnip.auth.util.Constants
import gg.turnip.auth.util.Constants.SHOULD_SHOW_RECOMMENDATION
import gg.turnip.auth.util.Constants.HAS_SHOWN_CONTACT_SYNC_PAGE
import gg.turnip.auth.util.Constants.ONBOARDING_STAGE
import gg.turnip.auth.util.Prefs

object OnboardingUtils {

    private var hasRetrivedUserName: Boolean = false
    private var hasRetrivedUserHandle: Boolean = false
    private var hasRetrivedUserProfileImage: Boolean = false
    private var hasRetrivedOnboardedState: Boolean = false

    fun saveUserOnboardedState(userOnboarded: Boolean) =
        Prefs.putBoolean(Constants.USER_ONBOARDED, userOnboarded)

    fun getHasUserOnboarded() =
        AuthUtils.isUserTokenPresent() && Prefs.getBoolean(Constants.USER_ONBOARDED, true)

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

    fun saveUserOnboardedHandle(userHandle: String) =
        Prefs.putString(Constants.ENTERED_HANDLE, userHandle)


    fun getUserOnboardedHandleOnlyOnce(): String? {
        if (hasRetrivedUserHandle.not()) {
            hasRetrivedUserHandle = true
            return Prefs.getString(Constants.ENTERED_HANDLE, "")
        }
        return null
    }

    fun getUserOnboardedHandle(): String? {
        return Prefs.getString(Constants.ENTERED_HANDLE, "")
    }


    fun saveUserPhoneNumber(phoneNumber: String) =
        Prefs.putString(Constants.USER_PHONE_NUMER, phoneNumber)


    fun getUserPhoneNumber() = Prefs.getString(Constants.USER_PHONE_NUMER, "")

    fun saveHasVerifiedPhoneNumber() {
        Prefs.putBoolean(Constants.HAS_VERIFIED_PHONE_NUMBER, true)
    }

    fun hasVerifiedPhoneNumber() =
        Prefs.getBoolean(Constants.HAS_VERIFIED_PHONE_NUMBER, false)


    fun clearOnboardingUtils() {
        Prefs.remove(Constants.ACCESS_TOKEN)
        Prefs.remove(Constants.ENTERED_NAME)
        Prefs.remove(Constants.ENTERED_HANDLE)
        Prefs.remove(Constants.ONBOARDING_STAGE)
        Prefs.remove(Constants.HAS_VERIFIED_PHONE_NUMBER)
        hasRetrivedUserName = false
        hasRetrivedOnboardedState = false
    }

    fun doesUserNeedsOnboarding() {
        // 1. When there is not access token.
        // 2. when user_onboarded flag is not true.
        //
    }


    fun saveUserOnboardingStage(onboardingStage: OnboardingStage) {
        Prefs.putString(ONBOARDING_STAGE, onboardingStage.value)
    }

    fun getOnboardingStage(): OnboardingStage {
        val onboardingStage = Prefs.getString(ONBOARDING_STAGE)
        return when (onboardingStage) {
            ENTER_USER_NAME.value -> {
                ENTER_USER_NAME
            }
            ENTER_USER_HANDLE.value -> {
                ENTER_USER_HANDLE
            }
            ADD_PROFILE_PICTURE.value -> {
                ADD_PROFILE_PICTURE
            }
            SYNC_CONTACTS.value -> {
                SYNC_CONTACTS
            }
            else -> {
                ENTER_USER_NAME
            }
        }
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


    enum class OnboardingStage(val value: String) {
        ENTER_USER_NAME("enter_user_name"),
        ENTER_USER_HANDLE("enter_user_handle"),
        ADD_PROFILE_PICTURE("add_profile_picture"),
        SYNC_CONTACTS("sync_contacts")
    }

}