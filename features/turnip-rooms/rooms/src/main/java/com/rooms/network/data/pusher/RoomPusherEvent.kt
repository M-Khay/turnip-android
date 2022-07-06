package com.rooms.network.data.pusher

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.rooms.network.data.clubdetail.ClubDetails
import com.rooms.network.data.roomdetails.RegistrationDetails
import com.rooms.network.data.roomdetails.RoomDetails
import com.rooms.network.data.roomdetails.RoomMemberInfo

@Keep
data class RoomPusherEvent(
    val eventType: String,
    val id: String,
    val timestamp: Long,
    val payload: RoomEventMetadata?
)

@Keep
data class RoomEventMetadata(
    val _id: String?,
    val name: String,
    val memberCount: Int,
    val audienceCount: Int,
    val publisher: Boolean?,
    val publisherCount: Int,
    val members: List<RoomMemberInfo>?,
    val score: Double?,
    val clubScore: Double?,
    val clubId: String?,
    val role: String?,
    val toast: String?,
    val thumbnailUrl: String?,
    val userId: String?,
    val agoraChannel: String?,
    val host: Boolean?,
    val roomEntryAllowed: Boolean?,
    val inviteDynamicLink: String?,
    val club: ClubDetails?,
    val rtmToken: String?,
    val details: RoomDetails?,
    val hasRegistration: Boolean?,
    val hasDonation: Boolean?,
    @SerializedName("items")
    val registrationDetails: MutableList<RegistrationDetails>?,
    val joinMuted : Boolean?,
    var permissions: List<String>?,
    val hasAudience: Boolean?,
    val hostNote : String?,
    val kycStatus : String?,
    val handRaised : Boolean?,
    val speakers:MutableList<Int>?
)
