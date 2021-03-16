package gg.turnip.chats_api.listener

import io.agora.rtm.RtmMessage

// To send events from ChatManager -> RoomService
data class UserInfo(val firstName :String, val lastName :String, val thumbnailImage: String, val agoraUid: String)
data class Message(val text :String?, val timeStamp : Long)
data class RtmMessageBean(val userInfo : UserInfo?, val message: Message)
interface ChatsApiListener {
    fun onChatMessageReceived(rtmMessage : Message?, userInfo : UserInfo?)
    fun clearLastChannelChats()
}