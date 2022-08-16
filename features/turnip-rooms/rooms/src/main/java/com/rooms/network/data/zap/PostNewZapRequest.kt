package com.rooms.network.data.zap

import androidx.annotation.Keep

@Keep
data class PostNewZapRequest(val data:PostNewZapRequestBody)
@Keep
data class PostNewZapRequestBody(val contentType:String, val clubId:String?, val fileUrl:String?, val fileThumbnailUrl:String?, val type:String="original")