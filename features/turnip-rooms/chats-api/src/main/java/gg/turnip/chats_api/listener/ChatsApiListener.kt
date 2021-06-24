package gg.turnip.chats_api.listener

import gg.turnip.chats_api.data.Message
import gg.turnip.chats_api.data.UserInfo
import io.agora.rtm.RtmMessage

// To send events from ChatManager -> RoomService
interface ChatsApiListener {
    fun onChatMessageReceived(rtmMessage : Message?, userInfo : UserInfo?)
    fun clearLastChannelChats()
    fun onChatLoginSuccess()
}