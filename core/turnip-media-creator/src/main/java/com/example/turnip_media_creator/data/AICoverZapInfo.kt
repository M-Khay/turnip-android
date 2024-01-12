package com.example.turnip_media_creator.data

import android.graphics.Bitmap
import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.android.parcel.Parcelize

@Keep
@Parcelize
data class AICoverZapInfo(
    val properties: AiProperties,
    val selectedFacePairs: MutableList<Pair<FaceUploadData, Bitmap>>,
    val coverId : String
) : Parcelable