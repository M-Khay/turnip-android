package com.rooms.network.data.zap.invite

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.android.parcel.Parcelize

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
    ZAPS("zaps"),
    AI_ZAP("ui_zaps"),
    PROFILE("profile"),

}