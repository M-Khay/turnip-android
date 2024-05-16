package gg.turnip.android.network.data.onboarding

import androidx.annotation.Keep

@Keep
data class VerifyOtpRequest(val countryCode:String,val number:String, val otp: Int, val appsflyerId : String)
