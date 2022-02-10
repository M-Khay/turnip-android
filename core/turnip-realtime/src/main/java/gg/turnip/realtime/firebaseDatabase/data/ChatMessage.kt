package gg.turnip.realtime.firebaseDatabase.data;

import android.net.Uri
import androidx.annotation.Keep
import java.io.Serializable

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
    var objectKey:String? = null,
    var status:String? = null,
    var imageProperties: ImageProperties? = null

)

@Keep
data class ImageChatMessageData(val caption : String? = ""
                                , val imageUrl:String? = "", val thumbnailUrl:String?="")

@Keep
enum class ChatMessageType(val value: String){
    CHAT("chat"),
    IMAGE("image")
}

@Keep
data class ImageProperties(val width: Int =0,val height:Int=0, val localUri: String?= ""): Serializable
