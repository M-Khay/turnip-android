package com.rooms.network.remote.data

import androidx.annotation.Keep
import gg.turnip.auth.network.data.MyClubInfo
import gg.turnip.auth.util.Constants
import gg.turnip.auth.util.Prefs
import gg.turnip.streamer.ui.streamSetup.gameSelect.FeatureFlags

@Keep
data class MeResponse(
    val data: MeData
)

@Keep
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
    val socialInfo: SocialInfo?,
    val featureFlags: FeatureFlags?,
    val kycStatus : String?,
    val kycDetails : KYCInfo?,
    val firebaseToken : String,
    val clubs: List<MyClubInfo>,
    val phoneNumber:String,
    val phoneNumberRequired:Boolean,
    var onboarded:Boolean,
    val name:String,
    val contactList:String

)

@Keep
data class KYCInfo(val pan : String,val panName : String,val phone : String, val dob : String,
                   val name : String, val bankAccount : String,val ifsc : String )

@Keep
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

@Keep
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

@Keep
data class Statistics(
    val commentCount: Int? = null,
    val subscriberCount: Int? = null,
    val videoCount: Int? = null,
    val viewCount: Int? = null
)

@Keep
enum class ContactListSharingPreference(val value : String){
    MANDATORY("mandatory"),
    SYNCED("synced"),
    OPTIONAL("optional");

    companion object{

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

