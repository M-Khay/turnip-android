package gg.turnip.streamer.ui.streamSetup.gameSelect

import gg.turnip.streamer.network.enitity.UserInfo
import gg.turnip.streamer.network.enitity.UserName


data class StreamMeDataResponse(
    val data: MeData
)


data class MeData(
    val __v: Int?,
    val _id: String?,
    val accessToken: String,
    val createdAt: String?,
    val email: String?,
    val emailVerified: Boolean?,
    val firstName: String?,
    val lastName: String?,
    val profilePicUrl: String?,
    val streamingAccounts: List<StreamingAccount>?,
    val streamkey: String?,
    val type: String?,
    val updatedAt: String?,
    val newUser: Boolean,
    val socialInfo: SocialInfo?
)

data class SocialInfo(
    val paytm: String?,
    val upiHandle: String?,
    val twitterHandle: String?,
    val facebookHandle: String?,
    val instagramHandle: String?
){
    companion object {
        fun getSocialInfo(data: MeData): SocialInfo? {
            data.socialInfo?.let {
                return SocialInfo(
                    data.socialInfo.paytm,
                    data.socialInfo.upiHandle,
                    data.socialInfo.twitterHandle,
                    data.socialInfo.facebookHandle,
                    data.socialInfo.instagramHandle
                )
            }
            return null
        }
    }
}


data class StreamingAccount(
    val __v: Int?,
    val _id: String,
    val createdAt: String?,
    val description: String?,
    val platform: String?,
    val resourceId: String?,
    val statistics: Statistics?,
    val thumbnailUrl: String?,
    val title: String?,
    val type: String?,
    val updatedAt: String?,
    val userId: String?
)

data class Statistics(
    val commentCount: Int? = null,
    val subscriberCount: Int? = null,
    val videoCount: Int? = null,
    val viewCount: Int? = null
)


data class ToBeDeleted(
    val name : String,
    val job : String,
    val updatedAt : String
)