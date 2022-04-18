package com.rooms.ui.room.donation

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.android.parcel.Parcelize

@Keep
@Parcelize
data class DonationItems(
    val _id: String,
    val imageUrl: String,
    val price: Float,
    val totalInventory: Int,
    val inventoryBought: Int,
    val limitedInventory: Boolean
) : Parcelable



@Keep
@Parcelize
data class DonationReceivedItem(
    val _id: String,
    val imageUrl: String,
    val name: String,
    val price: Int
    ) : Parcelable
