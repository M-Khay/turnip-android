package gg.turnip.streamer.ui.overlay.expanded.footer

import com.squareup.moshi.Json

data class StatsEntity(
    val eventType: String,
    val detailedEventType: String,
    @Json(name = "id")
    val eventId: String,
    @Json(name = "timestamp")
    val timeStamp: Long,
    val payload: Payload
)

data class Payload(val totalViewers: Int, val currentViewers: Int)