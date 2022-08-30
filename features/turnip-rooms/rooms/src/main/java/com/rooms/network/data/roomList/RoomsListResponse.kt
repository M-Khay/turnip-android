package com.rooms.network.data.roomList

import android.os.Parcelable
import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.rooms.network.data.roomdetails.*
import com.rooms.network.data.roomhome.Club
import kotlinx.android.parcel.Parcelize
import java.io.Serializable

@Keep
data class RoomsListResponse(val data : RoomsList)

@Keep
data class RoomsList(
    val type: String,
    val myRooms: List<Room>?,
    val roomsWithAccess: List<OtherRooms?>?,
    val turnipRooms: List<OtherRooms?>?,
    val pusherChannels: List<String>?
)

@Keep
@Parcelize
data class Room(
    val default: Boolean,
    val turnipRoom: Boolean,
    val active: Boolean,
    val _id: String,
    val name: String,
    val thumbnailUrl: String,
    val userId: String,
    val agoraChannel: String,
    val inviteCode: String,
    val inviteLink: String,
    val inviteDynamicLink: String,
    val __v: Int,
    val createdAt: String?,
    val updatedAt: String?,
    val memberCount: Int,
    val audienceCount: Int,
    val publisherCount: Int,
    val members : List<RoomMemberInfo>?,
    val token: String,
    var joined: Boolean,
    val club : Club?,
    val roomType: String,
    val score : Double?,
    val details: RoomDetails?,
    @SerializedName("items")
    val registrationDetails: MutableList<RegistrationDetails>?,
    val watchParty : WatchParty?,
    val unReadChatCount : Int?,
    val activePollList:List<String>?,
    var status : String,
    val endedAt : String?,
    val visits : Int?
) : Parcelable,Serializable


@Keep
data class OtherRooms(
    val _id: String,
    val name: String,
    val thumbnailUrl: String,
    val agoraChannel: String,
    val memberCount: Int,
    val audienceCount: Int,
    val publisherCount: Int,
    val token: String?,
    var joined: Boolean
)
