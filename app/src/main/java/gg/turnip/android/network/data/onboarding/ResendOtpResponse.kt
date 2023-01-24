package gg.turnip.android.network.data.onboarding

import androidx.annotation.Keep

@Keep
data class ResendOtpResponse(val data: ResendOtpResponseBody)

@Keep
data class ResendOtpResponseBody(val sent:Boolean,val message:String, val secondsRemaining:Int,val error:String)
