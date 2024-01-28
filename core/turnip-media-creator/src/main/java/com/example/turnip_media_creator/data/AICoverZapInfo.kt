package com.example.turnip_media_creator.data

import android.graphics.Bitmap
import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.android.parcel.Parcelize
import java.io.File

@Keep
@Parcelize
data class AICoverZapInfo(
    val properties: AiProperties,
    val selectedFacePairs: MutableList<Pair<FaceUploadData, String>>,
    val coverId : String,
    val coverType : String,
    val url : String
) : Parcelable