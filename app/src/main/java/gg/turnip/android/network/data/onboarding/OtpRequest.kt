package gg.turnip.android.network.data.onboarding

import androidx.annotation.Keep

@Keep
data class OtpRequest(val number:String, val countryCode: String)
