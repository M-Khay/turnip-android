package com.rooms.network.data.zap

data class PostZapBackRequest(val data: PostZapBackRequestBody)

data class PostZapBackRequestBody(
    val contentType: String,
    val clubId: String,
    val imageUrl: String,
    val imageThumbnailUrl: String,
    val type: String = "zapBack",
    val parentZapId: String
)
