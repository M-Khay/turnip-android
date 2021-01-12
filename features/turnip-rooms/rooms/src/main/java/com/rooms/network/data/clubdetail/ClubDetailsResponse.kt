package com.rooms.network.data.clubdetail

import androidx.annotation.Keep
import com.rooms.network.data.roomList.Room

@Keep
data class ClubDetailsResponse(val data: ClubDetails)

@Keep
data class ClubDetails(
    val type: String,
    val thumbnailUrl: String,
    val deleted: Boolean,
    val turnipClub: Boolean,
    val name: String,
    val _id: String,
    val userId: String,
    val inviteCode: String,
    val inviteLink: String,
    val inviteDynamicLink: String,
    val createdAt: String,
    val updatedAt: String,
    val rooms: List<Room>,
    var memberCount: Int,
    var roomCount: Int,
    var owner: Boolean
)
