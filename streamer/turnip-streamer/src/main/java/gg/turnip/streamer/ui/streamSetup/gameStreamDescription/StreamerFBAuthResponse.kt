package gg.turnip.streamer.ui.streamSetup.gameStreamDescription

data class StreamerFBAuthResponse(
    val data: StreamerGoogleAuthResponseData
)

data class StreamerFBAuthResponseData(
    val type: String,
    val id: String,
    val accessToken: String,
    val attributes: StreamerFBAuthResponseAttributes,
    val socialAccounts: List<FBSocialAccount>?

)

data class StreamerFBAuthResponseAttributes(
    val handle: String,
    val firstName: String,
    val lastName: String,
    val email: String,
    val emailVerified: Boolean,
    val phone: String?,
    val phoneVerified: String?,
    val profilePicUrl: String?
)

data class FBSocialAccount(
    val type: String,
    val name: String,
    val firstName: String,
    val lastName: String,
    val email: String,
    val pictureUrl: String,
    val viewCount: Long,
    val subscriberCount: Long
)



