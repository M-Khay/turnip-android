package com.rooms.network.data.zap

import androidx.annotation.Keep
import com.example.turnip_media_creator.data.FaceUploadData

@Keep
data class PostAiZapRequestBody(val data: PostAiZapRequest)

@Keep
data class PostAiZapRequest(val coverId : String,
                            val coverCategoryId: String,
                            val contentType : String = "image",
                            val faceList : List<FaceUploadData>,
                            val type: String = "",
                            val parentZapId: String?,
                            val coverType : String)
