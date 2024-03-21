package com.rooms.network.data.zap

import androidx.annotation.Keep
import com.example.turnip_media_creator.data.CustomLinkStickerMetaData
import com.example.turnip_media_creator.network.data.TaggedProfile
import com.google.gson.JsonObject

@Keep
data class PostNewZapRequest(val data: PostNewZapRequestBody)

@Keep
data class PostNewZapRequestBody(
    val contentType: String,
    val fileUrl: String?,
    val fileThumbnailUrl: String?,
    val type: String = "original",
    val metadata: Metadata,
    val taggedProfiles:List<TaggedProfile>,
    val taggedLinks:List<CustomLinkStickerMetaData>,
    val coverId: String?,
    val coverCategoryId: String?,
    val attributes: JsonObject?,
    val coverType: String?,
    val sourceZapId: String?,
    val sourceCtaSubType: String?,
    val texts: Array<String>?
)

@Keep
data class Metadata(val photoEditModel: String?)

@Keep
data class CTADetails(val text : String, val textColor : String, val zapBackParentId : String,
                      val allowedZapBackCoverTypes : Array<String>,
                      val backgroundColor : String, val iconUrl : String, val type : String,
                      val subType : String, var sourceZapId: String?, var link : String?,
                      var allowedModules : Array<String>?, val deepLink : String?)
