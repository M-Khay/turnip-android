package com.example.turnip_media_creator.data

import kotlin.reflect.full.memberProperties

data class CustomLinkStickerData(val link:String,val customText:String)



fun CustomLinkStickerData.asMap(): Map<String, String> =
    CustomLinkStickerData::class.memberProperties.associate { it.name to (it.get(this)?:"") as String }
