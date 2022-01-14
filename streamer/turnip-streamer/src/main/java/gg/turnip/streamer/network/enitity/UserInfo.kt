package gg.turnip.streamer.network.enitity

import gg.turnip.streamer.ui.streamSetup.gameSelect.FeatureFlags
import gg.turnip.streamer.ui.streamSetup.gameSelect.KYCInfo
import gg.turnip.streamer.ui.streamSetup.gameSelect.MeData
import gg.turnip.streamer.ui.streamSetup.gameStreamDescription.StreamerGoogleAuthResponseXData
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Prefs

data class UserInfo(
    val accessToken: String,
    val id: String,
    val name: UserName,
    val email: String,
    val agoraUid : Int,
    val profilePicUrl: String,
    val featureFlags: FeatureFlags?,
    val kycStatus : String?,
    val kycDetails : KYCInfo?,
    val roomPusherChannel : Set<String>,
    val firebaseToken : String?
    ) {
    companion object {

        fun getUserInfo(data: MeData): UserInfo {
            return UserInfo(
                data.accessToken,
                data._id ?: "",
                UserName(data.firstName ?: "", data.lastName ?: ""),
                data.email ?: "",
                data.agoraUid ?: 0,
                data.profilePicUrl ?: "",
                data.featureFlags,
                data.kycStatus,
                data.kycDetails,
                data.roomPusherChannel,
                data.firebaseToken
            )
        }
    }
}

data class UserName(val firstName: String, val lastName: String)