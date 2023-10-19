package com.example.turnip_media_creator.data

import android.net.Uri
import android.os.Parcel
import android.os.Parcelable
import androidx.annotation.Keep
import com.google.gson.JsonObject
import kotlinx.android.parcel.Parcelize
import org.json.JSONObject

@Keep
@Parcelize
data class ZapImageInfo(val uri: Uri?, val coverId: String?,val metaDataPath: String,
                        val coverType : String?, val attributes: String?,
                        val sourceZapId : String?, val sourceCtaSubType : String?, val texts : String) : Parcelable {
}