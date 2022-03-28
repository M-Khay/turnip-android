package com.rooms.network.data.roomdetails

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.rooms.network.data.clubdetail.ClubDetails
import com.rooms.network.data.pusher.RoomEventMetadata
import com.rooms.ui.room.container.RoomDetailsContainerFragment
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.Prefs
import java.io.Serializable
import java.lang.Exception

@Keep
data class RoomInfo(
    var _id: String,
    var name: String,
    var thumbnailUrl: String,
    var userId: String,
    var agoraChannel: String,
    var memberCount: Int,
    var audienceCount: Int,
    var publisherCount: Int,
    var host: Boolean,
    var roomEntryAllowed: Boolean,
    var isBanned: Boolean,
    var inviteDynamicLink: String,
    var members: MutableList<RoomMemberInfo>,
    var club: ClubDetails?,
    var rtmToken: String,
        var details: RoomDetails,
    var hasRegistration: Boolean,
    var hasDonation: Boolean,
    @SerializedName("items")
    var registrationDetails: MutableList<RegistrationDetails>?,
    var joinMuted : Boolean,
    var permissions: List<String>,
    var role :String,
    var hasAudience: Boolean,
    var publisher: Boolean,
    var hostNote : String?,
    var kycStatus : String?,
    var leaderBoard: RoomLeaderBoard,
    var watchParty : WatchParty?,
    val token: String,
    val roomType: String,
    val unReadChatCount : Int,
    var slowModeChatInterval: Int,
    val privilegedChat:Boolean
    ) : Serializable {

    fun updateData(payload: RoomEventMetadata?) {
        Log.d("RoomInfo", "updateData: $payload")
        payload?.let {
            it.members?.let { list ->
                updateMembers(list)
            }
            audienceCount = it.audienceCount
            publisherCount = it.publisherCount
            it.publisher?.let { isPub ->
                    publisher = isPub
            }
            it.role?.let { r ->
                    role = r
            }
        }
    }

    fun memberListUpdate(payload: RoomEventMetadata?) {
        payload?.let {
            memberCount = it.memberCount
            it.members?.let { list ->
                updateMembers(list)
            }
            audienceCount = it.audienceCount
            publisherCount = it.publisherCount
        }
    }

    fun updateRole(payload: RoomEventMetadata?) {
        payload?.let {
            it.role?.let { r ->
                role = r
            }
            it.permissions?.let { permissionList ->
                    permissions = permissionList
            }
        }
    }

    fun updateMembers(roomMembers : List<RoomMemberInfo>) {
        members.clear()
        roomMembers.let { membersAll ->
            members.addAll(membersAll)
        }
        memberCount = members.size
    }

    fun addMember(member : RoomMemberInfo) {
        if (members.isNullOrEmpty()) {
            members = listOf(member).toMutableList()
        } else {
            members.add(member)
        }
        memberCount++
    }

    fun updatePublisher(payload: RoomEventMetadata?) {
        payload?.members?.let {
            updateMembers(it)
        }
        val self = findSelfFromMemberList()
        self?.let { user ->
            publisher = user.publisher
            role = user.role
        }
    }
    fun  updateAudienceSection(payload: RoomEventMetadata?) {
        hasAudience = payload?.hasAudience ?: hasAudience
    }

    private fun findSelfFromMemberList() =
        members.find { it.agoraUid == Prefs.getInt(Constants.ROOM_UID) }

    fun updateAllData(meta: RoomEventMetadata) {
        try {
            _id = meta._id!!
            name = meta.name
            thumbnailUrl = meta.thumbnailUrl!!
            userId = meta.userId!!
            agoraChannel = meta.agoraChannel!!
            memberCount = meta.memberCount
            publisherCount = meta.publisherCount
            audienceCount = meta.audienceCount
            host = meta.host!!
//            roomEntryAllowed = meta.roomEntryAllowed!!
            inviteDynamicLink = meta.inviteDynamicLink!!
            members = meta.members?.toMutableList() ?: members
            club = meta.club
            rtmToken = meta.rtmToken!!
            details = meta.details!!
            hasRegistration = meta.hasRegistration!!
            hasDonation = meta.hasDonation!!
            registrationDetails = meta.registrationDetails ?: registrationDetails
            hostNote = meta.hostNote
            kycStatus = meta.kycStatus!!
            hasAudience = meta.hasAudience ?: hasAudience
        } catch (e : Exception) {
            Log.e(RoomDetailsContainerFragment.TAG, "onPusherEvent: ExceptionParsing",e )
        }
    }

    fun updateInfoFromFirebase(memberList: List<RoomMemberInfo>) {
        updateMembers(memberList)
        val user = findSelfFromMemberList()
        user?.let {
            publisher = user.publisher
            role = user.role

        }
    }

    fun updateCount(membersCount: Int) {
        memberCount = membersCount
    }

    fun updateDataOnMemberUpdated(memberInfo: RoomMemberInfo) {
        publisher = memberInfo.publisher
        role = memberInfo.role

    }
}

@Keep
data class RoomMemberInfo(
    val id: String,
    val firstName: String,
    val lastName: String,
    val profilePicUrl: String,
    val agoraUid: Int,
    var publisher: Boolean,
    val host: Boolean,
    val active : Boolean,
    val role : String,
    val handRaised: Boolean?,
    val score : Double?,
    val interaction : String?,
    var muted: Boolean = false,
    var volumeInfo: Int? = null,
    var audioOutputVolumeInfo : Int?=null
) : Serializable {

    constructor(): this("","","","",-1,false,false,false,"",false,1.0,"")

    fun getVolumeInfoInt() = volumeInfo ?: 0
}

@Keep
data class RoomDetails(val description: String?, val eventTime: String?, val prizeMoney: Int?,val coverImageUrl:String?) :
    Serializable

@Keep
data class RegistrationDetails(
    val registrationTemplate: RegistrationTemplate?,
    val inventoryBought: Int,
    val price: Float,
    val commissionPercent: Float,
    val type: String,
    val _id: String,
    val limitedInventory: Boolean,
    val totalInventory: Int,
    val registrationRequired: Boolean,
    val createdBy: String,
    val state: String,
    val parentId: String,
    val parentType: String,
    val createdAt: String,
    val updatedAt: String,
    val __v: Int,
    val imageUrlApp: String,
    val imageUrlStream: String
) : Serializable

@Keep
data class RegistrationTemplate(val fields: MutableList<Fields>) : Serializable

@Keep
data class Fields(
    val values: List<String>,
    val name: String,
    val inputType: String,
    var isRequired: Boolean,
    var index: Int = 0,
    val placeholder : String?,
    val lastUsedValue:String?
) : Serializable {
    override fun equals(other: Any?): Boolean {
        return when (other) {
            is Fields -> {
                this.name == other.name
            }
            else -> false
        }
    }
}


@Keep
data class RoomLeaderBoard(val  imageUrls: List<String>?): Serializable

@Keep
data class WatchParty(val _id : String,val hostUserId : String, val url : String, val title : String,
                      val platform : String, val thumbnailUrl : String, val type : String,
                      val active : Boolean, val startTime : String) : Serializable

@Keep
enum class RegistrationState(val value: String) {
    ACTIVE("active"),
    INACTIVE("inactive"),
    REGISTERED("registered"),
    SOLD_OUT("soldOut")
}

@Keep
enum class FieldName(val value: String) {
    NAME("Name"),
    EMAIL("Email ID"),
    PHONE("Phone Number"),
    DISCORD("Discord Tag/ID")
}

@Keep
enum class FieldType(val value: String){
    TEXT("text"),
    TEXT_AREA("textArea"),
    SELECT("select")
}


@Keep
enum class ItemType(val value: String){
    ROOM_ENTRY("roomEntry"),
    DONATION("donation")
}



@Keep
enum class RoomType(val value: String){
    AUDIO("audio"),
    CHAT("chat")
}


