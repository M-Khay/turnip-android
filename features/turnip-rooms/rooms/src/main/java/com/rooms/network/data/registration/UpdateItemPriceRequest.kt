package com.rooms.network.data.registration

import androidx.annotation.Keep

@Keep
data class UpdateItemPriceRequest(val data : PriceUpdate)

@Keep
data class PriceUpdate(
    val price: String
)