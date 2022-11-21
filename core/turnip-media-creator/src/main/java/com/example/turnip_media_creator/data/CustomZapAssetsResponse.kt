package com.example.turnip_media_creator.data

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.android.parcel.Parcelize

@Keep
data class CustomZapAssetsResponse(val data : CustomZapAssetData)

@Keep class CustomZapAssetData(val stickers : List<CustomZapAsset>)

@Keep
data class CustomZapAsset( val url : String, val tag : String)