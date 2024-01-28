package gg.turnip.auth.util

import android.Manifest
import android.app.Activity
import android.app.AlarmManager
import android.content.Context
import android.os.Build
import android.telephony.TelephonyManager
import android.util.Log
import androidx.annotation.Keep
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import com.turnipstyle.dialog.ExactAlarmPermissionDialogFragment
import gg.turnip.auth.network.data.UserInterestObject
import gg.turnip.auth.util.Constants.FEATURE_ZAPS
import gg.turnip.auth.util.Constants.HAS_SHOWN_ZAP_INTRODUCTION_PAGE
import gg.turnip.auth.util.Constants.USER_SELECTED_INTEREST_LIST
import gg.turnip.auth.util.UserUtil.ContactListSharingPreference.MANDATORY
import gg.turnip.auth.util.UserUtil.ContactListSharingPreference.OPTIONAL
import gg.turnip.auth.util.UserUtil.ContactListSharingPreference.SYNCED
import gg.turnip.permission.handler.TurnipPermissionApi
import gg.turnip.platform.TurnipPlatformApiImpl

object UserUtil {
    val TAG = UserUtil.javaClass.name

    val USER_DAFULT_COUNTRY_NAME_CODE = "IN"
    val USER_DAFULT_COUNTRY_PHONE_CODE = 91
    fun getUserCountry(context: Context): String {
        return getUserCountryNameCode()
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

    fun hasZapFeatureFlagEnabled() =
        Prefs.getBoolean(Constants.FEATURE_ZAPS, false)


    fun hasRoomFeatureFlagEnabled() = Prefs.getBoolean(Constants.FEATURE_ROOMS, false)

    fun saveUserContactListSharingPreference(value: String) =
        Prefs.putString(Constants.HAS_SYNCED_CONTACT_LIST, value)


    fun getUserContactListSharingPreference(): ContactListSharingPreference {
        return when (Prefs.getString(Constants.HAS_SYNCED_CONTACT_LIST, OPTIONAL.value)) {
            MANDATORY.value -> {
                MANDATORY
            }
            OPTIONAL.value -> {
                OPTIONAL
            }
            SYNCED.value -> {
                SYNCED
            }
            else -> {
                OPTIONAL
            }
        }
    }

    fun hasUserSyncedContactList(): Boolean {
        return Prefs.getString(Constants.HAS_SYNCED_CONTACT_LIST, OPTIONAL.value) == SYNCED.value
    }

    fun shouldShowRecommendation(): Boolean {
        val clubId = AuthPrefsUtil.getPrimaryClubId()
        return Prefs.getBoolean(
            Constants.SHOULD_SHOW_RECOMMENDATION + clubId, false
        ) && hasZapFeatureFlagEnabled()
    }


    fun setShouldShowRecommendations(value: Boolean, clubId: String) {
        Prefs.putBoolean(Constants.SHOULD_SHOW_RECOMMENDATION + clubId, value)
    }

    fun shouldShowAddBestie(): Boolean {
        val clubId = AuthPrefsUtil.getPrimaryClubId()
        return Prefs.getBoolean(
            Constants.HAVE_MARKED_BESTIE + clubId , false
        ).not()   && hasZapFeatureFlagEnabled()
    }

    fun setHaveMarkedBestie(value: Boolean,clubId: String ) {
        Prefs.putBoolean(Constants.HAVE_MARKED_BESTIE + clubId, value)
    }

    fun setCanInvitePeople(value: Boolean,clubId: String ) {
        Log.d("canInvitePeople", "$value clubId: $clubId")
        Prefs.putBoolean(Constants.CAN_INVITE_PEOPLE + clubId, value)
    }

    fun shouldShowInvitePeopleIcon(): Boolean {
        val clubId = AuthPrefsUtil.getPrimaryClubId()
        return Prefs.getBoolean(
            Constants.CAN_INVITE_PEOPLE + clubId , false
        )
    }

    fun shouldShowEnterBirthdayPage(clubId: String): Boolean {
        return Prefs.getBoolean(
            Constants.SHOULD_SHOW_BIRTHDATE_PAGE + clubId, false
        )
    }

    fun setShouldShowBirthdayPage( clubId: String,value: Boolean ) {
        Prefs.putBoolean(Constants.SHOULD_SHOW_BIRTHDATE_PAGE + clubId, value)
    }

    fun shouldShowEnterInstitutePage(): Boolean {
        return Prefs.getBoolean(
            Constants.SHOULD_SHOW_ADD_INSTITUTE_PAGE, false
        )
    }

    fun setShouldShowEnterInstitutePage(value: Boolean) {
        Prefs.putBoolean(Constants.SHOULD_SHOW_ADD_INSTITUTE_PAGE, value)
    }


    fun setHasShownPNPermissionPage(value: Boolean) {
        Prefs.putBoolean(Constants.HAS_SHOWN_PN_PERMISSION_PAGE, value)
    }

    fun hasShownPNPermissionPage(): Boolean {
        return Prefs.getBoolean(Constants.HAS_SHOWN_PN_PERMISSION_PAGE)
    }

    fun shouldShowPnPermissionPage(homeActivity: Activity): Boolean {
        return (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && hasShownPNPermissionPage().not()
                && hasPnPermissionGranted(homeActivity).not() &&
                hasZapFeatureFlagEnabled()
                )
    }

    @Keep
    enum class ContactListSharingPreference(val value: String) {
        MANDATORY("mandatory"),
        SYNCED("synced"),
        OPTIONAL("optional");

        companion object {

            fun getUserContactListSharingPreference(contactList: String): ContactListSharingPreference {
                return when (contactList) {
                    MANDATORY.value -> {
                        MANDATORY
                    }
                    OPTIONAL.value -> {
                        OPTIONAL
                    }
                    SYNCED.value -> {
                        SYNCED
                    }
                    else -> {
                        OPTIONAL
                    }
                }
            }
        }
    }


    fun saveUserCountryPhoneCode(userCountryCode: Int) {
        try {
            Prefs.putInt(Constants.USER_COUNTRY_PHONE_CODE, userCountryCode)
        } catch (npe: java.lang.NumberFormatException) {
            // in case of any exception save default country as India.
            Prefs.putInt(Constants.USER_COUNTRY_PHONE_CODE, 91)

        }
    }

    fun saveUserCountryNameCode(userCountryNameCode: String) {
        Prefs.putString(Constants.USER_COUNTRY_NAME_CODE, userCountryNameCode)

    }

    fun getUserCountryPhoneCode(): Int {
        return Prefs.getInt(Constants.USER_COUNTRY_PHONE_CODE, 91)
    }

    fun getUserCountryNameCode(): String {
        return Prefs.getString(Constants.USER_COUNTRY_NAME_CODE, USER_DAFULT_COUNTRY_NAME_CODE)
            ?: USER_DAFULT_COUNTRY_NAME_CODE
    }


    fun hasPnPermissionGranted(context: Context): Boolean {
        return TurnipPlatformApiImpl.getApp().getAPI(TurnipPermissionApi::class.java)
            ?.hasPermissionsGranted(context, listOf(Manifest.permission.POST_NOTIFICATIONS))
            ?: false

    }

    fun hasPnPermissionPermanentlyDenied(fragment: Fragment): Boolean {
        return TurnipPlatformApiImpl.getApp().getAPI(TurnipPermissionApi::class.java)
            ?.isPermissionPermanentlyDenied(fragment, Manifest.permission.POST_NOTIFICATIONS)
            ?: false

    }

    fun saveUserInterestList(clubId: String, interestList: List<UserInterestObject>){
        val userSelectedInterestList= mutableListOf<String>()
        interestList.forEach {
            userSelectedInterestList.add(it._id)
        }
        Prefs.putStringSet(USER_SELECTED_INTEREST_LIST+clubId,userSelectedInterestList.toSet())
    }

    fun getUserSelectedInterestList(clubId: String):Set<String>?{
        return Prefs.getStringSet(USER_SELECTED_INTEREST_LIST+clubId, emptySet())
    }

    fun checkExactAlarmPermissionGranted(context: FragmentActivity): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager =
                ContextCompat.getSystemService(context, AlarmManager::class.java)
            if (alarmManager?.canScheduleExactAlarms() == false) {
                if (Prefs.getBoolean(FEATURE_ZAPS).not() ||  Prefs.getBoolean(HAS_SHOWN_ZAP_INTRODUCTION_PAGE)) {
                    ExactAlarmPermissionDialogFragment().show(
                        context.supportFragmentManager,
                        "ExactAlarmPermission"
                    )
                }
                return false
            }
        }
        return true
    }

}

