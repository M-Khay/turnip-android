package gg.turnip.android.network

import android.content.Context
import android.os.Build
import com.example.rooms_ui.BuildConfig
import com.facebook.stetho.okhttp3.StethoInterceptor
import com.rooms.network.data.clubsettings.UpdateClubInfoRequest
import com.rooms.network.data.clubsettings.UpdateGenderRequest
import com.rooms.network.data.zap.EditFeatureRequest
import com.rooms.util.Constants
import com.turnipstyle.util.RandomUtils.getDeviceLocale
import com.turnipstyle.util.RandomUtils.getUniqueDeviceId
import com.turnipstyle.util.RandomUtils.getVersionAndBuildNumber
import gg.turnip.android.network.data.AddBestiesRequest
import gg.turnip.android.network.data.SyncFCMTokenRequest
import gg.turnip.android.network.data.SyncUserContactRequest
import gg.turnip.android.network.data.onboarding.AllSelectedProfilesFollowRequest
import gg.turnip.android.network.data.onboarding.OnboardUserRequest
import gg.turnip.android.network.data.onboarding.OtpRequest
import gg.turnip.android.network.data.onboarding.VerifyOtpRequest
import gg.turnip.auth.util.AuthUtils
import gg.turnip.auth.util.Prefs
import gg.turnip.streamer.network.data.overlay.GetOverlayUrlRequestBody
import gg.turnip.streamer.network.remote.RetrofitInternetCheckInterceptor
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
    private var baseUrl =
        if (gg.turnip.streamer.BuildConfig.DEBUG && false) "https://fortnite.turnip.gg/" else "https://asphalt.turnip.gg"


    init {
        val retrofit = initRetrofit(context)
        initServices(retrofit)
    }

    private fun initRetrofit(context: Context): Retrofit {
        val interceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY

        }
        val client = OkHttpClient.Builder()
            .connectTimeout(10000, TimeUnit.SECONDS) //10 sec - test
            .retryOnConnectionFailure(true)
            .readTimeout(10000, TimeUnit.SECONDS)
            .apply {
                networkInterceptors().add(
                    Interceptor { chain ->
                        val original = chain.request()
                        val requestBuilder = original.newBuilder()
                            .method(original.method(), original.body())
                            .addHeader("OS", Build.VERSION.RELEASE)
                            .addHeader(
                                "App-Version",
                                getVersionAndBuildNumber(context).first
                            )
                            .addHeader(
                                "Platform",
                                "Android"
                            )
                            .addHeader(
                                "Build-Number",
                                getVersionAndBuildNumber(context).second
                            )
                            .addHeader(
                                "Unique-Device-Id",
                                getUniqueDeviceId(context)
                            )
                            .addHeader("Accept-Language", getDeviceLocale())
                            .addHeader("x-api-key", StreamerRemoteConfig.getString("android_x_api_secret_key") ?: "")

                        if (Prefs.getString(Constants.PRIMARY_CLUB_TOKEN).isNotEmpty()) {
                            requestBuilder.addHeader(
                                "x-profile",
                                Prefs.getString(Constants.PRIMARY_CLUB_TOKEN)
                            )
                        }

                        if (AuthUtils.isUserTokenPresent()) {
                            requestBuilder.addHeader(
                                "Authorization", "Bearer ${AuthUtils.getAccessToken()}"
                            )
                        }
                        val request = requestBuilder.build()
                        chain.proceed(request)
                    })
                if (BuildConfig.DEBUG) {
                    addNetworkInterceptor(StethoInterceptor())
                    addInterceptor(interceptor)
                }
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

    suspend fun syncFCMToken(fcmTokenRequest: SyncFCMTokenRequest) =
        apiService.syncFCMToken(fcmTokenRequest)

    suspend fun enabledFeature(request: EditFeatureRequest) = apiService.enabledFeature(request)
    suspend fun syncUserContacts(request: SyncUserContactRequest) = apiService.syncContacts(request)
    suspend fun generateOtpRequest(request:OtpRequest) = apiService.generateOtpRequest(request)
    suspend fun resendOtpRequest(request:OtpRequest) = apiService.resendOtpRequest(request)
    suspend fun verifyOtp(verifyOtpRequest: VerifyOtpRequest) = apiService.verifyOtp(verifyOtpRequest)
    suspend fun onboardUser(onboardUserRequest: OnboardUserRequest) = apiService.onboardUser(onboardUserRequest)

    suspend fun updateUserGender(clubId: String, onboardUserRequest: UpdateGenderRequest) = apiService.updateUserGender(clubId,onboardUserRequest)
    suspend fun checkUserHandleAvailability(userNameToCheck: String) = apiService.checkUserHandleAvailability(userNameToCheck)
    suspend fun getUploadUrl(data : GetOverlayUrlRequestBody) = apiService.getUploadUrl(data.mimeType,data.size,data.reason)
    suspend fun getOnboardingVersionForUser() = apiService.getOnboardingVersionForUser()
    suspend fun uploadImage(url: String, file: File): Response<ResponseBody> {
        val requestFile = RequestBody.create(MediaType.parse("application/octet-stream"), file);
//        val body = MultipartBody.Part.createFormData("turnip_overlay",file.name,requestFile)
        return apiService.uploadImage(url, requestFile)
    }

    suspend fun addBirthdayAndUniversity(clubId: String, updateClubInfoRequest: UpdateClubInfoRequest) =
        apiService.addBirthdayAndUniversity(clubId, updateClubInfoRequest)

    suspend fun logoutUser() = apiService.logoutUser()
    suspend fun getRecommendedProfiles() = apiService.getFollowProfileRecommendation()
    suspend fun followSelectedUsersFromRecommendation(allSelectedProfilesFollowRequest: AllSelectedProfilesFollowRequest) =
        apiService.followSelectedUsersFromRecommendation(allSelectedProfilesFollowRequest)

    suspend fun getInstituteList(searchText:String) = apiService.getInstituteList(searchText)
    suspend fun addBesties(addBestieRequest: AddBestiesRequest) = apiService.addBesties(addBestieRequest)
    suspend fun getOnboardedUsersForInstitute() = apiService.getOnboardedUsersForInstitute()

    suspend fun getAllCoverClassList() = apiService.getCoverClassList()

}