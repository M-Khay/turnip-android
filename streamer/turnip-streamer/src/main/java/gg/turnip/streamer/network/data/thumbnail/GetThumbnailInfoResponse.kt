package gg.turnip.streamer.network.data.thumbnail

import androidx.annotation.Keep

@Keep
data class GetThumbnailInfoResponse(
    val data: ThumbnailInfo
)

@Keep
data class ThumbnailInfo(
    val uploadUrl: String?,
    val thumbnailUrl: String?
)