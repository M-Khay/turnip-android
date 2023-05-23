package com.example.turnip_media_creator.data

import androidx.annotation.Keep
import java.io.Serializable
import java.util.jar.Attributes

@Keep
data class CustomZapAssetsResponse(val data : CustomZapAssetData)

@Keep data class CustomZapAssetData(val stickers : List<CustomZapAsset>?, val overlays : List<CustomZapAsset>?)

@Keep
data class CustomZapAsset(val _id : String, val url : String, val tag : String, val attributes: AttributesData, val type : String) : Serializable

@Keep
data class AttributesData(val anonymous : Boolean, val guessable : Boolean)