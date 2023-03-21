package gg.turnip.android.network.data.onboarding

data class RecommendedProfileResponse(val selected:Int ,val expanded:Int ,val profiles: List<RecommendedProfileResponseBody>,val count : Int?)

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
