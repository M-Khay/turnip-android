package com.rooms.network.data.donation

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class GetDonationResponse(val data: DonationSentOrReceived)

@Keep
data class DonationSentOrReceived(val received: List<DonationReceived>?, val sent: List<DonationSent>?)

@Keep
data class DonationSent(
    val _id: String,
    @SerializedName("itemId")
    val itemDetails: ItemDetails
)

@Keep
data class DonationReceived(
    val _id: String,
    @SerializedName("itemId")
    val itemDetails: ItemDetails,
    @SerializedName("userId")
    val userDetails: UserDetails
)

@Keep
data class ItemDetails(
    val price: Int,
    val type: String,
    val _id: String,
    val imageUrlApp: String,
    val limitedInventory: Boolean
)

@Keep
data class UserDetails(
    val id: String,
    val name: String,
    val profilePicUrl: String
)