package com.rooms.network.data.roomdetails

import androidx.annotation.Keep
import com.rooms.network.data.clubdetail.ClubDetails
import com.rooms.network.data.pusher.RoomEventMetadata

@Keep
data class RoomInfo(
    val _id: String,
    val name: String,
    val thumbnailUrl: String,
    val userId: String,
    val agoraChannel: String,
    var memberCount: Int,
    var audienceCount: Int,
    var publisherCount: Int,
    val host: Boolean,
    val inviteDynamicLink: String,
    var members: MutableList<RoomMemberInfo>,
    val club : ClubDetails
) {
    fun updateData(payload: RoomEventMetadata?) {
        payload?.let {
            memberCount = it.memberCount
            members.clear()
            it.members?.let {
                members.addAll(it)
            }
            audienceCount = it.audienceCount
            publisherCount = it.publisherCount
        }
    }
}

@Keep
data class RoomMemberInfo(
    val id: String,
    val firstName: String,
    val lastName: String,
    val profilePicUrl: String,
    val agoraUid: Int,
    val publisher: Boolean,
    val host: Boolean,
    val active : Boolean
)
