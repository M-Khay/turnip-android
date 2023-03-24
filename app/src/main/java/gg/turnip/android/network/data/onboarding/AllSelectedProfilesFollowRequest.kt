package gg.turnip.android.network.data.onboarding

import androidx.annotation.Keep


@Keep
data class AllSelectedProfilesFollowRequest(
    val follow: Boolean,
    val clubIds : List<String>,
    val recommended: Boolean
)
