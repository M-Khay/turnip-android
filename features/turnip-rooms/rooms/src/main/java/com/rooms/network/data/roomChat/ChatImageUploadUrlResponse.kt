package com.rooms.network.data.roomChat

import androidx.annotation.Keep

@Keep
data class ChatImageUploadUrlResponse(val data : UploadUrlData?)

@Keep
data class UploadUrlData(val uploadUrl : String?,val uploadUrlThumbnail : String?,val uploadUrlThumbnailHighRes : String?,var requestId: Int)
