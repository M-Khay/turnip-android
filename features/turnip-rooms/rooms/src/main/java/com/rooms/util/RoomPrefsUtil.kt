package com.rooms.util

import android.util.Log
import androidx.annotation.Keep
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.rooms.network.data.roomhome.Club
import com.rooms.util.Constants.OWNED_CLUB_LIST
import gg.turnip.streamer.utils.AuthUtils
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Constants.PRIMARY_CLUB
import gg.turnip.streamer.utils.Prefs
import java.lang.reflect.Type

const val TAG = "RoomPrefsUtil"

object RoomPrefsUtil {

    fun getUserFirstName() = Prefs.getString(Constants.FIRST_NAME)
    fun getUserLastName() = Prefs.getString(Constants.LAST_NAME)
    fun getProfileUrl() = Prefs.getString(Constants.PROFILE_PIC)
    fun getUID() : Int= Prefs.getInt(Constants.ROOM_AGORA_UID)
    fun getUserId() : String = Prefs.getString(Constants.USER_ID, "") ?: ""
    fun getUserToken() : String = AuthUtils.getAccessToken()
    fun getPrimaryClubId() : String = Prefs.getString(PRIMARY_CLUB)

    fun saveClubsList(ownedClubList: List<Club>) {
        val clubList : MutableList<ClubBasicInfo> = mutableListOf()
        ownedClubList.forEach {
            clubList.add(ClubBasicInfo(it._id,it.thumbnailUrl,it.name))
        }
        Prefs.putString(OWNED_CLUB_LIST, Gson().toJson(clubList))
    }

    fun getClubsList() : List<ClubBasicInfo> {
        try {
            val clubList = Prefs.getString(OWNED_CLUB_LIST)
            val listType: Type = object : TypeToken<List<ClubBasicInfo>>() {}.type
            return Gson().fromJson(clubList,listType)
        } catch (e : Exception) {
            Log.d(TAG, "getClubsList: ${e.localizedMessage}")
        }

        return emptyList()
    }

    fun removePrimaryClub() {
        Prefs.remove(PRIMARY_CLUB)
    }

    fun savePrimaryClub(id: String) {
        Prefs.putString(PRIMARY_CLUB,id)
    }

}

@Keep
data class ClubBasicInfo(val id : String,val thumbnail : String?, val name : String)