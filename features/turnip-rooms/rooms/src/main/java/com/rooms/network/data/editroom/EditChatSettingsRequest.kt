package com.rooms.network.data.editroom

import androidx.annotation.Keep
import com.rooms.network.data.roomdetails.ChatModeration

@Keep
data class EditChatSettingsRequest(val data: ChatSettingData)

@Keep
data class ChatSettingData(  val slowMode : Boolean, val chatModeration: ChatModeration,val type : String = "Room")