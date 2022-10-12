package com.rooms.util

import android.content.Context
import androidx.core.content.ContentProviderCompat.requireContext
import com.rooms.network.data.roomdetails.RoomInfo
import com.rooms.network.data.roomdetails.RoomType
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.chat.ui.util.FileUtil

class RoomChatEventTrackerHelper(context: Context) {
    var  mContext :Context = context

    fun trackViewFileEvent(roomInfo: RoomInfo?,mimeType: String) {
        var eventName: String = ""
        if (roomInfo?.roomType == RoomType.CHAT.value) {
            eventName = Analytics.TA_VIEW_FILE_CHATROOM
        } else if (roomInfo?.roomType == RoomType.AUDIO.value) {
            eventName = Analytics.TA_VIEW_FILE_AUDIOROOM
        }
        roomInfo?.let {
            val properties = listOf<Property>(
                Property("club_id", it.club?._id ?: ""),
                Property("room_id", it._id),
                Property("file_format", FileUtil.humanReadableMimeType(mimeType ?: ""))
            )
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, properties)
        }
    }

    fun trackSendFileEvent(roomInfo: RoomInfo?,fileFormat: String, replyMessage: Boolean = false) {
        var eventName: String = Analytics.TA_SEND_FILE_CHATROOM
        if (roomInfo?.roomType == RoomType.AUDIO.value) {
            eventName = Analytics.TA_SEND_FILE_AUDIOROOM
        }
        roomInfo?.let {
            val properties = listOf<Property>(
                Property("club_id", it.club?._id ?: ""),
                Property("room_id", it._id),
                Property("file_format", fileFormat),
                Property("user_role", roomInfo?.role ?: ""),
                Property("reply", replyMessage.toString())

            )
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, properties)
        }
    }


    fun trackSaveFileEvent(roomInfo: RoomInfo?, fileFormat: String) {
        var eventName = Analytics.TA_DOWNLOAD_FILE_CHATROOM
        if (roomInfo?.roomType == RoomType.AUDIO.value) {
            eventName = Analytics.TA_DOWNLOAD_FILE_AUDIOROOM
        }
        roomInfo?.let {
            val properties = listOf<Property>(
                Property("club_id", it.club?._id ?: ""),
                Property("room_id", it._id),
                Property("file_format", fileFormat)
            )
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, properties)
        }
    }


    fun trackSaveImageEvent(roomInfo: RoomInfo?) {
        var eventName =Analytics.TA_SAVE_IMAGE_CHATROOM
        if (roomInfo?.roomType == RoomType.AUDIO.value) {
            eventName = Analytics.TA_SAVE_IMAGE_AUDIOROOM
        }
        roomInfo?.let {
            val properties = listOf<Property>(
                Property("club_id", it.club?._id ?: ""),
                Property("room_id", it._id)
            )
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, properties)
        }

    }

    fun trackSendImageEvent(roomInfo: RoomInfo?,replyMessage: Boolean = false) {
        var eventName = Analytics.TA_SEND_IMAGE_CHAT_CHATROOM
        if (roomInfo?.roomType == RoomType.AUDIO.value) {
            eventName = Analytics.TA_SEND_IMAGE_CHAT_AUDIOROOM
        }
        roomInfo?.let {
            val properties = listOf<Property>(
                Property("club_id", it.club?._id ?: ""),
                Property("room_id", it._id),
                Property("image_count", 1.toString()),
                Property("user_role", roomInfo?.role ?: ""),
                Property("reply", replyMessage.toString())
            )
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, properties)
        }
    }

    fun trackViewReactionEvent(roomInfo: RoomInfo?, reactionCount: String, pushKey: String?) {
        var eventName = Analytics.TA_VIEW_CHAT_REACTION_CHAT_ROOM
        if (roomInfo?.roomType == RoomType.AUDIO.value) {
            eventName = Analytics.TA_VIEW_CHAT_REACTION_AUDIO_ROOM
        }
        roomInfo?.let {
            val properties = listOf<Property>(
                Property("club_id", it.club?._id ?: ""),
                Property("room_id", it._id),
                Property("reaction_count", reactionCount),
                Property("chat_id", pushKey ?: ""),

                )
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, properties)
        }

    }

    fun trackSendReactionEvent(roomInfo: RoomInfo?, reactionUx: String, pushKey: String?) {
        var eventName = Analytics.TA_ADD_CHAT_REACTION_CHAT_ROOM
        if (roomInfo?.roomType == RoomType.AUDIO.value) {
            eventName = Analytics.TA_ADD_CHAT_REACTION_AUDIO_ROOM
        }
        roomInfo?.let {
            val properties = listOf<Property>(
                Property("club_id", it.club?._id ?: ""),
                Property("room_id", it._id),
                Property("chat_id", pushKey ?: ""),
                Property("reaction_ux", reactionUx),

                )
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, properties)
        }

    }


    fun trackSendChatEvent(roomInfo: RoomInfo?, textSent: String, replyMessage: Boolean = false) {
        var eventName = Analytics.TA_SEND_TEXT_CHAT_CHATROOM
        if (roomInfo?.roomType == RoomType.AUDIO.value) {
            eventName = Analytics.TA_SEND_TEXT_CHAT_AUDIOROOM
        }
        roomInfo?.let {
            val properties = listOf<Property>(
                Property("club_id", it.club?._id ?: ""),
                Property("room_id", it._id),
                Property("char_count", textSent.length.toString()),
                Property("user_role", roomInfo?.role ?: ""),
                Property("reply", replyMessage.toString())

            )
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, properties)
        }

    }

    fun trackReplyToChatEvent(roomInfo: RoomInfo?, messageType: String?) {
        var eventName = Analytics.TA_SEND_REPLY_CHAT_CHATROOM
        if (roomInfo?.roomType == RoomType.AUDIO.value) {
            eventName = Analytics.TA_SEND_REPLY_CHAT_AUDIOROOM
        }
        roomInfo?.let {
            val properties = listOf<Property>(
                Property("club_id", it.club?._id ?: ""),
                Property("room_id", it._id),
                Property("reply_message_type", messageType ?: ""),
                Property("user_role", roomInfo?.role ?: ""),

            )
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, properties)
        }

    }

    fun trackDismissReplyToChatEvent(roomInfo: RoomInfo?, messageType: String?) {
        var eventName = Analytics.TA_SEND_DISMISS_REPLY_CHATROOM
        if (roomInfo?.roomType == RoomType.AUDIO.value) {
            eventName = Analytics.TA_SEND_DISMISS_REPLY_AUDIOROOM
        }
        roomInfo?.let {
            val properties = listOf<Property>(
                Property("club_id", it.club?._id ?: ""),
                Property("room_id", it._id),
                Property("reply_message_type", messageType ?: ""),
                Property("user_role", roomInfo?.role ?: ""),

                )
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, properties)
        }

    }

}