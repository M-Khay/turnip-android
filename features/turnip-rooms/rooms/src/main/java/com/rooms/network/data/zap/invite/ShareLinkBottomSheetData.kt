package com.rooms.network.data.zap.invite

import android.os.Parcelable
import androidx.annotation.Keep
import com.google.gson.JsonObject
import kotlinx.android.parcel.Parcelize
import kotlinx.android.parcel.RawValue

@Parcelize
@Keep
data class ShareLinkBottomSheetData(
    val shareHeader: String?,
    val shareSubHeader: String?,
    val shareText: String?,
    val shareUrl: String?,
    val backgroundTopColor: String?,
    val backgroundBottomColor: String?,
    val shareType:ShareType?,
    val baseCaption:String?=null,
    val footerCaption:String?=null,
    var analytics: String? = null
):Parcelable

@Parcelize
@Keep
data class SharedZapMetaData(
    val userName: String?,
    val userImage: String?,
    val userUniversity: String?,
    val zapBackCount: Int?,
    val topTwoReactionsUrl: List<String?>?
):Parcelable

enum class ShareType(val value:String){
    ZAPS("zap"),
    AI_ZAP("ai_zap"),
    PROFILE("profile"),

}