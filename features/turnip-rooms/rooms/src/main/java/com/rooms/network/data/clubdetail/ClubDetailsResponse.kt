package com.rooms.network.data.clubdetail

import android.os.Parcelable
import androidx.annotation.Keep
import com.google.gson.JsonObject
import com.rooms.network.data.clubsettings.NotificationType
import com.rooms.network.data.roomList.Room
import gg.turnip.auth.network.data.Institute
import kotlinx.android.parcel.Parcelize
import kotlinx.android.parcel.RawValue
import java.io.Serializable

@Keep
data class ClubDetailsResponse(val data: ClubDetails)

@Keep
@Parcelize
data class ClubDetails(
    val type: String?,
    val details: Details?,
    val thumbnailUrl: String,
    val deleted: Boolean,
    val turnipClub: Boolean,
    val name: String,
    val _id: String,
    val userId: String?,
    val inviteCode: String,
    val inviteLink: String,
    val profileShareLink: String,
    val inviteDynamicLink:String,
    val createdAt: String?,
    val updatedAt: String?,
    val rooms: List<Room>,
    var memberCount: Int,
    var roomCount: Int,
    var owner: Boolean,
    var permissions: List<String>,
    var about:  About,
    var leaderBoard: LeaderBoard?,
    val totalViews: Int,
    val followers: Int?,
    val following: Int?,
    val youtubeTierIntegration : Boolean? = true,
    var notificationSubscriptionType : NotificationType? = null,
    val clubToken: String?,
    val private : Boolean,
    var myFollowState : String,
    var profileFollowState : String,
    val birthDate:String?,
    val institute : Institute?,
    val username : String?,
    val usernameNormalised : String?,
    var isBestie : Boolean?,
    var hasBestiedMe: Boolean?,
    val originalProfilePic : String?,
    val shareHeader : String?,
    val shareSubHeader : String?,
    val shareText : String?,
    val socialCardImageUrl:String?,
    val topics:List<String>?,
    val analytics : @RawValue JsonObject?,
) : Parcelable,Serializable {

    override fun hashCode(): Int {
        return updatedAt?.toInt() ?: System.currentTimeMillis().toInt()
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as ClubDetails
        if (_id != other._id) return false
        if (createdAt != other.createdAt) return false
        if (updatedAt != other.updatedAt) return false
        if (myFollowState != other.myFollowState) return false
        if (profileFollowState != other.profileFollowState) return false
        return true
    }
}


@Keep
@Parcelize
data class Details(var description: String?,val coverImageUrl : String?): Parcelable,Serializable

@Keep
@Parcelize
data class About(val banners: List<Banners>?, val title:String?) :Parcelable, Serializable

@Keep
@Parcelize
data class LeaderBoard(val boards: List<Boards>?,val title:String?):Parcelable,Serializable

@Keep
@Parcelize
data class Banners(val imageUrl :String, val imageCTA: String?):Parcelable, Serializable


@Keep
@Parcelize
data class Boards(val imageUrl :String, val title: String):Parcelable, Serializable

@Keep
enum class FollowState(val state : String) {
    REQUESTED(state ="requested"),
    FOLLOWING(state = "following"),
    NOT_FOLLOWING(state = "notFollowing"),
}



