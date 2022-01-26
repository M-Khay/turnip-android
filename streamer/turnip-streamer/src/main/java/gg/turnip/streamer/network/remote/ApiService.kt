package gg.turnip.streamer.network.remote

import gg.turnip.streamer.infobar.GetOverlayInfoResponse
import gg.turnip.streamer.network.data.*
import gg.turnip.streamer.network.data.kyc.EarningsResponse
import gg.turnip.streamer.network.data.kyc.KYCDetailsResponse
import gg.turnip.streamer.network.data.kyc.KYCMetaData
import gg.turnip.streamer.network.data.overlay.GetOverlayUrlRequestBody
import gg.turnip.streamer.network.data.overlay.GetOverlayUrlResponse
import gg.turnip.streamer.network.data.recording.CreateRecordingRequest
import gg.turnip.streamer.network.data.recording.CreateRecordingRequestData
import gg.turnip.streamer.network.data.recording.CreateRecordingResponse
import gg.turnip.streamer.network.data.stream.StreamHomeResponse
import gg.turnip.streamer.network.data.thumbnail.GetThumbnailInfoResponse
import gg.turnip.streamer.ui.overlay.expanded.panel.chatOverlay.ChatReplyOverlayModel
import gg.turnip.streamer.ui.streamEnd.StreamStatResponse
import gg.turnip.streamer.ui.streamSetup.gameSelect.*
import gg.turnip.streamer.ui.streamSetup.gameStreamDescription.StreamerFBAuthParam
import gg.turnip.streamer.ui.streamSetup.gameStreamDescription.StreamerGameDescResponse
import gg.turnip.streamer.ui.streamSetup.gameStreamDescription.StreamerGoogleAuthParam
import gg.turnip.streamer.ui.streamSetup.gameStreamDescription.*
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*


interface ApiService {


    @GET(ApiConstant.STREAM_OPTIONS)
    suspend fun getStreamOptions(): Response<GameSetupStreamOptionsResponse>

    @GET(ApiConstant.ME_DATA)
    suspend fun getMeData(
        @Header("Token") accessToken: String,
        @Query("userCountry") userCountry: String
    ): Response<StreamMeDataResponse>

    @POST(ApiConstant.GAME_DESCRIPTION)
    suspend fun gameDescription(
        @Body streamDescParam: StreamDescParam
    ): Response<StreamerGameDescResponse>

    @POST(ApiConstant.CREATE_STREAM)
    suspend fun createStream(
        @Body streamData: CreateStreamRequest
    ): Response<CreateStreamResponse>

    @POST(ApiConstant.LIVE_STREAM)
    suspend fun liveStream(
        @Path("streamId") streamId: String
    ): Response<TurnipResponse>

    @POST(ApiConstant.GOOGLE_AUTH)
    suspend fun googleAuth(
        @Body streamerGoogleAuthParam: StreamerGoogleAuthParam
    ): Response<StreamMeDataResponse>

    @POST(ApiConstant.TWITCH_AUTH)
    suspend fun twitchAuth(
        @Body twitchAuthParam: StreamerTwitchAuthParam
    ): Response<StreamMeDataResponse>

    @POST(ApiConstant.FACEBOOK_AUTH)
    suspend fun facebookAuth(
        @Body streamerFBAuthParam: StreamerFBAuthParam
    ): Response<StreamMeDataResponse>

    @POST(ApiConstant.END_STREAM)
    suspend fun endStream(
        @Path("streamId") streamId: String
    ): Response<TurnipResponse>

    @POST(ApiConstant.CANCEL_STREAM)
    suspend fun cancelStream(
        @Path("streamId") streamId: String
    ): Response<TurnipResponse>

    @DELETE(ApiConstant.REMOVE_STREAMING_ACCOUNT)
    suspend fun removeStreamingAccount(
        @Path("removeStreamingAccount") removeStreamingAccount: String
    ): Response<StreamMeDataResponse>

    @GET(ApiConstant.GET_OVERLAY_INFO)
    suspend fun getOverlayInfo(): Response<GetOverlayInfoResponse>

    @PUT(ApiConstant.UPLOAD_THUMBNAIL)
    suspend fun uploadThumbnail(): Response<Any>

    @Streaming
    @GET
    suspend fun downloadFile(@Url fileUrl: String): Response<ResponseBody>

    @GET(ApiConstant.GET_THUMBNAIL_INFO)
    suspend fun getThumbnailInfo(): Response<GetThumbnailInfoResponse>

    @DELETE(ApiConstant.DELETE_THUMBNAIL)
    suspend fun deleteThumbnail(
        @Query("thumbnailUrl") thumbnailUrl: String
    ): Response<ResponseBody>

    @PUT
    suspend fun uploadImage(
        @Url uploadUrl: String,
        @Body image: RequestBody
    ): Response<ResponseBody>

    @DELETE(ApiConstant.DELETE_OVERLAY)
    suspend fun deleteOverlay(
        @Query("overlayUrl") overlayUrl: String
    ): Response<ResponseBody>

    @POST(ApiConstant.COMMENT)
    suspend fun replyInChat(
        @Path("streamId") streamId: String,
        @Body chatReplyOverlayModel: ChatReplyOverlayModel
    ): Response<ResponseBody>


    @POST(ApiConstant.REGISTER_KYC)
    suspend fun registerForKYC(
        @Body request : KYCMetaData
    ): Response<ResponseBody>

    @GET(ApiConstant.REGISTER_KYC)
    suspend fun getKYCData(): Response<KYCDetailsResponse>

    @GET(ApiConstant.USER_EARNINGS)
    suspend fun getEarnings(): Response<EarningsResponse>

    @PUT(ApiConstant.UPDATE_USER)
    suspend fun updateUser(@Body updateUserRequest: UpdateUserRequest): Response<StreamMeDataResponse>

    @POST(ApiConstant.CUSTOM_RTMP)
    suspend fun updateCustomRTMP(@Body data: CustomRTMPRequestBody): Response<StreamMeDataResponse>

    @GET(ApiConstant.STREAM_HOME)
    suspend fun getStreamHome(): Response<StreamHomeResponse>

    @GET(ApiConstant.STREAM_STAT)
    suspend fun getStreamStat(
        @Path("streamId") streamId: String
    ): Response<StreamStatResponse>

    @POST(ApiConstant.CLIENT_RTMP_UPDATE)
    suspend fun clientRTMPUpdate(@Body data: ClientRTMPUpdate): Response<ResponseBody>

    @POST(ApiConstant.CLIENT_RTMP_PUBLISH)
    suspend fun clientRTMPPublish(@Body data: ClientRTMPPublish): Response<ResponseBody>

    @POST(ApiConstant.CLIENT_RTMP_PUBLISH_DONE)
    suspend fun clientRTMPPublishDone(@Body data: ClientRTMPPublishDone): Response<ResponseBody>

    @GET(ApiConstant.GET_UPLOAD_URL)
    suspend fun getUploadUrl(
        @Query("mimeType") mimeType : String,
        @Query("size") size : Long,
        @Query("reason") reason : String): Response<GetOverlayUrlResponse>
    
    @POST(ApiConstant.CREATE_RECORDING)
    suspend fun createRecording(
        @Body recordingData: CreateRecordingRequest
    ) : Response<CreateRecordingResponse>

    @POST(ApiConstant.END_RECORDING)
    suspend fun endRecording(@Path("recordId") recordId: String) : Response<TurnipResponse>

    @POST(ApiConstant.LOGOUT)
    suspend fun logoutUser(): Response<ResponseBody>
}