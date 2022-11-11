package gg.turnip.streamer.ui.streamSetup.gameSelect

import android.os.Parcelable
import androidx.annotation.Keep
import gg.turnip.streamer.network.enitity.UserInfo
import gg.turnip.streamer.network.enitity.UserName
import kotlinx.android.parcel.Parcelize


data class StreamMeDataResponse(
    val data: MeData
)


data class MeData(
    val __v: Int?,
    val _id: String?,
    val accessToken: String,
    val createdAt: String?,
    val email: String?,
    val overlayUrl: List<String?>?,
    val emailVerified: Boolean?,
    val firstName: String?,
    val lastName: String?,
    val profilePicUrl: String?,
    val streamingAccounts: List<StreamingAccount>?,
    val streamkey: String?,
    val type: String?,
    val updatedAt: String?,
    val newUser: Boolean,
    val featureFlags:FeatureFlags?,
    val socialInfo: SocialInfo?,
    val customOverlay: Boolean?,
    val kycStatus: String?,
    val kycDetails : KYCInfo?,
    val firebaseToken : String
)

@Keep
data class KYCInfo(val pan : String,val panName : String,val phone : String, val dob : String,
                   val name : String, val bankAccount : String,val ifsc : String )

@Keep
@Parcelize
data class FeatureFlags(val registration: Boolean, val zaps : Boolean, val streamer : Boolean?, val rooms : Boolean?):Parcelable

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
    val userId: String?,
    val rtmpUrl: String?,
    val streamkey: String?,
    val scope: String?
)

data class Statistics(
    val commentCount: Int? = null,
    val subscriberCount: Int? = null,
    val videoCount: Int? = null,
    val viewCount: Int? = null
)
