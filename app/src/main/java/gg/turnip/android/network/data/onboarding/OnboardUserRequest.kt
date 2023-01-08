package gg.turnip.android.network.data.onboarding

import androidx.annotation.Keep


@Keep
data class OnboardUserRequest(val name:String, val username: String,val profilePicUrl:String="https://turnip-public.s3.ap-south-1.amazonaws.com/room-icons/Club/Club_College_B.webp")
