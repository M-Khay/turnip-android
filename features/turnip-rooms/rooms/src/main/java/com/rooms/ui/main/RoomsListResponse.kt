package com.rooms.ui.main

data class RoomsList(val data : RoomsListResponse)

data class RoomsListResponse(
    val type: String, val myRooms: List<MyRooms>?,
    val roomsWithAccess: List<OtherRooms?>?,
    val turnipRooms: List<OtherRooms?>?
)

data class MyRooms(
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
    val members : List<Members>,
    val token: String?
)

data class Members(
        val _id : String,
        val firstName: String,
        val lastName :String,
        val profilePicUrl : String,
        val agoraUid :String,
        val publisher : Boolean,
        val host: Boolean
)
data class OtherRooms(
    val _id: String,
    val name: String,
    val thumbnailUrl: String,
    val agoraChannel: String,
    val memberCount: Int,
    val audienceCount: Int,
    val publisherCount: Int,
    val token: String?
)
