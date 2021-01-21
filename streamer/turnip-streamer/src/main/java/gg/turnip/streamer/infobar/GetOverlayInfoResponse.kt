package gg.turnip.streamer.infobar

data class GetOverlayInfoResponse(
    val data: OverlayInfo
)

data class OverlayInfo(
    val uploadUrl: String?,
    val overlayUrl: String?,
    val customOverlay: Boolean?
)