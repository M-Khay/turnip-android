package gg.turnip.chats_api.data

data class UserInfo(val firstName :String, val lastName :String, val thumbnailImage: String, val agoraUid: String)
data class Message(val text :String?, val timeStamp : Long)
data class RtmMessageBean(val userInfo : UserInfo?, val message: Message)