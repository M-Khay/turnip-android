package com.example.turnip_media_creator.data

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.parcelize.Parcelize

@Keep
@Parcelize
data class AICoverZapInfo(
    val properties: AiProperties,
    val selectedFacePairs: MutableList<Pair<FaceUploadData, String>>,
    val coverId : String,
    val categoryId : String,
    val coverType : String,
    val url : String,
    val parentZapBackId : String?,
    val timestamp : Long = System.currentTimeMillis()
) : Parcelable