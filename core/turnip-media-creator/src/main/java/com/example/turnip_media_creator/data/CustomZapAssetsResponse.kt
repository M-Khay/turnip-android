package com.example.turnip_media_creator.data

import android.os.Parcelable
import androidx.annotation.Keep
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.parcelize.Parcelize
import java.io.Serializable

@Keep
data class CustomZapAssetsResponse(val data: CustomZapAssetData)

@Keep
data class CustomZapAssetData(
    val stickers: List<CustomZapAsset>?,
    val overlays: List<CustomZapAsset>?,
    val categories: List<OverlayCategory>
)

@Keep
data class OverlayCategory(
    val name: String,
    val priority: Int
)

@Keep
data class CustomZapAsset(
    val _id: String,
    val url: String,
    val tag: String,
    val attributes: JsonObject?,
    val type: String,
    val minimumTagCount: Int,
    val textCover: Boolean?,
    val imageRequired: Boolean?,
    val minimumImageCount: Int?,
    val categories: List<String>?,
    val pastVerb: String?,
    val presentVerb: String?,
    val thumbnailUrl: String?,
    val aiCover: Boolean?,
    val aiProperties: AiProperties,
    val unlocksAt: String?,
    val lockText: String?,
    val locked: Boolean?
) : Serializable {

    fun getAttributesString(): String {
        try {
            if (attributes != null) {
                return Gson().toJson(attributes)
            }
        } catch (e: java.lang.Exception) {
        }
        return ""
    }
}

@Keep
@Parcelize
data class AiProperties(
    val faceList: List<FaceItem>,
    val baseImageUrl: String?,
    val minimumCount: Int
) : Parcelable

@Keep
@Parcelize
data class FaceItem(val index: Int, val name: String, val faceIconUrl: String,val gender: String?, val defaultProfile : DefaultProfileData?) : Parcelable

@Keep
data class AttributesData(val anonymous: Boolean, val guessable: Boolean)

@Keep
@Parcelize
data class DefaultProfileData(val _id : String, val userId : String, val userUploadedImage : String, val name : String, val phoneNumber : String?) : Parcelable


@Keep
@Parcelize
data class FaceUploadData(
    val index: Int,
    var url: String,
    val profileId: String?,
    val profileName: String?,
    val phoneNumber: String?
) : Parcelable