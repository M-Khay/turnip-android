package gg.turnip.android.network.data.onboarding

import androidx.annotation.Keep


@Keep
data class RecommendedProfileResponse(val selected:Int ,val expanded:Int ,val profiles: List<RecommendedProfileResponseBody>,val count : Int?)

@Keep
data class RecommendedProfileResponseBody(
    val _id: String,
    val profileId: String,
    val userId: String,
    val username: String,
    val name: String,
    val thumbnailUrl: String,
    val subText: String,
    val stickerUrl: String
)
