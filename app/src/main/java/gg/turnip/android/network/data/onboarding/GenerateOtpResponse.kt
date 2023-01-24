package gg.turnip.android.network.data.onboarding

import androidx.annotation.Keep


@Keep
data class GenerateOtpResponse(val data: GenerateOtpResponseBody)
@Keep
data class GenerateOtpResponseBody(val generated: Boolean,val secondsRemaining:Int, val error:String)
