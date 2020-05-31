package gg.turnip.streamer.ui.streamSetup.gameStreamDescription

data class StreamerGoogleAuthResponse(
    val data: StreamerGoogleAuthResponseData
)

data class StreamerGoogleAuthResponseData(
    val type: String,
    val id: String,
    val accessToken: String,
    val attributes: StreamerGoogleAuthResponseAttributes,
    val socialAccounts: List<SocialAccount>?

)

data class StreamerGoogleAuthResponseAttributes(
    val handle: String,
    val firstName: String,
    val lastName: String,
    val email: String,
    val emailVerified: Boolean,
    val phone: String?,
    val phoneVerified: String?,
    val profilePicUrl: String?
)

data class SocialAccount(
    val type: String,
    val name: String,
    val firstName: String,
    val lastName: String,
    val email: String,
    val pictureUrl: String,
    val viewCount: Long,
    val subscriberCount: Long
)



