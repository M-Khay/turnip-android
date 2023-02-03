package gg.turnip.android.network.data.onboarding

import androidx.annotation.Keep

@Keep
data class OnboardUserResponse(val data: OnboardUserResponseBody)

@Keep
data class OnboardUserResponseBody(val onboarded: Boolean,val accessToken:String)
