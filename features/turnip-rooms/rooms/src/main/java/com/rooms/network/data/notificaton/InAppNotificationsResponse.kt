package com.rooms.network.data.notificaton

import androidx.annotation.Keep
import com.turnipstyle.UiUtil.getTimestampOfUTC

@Keep
data class InAppNotificationsResponse(val data: List<InAppNotificationItem>)

@Keep
data class InAppNotificationItem(
    val id: String,
    val type: String,
    val title: String,
    val description: String?,
    val timestamp: String,
    val unread: Boolean,
    val profileList: List<ProfileInfo>,
    val zapImageUrl: String?,
    val zapReactionId: String?,
    val chatReaction: String?,
    val action: String?,
    val deepLink: String?,
    val roomId: String?,
    val zapId: String?,
    val chatMessageId: String?
) {
    fun getTimeStampMillis() = getTimestampOfUTC(timestamp)
}

@Keep
data class ProfileInfo(
    val followed: Boolean, val profileId: String, val profileName: String,
    val profilePic: String, val _id: String
)

@Keep
enum class NotificationType(val type: String) {
    ZAPBACK("zapback"),
    ZAP_REACTION("zapReaction"),
    FOLLOW("follow"),
    CHAT_REACTION("chatReaction")
}