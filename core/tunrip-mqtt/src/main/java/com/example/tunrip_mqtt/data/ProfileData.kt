package com.example.tunrip_mqtt.data

import androidx.annotation.Keep

@Keep
data class ProfileData(
    val profileId: String,
    val profileName: String?,
    val profileHandle: String?
)