package com.rooms.network.data.roomhome

import android.os.Parcelable
import androidx.annotation.Keep
import com.rooms.network.data.clubdetail.ClubDetails
import com.rooms.network.data.roomList.Room
import kotlinx.android.parcel.Parcelize

@Keep
data class RoomsHomeResponse(val data: RoomHomeResult)

@Keep
data class RoomHomeResult(
    val type: String,
    val personalRooms: PersonalRoom,
    val clubs: List<Club>,
    val rooms: List<Room>,
    val pusherChannels: List<String>,
    val roomOptions: IconOptions,
    val clubOptions: IconOptions
    )

@Keep
data class PersonalRoom(val roomsCount: Int)


// TODO
// remove nullable type for clubImage after API's have been updated.
@Keep
@Parcelize
data class Club(
    val _id: String,
    val name: String,
    val roomCount: Int,
    val turnipClub: Boolean,
    val thumbnailUrl: String?,
    val owner: Boolean,
    val score : Int?
) : Parcelable

@Keep
data class IconOptions(val iconUrls: List<IconsUrls>)


@Keep
data class IconsUrls(val iconSelectedUrl: String, val iconUnselectedUrl: String)


