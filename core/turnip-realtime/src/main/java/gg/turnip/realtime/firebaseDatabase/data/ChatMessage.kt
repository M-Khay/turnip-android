package gg.turnip.realtime.firebaseDatabase.data;

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.android.parcel.Parcelize
import java.io.Serializable

//abstract open class BaseChatMessage(var reactions:MessageReaction?)

data class MessageReaction(val reactionId2: String, var count : Int)

data class MessageReactionCount(var count: Int)

// This is the Object that is pushed onto firebase DB.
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
    val type: String = ChatMessageType.CHAT.value,
    var objectKey: String? = null,
    var status: String? = null,
    var objectProperties: ObjectProperties? = null,
    val role:String="",
    val reactions: HashMap<String,Int>? = null,
)

@Parcelize
@Keep
data class ImageChatMessageData(
    val caption: String? = "",
    val imageUrl: String? = "",
    val thumbnailUrl: String? = "",
    val deleted: Boolean = false,
    val profilePic: String="",
    val sender: String = "",
    val senderId: String = "",
    val serverTimestamp: Long = 0,
    var pushKey: String?= "",
    val type: String="image"
    ):Parcelable

@Parcelize
@Keep
data class VideoChatMessageData(
    val fileName: String? = "",
    val fileSize: String = "",
    val mimeType: String = "",
    val fileUrl: String? = "",
    val duration: Long=0,
    val thumbnailUrl: String? = "",
    val highResThumbnailUrl: String? = "",
    val deleted: Boolean = false,
    val profilePic: String="",
    val sender: String = "",
    val senderId: String = "",
    val serverTimestamp: Long = 0,
    var pushKey: String?= "",
    val type: String = "video"
    ):Parcelable

@Keep
data class FileChatMessageData(
    val fileName: String? = "",
    val fileSize: String = "",
    val mimeType: String = "",
    val fileUrl: String? = "",
    val thumbnailUrl: String? = "",
    val deleted: Boolean = false,
    val profilePic: String="",
    val sender: String = "",
    val senderId: String = "",
    val serverTimestamp: Long = 0,
    var pushKey: String?= ""
    )



//@Keep
//data class UserReactionData(val data:List<UserReaction>)

@Keep
data class UserReaction(val userReaction:HashMap<String,UserReactionValue>)

@Keep
data class UserReactionValue( val reactionId: String = "reactionId", val userName: String, val userProfilePic: String )



@Keep
enum class ChatMessageType(val value: String) {
    CHAT("chat"),
    IMAGE("image"),
    FILE("file"),
    POLL_SUMMARY("pollSummary"),
    VIDEO("video")
}

@Keep
data class ObjectProperties(val width: Int = 0, val height: Int = 0, val localUri: String? = "") :
    Serializable

@Keep
enum class MessageStatus(val value: String) {
    SENDING("sending"),
    FAILED("failed"),
    SUCCESS("success")
}