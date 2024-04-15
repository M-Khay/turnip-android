package com.example.turnip_media_creator.data

import android.net.Uri
import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.parcelize.Parcelize

@Keep
@Parcelize
data class ZapImageInfo(val uri: Uri?, val coverId: String?,val categoryId: String?,val metaDataPath: String,
                        val coverType : String?, val attributes: String?,
                        val sourceZapId : String?, val sourceCtaSubType : String?, val texts : Array<String>, val parentZapBackId : String? = null, val timestamp: Long = System.currentTimeMillis()) : Parcelable {
}