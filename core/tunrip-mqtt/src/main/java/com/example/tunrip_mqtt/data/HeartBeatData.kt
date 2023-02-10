package com.example.tunrip_mqtt.data

import androidx.annotation.Keep
import com.example.tunrip_mqtt.PLATFORM
import com.example.tunrip_mqtt.VERSION

@Keep
data class HeartBeatData(
    val view: String,
    val userId: String,
    val profile: ProfileData?,
    val deviceId: String?,
    val room: RoomData?,
    val clientTimeStamp: Long = System.currentTimeMillis(),
    val requestId: String = "$userId#$deviceId#${System.currentTimeMillis()}",
    val v: String = VERSION,
    val platform: String = PLATFORM
)

