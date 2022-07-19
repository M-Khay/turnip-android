package gg.turnip.streamer.network.remote

import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers


object ApiConstant {

    //endpoints
    const val STREAM_OPTIONS = "api/v1/streams/options"
    const val ME_DATA = "api/v1/users/me"
    const val GAME_DESCRIPTION = "api/v1/streams/suggestions"
    const val GOOGLE_AUTH = "api/v1/oauth/callback/google"
    const val TWITCH_AUTH = "api/v1/oauth/callback/twitch"
    const val FACEBOOK_AUTH = "api/v1/oauth/callback/facebook"
    const val CREATE_STREAM = "api/v1/streams"
    const val LIVE_STREAM = "api/v1/streams/{streamId}/live"
    const val END_STREAM = "api/v1/streams/{streamId}/end"
    const val CANCEL_STREAM = "api/v1/streams/{streamId}/cancel"
    const val REMOVE_STREAMING_ACCOUNT = "/api/v1/streaming_accounts/{removeStreamingAccount}"
    const val GET_OVERLAY_INFO = "/api/v1/streams/overlays"
    const val DELETE_OVERLAY = "/api/v1/streams/overlays/"
    const val EARNING = "api/v1/users/earnings"
    const val UPLOAD_THUMBNAIL = ""
    const val GET_THUMBNAIL_INFO = "/api/v1/streams/thumbnails"
    const val DELETE_THUMBNAIL = "/api/v1/streams/thumbnails/"
    const val COMMENT = "/api/v1/streams/{streamId}/comment"

    const val USER_EARNINGS = "/api/v1/users/earnings"
    const val UPDATE_USER = "/api/v1/users"

    const val CUSTOM_RTMP = "/api/v1/streaming_accounts/custom_rtmp"
    const val LOGOUT = "/api/v1/users/logout"

    const val STREAM_STAT = "/api/v1/streams/{streamId}/stats"
    const val CLIENT_RTMP_UPDATE = "/api/v1/rtmp/update"
    const val CLIENT_RTMP_PUBLISH = "/api/v1/rtmp/publish"
    const val CLIENT_RTMP_PUBLISH_DONE = "/api/v1/rtmp/publishdone"

    const val GET_UPLOAD_URL = "/api/v1/uploadUrl"
    const val POST_ZAP_BACK = "/api/v1/zaps"
    const val POST_NEW_ZAP = "/api/v1/zaps"

    //kyc
    const val REGISTER_KYC = "/api/v1/users/kyc"

    //stream home
    const val STREAM_HOME = "api/v1/streams/home"
    
    //Screen recording
    const val CREATE_RECORDING = "api/v1/recording"
    const val END_RECORDING = "api/v1/recording/{recordId}/end"

    val context = Dispatchers.IO + CoroutineExceptionHandler { _, t ->
        t.printStackTrace()
    }

}