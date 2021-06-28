package com.rooms.network.data.roomdetails

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.rooms.network.data.clubdetail.ClubDetails
import com.rooms.network.data.pusher.RoomEventMetadata
import java.io.Serializable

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
    val roomEntryAllowed: Boolean,
    val inviteDynamicLink: String,
    var members: MutableList<RoomMemberInfo>,
    val club: ClubDetails,
    val rtmToken: String,
    val details: RoomDetails,
    val hasRegistration: Boolean,
    val hasDonation: Boolean,
    @SerializedName("items")
    val registrationDetails: MutableList<RegistrationDetails>?,
    val joinMuted : Boolean,
    var permissions: List<String>,
    var role :String,
    val hasAudience: Boolean,
    var publisher: Boolean,
    val hostNote : String?,
    val kycStatus : String?
    ) : Serializable {
    fun updateData(payload: RoomEventMetadata?) {
        payload?.let {
            memberCount = it.memberCount
            it.members?.let { list ->
                updateMembers(list)
            }
            audienceCount = it.audienceCount
            publisherCount = it.publisherCount
            publisher = it.publisher
            role = it.role
        }
    }

    private fun updateMembers(roomMembers : List<RoomMemberInfo>) {
        members.clear()
        roomMembers.let { membersAll ->
            members.addAll(membersAll)
        }
    }

    fun addMember(member : RoomMemberInfo) {
        if (members.isNullOrEmpty()) {
            members = listOf(member).toMutableList()
        } else {
            members.add(member)
        }
        memberCount++
    }

    fun updateUserRole(role: String?, userId: String) {
        members.forEach { member ->
            if (member.id == userId) {
                member.role = role ?: ""
            }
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
    val active : Boolean,
    var role : String
) : Serializable

@Keep
data class RoomDetails(val description: String?, val eventTime: String?, val prizeMoney: Int?) :
    Serializable

@Keep
data class RegistrationDetails(
    val registrationTemplate: RegistrationTemplate,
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
    TEXT_AREA("textArea")
}


@Keep
enum class ItemType(val value: String){
    ROOM_ENTRY("roomEntry"),
    DONATION("donation")
}

