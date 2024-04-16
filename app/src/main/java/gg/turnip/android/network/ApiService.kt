package gg.turnip.android.network

import com.example.turnip_media_creator.data.CoverClassListResponse
import com.rooms.network.data.clubdetail.ClubDetailsResponse
import com.rooms.network.data.clubsettings.UpdateClubInfoRequest
import com.rooms.network.data.clubsettings.UpdateGenderRequest
import com.rooms.network.data.zap.EditFeatureRequest
import com.rooms.network.remote.data.MeResponse
import gg.turnip.android.network.data.*
import gg.turnip.android.network.data.onboarding.*
import gg.turnip.android.util.ApiConstant
import gg.turnip.streamer.network.data.overlay.GetOverlayUrlResponse
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST(ApiConstant.SYNC_FCM_TOKEN)
    suspend fun syncFCMToken(
        @Body fcmTokenRequest: SyncFCMTokenRequest
    ): Response<ResponseBody>


    @POST(ApiConstant.ENABLE_FEATURE)
    suspend fun enabledFeature(
        @Body request: EditFeatureRequest
    ): Response<EditFeatureResponse>

    @POST(ApiConstant.SYNC_CONTACT)
    suspend fun syncContacts(
        @Body request: SyncUserContactRequest
    ): Response<ResponseBody>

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
    ): Response<MeResponse>

    @PATCH(ApiConstant.UPDATE_CLUB_DETAILS)
    suspend fun updateUserGender(
        @Path("clubId") roomId: String,
        @Body data: UpdateGenderRequest
    ): Response<Any>

    @GET(ApiConstant.CHECK_USER_HANDLE)
    suspend fun checkUserHandleAvailability(
        @Query("username") userName: String
    ): Response<CheckUserHandleResponse>

    @GET(ApiConstant.INSTITUTE_LIST)
    suspend fun getInstituteList(
        @Query("text") searchText: String
    ): Response<InstitutionListResponse>


    @POST(ApiConstant.ADD_BESTIES)
    suspend fun addBesties(
        @Body request: AddBestiesRequest
    ): Response<ResponseBody>

    @GET(ApiConstant.GET_ONBOARDED_USERS)
    suspend fun getOnboardedUsersForInstitute(
    ): Response<GetOnboardedUsersForUniversityResponse>

    @GET(ApiConstant.GET_COVER_CLASS_LIST)
    suspend fun getCoverClassList(
    ): Response<CoverClassListResponse>


    @PUT
    suspend fun uploadImage(
        @Url uploadUrl: String,
        @Body image: RequestBody
    ): Response<ResponseBody>

    @PATCH(ApiConstant.UPDATE_CLUB_DETAILS)
    suspend fun addBirthdayAndUniversity(
        @Path("clubId") roomId: String,
        @Body updateClubInfoRequest: UpdateClubInfoRequest
    ): Response<ClubDetailsResponse>


    @GET(ApiConstant.GET_UPLOAD_URL)
    suspend fun getUploadUrl(
        @Query("mimeType") mimeType: String,
        @Query("size") size: Long,
        @Query("reason") reason: String
    ): Response<GetOverlayUrlResponse>


    @GET(ApiConstant.PRE_BOARD)
    suspend fun getOnboardingVersionForUser(): Response<OnboardingVersionResponse>

    @POST(ApiConstant.LOGOUT)
    suspend fun logoutUser(): Response<ResponseBody>

    @GET(ApiConstant.FOLLOW_PROFILE_RECOMMENDATION)
    suspend fun getFollowProfileRecommendation(): Response<RecommendedProfileResponse>

    @POST(ApiConstant.FOLLOW_SELECTED_USERS_FROM_RECOMMENDATION)
    suspend fun followSelectedUsersFromRecommendation(
        @Body request: AllSelectedProfilesFollowRequest
    ): Response<ResponseBody>


}

