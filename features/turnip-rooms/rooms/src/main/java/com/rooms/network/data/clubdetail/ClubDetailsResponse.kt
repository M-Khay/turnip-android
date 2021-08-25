package com.rooms.network.data.clubdetail

import android.os.Parcelable
import androidx.annotation.Keep
import com.rooms.network.data.roomList.Room
import kotlinx.android.parcel.Parcelize
import java.io.Serializable

@Keep
data class ClubDetailsResponse(val data: ClubDetails)

@Keep
@Parcelize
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
    var owner: Boolean,
    var permissions: List<String>
) : Parcelable,Serializable {

    fun isModerator() : Boolean{
        return permissions.isNotEmpty()
    }

}
