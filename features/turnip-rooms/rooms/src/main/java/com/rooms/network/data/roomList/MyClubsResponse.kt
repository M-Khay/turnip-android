package com.rooms.network.data.roomList

import androidx.annotation.Keep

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
    val inviteLink: String,
    val inviteDynamicLink: String,
    val inviteCode: String,
    val clubToken: String,
    val agoraUid: Int
)