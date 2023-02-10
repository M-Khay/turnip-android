package com.example.tunrip_mqtt.data

import androidx.annotation.Keep

@Keep
data class RoomMetaData(
    val v: String?,
    val timestamp: String?,
    val online: Int
)