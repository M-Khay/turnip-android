package gg.turnip.streamer.ui.overlay.expanded.panel.chatOverlay

import androidx.annotation.Keep
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
@Keep
data class ChatEntity(
    val eventType: String?,
    val detailedEventType: String?,
    val platform: String?,
    @Json(name = "id")
    val eventId: String?,
    @Json(name = "timestamp")
    val timeStamp: Long?,
    val payload: Payload?,
    val user: User?
)

@JsonClass(generateAdapter = true)
@Keep
data class Payload(val message: Message?)

@JsonClass(generateAdapter = true)
@Keep
data class Message(val text: String?)

@JsonClass(generateAdapter = true)
@Keep
data class User(
    val name: String?,
    val profilePicUrl: String?
    // val handle: String
)