package com.rooms.util

import com.example.tunrip_mqtt.data.ChatData
import gg.turnip.chat.ui.viewholder.MessageType

fun MessageType.toChatUpdateType() = when(this) {
    MessageType.VIEW_TYPE_USER_MESSAGE_ME,
    MessageType.VIEW_TYPE_USER_MESSAGE_OTHER -> ChatData.Companion.ChatUpdateType.TEXT

    MessageType.VIEW_TYPE_FILE_MESSAGE_IMAGE_ME,
    MessageType.VIEW_TYPE_FILE_MESSAGE_IMAGE_OTHER -> ChatData.Companion.ChatUpdateType.IMAGE

    MessageType.VIEW_TYPE_FILE_MESSAGE_VIDEO_ME,
    MessageType.VIEW_TYPE_FILE_MESSAGE_VIDEO_OTHER -> ChatData.Companion.ChatUpdateType.VIDEO

    MessageType.VIEW_TYPE_FILE_MESSAGE_ME,
    MessageType.VIEW_TYPE_FILE_MESSAGE_OTHER -> ChatData.Companion.ChatUpdateType.FILE

    MessageType.VIEW_TYPE_UNKNOWN_MESSAGE_OTHER -> ChatData.Companion.ChatUpdateType.UNKNOWN

    else -> ChatData.Companion.ChatUpdateType.UNKNOWN
}