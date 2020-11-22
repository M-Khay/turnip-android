package gg.turnip.streamer.network.enitity

import gg.turnip.streamer.ui.streamSetup.gameSelect.MeData
import gg.turnip.streamer.ui.streamSetup.gameStreamDescription.StreamerGoogleAuthResponseXData
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Prefs

data class UserInfo(
    val accessToken: String,
    val id: String,
    val name: UserName,
    val email: String,
    val agoraUid : Long
) {
    companion object {
        fun getUserInfo(data: StreamerGoogleAuthResponseXData): UserInfo {
            return UserInfo(
                data.accessToken,
                data._id,
                UserName(data.firstName, data.lastName),
                data.email
            )
        }

        fun getUserInfo(data: MeData): UserInfo {
            return UserInfo(
                data.accessToken,
                data._id ?: "",
                UserName(data.firstName ?: "", data.lastName ?: ""),
                data.email ?: ""
            )
        }

        fun getStoredUserInfo(): UserInfo {
            return UserInfo(
                Prefs.getString(Constants.ACCESS_TOKEN),
                Prefs.getString(Constants.USER_ID),
                UserName(
                    Prefs.getString(Constants.FIRST_NAME),
                    Prefs.getString(Constants.LAST_NAME)
                ),
                Prefs.getString(Constants.EMAIL)
            )
        }
    }
}

data class UserName(val firstName: String, val lastName: String)