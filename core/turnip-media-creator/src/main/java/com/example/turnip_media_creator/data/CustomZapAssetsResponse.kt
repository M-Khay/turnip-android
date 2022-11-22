package com.example.turnip_media_creator.data

import androidx.annotation.Keep

@Keep
data class CustomZapAssetsResponse(val data : CustomZapAssetData)

@Keep data class CustomZapAssetData(val stickers : List<CustomZapAsset>?, val overlays : List<CustomZapAsset>?)

@Keep
data class CustomZapAsset( val url : String, val tag : String)