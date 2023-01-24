package gg.turnip.android.network.data.onboarding

import androidx.annotation.Keep


@Keep
data class OnboardUserRequest(val name:String, val username: String,val profilePicUrl:String)
