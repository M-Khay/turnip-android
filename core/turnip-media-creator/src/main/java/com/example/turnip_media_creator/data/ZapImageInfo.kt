package com.example.turnip_media_creator.data

import android.net.Uri
import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.android.parcel.Parcelize

@Keep
@Parcelize
data class ZapImageInfo(val uri: Uri?, val coverId: String?, val anonymous: Boolean?, val metaDataPath: String, val guessable: Boolean?, val coverType : String?) : Parcelable