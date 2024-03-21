package com.rooms.network.remote

import android.content.Context
import androidx.lifecycle.MutableLiveData
import com.example.rooms_ui.BuildConfig
import com.facebook.stetho.okhttp3.StethoInterceptor
import com.rooms.database.TurnipRoomDatabaseClient
import com.rooms.network.data.audioLobby.ChangeRoomReactionRequest
import com.rooms.network.data.audioLobby.ChangeUserAudioLobbyRoleRequest
import com.rooms.network.data.clubdetail.AddBestiesRequestBody
import com.rooms.network.data.clubdetail.FollowRequestBody
import com.rooms.network.data.clubsettings.ClubImageUploadUrlRequest
import com.rooms.network.data.clubsettings.ClubNotificationsRequest
import com.rooms.network.data.clubsettings.UpdateClubBannerRequest
import com.rooms.network.data.clubsettings.UpdateClubDetailsRequest
import com.rooms.network.data.clubsettings.UpdateClubInfoRequest
import com.rooms.network.data.donation.SendDonationRequest
import com.rooms.network.data.editClub.ClubBannerUploadUrlRequest
import com.rooms.network.data.editroom.EditAudioLobbySettingsRequest
import com.rooms.network.data.editroom.EditChatSettingsRequest
import com.rooms.network.data.editroom.EditRoomInfoRequest
import com.rooms.network.data.editroom.RoomBannerUploadUrlRequest
import com.rooms.network.data.editroom.UpdateHostNote
import com.rooms.network.data.editroom.UpdateRoomBannerRequest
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
import com.rooms.network.data.zap.PostAiZapRequestBody
import com.rooms.network.data.zap.PostNewZapRequest
import com.rooms.network.data.zap.PostZapBackRequest
import com.rooms.network.data.zap.RecommendLessRequest
import com.rooms.network.data.zap.RecommendLessRequestBody
import com.rooms.network.data.zap.SetUserInterestRequest
import com.rooms.network.data.zap.ZapBackUploadUrlRequest
import com.rooms.network.data.zap.ZapFeedChainItem
import com.rooms.network.data.zap.ZapListForExplore
import com.rooms.network.data.zap.ZapListForHome
import com.rooms.network.data.zap.ZapListForHomeBody
import com.rooms.network.data.zap.invite.MarkInvitedRequest
import com.rooms.network.data.zap.reaction.PostZapReactionRequest
import com.rooms.network.data.zap.upload.NewProgressRequestBody
import com.rooms.network.remote.data.CreateNewClubRequest
import com.rooms.network.remote.data.CreateNewRoomRequest
import com.rooms.network.remote.data.FacebookAuthParam
import com.rooms.network.remote.data.GoogleAuthParam
import com.rooms.network.remote.data.MeResponse
import com.rooms.network.reportUser.ReportUserRequest
import com.rooms.util.Constants.PRIMARY_CLUB_TOKEN
import com.rooms.util.RoomRemoteConfigHelper
import com.turnipstyle.util.RandomUtils.getDeviceLocale
import com.turnipstyle.util.RandomUtils.getUniqueDeviceId
import com.turnipstyle.util.RandomUtils.getVersionAndBuildNumber
import gg.turnip.auth.util.AuthUtils
import gg.turnip.auth.util.Prefs
import gg.turnip.streamer.network.data.overlay.GetOverlayUrlRequestBody
import gg.turnip.streamer.network.remote.Cached
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.NullOrEmptyConverterFactory
import gg.turnip.streamer.network.remote.RetrofitInternetCheckInterceptor
import gg.turnip.streamer.network.remote.StatefulResponseHandlerWithLiveEvent
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.utils.LiveEvent
import gg.turnip.streamer.utils.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okhttp3.Interceptor
import okhttp3.MediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.ResponseBody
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

    private val TAG = ApiClient::class.java.name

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
        val client = OkHttpClient.Builder().connectTimeout(60, TimeUnit.SECONDS) //10 sec - test
            .readTimeout(120, TimeUnit.SECONDS).writeTimeout(120, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true).apply {
                networkInterceptors().add(Interceptor { chain ->
                    val original = chain.request()
                    val requestBuilder =
                        original.newBuilder().method(original.method(), original.body())
                            .addHeader("OS", android.os.Build.VERSION.RELEASE).addHeader(
                                "App-Version", getVersionAndBuildNumber(context).first
                            ).addHeader(
                                "Platform", "Android"
                            ).addHeader(
                                "Build-Number", getVersionAndBuildNumber(context).second
                            ).addHeader(
                                "Unique-Device-Id", getUniqueDeviceId(context)
                            ).addHeader("Accept-Language", getDeviceLocale()).addHeader(
                                "x-api-key",
                                RoomRemoteConfigHelper.getString("android_x_api_secret_key") ?: ""
                            )


                    if (Prefs.getString(PRIMARY_CLUB_TOKEN).isNotEmpty()) {
                        requestBuilder.addHeader(
                            "x-profile", Prefs.getString(PRIMARY_CLUB_TOKEN)
                        )
                    }

                    if (AuthUtils.isUserTokenPresent() && isAuthenticatedRequest(
                            original.url().toString()
                        )
                    ) {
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
            .addConverterFactory(NullOrEmptyConverterFactory())
            .addConverterFactory(GsonConverterFactory.create()).client(client.build()).build()
    }


    private fun initServices(retrofit: Retrofit?) {
        if (retrofit != null) apiService = retrofit.create(ApiService::class.java)
    }

    suspend fun getRoomsHomeList() = apiService.getRoomsHomeList()

    suspend fun getPersonalRoomList() = apiService.getPersonalRoomList()

    suspend fun getRoomDetails(roomId: String?) = apiService.getRoomDetails(roomId)

    suspend fun addOrEditRoomInfo(editRoomInfoRequest: EditRoomInfoRequest, roomId: String) =
        apiService.addOrEditRoomInfo(roomId, editRoomInfoRequest)


    suspend fun getRecommendedProfileListForFollow() =
        apiService.getRecommendedProfileListForFollow()

    suspend fun getAllInterestList() = apiService.getAllInterestList()
    suspend fun getAllZapsForProfile(profileId: String, startToken: String?) =
        apiService.getAllZapsForProfile(profileId, startToken)

    suspend fun getAllZapsForHome(
        limit: Int,
        startToken: String,
        _allZapList: MutableLiveData<StatefulResult<LiveEvent<ZapListForHome>>>,
        _nextPageZapList: MutableLiveData<StatefulResult<LiveEvent<ZapListForHome>>>,
        scope: CoroutineScope,
        context: Context
    ) {
        var result: Response<ZapListForHome>? = null
        val savedZapList =
            TurnipRoomDatabaseClient.instance.zapListForHomeResponseDao().getZapListForHome()
        scope.launch {
            Log.d(TAG, "called Friends Feed API")
            val allSavedZapChains: MutableList<ZapFeedChainItem> =
                emptyList<ZapFeedChainItem>().toMutableList()
            var lastSavedToken: String? = null
            var lastSavedFeedId: String? = null
            savedZapList?.forEachIndexed { index, item ->
                item?.data?.rows?.let { allSavedZapChains.addAll(it) }
                lastSavedToken = item?.data?.nextToken
                lastSavedFeedId = item?.data?.feedId
            }
            StatefulResponseHandlerWithLiveEvent(_allZapList) {
                result = apiService.getAllZapsForHome(limit, startToken)
                Log.d(TAG, "saving new fetched friends feed zapList Data to DB ${result?.body()}")
                TurnipRoomDatabaseClient.instance.zapListForHomeResponseDao()
                    .deleteAllSavedZapListForHome()
                result?.body()?.let {
//                    it.data.rows?.forEachIndexed { index, zapFeedChainItem ->
//                        if (zapFeedChainItem.widgetType == "UserTopicFirst") {
//                            it.data.rows.removeAt(index)
//                        }
//                    }
                    TurnipRoomDatabaseClient.instance.zapListForHomeResponseDao()
                        .saveZapListForHome(it)
                }
                result!!
            }.handleResponse(
                context, savedZapList != null, (ZapListForHome(
                    0, ZapListForHomeBody(allSavedZapChains, lastSavedToken, lastSavedFeedId, null)
                ))

            )
        }
        scope.launch {
            delay(2000)
            Log.d(TAG, "checking if no data is returned from friends feed API after 2 seconds also")
            if (_allZapList.value is Loading) {
                val savedZapList = TurnipRoomDatabaseClient.instance.zapListForHomeResponseDao()
                    .getZapListForHome()
                if (savedZapList.isNullOrEmpty().not()) {
                    Log.d(TAG, "returning last saved friends feed ZapList ${savedZapList}")
                    val allSavedZapChains: MutableList<ZapFeedChainItem> =
                        emptyList<ZapFeedChainItem>().toMutableList()
                    var lastSavedToken: String? = null
                    var lastSavedFeedId: String? = null
                    savedZapList?.forEachIndexed { index, item ->
                        item?.data?.rows?.let { allSavedZapChains.addAll(it) }
                        lastSavedToken = item?.data?.nextToken
                        lastSavedFeedId = item?.data?.feedId
                    }
                    _allZapList.postValue(
                        Cached(
                            LiveEvent(
                                ZapListForHome(
                                    0, ZapListForHomeBody(
                                        allSavedZapChains, lastSavedToken, lastSavedFeedId, null
                                    )
                                )
                            ), false
                        )
                    )
                }
            }
        }
    }

    suspend fun getNextPageZapsForHome(
        limit: Int,
        startToken: String,
        _nextPageZapList: MutableLiveData<StatefulResult<LiveEvent<ZapListForHome>>>,
        scope: CoroutineScope,
        context: Context
    ) {
        var result: Response<ZapListForHome>? = null
        scope.launch {
            StatefulResponseHandlerWithLiveEvent(_nextPageZapList) {
                result = apiService.getAllZapsForHome(limit, startToken)
                Log.d(TAG, "saving next friends feed fetched ZapList data to DB ${result?.body()}")
                result?.body()?.let {
                    TurnipRoomDatabaseClient.instance.zapListForHomeResponseDao()
                        .saveZapListForHome(it)
                }
                result!!
            }.handleResponse(
                context
            )
        }
    }

    suspend fun getAllZapsForExplore(
        limit: Int,
        startToken: String,
        feedId: String,
        _allZapList: MutableLiveData<StatefulResult<LiveEvent<ZapListForHome>>>,
        scope: CoroutineScope,
        context: Context
    ) {
        var result: Response<ZapListForHome>? = null
        val savedZapList =
            TurnipRoomDatabaseClient.instance.zapListForExploreResponseDao().getZapListForExplore()
        scope.launch {
            Log.d(TAG, "called Explore Feed API")
            val allSavedZapChains: MutableList<ZapFeedChainItem> =
                emptyList<ZapFeedChainItem>().toMutableList()
            var lastSavedToken: String? = null
            var lastSavedFeedId: String? = null
            savedZapList?.forEachIndexed { index, item ->
                item?.data?.rows?.let { allSavedZapChains.addAll(it) }
                lastSavedToken = item?.data?.nextToken
                lastSavedFeedId = item?.data?.feedId
            }
            StatefulResponseHandlerWithLiveEvent(_allZapList) {
                result = apiService.getAllZapsForExplore(limit, feedId, startToken)
                Log.d(TAG, "saving new fetched explore feed zapList Data to DB ${result?.body()}")
                TurnipRoomDatabaseClient.instance.zapListForExploreResponseDao()
                    .deleteAllSavedZapListForExplore()
                val convertedToExploreResult = convertZapListForHomeToExplore(result)
                if (convertedToExploreResult != null) {
                    TurnipRoomDatabaseClient.instance.zapListForExploreResponseDao()
                        .saveZapListForExplore(convertedToExploreResult)
                }
                result!!
            }.handleResponse(
                context, savedZapList != null, (ZapListForHome(
                    0, ZapListForHomeBody(allSavedZapChains, lastSavedToken, lastSavedFeedId, null)
                ))
            )
        }

        scope.launch {
            delay(2000)
            Log.d(TAG, "checking if no data is returned from explore feed API after 2 seconds also")
            if (_allZapList.value is Loading) {
                val savedZapList = TurnipRoomDatabaseClient.instance.zapListForExploreResponseDao()
                    .getZapListForExplore()
                if (savedZapList.isNullOrEmpty().not()) {
                    Log.d(TAG, "returning last saved explore feed ZapList ${savedZapList}")
                    val allSavedZapChains: MutableList<ZapFeedChainItem> =
                        emptyList<ZapFeedChainItem>().toMutableList()
                    var lastSavedToken: String? = null
                    var lastSavedFeedId: String? = null
                    savedZapList?.forEachIndexed { index, item ->
                        item?.data?.rows?.let { allSavedZapChains.addAll(it) }
                        lastSavedToken = item?.data?.nextToken
                        lastSavedFeedId = item?.data?.feedId
                    }
                    _allZapList.postValue(
                        Cached(
                            LiveEvent(
                                ZapListForHome(
                                    0, ZapListForHomeBody(
                                        allSavedZapChains, lastSavedToken, lastSavedFeedId, null
                                    )
                                )
                            ), false
                        )
                    )
                }
            }
        }

    }


    suspend fun getNextPageZapsForExplore(
        limit: Int,
        startToken: String,
        feedId: String,
        _nextPageZapList: MutableLiveData<StatefulResult<LiveEvent<ZapListForHome>>>,
        scope: CoroutineScope,
        context: Context
    ) {
        var result: Response<ZapListForHome>? = null
        scope.launch {
            StatefulResponseHandlerWithLiveEvent(_nextPageZapList) {
                result = apiService.getAllZapsForExplore(limit, feedId, startToken)
                Log.d(TAG, "saving next friends feed fetched ZapList data to DB ${result?.body()}")
                val convertedToExploreResult = convertZapListForHomeToExplore(result)
                if (convertedToExploreResult != null) {
                    TurnipRoomDatabaseClient.instance.zapListForExploreResponseDao()
                        .saveNextPageZapListForExplore(convertedToExploreResult)
                }
                result!!
            }.handleResponse(
                context
            )
        }
    }

    private fun convertZapListForExploreToHome(savedZapList: ZapListForExplore): ZapListForHome {
        val zapListForHome = ZapListForHome(savedZapList.id, savedZapList.data)
        return zapListForHome
    }

    private fun convertZapListForHomeToExplore(result: Response<ZapListForHome>?): ZapListForExplore? {
        val zapListForExplore = result?.body()?.data?.let {
            result?.body()?.id?.let { it1 ->
                ZapListForExplore(
                    it1, it
                )
            }
        }
        return zapListForExplore
    }

    suspend fun setUserInterest(setUserInterestRequest: SetUserInterestRequest) =
        apiService.setUserInterest(setUserInterestRequest)


    suspend fun getProfileListForSearchText(searchText: String) =
        apiService.getProfileListForSearchText(searchText)

    suspend fun getAllZapsForOpenExplore(limit: Int, feedId: String, startToken: String) =
        apiService.getAllZapsForOpenExplore(limit, feedId, startToken)

    suspend fun deleteZap(zapId: String) = apiService.deleteZap(zapId)


    suspend fun getAllZapInDepthOf(zapId: String) = apiService.getAllZapInDepthOfZap(zapId)

    suspend fun getAllZapBackForZap(zapId: String) = apiService.getAllZapBackForZap(zapId)

    suspend fun postZapReaction(zapId: String, postZapReactionRequest: PostZapReactionRequest) =
        apiService.postZapReaction(zapId, postZapReactionRequest)

    suspend fun getAllReactionsOnZap(zapId: String) = apiService.getAllReactionsOnZap(zapId)

    suspend fun deleteZapReaction(zapId: String) = apiService.deleteZapReaction(zapId)

    suspend fun removeRecommendedZap(zapId: String) = apiService.removeRecommendedZap(zapId)

    suspend fun removeRecommendedZapChainId(request: RecommendLessRequest) =
        apiService.removeRecommendedZapChain(RecommendLessRequestBody(request))

    suspend fun getClubDetails(clubId: String) = apiService.getClubDetails(clubId)

    suspend fun getRoomMembers(roomId: String) = apiService.getRoomMembers(roomId)

    suspend fun getClubMembers(clubId: String) = apiService.getClubMembers(clubId)

    suspend fun getFollowers(clubId: String, index: Int) = apiService.getFollowers(clubId, index)

    suspend fun getFollowings(clubId: String, index: Int) = apiService.getFollowing(clubId, index)

    suspend fun createNewRoom(createNewRoomRequest: CreateNewRoomRequest) =
        apiService.createNewRoom(createNewRoomRequest)

    suspend fun createNewClub(createNewClubRequest: CreateNewClubRequest) =
        apiService.createNewClub(createNewClubRequest)

    suspend fun deleteRoom(roomId: String) = apiService.deleteRoom(roomId)

    suspend fun deleteClub(clubId: String) = apiService.deleteClub(clubId)

    suspend fun getInvitedRoomDetails(roomId: String) = apiService.getInvitedRoomDetails(roomId)

    suspend fun joinInvitedRoom(roomId: String) = apiService.joinInvitedRoom(roomId)

    suspend fun joinInvitedClub(clubId: String) = apiService.joinInvitedClub(clubId)

    suspend fun googleAuth(auth: GoogleAuthParam, createAccountIfNotExist: Boolean) =
        apiService.googleAuth(auth, createAccountIfNotExist)

    suspend fun facebookAuth(auth: FacebookAuthParam, createAccountIfNotExist: Boolean) =
        apiService.facebookAuth(auth, createAccountIfNotExist)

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
        roomId: String?, createRoomRegistrationRequest: CreateRoomRegistrationRequest
    ) = apiService.createRoomRegistration(roomId, createRoomRegistrationRequest)

    suspend fun getAllRegistrationFields() = apiService.getAllRegistrationFields()
    suspend fun doRoomRegistration(roomRegistrationRequest: DoRoomRegistrationRequest) =
        apiService.doRoomRegistration(roomRegistrationRequest)

    suspend fun sendDonation(sendDonationRequest: SendDonationRequest) =
        apiService.sendDonation(sendDonationRequest)

    suspend fun reportUser(roomId: String, memberId: String, reportUserRequest: ReportUserRequest) =
        apiService.reportUser(roomId, memberId, reportUserRequest)

    suspend fun getDonations(roomId: String) = apiService.getDonations(roomId)

    suspend fun enableDonations(roomId: String) = apiService.enableDonation(roomId)

    suspend fun editAudioLobbySettings(
        roomId: String, editAudioLobbySettingsRequest: EditAudioLobbySettingsRequest
    ) = apiService.editAudioLobbySettings(roomId, editAudioLobbySettingsRequest)

    suspend fun endRoomRegistration(
        endRegistrationRequest: EndRegistrationRequest, roomId: String
    ) = apiService.endRoomRegistration(roomId, endRegistrationRequest)

    suspend fun updateRoomPrice(roomId: String, request: UpdateItemPriceRequest) =
        apiService.updateRoomPrice(roomId, request)

    suspend fun makeUserAsAdmin(
        clubId: String, memberId: String, updateClubRequest: UpdateClubDetailsRequest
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
            data.mimeType, data.size, data.reason, data.roomId, data.clubId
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
        return apiService.uploadFile(url, file)
    }

    // when uploading images to s3 this method returns false.
    private fun isAuthenticatedRequest(url: String): Boolean = when {
        url.contains(".turnip.gg/") -> true
        else -> false
    }

    suspend fun toggleSlowModeForChats(
        roomId: String, toggleSlowModelRequest: EditChatSettingsRequest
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

    suspend fun followClub(clubId: String, follow: Boolean) =
        apiService.followClub(clubId, FollowRequestBody((follow)))

    suspend fun getAllNotifications(read: Boolean) = apiService.getAllNotifications(read)

    suspend fun getMeData(
        accessToken: String, userCountry: String, scope: CoroutineScope
    ): Response<MeResponse> {
        val fetchMeData = scope.async {
            val data = apiService.getMeData(accessToken, userCountry)
            data.body()
                ?.let {
                    TurnipRoomDatabaseClient.instance.meResponseDao().saveMeResponse(it)
                }
            Log.d(TAG, "saving new fetched me data to DB")
            return@async
        }
        fetchMeData.await()
        val savedResponse = TurnipRoomDatabaseClient.instance.meResponseDao().getMeResponse()
        if (savedResponse != null) {
            Log.d(TAG, "returning last saved me data")
            return Response.success(
                savedResponse, okhttp3.Response.Builder() //
                    .code(200).message("Returned Cached ME Data").protocol(Protocol.HTTP_1_1)
                    .request(Request.Builder().url("http://localhost/").build()).build()
            )
        }
        return Response.success(
            savedResponse, okhttp3.Response.Builder() //
                .code(200).message("Returned new fetched ME Data").protocol(Protocol.HTTP_1_1)
                .request(Request.Builder().url("http://localhost/").build()).build()
        )
    }

    suspend fun getInviteContactList() = apiService.getInviteContactList()
    suspend fun markInvitedForContact(markInvitedRequest: MarkInvitedRequest) =
        apiService.markInvitedForContact(markInvitedRequest)

    suspend fun inviteAllContacts() = apiService.inviteAll()

    suspend fun getStickers() = apiService.getStickers()

    suspend fun getOverlays() = apiService.getOverlays()

    suspend fun getZapStatus(zapId: String) = apiService.getZapStatus(zapId)

    suspend fun getReactions() = apiService.getReactions()

    suspend fun getFollowRequests(clubId: String) = apiService.getFollowRequests(clubId)

    suspend fun followAction(followActionRequest: FollowActionRequest) =
        apiService.followAction(followActionRequest)

    suspend fun getRecommendedFriends() = apiService.getRecommendedFriends()

    suspend fun addBesties(addBestieRequest: AddBestiesRequestBody) =
        apiService.addBesties(addBestieRequest)

    suspend fun getTagFeedDetails(tagId: String) = apiService.getTagFeedDetails(tagId)

    suspend fun getTagFeed(tagId: String,nextToken:String) = apiService.getTagFeed(tagId,nextToken)

    suspend fun postAIZap(data: PostAiZapRequestBody) =
        apiService.posAiZap(postAIZapRequest = data)

}


