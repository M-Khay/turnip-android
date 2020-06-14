package gg.turnip.streamer.ui.overlay.expanded.panel.subscribersOverlay

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import gg.turnip.streamer.ui.overlay.expanded.panel.chatOverlay.Payload
import gg.turnip.streamer.ui.overlay.expanded.panel.chatOverlay.User

@JsonClass(generateAdapter = true)
data class SubscriptionEntity(val eventType: String,
                              val detailedEventType: String,
                              val platform: String,
                              @Json(name = "id")
                              val eventId: String,
                              @Json(name = "timestamp")
                              val timeStamp: Long,
                              val payload: Payload,
                              val user: User
)