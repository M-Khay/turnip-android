package com.rooms.network.remote

import android.content.Context
import android.util.Log
import com.facebook.stetho.okhttp3.StethoInterceptor
import com.google.gson.GsonBuilder
import com.rooms.network.data.audioLobby.ChangeRoomReactionRequest
import com.rooms.network.data.audioLobby.ChangeUserAudioLobbyRoleRequest
import com.rooms.network.data.clubdetail.AddBestiesRequestBody
import com.rooms.network.data.clubdetail.FollowRequestBody
import com.rooms.network.data.clubsettings.*
import com.rooms.network.data.donation.SendDonationRequest
import com.rooms.network.data.editClub.ClubBannerUploadUrlRequest
import com.rooms.network.data.editroom.*
import com.rooms.network.data.notificaton.FollowActionRequest
import com.rooms.network.data.poll.AddPollData
import com.rooms.network.data.poll.SubmitPollResponseRequest
import com.rooms.network.data.registration.CreateRoomRegistrationRequest
import com.rooms.network.data.registration.DoRoomRegistrationRequest
import com.rooms.network.data.registration.EndRegistrationRequest
import com.rooms.network.data.registration.UpdateItemPriceRequest
import com.rooms.network.data.roomChat.ChatImageUploadRequest
import com.rooms.network.data.roomdetails.RaiseHandRequestBody
import com.rooms.network.data.roomsettings.RoomImageUploadUrlRequest
import com.rooms.network.data.roomsettings.UpdateRoomInfoRequest
import com.rooms.network.data.watchparty.CreateWatchPartyRequest
import com.rooms.network.data.zap.*
import com.rooms.network.data.zap.reaction.PostZapReactionRequest
import com.rooms.network.data.zap.upload.NewProgressRequestBody
import com.rooms.network.remote.data.CreateNewClubRequest
import com.rooms.network.remote.data.CreateNewRoomRequest
import com.rooms.network.remote.data.FacebookAuthParam
import com.rooms.network.remote.data.GoogleAuthParam
import com.rooms.network.reportUser.ReportUserRequest
import com.rooms.util.Constants.PRIMARY_CLUB_TOKEN
import com.rooms.util.RoomRemoteConfigHelper
import com.turnipstyle.util.RandomUtils.getDeviceLocale
import com.turnipstyle.util.RandomUtils.getUniqueDeviceId
import com.turnipstyle.util.RandomUtils.getVersionAndBuildNumber
import gg.turnip.streamer.network.data.overlay.GetOverlayUrlRequestBody
import gg.turnip.auth.util.AuthUtils
import gg.turnip.auth.util.Prefs
import gg.turnip.streamer.BuildConfig
import gg.turnip.streamer.network.remote.NullOrEmptyConverterFactory
import gg.turnip.streamer.network.remote.RetrofitInternetCheckInterceptor
import gg.turnip.streamer.utils.Config
import gg.turnip.streamer.utils.StreamerRemoteConfig
import okhttp3.*
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Call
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

        var interceptor = HttpLoggingInterceptor().apply {
            // todo changes based on url, only keep it Leve.None for S3 url upload request Otherwise keep it to Level.Body
            level = HttpLoggingInterceptor.Level.BODY

        }
        val token = AuthUtils.getAccessToken()
        Log.d("Mukesh", "initRetrofit: $token")
        val client = OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS) //10 sec - test
            .readTimeout(120, TimeUnit.SECONDS)
            .writeTimeout(120, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .apply {
                networkInterceptors().add(
                    Interceptor { chain ->
                        val original = chain.request()
                        val requestBuilder = original.newBuilder()
                            .method(original.method(), original.body())
                            .addHeader("OS", android.os.Build.VERSION.RELEASE)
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
                            .addHeader("x-api-key", RoomRemoteConfigHelper.getString("android_x_api_secret_key") ?: "")


                        if (Prefs.getString(PRIMARY_CLUB_TOKEN).isNotEmpty()) {
                            requestBuilder.addHeader("x-profile",Prefs.getString(PRIMARY_CLUB_TOKEN))
                        }

                        if (AuthUtils.isUserTokenPresent() && isAuthenticatedRequest(original.url().toString())) {
                            requestBuilder.addHeader(
                                "Authorization", "Bearer $token"
                            )
                        }
                        val request = requestBuilder.build()
                        chain.proceed(request)
                    })
                if (BuildConfig.DEBUG) {
                    addInterceptor(interceptor)
                    addNetworkInterceptor(StethoInterceptor())
                }
                addInterceptor(RetrofitInternetCheckInterceptor(context))
            }



        return Retrofit.Builder().baseUrl(baseUrl)
            .addConverterFactory( NullOrEmptyConverterFactory())
            .addConverterFactory(GsonConverterFactory.create())
            .client(client.build())
            .build()
    }


    private fun initServices(retrofit: Retrofit?) {
        if (retrofit != null)
            apiService = retrofit.create(ApiService::class.java)
    }

    suspend fun getRoomsHomeList() = apiService.getRoomsHomeList()

    suspend fun getPersonalRoomList() = apiService.getPersonalRoomList()

    suspend fun getRoomDetails(roomId: String?) = apiService.getRoomDetails(roomId)

    suspend fun addOrEditRoomInfo(editRoomInfoRequest: EditRoomInfoRequest, roomId: String) =
        apiService.addOrEditRoomInfo(roomId, editRoomInfoRequest)


    suspend fun getRecommendedProfileListForFollow() = apiService.getRecommendedProfileListForFollow()
    suspend fun getAllInterestList() = apiService.getAllInterestList()
    suspend fun getAllZapsForProfile(profileId:String,startToken: String?) =
        apiService.getAllZapsForProfile(profileId,startToken)

    suspend fun getAllZapsForHome(limit:Int, startToken: String) =
        apiService.getAllZapsForHome(limit, startToken)

    suspend fun setUserInterest(setUserInterestRequest:SetUserInterestRequest) =
        apiService.setUserInterest(setUserInterestRequest)

    suspend fun getAllZapsForExplore(limit:Int ,feedId:String,startToken:String) =
        apiService.getAllZapsForExplore(limit,feedId,startToken)

    suspend fun getProfileListForSearchText(searchText:String) =
        apiService.getProfileListForSearchText(searchText)

    suspend fun getAllZapsForOpenExplore(limit:Int ,feedId:String,startToken:String) =
        apiService.getAllZapsForOpenExplore(limit,feedId,startToken)

    suspend fun deleteZap(zapId: String) =
        apiService.deleteZap(zapId)


    suspend fun getAllZapInDepthOf(zapId: String) =
        apiService.getAllZapInDepthOfZap(zapId)

    suspend fun getAllZapBackForZap(zapId: String) =
        apiService.getAllZapBackForZap(zapId)

    suspend fun postZapReaction(zapId: String, postZapReactionRequest: PostZapReactionRequest) =
        apiService.postZapReaction(zapId, postZapReactionRequest)

    suspend fun getAllReactionsOnZap(zapId: String) =
        apiService.getAllReactionsOnZap(zapId)

    suspend fun deleteZapReaction(zapId: String) =
        apiService.deleteZapReaction(zapId)

    suspend fun removeRecommendedZap(zapId: String) =
        apiService.removeRecommendedZap(zapId)

    suspend fun removeRecommendedZapChainId(request: RecommendLessRequest) =
        apiService.removeRecommendedZapChain(RecommendLessRequestBody(request))

    suspend fun getClubDetails(clubId: String) = apiService.getClubDetails(clubId)

    suspend fun getRoomMembers(roomId: String) = apiService.getRoomMembers(roomId)

    suspend fun getClubMembers(clubId: String) = apiService.getClubMembers(clubId)

    suspend fun getFollowers(clubId: String, index: Int) = apiService.getFollowers(clubId,index)

    suspend fun getFollowings(clubId: String, index: Int) = apiService.getFollowing(clubId,index)

    suspend fun createNewRoom(createNewRoomRequest: CreateNewRoomRequest) =
        apiService.createNewRoom(createNewRoomRequest)

    suspend fun createNewClub(createNewClubRequest: CreateNewClubRequest) =
        apiService.createNewClub(createNewClubRequest)

    suspend fun deleteRoom(roomId: String) = apiService.deleteRoom(roomId)

    suspend fun deleteClub(clubId: String) = apiService.deleteClub(clubId)

    suspend fun getInvitedRoomDetails(roomId: String) = apiService.getInvitedRoomDetails(roomId)

    suspend fun joinInvitedRoom(roomId: String) = apiService.joinInvitedRoom(roomId)

    suspend fun joinInvitedClub(clubId: String) = apiService.joinInvitedClub(clubId)

    suspend fun googleAuth(auth: GoogleAuthParam,createAccountIfNotExist: Boolean ) = apiService.googleAuth(auth,createAccountIfNotExist)

    suspend fun facebookAuth(auth: FacebookAuthParam,createAccountIfNotExist: Boolean ) = apiService.facebookAuth(auth,createAccountIfNotExist)

    suspend fun removeUserFromRoom(roomId: String, userId: String) =
        apiService.removeUserFromRoom(roomId, userId)

    suspend fun banUserFromRoom(clubId: String, userId: String) =
        apiService.banUserFromRoom(clubId, userId)

    suspend fun removeUserFromClub(clubId: String, userId: String) =
        apiService.removeUserFromClub(clubId, userId)

    suspend fun updateRoomDetails(roomId: String, updateRoomInfoRequest: UpdateRoomInfoRequest) =
        apiService.updateRoomDetails(roomId, updateRoomInfoRequest)

    suspend fun updateRoomBanner(roomId: String, updateRoomInfoRequest: UpdateRoomBannerRequest) =
        apiService.updateRoomBanner(roomId, updateRoomInfoRequest)

    suspend fun updateClubDetails(clubId: String, updateClubInfoRequest: UpdateClubInfoRequest) =
        apiService.updateClubDetails(clubId, updateClubInfoRequest)

    suspend fun updateClubBanner(clubId: String, updateClubInfoRequest: UpdateClubBannerRequest) =
        apiService.updateClubBanner(clubId, updateClubInfoRequest)

    suspend fun muteUserInRoom(roomId: String, userId: String) =
        apiService.muteUserInRoom(roomId, userId)

    suspend fun leaveClub(clubId: String) = apiService.leaveClub(clubId)
    suspend fun createRoomRegistration(
        roomId: String?,
        createRoomRegistrationRequest: CreateRoomRegistrationRequest
    ) = apiService.createRoomRegistration(roomId, createRoomRegistrationRequest)

    suspend fun getAllRegistrationFields() = apiService.getAllRegistrationFields()
    suspend fun doRoomRegistration(roomRegistrationRequest: DoRoomRegistrationRequest) =
        apiService.doRoomRegistration(roomRegistrationRequest)

    suspend fun sendDonation(sendDonationRequest: SendDonationRequest) =
        apiService.sendDonation(sendDonationRequest)

    suspend fun reportUser(roomId: String, memberId: String, reportUserRequest: ReportUserRequest) =
        apiService.reportUser(roomId, memberId, reportUserRequest)

    suspend fun getDonations(roomId: String) =
        apiService.getDonations(roomId)

    suspend fun enableDonations(roomId: String) =
        apiService.enableDonation(roomId)

    suspend fun editAudioLobbySettings(
        roomId: String,
        editAudioLobbySettingsRequest: EditAudioLobbySettingsRequest
    ) =
        apiService.editAudioLobbySettings(roomId, editAudioLobbySettingsRequest)

    suspend fun endRoomRegistration(
        endRegistrationRequest: EndRegistrationRequest,
        roomId: String
    ) = apiService.endRoomRegistration(roomId, endRegistrationRequest)

    suspend fun updateRoomPrice(roomId: String, request: UpdateItemPriceRequest) =
        apiService.updateRoomPrice(roomId, request)

    suspend fun makeUserAsAdmin(
        clubId: String,
        memberId: String,
        updateClubRequest: UpdateClubDetailsRequest
    ) = apiService.editUserClubRole(clubId, memberId, updateClubRequest)

    suspend fun changeUserAudioLobbyRole(
        roomId: String,
        memberId: String,
        changeUserAudioLobbyRoleRequest: ChangeUserAudioLobbyRoleRequest
    ) = apiService.changeUserAudioLobbyRole(roomId, memberId, changeUserAudioLobbyRoleRequest)

    suspend fun updateHostNote(roomId: String, note: UpdateHostNote) =
        apiService.updateHostNote(roomId, note)

    suspend fun getRoomRegistrationEntries(roomId: String) =
        apiService.getRoomRegistrationEntries(roomId)

    suspend fun raiseHandForRoom(roomId: String, raiseHandRequestBody: RaiseHandRequestBody) =
        apiService.raiseHandForRoom(roomId, raiseHandRequestBody)

    suspend fun updateRoomReaction(roomID: String, reaction: ChangeRoomReactionRequest) =
        apiService.updateRoomReaction(roomID, reaction)

    suspend fun createWatchParty(roomId: String, request: CreateWatchPartyRequest) =
        apiService.createWatchParty(roomId, request)

    suspend fun deleteWatchParty(roomId: String) = apiService.deleteWatchParty(roomId)

    suspend fun getChatFileUploadUrl(data: ChatImageUploadRequest) =
        apiService.getChatFileUploadUrl(
            data.mimeType,
            data.size,
            data.reason,
            data.roomId,
            data.clubId
        )

    suspend fun getUploadUrl(data: GetOverlayUrlRequestBody) =
        apiService.getUploadUrl(data.mimeType, data.size, data.reason)

    suspend fun getUploadUrlForClubImage(data: ClubImageUploadUrlRequest) =
        apiService.getUploadUrlForClubImage(data.mimeType, data.size, data.reason, data.clubId)

    suspend fun getUploadUrlForRoomImage(data: RoomImageUploadUrlRequest) =
        apiService.getUploadUrlForRoomImage(data.mimeType, data.size, data.reason, data.roomId)

    suspend fun getUploadUrlForClubBanner(data: ClubBannerUploadUrlRequest) =
        apiService.getUploadUrlForClubImage(data.mimeType, data.size, data.reason, data.clubId)

    suspend fun getUploadUrlForRoomBanner(data: RoomBannerUploadUrlRequest) =
        apiService.getUploadUrlForRoomImage(data.mimeType, data.size, data.reason, data.roomId)

    suspend fun getUploadUrlForZapBack(data: ZapBackUploadUrlRequest) =
        apiService.getUploadUrlForZapBack(data.mimeType, data.size, data.reason, data.clubId)

    suspend fun postZapBack(data: PostZapBackRequest) =
        apiService.postZapBack(postZapBackRequest = data)

    suspend fun postNewZap(data: PostNewZapRequest) =
        apiService.postNewZap(postNewZapRequest = data)

    suspend fun uploadImageChat(url: String, file: File): Response<ResponseBody> {
        val requestFile = RequestBody.create(MediaType.parse("application/octet-stream"), file);
//        val body = MultipartBody.Part.createFormData("turnip_overlay",file.name,requestFile)
        return apiService.uploadImageChat(url, requestFile)
    }

    suspend fun uploadImage(url: String, file: NewProgressRequestBody): Call<Any> {
        return apiService.uploadFile(url,file)
    }

    // when uploading images to s3 this method returns false.
    private fun isAuthenticatedRequest(url: String): Boolean = when {
        url.contains(".turnip.gg/") -> true
        else -> false
    }

    suspend fun toggleSlowModeForChats(
        roomId: String,
        toggleSlowModelRequest: EditChatSettingsRequest
    ) = apiService.toggleSlowModeForChats(roomId, toggleSlowModelRequest)

    suspend fun fetchAuditLogsRoom(roomId: String, index: Int, limit: Int) =
        apiService.fetchAuditLogsRoom(roomId, index, limit)

    suspend fun fetchAuditLogsClub(clubId: String, index: Int, limit: Int) =
        apiService.fetchAuditLogsClub(clubId, index, limit)

    suspend fun downloadFile(fileUrl: String) = apiService.downloadFile(fileUrl)

    suspend fun addPoll(createPollRequest: AddPollData) = apiService.addPoll(createPollRequest)

    suspend fun submitPollResponse(submitPoll: SubmitPollResponseRequest) =
        apiService.submitPollResponse(submitPoll)

    suspend fun endPoll(pollId: String) = apiService.endPoll(pollId)

    suspend fun getPollSummary(pollId: String) = apiService.getPollSummary(pollId)

    suspend fun deletePoll(pollId: String) = apiService.deletePoll(pollId)

    suspend fun endRoom(roomId: String) = apiService.endRoom(roomId)

    suspend fun roomStats(roomId: String) = apiService.roomStats(roomId)

    suspend fun updateClubSubscription(clubId: String, request: ClubNotificationsRequest) =
        apiService.updateClubSubscription(clubId, request)

    suspend fun getMyClubs() = apiService.getMyClubs()

    suspend fun followClub(clubId : String,follow : Boolean) = apiService.followClub(clubId, FollowRequestBody((follow)))

    suspend fun getAllNotifications(read : Boolean) = apiService.getAllNotifications(read)

    suspend fun getMeData(accessToken :String,userCountry:String) = apiService.getMeData(accessToken, userCountry)

    suspend fun getStickers() = apiService.getStickers()

    suspend fun getOverlays() = apiService.getOverlays()

    suspend fun getZapStatus(zapId: String) = apiService.getZapStatus(zapId)

    suspend fun getReactions() = apiService.getReactions()

    suspend fun getFollowRequests(clubId: String) = apiService.getFollowRequests(clubId)

    suspend fun followAction(followActionRequest: FollowActionRequest) = apiService.followAction(followActionRequest)

    suspend fun getRecommendedFriends() = apiService.getRecommendedFriends()

    suspend fun addBesties(addBestieRequest: AddBestiesRequestBody) = apiService.addBesties(addBestieRequest)

}


