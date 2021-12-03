package com.rooms.network.reportUser

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.android.parcel.Parcelize

@Keep
@Parcelize
data class ReportUserRequest (val issue: String): Parcelable