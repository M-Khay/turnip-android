package gg.turnip.android.ui

import android.content.Intent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.rooms.network.remote.data.MeData
import com.rooms.network.remote.data.MeResponse
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.android.ui.home.HomeActivity
import gg.turnip.android.ui.home.HomeViewModel
import gg.turnip.android.util.AppRemoteConfigHelper
import gg.turnip.android.util.KEY_TURNIP_INTRO_VIDEO
import gg.turnip.auth.helper.activity.SignInActivity
import gg.turnip.auth.helper.activity.SignInActivity.Companion.CREATE_ACCOUNT_IF_NOT_EXIST
import gg.turnip.auth.network.data.Institute
import gg.turnip.auth.network.data.MyClubInfo
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.auth.util.AuthUtils
import gg.turnip.auth.util.Constants.FEATURE_REGISTRATION
import gg.turnip.auth.util.Constants.FEATURE_ROOMS
import gg.turnip.auth.util.Constants.FEATURE_STREAMER
import gg.turnip.auth.util.Constants.FEATURE_ZAPS
import gg.turnip.auth.util.Prefs
import gg.turnip.auth.util.UserUtil
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.streamer.ui.streamSetup.gameSelect.FeatureFlags
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Constants.OPT_IN_ZAP
import gg.turnip.streamer.utils.Log

open class BaseLoginActivity : AppCompatActivity() {
    val viewModel: HomeViewModel by  viewModels()

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            SignInActivity.RC_SIGN_IN -> {
                val token = data?.getStringExtra(SignInActivity.ACCESS_TOKEN)
                token?.let {
                    val type = data.getStringExtra("type")
                    val createAccountIfNotExist =
                        data.getBooleanExtra(CREATE_ACCOUNT_IF_NOT_EXIST, true)
                    if (type == SignInActivity.GOOGLE_SIGN_IN) {
                        onGoogleAccessToken(it, createAccountIfNotExist)
                    } else if (type == SignInActivity.FB_SIGN_IN) {
                        onFBAccessToken(it, createAccountIfNotExist)
                    }
                }
            }
        }
    }

    private fun onFBAccessToken(token: String, createAccountIfNotExist: Boolean = true) {
        viewModel.syncFBAccessToken(token, createAccountIfNotExist, this)
    }

    private fun onGoogleAccessToken(token: String, createAccountIfNotExist: Boolean = true) {
        viewModel.syncGoogleAccessToken(token, createAccountIfNotExist, this)
    }


    fun saveMeResponse(meResponse: MeResponse) {
        storeUserDataToPreference(meResponse.data)
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.loginWithFirebaseApp(meResponse.data.firebaseToken)
        Prefs.putString(
            Constants.STREAMING_ACCOUNTS,
            Gson().toJson(meResponse.data.streamingAccounts)
        )
    }

    private fun storeUserDataToPreference(userData: MeData) {
        val userId = userData._id ?: ""
        AuthUtils.saveAccessToken(userData.accessToken)
        Prefs.putString(Constants.USER_ID, userId)
        Prefs.putString(Constants.FIRST_NAME, userData.firstName ?: "")
        Prefs.putString(Constants.LAST_NAME, userData.lastName ?: "")
        Prefs.putString(Constants.USER_NAME, (userData.firstName + " " + userData.lastName))
        Prefs.putString(Constants.PROFILE_PIC, userData.profilePicUrl ?: "")
        Prefs.putString(Constants.EMAIL, userData.email ?: "")
        Prefs.putBoolean(Constants.NEW_USER, userData.newUser)
        Prefs.putString(Constants.FIREBASE_AUTH, userData.firebaseToken)
        Prefs.putString(Constants.APP_HEADER_TEXT, userData.appHeaderText ?: "")
        Prefs.putString(Constants.APP_ICON_URL, userData.appIconUrl ?: "")
        Prefs.putString(gg.turnip.auth.util.Constants.USER_PHONE_NUMER, userData.phoneNumber ?: "")

        storeKYCData(userData)
        saveFeatureFlags(userData.featureFlags)
        saveContactListSyncInfo(userData.contactList)
        setHaveMarkedBestie(userData.clubs)
        setCanInvitePeople(userData.clubs)
        AuthPrefsUtil.saveClubsList(userData.clubs)
        saveShouldShowRecommendation(userData.clubs)
        saveShouldShowAddBirthday(userData.clubs)
        saveUserInterestList(userData.clubs)
        // by default use first club in list as primary club.
        if (AuthPrefsUtil.getPrimaryClubId().isEmpty()) {
            AuthPrefsUtil.savePrimaryClub(userData.clubs[0])
            TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                ?.setUserId(userId)
            TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                ?.setCustomKey(
                    Pair(Constants.FIRST_NAME, userData.firstName ?: "")
                )
            TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                ?.setCustomKey(
                    Pair(Constants.LAST_NAME, userData.lastName ?: "")
                )
            TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                ?.setCustomKey(
                    Pair(Constants.EMAIL, userData.email ?: "")
                )
        } else {
            val primaryClub = AuthPrefsUtil.getPrimaryClubId()
            userData.clubs.firstOrNull {it._id == primaryClub}?.let {
                AuthPrefsUtil.savePrimaryClub(it)
            }
        }
    }

    private fun setHaveMarkedBestie(userData: List<MyClubInfo>) {
        userData.forEach {
            UserUtil.setHaveMarkedBestie(it.markedBesties ?: false, it._id)
        }
    }

   private fun setCanInvitePeople(userData: List<MyClubInfo>) {
        userData.forEach {
            UserUtil.setCanInvitePeople(it.canInvitePeople ?: false, it._id)
        }
    }

    private fun saveContactListSyncInfo(contactList: String?) {
        // default value for contact list sharing preference is OPTIONAL
        UserUtil.saveUserContactListSharingPreference(
            contactList ?: UserUtil.ContactListSharingPreference.OPTIONAL.value
        )
    }

    private fun saveShouldShowRecommendation(userData: List<MyClubInfo>) {
        userData.forEach {
            UserUtil.setShouldShowRecommendations(it.shouldShowRecommendedProfiles ?: false, it._id)
        }
    }
  private fun saveUserInterestList(userData: List<MyClubInfo>) {
        userData.forEach {
            UserUtil.saveUserInterestList(it._id,it.topics?: emptyList())
        }
    }

    private fun saveShouldShowAddBirthday(userData: List<MyClubInfo>) {
        userData.forEach {
            if (it.birthDate.isNullOrEmpty()) {
                UserUtil.setShouldShowBirthdayPage(
                    it._id,
                    true
                )
            } else {
                UserUtil.setShouldShowBirthdayPage(
                    it._id,
                    false
                )
            }
        }

    }

    private fun saveShouldShowAddInstitute(institute: Institute?) {
        if (institute?.instituteId.isNullOrEmpty()) {
            UserUtil.setShouldShowEnterInstitutePage(
                true
            )
        } else {
            UserUtil.setShouldShowEnterInstitutePage(
                false
            )
        }
    }


    fun saveFeatureFlags(featureFlags: FeatureFlags?) {
        Prefs.putBoolean(
            FEATURE_REGISTRATION,
            featureFlags?.registration ?: false
        )
        Prefs.putBoolean(
            FEATURE_ZAPS,
            featureFlags?.zaps ?: false
        )
        Prefs.putBoolean(
            FEATURE_ROOMS,
            featureFlags?.rooms ?: false
        )
        Prefs.putBoolean(
            FEATURE_STREAMER,
            featureFlags?.stream ?: false
        )

        if (featureFlags?.zaps == true) {
            Prefs.putBoolean(OPT_IN_ZAP,true)
            AnalyticsApiImpl.optInMixpanel(true, this)
        } else {
            AnalyticsApiImpl.optInMixpanel(false, this)
            Prefs.putBoolean(OPT_IN_ZAP,false)
        }
    }

    private fun storeKYCData(userData: MeData) {
        try {
            Prefs.putString(Constants.KYC_STATUS, userData.kycStatus ?: "")
            val kycDetails = Gson().toJson(userData.kycDetails)
            Prefs.putString(Constants.KYC_DETAILS, kycDetails)
        } catch (e: Exception) {
            Log.e(HomeActivity.TAG, "storeKYCData: ", e)
        }
    }


    fun startIntroVideoDownload() {
        val onboardingVideoUrl =
                AppRemoteConfigHelper.getString(KEY_TURNIP_INTRO_VIDEO)
//
        viewModel.downloadIntroVideo(
            this,
            onboardingVideoUrl?:""
        )
    }

}