package com.rooms.util

import android.util.Log
import androidx.annotation.Keep
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.rooms.network.data.roomList.MyClubInfo
import com.rooms.util.Constants.OWNED_CLUB_LIST
import com.rooms.util.Constants.PRIMARY_CLUB_TOKEN
import gg.turnip.streamer.utils.AuthUtils
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Constants.PRIMARY_CLUB
import gg.turnip.streamer.utils.Constants.PRIMARY_CLUB_NAME
import gg.turnip.streamer.utils.Constants.PRIMARY_CLUB_THUMBNAIL
import gg.turnip.streamer.utils.Prefs
import java.lang.reflect.Type

const val TAG = "RoomPrefsUtil"

object RoomPrefsUtil {

    fun getUID() : Int= Prefs.getInt(Constants.ROOM_AGORA_UID)
    fun getUserId() : String = Prefs.getString(Constants.USER_ID, "") ?: ""
    fun getUserToken() : String = AuthUtils.getAccessToken()

    //profile v2
    fun getPrimaryClubId() : String = Prefs.getString(PRIMARY_CLUB)
    fun getPrimaryClubName() : String = Prefs.getString(PRIMARY_CLUB_NAME)
    fun getPrimaryClubIcon() : String = Prefs.getString(PRIMARY_CLUB_THUMBNAIL)

    fun saveClubsList(ownedClubList: List<MyClubInfo>) {
        Prefs.putString(OWNED_CLUB_LIST, Gson().toJson(ownedClubList))
    }

    fun getClubsList() : List<MyClubInfo> {
        try {
            val clubList = Prefs.getString(OWNED_CLUB_LIST)
            val listType: Type = object : TypeToken<List<MyClubInfo>>() {}.type
            return Gson().fromJson(clubList,listType)
        } catch (e : Exception) {
            Log.d(TAG, "getClubsList: ${e.localizedMessage}")
        }

        return emptyList()
    }

    fun removePrimaryClub() {
        Prefs.remove(PRIMARY_CLUB)
    }

    fun savePrimaryClub(info: MyClubInfo) {
        Prefs.putString(PRIMARY_CLUB,info._id)
        Prefs.putString(PRIMARY_CLUB_NAME,info.name)
        Prefs.putString(PRIMARY_CLUB_THUMBNAIL,info.thumbnailUrl)
        Prefs.putString(PRIMARY_CLUB_TOKEN, info.clubToken)
        Prefs.putInt(Constants.ROOM_AGORA_UID, info.agoraUid)
    }

    fun updateClubNameProfile(name: String, thumbnailUrl: String) {
        Prefs.putString(PRIMARY_CLUB_NAME,name)
        Prefs.putString(PRIMARY_CLUB_THUMBNAIL,thumbnailUrl)
    }
}