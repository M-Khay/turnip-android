package com.example.turnip_media_creator.data

import androidx.annotation.Keep

@Keep
data class ZapMetaData(val meta:ZapMetaDataBody)

@Keep
data class ZapMetaDataBody(val createdAt:String,val platform:String,val version:String)

@Keep
data class ZapImageDetails(val image:ZapImageDetailsBody)

@Keep
data class ZapImageDetailsBody(val width:Int,val height:Int, val type:String)
