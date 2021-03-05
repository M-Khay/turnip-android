package gg.turnip.chats_api

import io.agora.rtm.RtmMessage

// Defines a contract for communication between RoomService and ChatManager
interface ChatsManagerApi {
    fun createAndJoinChannel(channelName: String, authToken : String)
    fun leaveAndReleaseChannel()
    fun sendChannelMessage(message: RtmMessage)
}