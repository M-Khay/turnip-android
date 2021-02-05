package gg.turnip.streamer.infobar

import androidx.annotation.Keep

@Keep
data class GetOverlayInfoResponse(
    val data: OverlayInfo
)

@Keep
data class OverlayInfo(
    val uploadUrl: String?,
    val overlayUrl: String?,
    val customOverlay: Boolean?
)