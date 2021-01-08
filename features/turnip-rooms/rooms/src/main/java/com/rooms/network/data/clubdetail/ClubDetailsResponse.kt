package com.rooms.network.data.clubdetail

import androidx.annotation.Keep
import com.rooms.network.data.roomList.Room
import okhttp3.Response

@Keep
data class ClubDetailsResponse(val data : ClubDetails)

@Keep
data class ClubDetails(val type : String,
                       val thumbnailUrl : String,
                       val deleted: Boolean,
                       val turnipClub: Boolean,
                       val name : String,
                       val _id: String,
                       val userId: String,
                       val inviteCode : String,
                       val inviteLink : String,
                       val inviteDynamicLink: String,
                       val createdAt: String,
                       val updatedAt: String,
                       val roomsList : List<Room>,
                       var memberCount: Int,
                       var roomCount: Int)
