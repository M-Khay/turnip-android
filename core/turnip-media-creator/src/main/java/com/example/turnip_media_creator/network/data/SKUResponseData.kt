package com.example.turnip_media_creator.network.data

import androidx.annotation.Keep


@Keep
data class SKUResponseData(val data : SKUResponse)

@Keep
data class SKUResponse(val bgImageUrl : String, val text : String, val skus : List<SKUItem>)

@Keep
data class SKUItem(val tags : List<SKUTAGItem>?, val priceSubText : String, val skuId : String,
                   val multiplierUnit : String?, val multiplierFactor : Float, val basePlanId : String?, val preSelected : Boolean?)

@Keep
data class SKUTAGItem(val bgColor : String, val textColor : String, val text : String)