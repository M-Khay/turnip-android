package gg.turnip.realtime.firebaseDatabase.data;

import androidx.annotation.Keep

@Keep
data class ChatMessage(
    var pushKey: String?,
    val message: String,
    val sender: String,
    val serverTimestamp: Long,
    val clientTimestamp: Long,
    val profilePic: String,
    val deleted: Boolean = false,
    val senderId: String = "",
    val type:String = ChatMessageType.CHAT.value,
    var objectKey:String? = null
)

@Keep
data class ImageChatMessageData(val caption : String? = ""
                                , val imageUrl:String? = "", val thumbnailUrl:String?=""){

}


@Keep
enum class ChatMessageType(val value: String){
    CHAT("chat"),
    IMAGE("image")
}