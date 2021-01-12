package com.rooms.network.data.roomList

import android.os.Parcelable
import androidx.annotation.Keep
import com.rooms.network.data.roomhome.Club
import kotlinx.android.parcel.Parcelize

@Keep
data class RoomsListResponse(val data : RoomsList)

data class RoomsList(
    val type: String, val myRooms: List<Room>?,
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
    val createdAt: String,
    val updatedAt: String,
    val memberCount: Int,
    val audienceCount: Int,
    val publisherCount: Int,
    val members : List<Members>?,
    val token: String,
    var joined: Boolean,
    val club : Club
) : Parcelable

@Keep
@Parcelize
data class Members(
        val _id : String,
        val firstName: String,
        val lastName :String,
        val profilePicUrl : String,
        val agoraUid :String,
        val publisher : Boolean,
        val host: Boolean
) : Parcelable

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
