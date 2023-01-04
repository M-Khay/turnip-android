package gg.turnip.android.network.data.onboarding

data class ResendOtpResponse(val data: ResendOtpResponseBody)

data class ResendOtpResponseBody(val sent:Boolean,val message:String, val secondsRemaining:Int)
