package com.rooms.network.data.zap

import androidx.annotation.Keep

@Keep
data class PostNewZapRequest(val data: PostNewZapRequestBody)

@Keep
data class PostNewZapRequestBody(
    val contentType: String,
    val fileUrl: String?,
    val fileThumbnailUrl: String?,
    val type: String = "original",
    val metadata: Metadata
)

@Keep
data class Metadata(val photoEditModel: String?)