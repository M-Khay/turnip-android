package com.rooms.network.data.zap

import androidx.annotation.Keep

@Keep
data class PostZapBackRequest(val data: PostZapBackRequestBody)

@Keep
data class PostZapBackRequestBody(
    val contentType: String,
    val clubId: String?,
    val imageUrl: String?,
    val imageThumbnailUrl: String?,
    val type: String = "zapBack",
    val parentZapId: String?
)
