package com.rooms.network.data.registration

data class UpdateItemPriceRequest(val data : PriceUpdate)

data class PriceUpdate(
    val price: String
)