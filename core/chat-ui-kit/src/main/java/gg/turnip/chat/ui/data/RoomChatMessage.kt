package gg.turnip.chat.ui.data

import android.os.Parcelable
import androidx.annotation.Keep
import gg.turnip.realtime.firebaseDatabase.data.ImageProperties
import java.io.Serializable
import kotlinx.android.parcel.Parcelize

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
    var imageProperties: ImageProperties? = null
): Serializable

