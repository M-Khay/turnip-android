package com.rooms.network.data.roomInvite

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.android.parcel.Parcelize

@Keep
data class RoomInviteDetails(val type: String, val inviteCode: String, val room: InvitedRoomDetails)

@Parcelize
data class InvitedRoomDetails(val _id: String, val thumbnailUrl: String, val name: String, val memberCount: Int):Parcelable