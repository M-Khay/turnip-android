package gg.turnip.streamer.ui.overlay.expanded.panel

import com.squareup.moshi.Json

open class BaseEntity(val eventType: String,
                      val detailedEventType: String,
                      val platform: String,
                      @Json(name = "id")
                      val eventId: String,
                      @Json(name = "timestamp")
                      val timeStamp: Long) {

}