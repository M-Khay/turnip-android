package com.example.tunrip_mqtt.data

import androidx.annotation.Keep

@Keep
data class ZapSeenMetadata(val userId : String, val profileId : String, val zap : ZapInfo, val clientTimestamp : Long = System.currentTimeMillis())

@Keep
data class ZapInfo(val id : String, val timestamp : Long)