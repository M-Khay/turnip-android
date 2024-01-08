package com.rooms.network.data.zap

import androidx.annotation.Keep

@Keep
data class PostAiZapRequestBody(val data: PostAiZapRequest)

@Keep
data class PostAiZapRequest(val coverId : String, val contentType : String = "image", val faceList : List<FaceUploadData>)

@Keep
data class FaceUploadData(val index : Int, val url : String)