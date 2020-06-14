package gg.turnip.streamer.ui.overlay.expanded.panel.chatOverlay

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import gg.turnip.realtime.EventType

@JsonClass(generateAdapter = true)
data class ChatEntity(
    val eventType: String,
    val detailedEventType: String,
    val platform: String,
    @Json(name = "id")
    val eventId: String,
    @Json(name = "timestamp")
    val timeStamp: Long,
    val payload: Payload,
    val user: User
)

@JsonClass(generateAdapter = true)
data class Payload(val donation: Donation, val message: Message)

@JsonClass(generateAdapter = true)
data class Donation(val amount: Double, val currency: String, val amountText: String)

@JsonClass(generateAdapter = true)
data class Message(val text: String)

@JsonClass(generateAdapter = true)
data class User(
    val name: String,
    val profilePicUrl: String,
    val handle: String,
    val platform: String
)