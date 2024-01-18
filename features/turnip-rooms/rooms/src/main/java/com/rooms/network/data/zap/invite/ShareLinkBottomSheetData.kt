package com.rooms.network.data.zap.invite

import android.os.Parcelable
import androidx.annotation.Keep
import com.rooms.network.data.zap.BaseZapDetails.ZapCategory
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
    val category:ZapCategory?
):Parcelable