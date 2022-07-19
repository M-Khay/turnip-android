package com.rooms.network.data.zap

import androidx.annotation.Keep
@Keep
data class ZapImageUploadUrlResponse(val data : UploadUrlData?)

@Keep
data class UploadUrlData(val uploadUrl : String?,val uploadUrlThumbnail : String?,val uploadUrlThumbnailHighRes : String?,var requestId: Int)
