package gg.turnip.streamer.network.data.thumbnail

data class GetThumbnailInfoResponse(
    val data: ThumbnailInfo
)

data class ThumbnailInfo(
    val uploadUrl: String?,
    val thumbnailUrl: String?
)