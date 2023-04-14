package com.example.turnip_media_creator.data

import androidx.annotation.Keep
import kotlin.reflect.full.memberProperties

@Keep
open class BaseMetaData()

@Keep
data class CustomLinkStickerMetaData(val link:String, val customText:String):BaseMetaData()


@Keep
data class TaggedLinks(
   val taggedLinks:List<CustomLinkStickerMetaData>
)

fun CustomLinkStickerMetaData.asMap(): Map<String, String> =
    CustomLinkStickerMetaData::class.memberProperties.associate { it.name to (it.get(this)?:"") as String }
