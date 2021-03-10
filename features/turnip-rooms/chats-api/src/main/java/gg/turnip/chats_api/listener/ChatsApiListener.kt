package gg.turnip.chats_api.listener

import io.agora.rtm.RtmMessage

// To send events from ChatManager -> RoomService
data class UserInfo(val name :String, val thumbnailImage: String)
data class Message(val text :String?)
interface ChatsApiListener {
    fun onChatMessageReceived(rtmMessage : Message?, userInfo : UserInfo?)

}