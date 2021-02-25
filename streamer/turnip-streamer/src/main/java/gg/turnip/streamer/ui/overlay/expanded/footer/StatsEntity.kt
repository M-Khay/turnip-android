package gg.turnip.streamer.ui.overlay.expanded.footer

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class StatsEntity(
    val eventType: String?,
    val detailedEventType: String?,
    @Json(name = "id")
    val eventId: String?,
    @Json(name = "timestamp")
    val timeStamp: Long?,
    val payload: Payload?
)
@JsonClass(generateAdapter = true)
data class Payload(val totalViewers: Int?, val currentViewers: Int?)