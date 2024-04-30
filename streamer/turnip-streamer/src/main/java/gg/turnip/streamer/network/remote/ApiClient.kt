package gg.turnip.streamer.network.remote

import android.content.Context
import com.facebook.stetho.okhttp3.StethoInterceptor
import com.turnipstyle.util.RandomUtils.getDeviceLocale
import com.turnipstyle.util.RandomUtils.getUniqueDeviceId
import com.turnipstyle.util.RandomUtils.getVersionAndBuildNumber
import gg.turnip.streamer.BuildConfig
import gg.turnip.streamer.network.data.ClientRTMPPublish
import gg.turnip.streamer.network.data.ClientRTMPPublishDone
import gg.turnip.streamer.network.data.ClientRTMPUpdate
import gg.turnip.streamer.network.data.CreateStreamRequest
import gg.turnip.streamer.network.data.CustomRTMPRequestBody
import gg.turnip.streamer.network.data.UpdateUserRequest
import gg.turnip.streamer.network.data.kyc.KYCMetaData
import gg.turnip.streamer.network.data.overlay.GetOverlayUrlRequestBody
import gg.turnip.streamer.network.data.recording.CreateRecordingRequest
import gg.turnip.streamer.ui.overlay.expanded.panel.chatOverlay.ChatReplyOverlayModel
import gg.turnip.streamer.ui.streamSetup.gameSelect.StreamDescParam
import gg.turnip.streamer.ui.streamSetup.gameStreamDescription.StreamerFBAuthParam
import gg.turnip.streamer.ui.streamSetup.gameStreamDescription.StreamerGoogleAuthParam
import gg.turnip.streamer.ui.streamSetup.gameStreamDescription.StreamerTwitchAuthParam
import gg.turnip.streamer.utils.Config
import gg.turnip.streamer.utils.StreamerRemoteConfig
import okhttp3.Interceptor
import okhttp3.MediaType
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import okhttp3.ResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File
import java.util.concurrent.TimeUnit

class ApiClient(context: Context) {
    private lateinit var apiService: ApiService
   // private var testUrl = "https://7998ad8b-adbf-479c-a259-bd951a33c8bf.mock.pstmn.io/"
    private var baseUrl = Config.getURL(Config.API.TURNIP_BASE)

    init {
        val retrofit = initRetrofit(context)
        initServices(retrofit)
    }

    // when uploading images to s3 this method returns false.
    private fun isAuthenticatedRequest(url : String) : Boolean = when {
        url.contains(".turnip.gg/")  -> true
        else -> false
    }

    private fun initRetrofit(context: Context): Retrofit {
        val interceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        val buildNumber = getVersionAndBuildNumber(context)
        val client = OkHttpClient.Builder()
            .connectTimeout(10000, TimeUnit.SECONDS) //10 sec - test
            .writeTimeout(10000, TimeUnit.SECONDS)
            .readTimeout(10000, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .apply {
                networkInterceptors().add(
                    Interceptor { chain ->
                        val original = chain.request()
                        val requestBuilder = original.newBuilder()
                            .method(original.method(), original.body())
                            .addHeader("OS", android.os.Build.VERSION.RELEASE)
                            .addHeader("App-Version", buildNumber.first)
                            .addHeader("Build-Number", buildNumber.second)
                            .addHeader("Accept-Language",getDeviceLocale())
                            .addHeader("Unique-Device-Id", getUniqueDeviceId(context))
                            .addHeader("x-api-key",StreamerRemoteConfig.getString("android_x_api_secret_key") ?: "")
//                        if (AuthUtils.isUserTokenPresent() && isAuthenticatedRequest(original.url().toString())) {
//                            requestBuilder.addHeader(
//                                "Authorization", "Bearer ${AuthUtils.getAccessToken()}"
//                            )
//                        }
                        val request = requestBuilder.build()
                        chain.proceed(request)
                    })
                if (BuildConfig.DEBUG) {
                    addInterceptor(interceptor)
//                    addInterceptor(ChuckInterceptor(context))
                    addNetworkInterceptor(StethoInterceptor())
                }
//                addInterceptor(ConnectivityAwareClient(context))
                addInterceptor(RetrofitInternetCheckInterceptor(context))
            }
        return Retrofit.Builder().baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .client(client.build())
            .build()
    }


    private fun initServices(retrofit: Retrofit?) {
        if (retrofit != null)
            apiService = retrofit.create(ApiService::class.java)
    }


    suspend fun getStreamOptions() = apiService.getStreamOptions()
    suspend fun getMeData(accessToken :String,userCountry:String) = apiService.getMeData(accessToken, userCountry)
    suspend fun streamDescription(streamDescParam: StreamDescParam) =
        apiService.gameDescription(streamDescParam)

    suspend fun createStream(streamInfo: CreateStreamRequest) = apiService.createStream(streamInfo)
    suspend fun liveStream(streamId: String) = apiService.liveStream(streamId)
    suspend fun googleAuth(streamerGoogleAuthParam: StreamerGoogleAuthParam) =
        apiService.googleAuth(streamerGoogleAuthParam)

    suspend fun twitchAuth(twitchAuthParam: StreamerTwitchAuthParam) =
        apiService.twitchAuth(twitchAuthParam)

    suspend fun faceBookAuth(streamerFBAuthParam: StreamerFBAuthParam) =
        apiService.facebookAuth(streamerFBAuthParam)

    suspend fun removeStreamingAccount(streamingAccountID: String) =
        apiService.removeStreamingAccount(streamingAccountID)

    suspend fun endStream(streamId: String) = apiService.endStream(streamId)
    suspend fun cancelStream(streamId: String) = apiService.cancelStream(streamId)

    suspend fun uploadImage(url: String, file: File): Response<ResponseBody> {
        val requestFile = RequestBody.create(MediaType.parse("application/octet-stream"), file);
//        val body = MultipartBody.Part.createFormData("turnip_overlay",file.name,requestFile)
        return apiService.uploadImage(url, requestFile)
    }
    suspend fun downloadOverlay(url: String) = apiService.downloadFile(url)
    suspend fun getOverlayInfo() = apiService.getOverlayInfo()

    suspend fun uploadThumbnail() = apiService.uploadThumbnail()
    suspend fun getThumbnailInfo() = apiService.getThumbnailInfo()
    suspend fun deleteThumbnail(thumbnailUrl : String) = apiService.deleteThumbnail(thumbnailUrl)
    suspend fun deleteOverlay(overlayUrl : String) = apiService.deleteOverlay(overlayUrl)
    suspend fun replyInChat(streamId : String, chatReplyOverlayModel: ChatReplyOverlayModel) = apiService.replyInChat(streamId,chatReplyOverlayModel)

    suspend fun registerForKYC(request: KYCMetaData) = apiService.registerForKYC(request)

    suspend fun getKYCData() = apiService.getKYCData()

    suspend fun getEarnings() = apiService.getEarnings()
    suspend fun logoutUser() = apiService.logoutUser()
    suspend fun deleteProfile(profileId:String) = apiService.deleteProfile(profileId)
    suspend fun editUser(updateUserRequest: UpdateUserRequest) = apiService.editUser(updateUserRequest)

    suspend fun updateCustomRTMP(customRTMPRequestBody: CustomRTMPRequestBody) = apiService.updateCustomRTMP(customRTMPRequestBody)
    suspend fun downloadDonationEffect(url: String) = apiService.downloadFile(url)
    suspend fun rtmpUpdate(data: ClientRTMPUpdate) = apiService.clientRTMPUpdate(data)
    suspend fun rtmpPublish(data: ClientRTMPPublish) = apiService.clientRTMPPublish(data)
    suspend fun rtmpPublishDone(data: ClientRTMPPublishDone) = apiService.clientRTMPPublishDone(data)

    suspend fun getStreamHome() = apiService.getStreamHome()

    suspend fun getStreamStat(streamId : String) = apiService.getStreamStat(streamId)

    suspend fun getUploadUrl(data : GetOverlayUrlRequestBody) = apiService.getUploadUrl(data.mimeType,data.size,data.reason)

    suspend fun createRecording(recordingData: CreateRecordingRequest) =
        apiService.createRecording(recordingData)

    suspend fun endRecording(recordId: String) = apiService.endRecording(recordId)

}