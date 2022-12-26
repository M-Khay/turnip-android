package gg.turnip.android.network.data

import androidx.annotation.Keep

@Keep
data class UserLocationFromIPResponse(
    val status: String,
    val continent: String,
    val country: String,
    val countryCode: String,
    val region: String,
    val city: String,
    val asname: String,
    val proxy: String,
    val query: String,
    val message:String
)
