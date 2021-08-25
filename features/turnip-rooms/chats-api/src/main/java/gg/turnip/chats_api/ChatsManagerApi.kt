package gg.turnip.chats_api

import gg.turnip.chats_api.data.Message
import gg.turnip.chats_api.data.UserInfo
import io.agora.rtm.RtmMessage

// Defines a contract for communication between RoomService and ChatManager
interface ChatsManagerApi {
    fun loginAndJoinChannel(channelName: String, authToken : String?)
    fun leaveAndReleaseChannel()
    fun sendChannelMessage(message: Message)
    fun getUserAttributes(): UserInfo?
    fun setUserAttributes(firstName: String, lastName:String, profilePicUrl: String)
    suspend fun getUserAttributesForUser(uid: Int): Pair<String,String>
}