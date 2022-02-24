package com.rooms.service.event

import androidx.annotation.Keep
import gg.turnip.chat.ui.data.RoomChatMessage
import gg.turnip.realtime.firebaseDatabase.data.ImageChatMessageData

@Keep
data class ChatImageUploadEvent(val chatMessage: RoomChatMessage, val isSuccess:Boolean)