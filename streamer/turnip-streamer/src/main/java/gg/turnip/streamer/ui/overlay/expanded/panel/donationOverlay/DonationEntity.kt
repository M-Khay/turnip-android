package gg.turnip.streamer.ui.overlay.expanded.panel.donationOverlay

import androidx.annotation.Keep
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import gg.turnip.streamer.ui.overlay.expanded.panel.chatOverlay.Message
import gg.turnip.streamer.ui.overlay.expanded.panel.chatOverlay.User

@Keep
@JsonClass(generateAdapter = true)
data class DonationEntity(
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

@Keep
@JsonClass(generateAdapter = true)
data class Payload(val message: Message?, val donation: Donation?)

@Keep
@JsonClass(generateAdapter = true)
data class Donation(
    val amount: Double?,
    val currency: String?,
    val amountText: String?,
    val imageUrlStream: String?,
    val imageUrlApp: String?,
    val donationText: String?
)
