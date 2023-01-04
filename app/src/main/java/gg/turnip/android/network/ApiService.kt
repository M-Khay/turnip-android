package gg.turnip.android.network

import com.rooms.network.data.zap.EditFeatureRequest
import gg.turnip.android.network.data.EditFeatureResponse
import gg.turnip.android.network.data.SyncFCMTokenRequest
import gg.turnip.android.network.data.onboarding.*
import gg.turnip.android.util.ApiConstant
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {

    @POST(ApiConstant.SYNC_FCM_TOKEN)
    suspend fun syncFCMToken(
        @Body fcmTokenRequest: SyncFCMTokenRequest
    ): Response<ResponseBody>


    @POST(ApiConstant.ENABLE_FEATURE)
    suspend fun enabledFeature(
        @Body request: EditFeatureRequest
    ): Response<EditFeatureResponse>

    @POST(ApiConstant.GENERATE_OTP)
    suspend fun generateOtpRequest(
        @Body request: OtpRequest
    ): Response<GenerateOtpResponse>


    @POST(ApiConstant.RESEND_OTP)
    suspend fun resendOtpRequest(
        @Body request: OtpRequest
    ): Response<ResendOtpResponse>


    @POST(ApiConstant.VERIFY_OTP)
    suspend fun verifyOtp(
        @Body request: VerifyOtpRequest
    ): Response<VerifyOtpResponse>


    @POST(ApiConstant.ONBOARD_USER)
    suspend fun onboardUser(
        @Body request: OnboardUserRequest
    ): Response<OnboardUserResponse>



}

