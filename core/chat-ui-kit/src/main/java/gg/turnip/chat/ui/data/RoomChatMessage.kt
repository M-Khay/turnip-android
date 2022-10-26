package gg.turnip.chat.ui.data

import android.net.Uri
import android.os.Parcelable
import androidx.annotation.Keep
import gg.turnip.realtime.firebaseDatabase.data.ObjectProperties
import kotlinx.android.parcel.Parcelize
import java.io.Serializable

// This is the object used to populate client chat list.
@Keep
data class RoomChatMessage(
    var message: String = "",
    var sender: String = "",
    val serverTimestamp: Long = 0,
    val clientTimestamp: Long = 0,
    val profilePic: String = "",
    var pushKey: String = "",
    val deleted: Boolean = false,
    val senderId: String = "",
    val type: String? = null,
    var objectKey: String? = null,
    var roomId: String? = null,
    var clubId: String? = null,
    var status: String? = null,
    var objectProperties: ObjectProperties? = null,
    var download: Download? = null,
    val role:String ="",
    var isPreviousMine : Boolean = false,
    val reactions: HashMap<String,Int>? = null,
    var userReaction : HashMap<String,UserReactionValue>? = null,
    var replyToMessageId: String? = null,
    var replyToMessage : RoomChatMessage? = null,
    var highlightMessage: Boolean = false
) : Serializable


@Keep
data class FileChatMessageData(
    val fileName: String? = "",
    val fileSize: String = "",
    val mimeType: String = "",
    val fileUrl: String? = "",
    val thumbnailUrl: String? = "",
    val deleted: Boolean = false,
    val senderId: String = "",
    val serverTimestamp: Long = 0,
    var pushKey: String?= "",
    var download: Download? = null
    ) : Serializable


@Keep
data class Reactions (val item : String, val count : Int, val userReactionValue: UserReactionValue?=null )

@Keep
data class UserReaction(val userReaction:HashMap<String, UserReactionValue>?=null )

@Parcelize
@Keep
data class UserReactionValue(var userId: String="", val reactionId:String="", val userName: String="", val userProfilePic: String="" ):Parcelable

@Keep
data class Download(val downloadState: String, val fileSavedUri: String) : Serializable

@Keep
enum class DownloadState(val value: String) {
    DOWNLOADING("downloading"),
    DOWNLOADED("downloaded")
}
