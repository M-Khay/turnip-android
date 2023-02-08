package com.example.tunrip_mqtt.data

import androidx.annotation.Keep

@Keep
data class RoomData(
    val roomId: String,
    val type: String,
    val role: String?
)