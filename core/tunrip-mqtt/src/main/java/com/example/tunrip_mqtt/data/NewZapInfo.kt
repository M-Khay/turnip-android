package com.example.tunrip_mqtt.data

import androidx.annotation.Keep


@Keep
data class NewZapInfo( val event : String, val type : String, val payload : ZapPayloadData?)

@Keep
data class ZapPayloadData(val _id : String, val zapId : String, val profileId : String,
                          val userId : String, val thumbnailUrl : String,val name : String)