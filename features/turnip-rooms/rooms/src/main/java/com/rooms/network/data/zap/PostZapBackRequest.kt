package com.rooms.network.data.zap

import androidx.annotation.Keep
import com.example.turnip_media_creator.data.CustomLinkStickerMetaData
import com.example.turnip_media_creator.network.data.TaggedProfile
import com.google.gson.JsonObject

@Keep
data class PostZapBackRequest(val data: PostZapBackRequestBody)

@Keep
data class PostZapBackRequestBody(
    val contentType: String,
    val fileUrl: String?,
    val fileThumbnailUrl: String?,
    val type: String = "zapBack",
    val parentZapId: String?,
    val metadata: Metadata,
    val taggedProfiles:List<TaggedProfile>,
    val taggedLinks:List<CustomLinkStickerMetaData>,
    val coverId: String?,
    val coverCategoryId: String?,
    val coverType: String?,
    val attributes: JsonObject?,
    val sourceZapId : String?,
    val sourceCtaSubType : String?,
    val texts : Array<String>?
)
