package com.rooms.network.data.roomdetails

data class RoomInfo(
    val id: String,
    val name: String,
    val thumbnailUrl: String,
    val userId: String,
    val agoraChannel: String,
    val memberCount: Int,
    val audienceCount: Int,
    val publisherCount: Int,
    val host: Boolean,
    val inviteDynamicLink: String,
    val members: List<RoomMemberInfo>
)

data class RoomMemberInfo(
    val id: String,
    val firstName: String,
    val lastName: String,
    val profilePicUrl: String,
    val agoraUid: Int,
    val publisher: Boolean,
    val host: Boolean
)
