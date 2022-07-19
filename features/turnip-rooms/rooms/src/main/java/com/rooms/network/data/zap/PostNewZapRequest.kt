package com.rooms.network.data.zap

import androidx.annotation.Keep

@Keep
data class PostNewZapRequest(val data:PostNewZapRequestBody)
@Keep
data class PostNewZapRequestBody(val contentType:String= "image",val clubId:String?,val imageUrl:String?, val imageThumbnailUrl:String?,val type:String="original")