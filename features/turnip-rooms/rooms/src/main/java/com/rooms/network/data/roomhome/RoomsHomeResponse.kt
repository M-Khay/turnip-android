package com.rooms.network.data.roomhome

import android.os.Parcelable
import androidx.annotation.Keep
import com.rooms.firebaseDatabase.data.PollInfoData
import com.rooms.firebaseDatabase.data.PollOptionInfo
import com.rooms.network.data.roomdetails.RegistrationDetails
import com.rooms.network.data.roomdetails.RoomDetails
import com.rooms.network.data.roomdetails.WatchParty
import kotlinx.android.parcel.Parcelize

@Keep
data class RoomsHomeResponse(val data: RoomHomeResult)

@Keep
data class RoomHomeResult(
    val type: String,
    val personalRooms: PersonalRoom,
    val clubs: List<Club>,
    val pusherChannels: List<String>,
    val activities: List<RoomsActivity>,
    val roomOptions: IconOptions,
    val clubOptions: IconOptions
    )

@Keep
data class PersonalRoom(val roomsCount: Int)

@Keep
@Parcelize
data class RoomsActivity(
    val details: RoomDetails?,
    val roomType: String,
    val activePollList : List<String>?,
    val _id: String,
    val club: Club?,
    val thumbnailUrl: String?,
    val name: String?,
    val agoraChannel: String?,
    val inviteCode: String?,
    val inviteLink: String?,
    val userId: String?,
    val inviteDynamicLink: String?,
    val memberCount: Int?,
    val audienceCount: Int?,
    val publisherCount: Int?,
    val score : Double?,
    val activityType : String,
    val watchParty : WatchParty?,
    val responseCount: Int?,
    val description : String?,
    val options : List<PollOptionInfo>?,
    var room : RoomShortInfo?,
    val title : String?,
    val userName : String?,
    val profilePic : String?,
    val startTimestamp : String?,
    var registrationDetails: MutableList<RegistrationDetails>?,
    val unReadChatCount : Int?,
    val state : String?,
    var pollDetails : PollInfoData?,
    val status : String?,
    val visits : Int?
    ) : Parcelable

@Keep
@Parcelize
data class RoomShortInfo(
    val _id: String,
    val name: String?,
    val inviteDynamicLink: String?,
    val thumbnailUrl: String?,
    val agoraChannel: String?,
    var joined: Boolean,
    ) : Parcelable

// TODO
// remove nullable type for clubImage after API's have been updated.
@Keep
@Parcelize
data class Club(
    val _id: String,
    val name: String,
    val roomCount: Int?,
    val turnipClub: Boolean = false,
    val thumbnailUrl: String?,
    val owner: Boolean?,
    val score : Double?
) : Parcelable

@Keep
data class IconOptions(val iconUrls: List<IconsUrls>)


@Keep
data class IconsUrls(val iconSelectedUrl: String, val iconUnselectedUrl: String)

@Keep
enum class ActivityType(val type : String) {
    AUDIO_ROOM("audioRoom"),
    POLL("poll"),
    CHAT_ROOM("chatRoom"),
}


