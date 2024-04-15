package gg.turnip.android.network.data.onboarding

import androidx.annotation.Keep
import gg.turnip.auth.network.data.MyClubInfo

@Keep
data class OnboardUserResponse(val data: OnboardUserResponseBody)

@Keep
data class OnboardUserResponseBody(val onboarded: Boolean,val accessToken:String, val clubs: List<MyClubInfo>)
