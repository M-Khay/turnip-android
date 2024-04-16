package gg.turnip.auth.network.data

import androidx.annotation.Keep
import com.google.gson.JsonObject

@Keep
data class MyClubsResponse(val data : MyClubsList?)

@Keep
data class MyClubsList(val clubs : List<MyClubInfo>)

@Keep
data class MyClubInfo(
    val _id: String,
    val userId: String,
    val updatedAt: String,
    val thumbnailUrl: String,
    val thumbnailType: String,
    val name: String,
    val username: String, // this is user handle
    val inviteLink: String,
    val profileShareLink: String,
    val inviteDynamicLink:String,
    val inviteCode: String,
    val clubToken: String?,
    val agoraUid: Int,
    val shouldShowRecommendedProfiles : Boolean?,
    val birthDate:String?,
    val graduationStatus:String?,
    val institute : Institute?,
    val markedBesties: Boolean?,
    val topics:List<UserInterestObject>?,
    val canInvitePeople:Boolean?,
    val gender : String?,
    val aiSubscribed : Boolean?,
    val aiPlanDetails : JsonObject?
)