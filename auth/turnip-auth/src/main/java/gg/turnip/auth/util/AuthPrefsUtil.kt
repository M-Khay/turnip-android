package gg.turnip.auth.util

import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonObject
import gg.turnip.auth.network.data.MyClubInfo
import gg.turnip.auth.util.AuthUtils.getAccessToken
import gg.turnip.auth.util.Constants.AI_SUBSCRIBED
import gg.turnip.auth.util.Constants.AI_SUBSCRIBED_TIER
import gg.turnip.auth.util.Constants.OWNED_CLUB_LIST
import gg.turnip.auth.util.Constants.PRIMARY_CLUB
import gg.turnip.auth.util.Constants.PRIMARY_CLUB_HANDLE
import gg.turnip.auth.util.Constants.PRIMARY_CLUB_NAME
import gg.turnip.auth.util.Constants.PRIMARY_CLUB_THUMBNAIL
import gg.turnip.auth.util.Constants.PRIMARY_CLUB_TOKEN
import gg.turnip.auth.util.Constants.USER_PHONE_NUMER
import java.lang.reflect.Type

const val TAG = "RoomPrefsUtil"

object AuthPrefsUtil {

    fun getUID(): Int = Prefs.getInt(Constants.ROOM_AGORA_UID)
    fun getUserId(): String = Prefs.getString(Constants.USER_ID, "") ?: ""
    fun setUserId(userId:String) = Prefs.putString(Constants.USER_ID, userId)
    @Deprecated("Use V2 method getPrimaryClubId")
    fun getProfileId(): String = Prefs.getString(PRIMARY_CLUB_TOKEN, "") ?: ""
    fun getUserToken(): String = getAccessToken()

    //profile v2
    fun getPrimaryClubId(): String = Prefs.getString(PRIMARY_CLUB)
    fun getPrimaryClubName(): String = Prefs.getString(PRIMARY_CLUB_NAME)
    fun getPrimaryClubIcon(): String = Prefs.getString(PRIMARY_CLUB_THUMBNAIL)

    fun saveClubsList(ownedClubList: List<MyClubInfo>) {
        Prefs.putString(OWNED_CLUB_LIST, Gson().toJson(ownedClubList))
    }

    fun getClubsList(): List<MyClubInfo> {
        try {
            val clubList = Prefs.getString(OWNED_CLUB_LIST)
            val listType: Type =
                object : com.google.gson.reflect.TypeToken<List<MyClubInfo>>() {}.type
            return Gson().fromJson(clubList, listType)
        } catch (e: Exception) {
            Log.d(TAG, "getClubsList: ${e.localizedMessage}")
        }

        return emptyList()
    }

    fun getPrimaryClubInfo():MyClubInfo?{
        val clubList = getClubsList()
        val primaryClubId = getPrimaryClubId()
        clubList.forEach {
            if(it._id == primaryClubId){
                return it
            }
        }

        return null
    }

    fun getPrimaryClubInviteLink():String?{
        val myClubInfo = getPrimaryClubInfo()
        return  myClubInfo?.profileShareLink+"?c=10"
    }
    fun removePrimaryClub() {
        Prefs.remove(PRIMARY_CLUB)
    }

    fun savePrimaryClub(info: MyClubInfo) {
        Log.d(TAG, "savePrimaryClub: $info")
        Prefs.putString(PRIMARY_CLUB, info._id)
        Prefs.putString(PRIMARY_CLUB_NAME, info.name)
        Prefs.putString(PRIMARY_CLUB_HANDLE, info.username)
        Prefs.putString(PRIMARY_CLUB_THUMBNAIL, info.thumbnailUrl)
        Prefs.putString(PRIMARY_CLUB_TOKEN, info.clubToken ?: "")
        Prefs.putInt(Constants.ROOM_AGORA_UID, info.agoraUid)
        setIsPrimaryClubAiSubscribed(info.aiSubscribed?: false)
        setSubscriptionTier(info.aiPlanDetails)

        if (info.aiPlanDetails == null)  {
            Prefs.remove(Constants.AI_PLAN_DETAILS)
        } else {
            Prefs.putString(Constants.AI_PLAN_DETAILS,Gson().toJson(info.aiPlanDetails))
        }
    }

    fun isPrimaryClubAiSubscribed() : Boolean = Prefs.getBoolean(AI_SUBSCRIBED)

    fun updateClubInfo(name: String, thumbnailUrl: String, clubToken: String?) {
        Prefs.putString(PRIMARY_CLUB_NAME, name)
        Prefs.putString(PRIMARY_CLUB_THUMBNAIL, thumbnailUrl)
        clubToken?.let {
            Prefs.putString(PRIMARY_CLUB_TOKEN, it)
        }
    }

    fun isUserTokenPresent() =
        getAccessToken().isNotEmpty()

    fun getPhoneNumber(): String {
        return Prefs.getString(USER_PHONE_NUMER)
    }

    fun setIsPrimaryClubAiSubscribed(b: Boolean) {
        Log.d(TAG, "setIsPrimaryClubAiSubscribed: $b")
        Prefs.putBoolean(AI_SUBSCRIBED,b)
    }

    private fun setSubscriptionTier(data: JsonObject?) {
        try {
            Prefs.putString(AI_SUBSCRIBED_TIER,data!!.get("recurrence").asString)
        } catch (e : Exception) {
            Log.d(TAG, "setSubscriptionTier: empty")
            Prefs.putString(AI_SUBSCRIBED_TIER,"")
        }
    }

    fun getSubscriptionTier() : String = Prefs.getString(AI_SUBSCRIBED_TIER)
    fun getPrimaryClubToken(): String = Prefs.getString(PRIMARY_CLUB_TOKEN)

}