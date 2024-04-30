package gg.turnip.android.util

import android.app.Activity
import androidx.fragment.app.FragmentManager
import com.google.gson.Gson
import gg.turnip.android.ui.home.HomeViewModel
import gg.turnip.android.ui.onBoarding.AddBirthdayFragment
import gg.turnip.android.ui.onBoarding.contact_sync.SyncContactListFragment
import gg.turnip.android.ui.onBoarding.dialogbox.MandatorySyncContactsFragment
import gg.turnip.android.util.OnboardingUtils.OnboardingStage.ADD_PROFILE_PICTURE
import gg.turnip.auth.network.data.GraduationInfo
import gg.turnip.auth.util.AuthUtils
import gg.turnip.auth.util.Constants
import gg.turnip.auth.util.Constants.HAS_SHOWN_CONTACT_SYNC_PAGE
import gg.turnip.auth.util.Prefs
import gg.turnip.auth.util.UserUtil
import java.util.Date

object OnboardingUtils {

    private var hasRetrievedUserName: Boolean = false
    private var hasRetrievedUserHandle: Boolean = false
    private var hasRetrievedOnboardedState: Boolean = false
    private var hasRetrievedUserProfileImage: Boolean = false
    private var hasRetrievedGraduationInfo: Boolean = false
    private var hasRetrievedBirthdayInfo: Boolean = false

    fun saveUserOnboardedState(userOnboarded: Boolean) =
        Prefs.putBoolean(Constants.USER_ONBOARDED, userOnboarded)

    fun getHasUserOnboarded() = AuthUtils.isUserTokenPresent() && Prefs.getBoolean(Constants.USER_ONBOARDED, true)

    fun isOnboardingStepPending(activity: Activity, homeViewModel: HomeViewModel) : Boolean = /*Prefs.getBoolean(Constants.FEATURE_ZAPS) &&*/ (shouldShowZapIntroductionFragment(homeViewModel)
            || UserUtil.shouldShowPnPermissionPage(activity) || UserUtil.shouldShowRecommendation()) ||
            (Prefs.getString(Constants.HAS_SYNCED_CONTACT_LIST, UserUtil.ContactListSharingPreference.SYNCED.value) != UserUtil.ContactListSharingPreference.SYNCED.value && hasShownContactSyncPage().not())

    fun saveUserPhoneNumber(phoneNumber: String) =
        Prefs.putString(Constants.USER_PHONE_NUMER, phoneNumber)

    fun getUserPhoneNumber() = Prefs.getString(Constants.USER_PHONE_NUMER, "")

    fun saveHasVerifiedPhoneNumber() {
        Prefs.putBoolean(Constants.HAS_VERIFIED_PHONE_NUMBER, true)
    }

    fun saveGenderUpdated(updated : String) {
        Prefs.putString(Constants.HAS_UPDATED_GENDER,updated)
    }

    fun isGenderUpdated() : String = Prefs.getString(Constants.HAS_UPDATED_GENDER)

    fun hasVerifiedPhoneNumber() = AuthUtils.isUserTokenPresent() &&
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


  
    fun getUserAddedProfilePicOnlyOnce(): String? {
        if (hasRetrievedUserProfileImage.not()) {
            hasRetrievedUserProfileImage = true
            return Prefs.getString(Constants.ADDED_ONBOARDING_PROFILE_PIC_LOCAL_URI, "")
        }
        return null
    }
    
    fun getUserAddedProfilePicLocalUri(): String? {
        return Prefs.getString(Constants.ADDED_ONBOARDING_PROFILE_PIC_LOCAL_URI, "")
    }
    fun saveUserAddedProfilePicLocalUri(profilePic: String) =
        Prefs.putString(Constants.ADDED_ONBOARDING_PROFILE_PIC_LOCAL_URI, profilePic)
    
     fun getUserAddedProfilePicUrl(): String {
        return Prefs.getString(Constants.ADDED_ONBOARDING_PROFILE_PIC_URL, "")?:"error: unable to get profile pic url"
    }
    fun saveUserAddedProfilePicUrl(profilePic: String) =
        Prefs.putString(Constants.ADDED_ONBOARDING_PROFILE_PIC_URL, profilePic)
    
  


    fun saveUserAddedGraduationInfo(graduationInfo: GraduationInfo?) {
        val gson = Gson()
        val json = gson.toJson(graduationInfo)
        Prefs.putString(Constants.ADDED_GRADUATION_INFO, json)
    }

    fun clearUserAddedGraduationInfo() {
        Prefs.edit().remove(Constants.ADDED_GRADUATION_INFO).apply()
    }


    fun getUserAddedGraduationInfoOnlyOnce(): GraduationInfo? {
        if (hasRetrievedGraduationInfo.not()) {
            hasRetrievedGraduationInfo = true
            val gson = Gson()
            val json: String? = Prefs.getString(Constants.ADDED_GRADUATION_INFO, "")
            return gson.fromJson(json, GraduationInfo::class.java)
        }
        return null
    }

    fun getUserAddedGraduationInfo(): GraduationInfo? {
        val gson = Gson()
        val json: String? = Prefs.getString(Constants.ADDED_GRADUATION_INFO, "")
        return gson.fromJson(json, GraduationInfo::class.java)
    }

    fun saveUserAddedBirthdayInfo(birthdate: Long) {
        Prefs.putLong(Constants.ADDED_BIRTHDAY_INFO, birthdate)
    }

    fun getUserAddedBirthdayInfoOnlyOnce(): Date? {
        if (hasRetrievedBirthdayInfo.not()) {
            hasRetrievedBirthdayInfo = true
            val birthdate = Prefs.getLong(Constants.ADDED_BIRTHDAY_INFO, 0L)
            if (birthdate != 0L) {
                return Date((birthdate / 1000) * 1000L)
            }
            return null
        }
        return null
    }

    fun getUserAddedBirthdayInfo(): Long? {
        return Prefs.getLong(Constants.ADDED_BIRTHDAY_INFO, 0L)
    }


    fun hasShownContactSyncPage() = Prefs.getBoolean(HAS_SHOWN_CONTACT_SYNC_PAGE, false)

    fun setHasShownContactSyncPage(value: Boolean) {
        Prefs.putBoolean(HAS_SHOWN_CONTACT_SYNC_PAGE, value)
    }



    fun shouldShowZapIntroductionFragment(homeViewModel: HomeViewModel): Boolean {
        return (hasShowZapIntroductionFragment().not()
                && UserUtil.hasZapFeatureFlagEnabled() && homeViewModel.outputFile.exists()
                )
    }

    fun hasShowZapIntroductionFragment():Boolean{
        return Prefs.getBoolean(Constants.HAS_SHOWN_ZAP_INTRODUCTION_PAGE,false)

    }

    fun setHasShownZapIntroductionFragment(value: Boolean){
         Prefs.putBoolean(Constants.HAS_SHOWN_ZAP_INTRODUCTION_PAGE,value)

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

    fun isShowingBirthdatePage(fragmentManager: FragmentManager): Boolean {
        if (fragmentManager.findFragmentByTag(AddBirthdayFragment.TAG)?.isVisible == true
            || fragmentManager.findFragmentByTag(AddBirthdayFragment.TAG)?.isAdded == true
        ) {
            return true
        }
        return false
    }

    fun saveUserOnboardingStage(onboardingStage: OnboardingStage) {
        Prefs.putString(Constants.ONBOARDING_STAGE, onboardingStage.value)
    }


    fun getOnboardingStage(): OnboardingStage {
        val onboardingStage = Prefs.getString(Constants.ONBOARDING_STAGE)
        return when (onboardingStage) {
            OnboardingStage.ENTER_USER_NAME.value -> {
                OnboardingStage.ENTER_USER_NAME
            }
            OnboardingStage.ENTER_USER_HANDLE.value -> {
                OnboardingStage.ENTER_USER_HANDLE
            }
            ADD_PROFILE_PICTURE.value -> {
                ADD_PROFILE_PICTURE
            }
            OnboardingStage.SYNC_CONTACTS.value -> {
                OnboardingStage.SYNC_CONTACTS
            }
            else -> {
                OnboardingStage.ENTER_USER_NAME
            }
        }
    }

    fun clearOnboardingUtils() {
        AuthUtils.clearAccessToken()
        Prefs.remove(Constants.ENTERED_NAME)
        Prefs.remove(Constants.ENTERED_HANDLE)
        Prefs.remove(Constants.ADDED_ONBOARDING_PROFILE_PIC_LOCAL_URI)
        Prefs.remove(Constants.ONBOARDING_STAGE)
        Prefs.remove(Constants.HAS_VERIFIED_PHONE_NUMBER)
        Prefs.remove(Constants.ADDED_BIRTHDAY_INFO)
        Prefs.remove(Constants.ADDED_GRADUATION_INFO)
        Prefs.remove(Constants.HAS_SHOWN_ZAP_INTRODUCTION_PAGE)
        Prefs.remove(Constants.HAS_SHOWN_CONTACT_SYNC_PAGE)
        hasRetrievedUserName = false
        hasRetrievedOnboardedState = false
    }

    enum class OnboardingStage(val value: String) {
        ENTER_PHONE_NUMBER("enter_phone_number"),
        ENTER_USER_NAME("enter_user_name"),
        ENTER_USER_HANDLE("enter_user_handle"),
        ADD_PROFILE_PICTURE("add_profile_picture"),
        SYNC_CONTACTS("sync_contacts"),
        ADD_BIRTHDATE("add_birthdate"),
        ADD_INSTITUTION("add_institution")
    }


}