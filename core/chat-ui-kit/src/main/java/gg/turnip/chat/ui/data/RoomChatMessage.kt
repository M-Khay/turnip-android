package gg.turnip.chat.ui.data

import androidx.annotation.Keep
import gg.turnip.realtime.firebaseDatabase.data.ObjectProperties
import java.io.Serializable

// This is the object used populate client chat list.
@Keep
data class RoomChatMessage(
    var message: String = "",
    val sender: String = "",
    val serverTimestamp: Long = 0,
    val clientTimestamp: Long = 0,
    val profilePic: String = "",
    var pushKey: String? = "",
    val deleted: Boolean = false,
    val senderId: String = "",
    val type: String? = null,
    var objectKey:String? =null,
    var roomId: String?=null,
    var clubId: String?= null,
    var status:String? = null,
    var objectProperties: ObjectProperties? = null,
): Serializable

