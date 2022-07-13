package com.rooms.util

import gg.turnip.streamer.utils.AuthUtils
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Prefs

object RoomPrefsUtil {

    fun getUserFirstName() = Prefs.getString(Constants.FIRST_NAME)
    fun getUserLastName() = Prefs.getString(Constants.LAST_NAME)
    fun getProfileUrl() = Prefs.getString(Constants.PROFILE_PIC)
    fun getUID() = Prefs.getInt(Constants.ROOM_UID, 0)
    fun getUserId() : String = Prefs.getString(Constants.USER_ID, "") ?: ""
    fun getUserToken() : String = AuthUtils.getAccessToken()

}