package com.rooms.network.data.notificaton

import androidx.annotation.Keep

@Keep
data class InAppNotificationsResponse(val data: List<InAppNotificationItem>)

@Keep
data class InAppNotificationItem(
    val id: String,
    val type: String,
    val title: String,
    val description: String?,
    val timestamp: Long,
    val unread: Boolean,
    val profileList: List<ProfileInfo>,
    val zapImageUrl: String?,
    val zapReactionId: String?,
    val chatReaction: String?,
    val action: String?,
    val deepLink: String?,
    val roomId: String?,
    val zapId: String?,
    val chatMessageId: String?,
    val anonymous : Boolean?,
    val coverType : String?,
    val guessedCorrectly : Boolean?,
    val parentZapId : String?
)

@Keep
data class ProfileInfo(
    var followed: Boolean, val profileId: String, val profileName: String,
    val profilePic: String, val _id: String, var myFollowState : String, val private : Boolean, var accepted : Boolean
)

@Keep
enum class NotificationType(val type: String) {
    ZAPBACK("zapBack"),
    ZAP_REACTION("zapReaction"),
    FOLLOW("follow"),
    FOLLOW_REQUEST("followRequest"),
    CHAT_REACTION("chatReaction")
}