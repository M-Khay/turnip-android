package gg.turnip.android.network.data.onboarding

data class GenerateOtpResponse(val data: GenerateOtpResponseBody)
data class GenerateOtpResponseBody(val generated: Boolean,val secondsRemaining:Int)
