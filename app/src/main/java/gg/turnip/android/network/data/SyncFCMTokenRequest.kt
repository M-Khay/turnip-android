package gg.turnip.android.network.data

import androidx.annotation.Keep

@Keep
data class SyncFCMTokenRequest(
    val token: String,
    val deviceId :String,
    val type: String = "FCM"
)