package com.rooms.network.remote

import com.example.turnip_media_creator.data.CustomZapAssetsResponse
import com.rooms.network.data.audioLobby.ChangeRoomReactionRequest
import com.rooms.network.data.audioLobby.ChangeUserAudioLobbyRoleRequest
import com.rooms.network.data.audit.AuditDataResponse
import com.rooms.network.data.clubdetail.*
import com.rooms.network.data.clubsettings.ClubNotificationsRequest
import com.rooms.network.data.clubsettings.UpdateClubBannerRequest
import com.rooms.network.data.clubsettings.UpdateClubDetailsRequest
import com.rooms.network.data.clubsettings.UpdateClubInfoRequest
import com.rooms.network.data.createroom.CreateRoomResponse
import com.rooms.network.data.donation.GetDonationResponse
import com.rooms.network.data.donation.SendDonationRequest
import com.rooms.network.data.editroom.*
import com.rooms.network.data.notificaton.FollowActionRequest
import com.rooms.network.data.notificaton.FollowRequestsResponse
import com.rooms.network.data.notificaton.InAppNotificationsResponse
import com.rooms.network.data.poll.AddPollData
import com.rooms.network.data.poll.PollSummaryResponse
import com.rooms.network.data.poll.SubmitPollResponseRequest
import com.rooms.network.data.profile.SearchProfileResponse
import com.rooms.network.data.registration.*
import com.rooms.network.data.roomChat.ChatImageUploadUrlResponse
import com.rooms.network.data.roomInvite.JoinRoomResponse
import com.rooms.network.data.roomInvite.RoomInviteResponse
import com.rooms.network.data.roomList.PersonalRoomListResponse
import com.rooms.network.data.roomdetails.RaiseHandRequestBody
import com.rooms.network.data.roomdetails.RoomDetailsResponse
import com.rooms.network.data.roomdetails.RoomMembersResponse
import com.rooms.network.data.roomdetails.RoomStatsResponse
import com.rooms.network.data.roomhome.RoomsHomeResponse
import com.rooms.network.data.roomsettings.UpdateRoomInfoRequest
import com.rooms.network.data.search.FollowRecommendationResponse
import com.rooms.network.data.watchparty.CreateWatchPartyRequest
import com.rooms.network.data.zap.*
import com.rooms.network.data.zap.invite.InviteContactListResponse
import com.rooms.network.data.zap.invite.MarkInvitedRequest
import com.rooms.network.data.zap.reaction.CustomZapReactionsResponse
import com.rooms.network.data.zap.reaction.PostZapReactionRequest
import com.rooms.network.data.zap.reaction.ZapReactionResponse
import com.rooms.network.data.zap.tagFeed.TagFeedDetailsResponse
import com.rooms.network.data.zap.tagFeed.TagFeedResponse
import com.rooms.network.data.zap.upload.ZapUploadStateResponse
import com.rooms.network.remote.ApiConstant.FOLLOW_CLUB
import com.rooms.network.remote.data.*
import com.rooms.network.reportUser.ReportUserRequest
import gg.turnip.auth.network.data.MyClubsResponse
import gg.turnip.streamer.network.data.overlay.GetOverlayUrlResponse
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.*


interface ApiService {

    @GET(ApiConstant.ROOMS_HOME)
    suspend fun getRoomsHomeList(): Response<RoomsHomeResponse>

    @GET(ApiConstant.PERSONAL_ROOMS_LIST)
    suspend fun getPersonalRoomList(): Response<PersonalRoomListResponse>

    @GET(ApiConstant.INVITE_DETAILS)
    suspend fun getInvitedRoomDetails(
        @Path("inviteCode") inviteCode: String
    ): Response<RoomInviteResponse>

    @POST(ApiConstant.JOIN_ROOM)
    suspend fun joinInvitedRoom(
        @Path("inviteCode") inviteCode: String
    ): Response<JoinRoomResponse>

    @POST(ApiConstant.JOIN_CLUB)
    suspend fun joinInvitedClub(
        @Path("inviteCode") inviteCode: String
    ): Response<ClubDetailsResponse>

    @GET(ApiConstant.ROOM_DETAILS)
    suspend fun getRoomDetails(
        @Path("roomId") roomId: String?
    ): Response<RoomDetailsResponse>

    @GET(ApiConstant.ROOM_MEMBER_LIST)
    suspend fun getRoomMembers(
        @Path("roomId") roomId: String
    ): Response<RoomMembersResponse>

    @GET(ApiConstant.CLUB_MEMBER_LIST)
    suspend fun getClubMembers(
        @Path("clubId") roomId: String
    ): Response<RoomMembersResponse>

    @DELETE(ApiConstant.DELETE_ROOM)
    suspend fun deleteRoom(
        @Path("roomId") roomId: String
    ): Response<Any>

    @DELETE(ApiConstant.DELETE_CLUB)
    suspend fun deleteClub(
        @Path("clubId") clubId: String
    ): Response<Any>

    @GET(ApiConstant.CLUB_DETAILS)
    suspend fun getClubDetails(
        @Path("clubId") roomId: String
    ): Response<ClubDetailsResponse>

    @GET(ApiConstant.GET_RECOMMEND_PROFILE_FOR_FOLLOW)
    suspend fun getRecommendedProfileListForFollow(): Response<RecommendedProfileListResponse>

    @GET(ApiConstant.GET_ALL_INTEREST_LIST)
    suspend fun getAllInterestList(): Response<UserInterestFeedObject>

    @POST(ApiConstant.CREATE_NEW_CLUB)
    suspend fun createNewClub(
        @Body createNewClubRequest: CreateNewClubRequest
    ): Response<ClubDetailsResponse>

    @POST(ApiConstant.CREATE_NEW_ROOM)
    suspend fun createNewRoom(
        @Body createNewRoomRequest: CreateNewRoomRequest
    ): Response<CreateRoomResponse>

    @POST(ApiConstant.GOOGLE_AUTH)
    suspend fun googleAuth(
        @Body streamerGoogleAuthParam: GoogleAuthParam,
        @Query("createAccount") createAccount: Boolean = true
    ): Response<MeResponse>


    @POST(ApiConstant.FACEBOOK_AUTH)
    suspend fun facebookAuth(
        @Body streamerFBAuthParam: FacebookAuthParam,
        @Query("createAccount") createAccount: Boolean = true
    ): Response<MeResponse>

    @DELETE(ApiConstant.REMOVE_USER_FROM_ROOM)
    suspend fun removeUserFromRoom(
        @Path("roomId") roomId: String,
        @Path("userId") userId: String
    ): Response<Any>

    @POST(ApiConstant.BAN_USER_FROM_ROOM)
    suspend fun banUserFromRoom(
        @Path("roomId") roomId: String,
        @Path("userId") userId: String
    ): Response<ResponseBody>

    @POST(ApiConstant.MUTE_MEMBER)
    suspend fun muteUserInRoom(
        @Path("roomId") roomId: String,
        @Path("memberId") memberId: String
    ): Response<Any>

    @DELETE(ApiConstant.REMOVE_USER_FROM_CLUB)
    suspend fun removeUserFromClub(
        @Path("clubId") roomId: String,
        @Path("userId") userId: String
    ): Response<Any>

    @PATCH(ApiConstant.UPDATE_ROOM_DETAILS)
    suspend fun updateRoomDetails(
        @Path("roomId") roomId: String,
        @Body updateRoomInfoRequest: UpdateRoomInfoRequest
    ): Response<Any>

    @PATCH(ApiConstant.UPDATE_ROOM_DETAILS)
    suspend fun updateRoomBanner(
        @Path("roomId") roomId: String,
        @Body updateRoomInfoRequest: UpdateRoomBannerRequest
    ): Response<Any>

    @PATCH(ApiConstant.UPDATE_ROOM_DETAILS)
    suspend fun addOrEditRoomInfo(
        @Path("roomId") roomId: String,
        @Body editRoomInfoRequest: EditRoomInfoRequest
    ): Response<RoomDetailsResponse>

    @PATCH(ApiConstant.UPDATE_ROOM_DETAILS)
    suspend fun editAudioLobbySettings(
        @Path("roomId") roomId: String,
        @Body editRoomRequest: EditAudioLobbySettingsRequest
    ): Response<RoomDetailsResponse>

    @PATCH(ApiConstant.UPDATE_ROOM_DETAILS)
    suspend fun toggleSlowModeForChats(
        @Path("roomId") roomId: String,
        @Body slowModelRequest: EditChatSettingsRequest
    ): Response<RoomDetailsResponse>

    @PATCH(ApiConstant.UPDATE_CLUB_DETAILS)
    suspend fun updateClubDetails(
        @Path("clubId") roomId: String,
        @Body updateClubInfoRequest: UpdateClubInfoRequest
    ): Response<ClubDetailsResponse>

    @PATCH(ApiConstant.UPDATE_CLUB_DETAILS)
    suspend fun updateClubBanner(
        @Path("clubId") roomId: String,
        @Body updateClubInfoRequest: UpdateClubBannerRequest
    ): Response<Any>

    @POST(ApiConstant.LEAVE_CLUB)
    suspend fun leaveClub(@Path("clubId") clubId: String): Response<Any>

    @POST(ApiConstant.CREATE_ROOM_REGISTRATION)
    suspend fun createRoomRegistration(
        @Path("roomId") roomId: String?,
        @Body createRoomRegistrationRequest: CreateRoomRegistrationRequest
    ): Response<RoomDetailsResponse>

    @GET(ApiConstant.REGISTRATION_FIELDS)
    suspend fun getAllRegistrationFields(): Response<AllRegistrationFieldsResponse>

    @POST(ApiConstant.CREATE_ORDER)
    suspend fun doRoomRegistration(
        @Body roomRegistrationRequest: DoRoomRegistrationRequest
    ): Response<DoRegistrationResponse>

    @POST(ApiConstant.CREATE_ROOM_REGISTRATION)
    suspend fun endRoomRegistration(
        @Path("roomId") roomId: String,
        @Body endRoomRegistrationRequest: EndRegistrationRequest
    ): Response<RoomDetailsResponse>

    @POST(ApiConstant.CREATE_ROOM_REGISTRATION)
    suspend fun updateRoomPrice(
        @Path("roomId") roomId: String,
        @Body updateRequest: UpdateItemPriceRequest
    ): Response<RoomDetailsResponse>

    @POST(ApiConstant.CLUB_ROLE)
    suspend fun editUserClubRole(
        @Path("clubId") clubId: String, @Path("memberId") memberId: String,
        @Body updateClubRequest: UpdateClubDetailsRequest
    ): Response<Any>

    @POST(ApiConstant.AUDIO_ROOM_ROLE)
    suspend fun changeUserAudioLobbyRole(
        @Path("roomId") clubId: String, @Path("memberId") memberId: String,
        @Body changeUserAudioLobbyRequest: ChangeUserAudioLobbyRoleRequest
    ): Response<ResponseBody>


    @PATCH(ApiConstant.UPDATE_ROOM_DETAILS)
    suspend fun updateHostNote(
        @Path("roomId") roomId: String,
        @Body hostNote: UpdateHostNote
    ): Response<Any>

    @GET(ApiConstant.ROOM_REGISTRATION_DETAILS)
    suspend fun getRoomRegistrationEntries(@Path("roomId") roomId: String): Response<RoomRegistrationResponseDetails>

    @POST(ApiConstant.CREATE_ORDER)
    suspend fun sendDonation(
        @Body sendDonationRequest: SendDonationRequest
    ): Response<DoRegistrationResponse>


    @POST(ApiConstant.REPORT_USER)
    suspend fun reportUser(
        @Path("roomId") roomId: String, @Path("memberId") memberId: String,
        @Body reportUserRequest: ReportUserRequest
    ): Response<ResponseBody>

    @GET(ApiConstant.GET_DONATION)
    suspend fun getDonations(
        @Path("id") id: String
    ): Response<GetDonationResponse>

    @POST(ApiConstant.ENABLE_DONATION)
    suspend fun enableDonation(
        @Path("roomId") roomId: String
    ): Response<RoomDetailsResponse>

    @POST(ApiConstant.RAISE_HAND)
    suspend fun raiseHandForRoom(
        @Path("roomId") roomId: String,
        @Body request: RaiseHandRequestBody
    ): Response<Any>

    @POST(ApiConstant.UPDATE_ROOM_REACTION)
    suspend fun updateRoomReaction(
        @Path("roomId") roomId: String,
        @Body request: ChangeRoomReactionRequest
    ): Response<Any>

    @POST(ApiConstant.CREATE_WATCH_PARTY)
    suspend fun createWatchParty(
        @Path("roomId") roomId: String,
        @Body request: CreateWatchPartyRequest
    ): Response<Any>

    @DELETE(ApiConstant.CREATE_WATCH_PARTY)
    suspend fun deleteWatchParty(
        @Path("roomId") roomId: String,
    ): Response<Any>

    @GET(ApiConstant.GET_UPLOAD_URL)
    suspend fun getChatFileUploadUrl(
        @Query("mimeType") mimeType: String,
        @Query("size") size: Long,
        @Query("reason") reason: String,
        @Query("roomId") roomId: String,
        @Query("clubId") clubId: String
    )
            : Response<ChatImageUploadUrlResponse>

    @GET(ApiConstant.GET_UPLOAD_URL)
    suspend fun getUploadUrl(
        @Query("mimeType") mimeType: String,
        @Query("size") size: Long,
        @Query("reason") reason: String
    ): Response<GetOverlayUrlResponse>

    @GET(ApiConstant.GET_UPLOAD_URL)
    suspend fun getUploadUrlForClubImage(
        @Query("mimeType") mimeType: String,
        @Query("size") size: Long,
        @Query("reason") reason: String,
        @Query("clubId") clubId: String

    ): Response<GetOverlayUrlResponse>

    @GET(ApiConstant.GET_UPLOAD_URL)
    suspend fun getUploadUrlForRoomImage(
        @Query("mimeType") mimeType: String,
        @Query("size") size: Long,
        @Query("reason") reason: String,
        @Query("roomId") roomId: String
    ): Response<GetOverlayUrlResponse>

    @GET(ApiConstant.GET_UPLOAD_URL)
    suspend fun getUploadUrlForZapBack(
        @Query("mimeType") mimeType: String,
        @Query("size") size: Long,
        @Query("reason") reason: String,
        @Query("clubId") roomId: String
    ): Response<ZapImageUploadUrlResponse>

    @POST(ApiConstant.POST_ZAP_BACK)
    suspend fun postZapBack(
        @Body postZapBackRequest: PostZapBackRequest
    ): Response<PostZapBackResponse>

    @POST(ApiConstant.POST_NEW_ZAP)
    suspend fun postNewZap(
        @Body postNewZapRequest: PostNewZapRequest
    ): Response<PostNewZapResponse>

    @PUT
    suspend fun uploadImageChat(
        @Url uploadUrl: String,
        @Body image: RequestBody
    ): Response<ResponseBody>

    @PUT
    @Headers("Accept: application/json", "Content-Type: application/octet-stream")
    suspend fun uploadFile(
        @Url uploadUrl: String,
        @Body requestBody: RequestBody
    ): Call<Any>

    @GET(ApiConstant.GET_AUDIT_LOGS_ROOM)
    suspend fun fetchAuditLogsRoom(
        @Path("roomId") roomId: String,
        @Query("page") index: Int,
        @Query("limit") limit: Int
    ): Response<AuditDataResponse>

    @GET(ApiConstant.GET_AUDIT_LOGS_CLUB)
    suspend fun fetchAuditLogsClub(
        @Path("clubId") clubId: String,
        @Query("page") index: Int,
        @Query("limit") limit: Int
    ): Response<AuditDataResponse>

    @Streaming
    @GET
    suspend fun downloadFile(@Url fileUrl: String): Response<ResponseBody>

    @POST(ApiConstant.ADD_POLL)
    suspend fun addPoll(
        @Body createPollRequest: AddPollData
    ): Response<Any>

    @PUT(ApiConstant.SUBMIT_POLL_RESPONSE)
    suspend fun submitPollResponse(
        @Body submitPoll: SubmitPollResponseRequest
    ): Response<Any>

    @GET(ApiConstant.END_POLL)
    suspend fun endPoll(
        @Path("pollId") pollId: String
    ): Response<Any>

    @GET(ApiConstant.GET_POLL_SUMMARY)
    suspend fun getPollSummary(
        @Path("pollId") pollId: String
    ): Response<PollSummaryResponse>

    @DELETE(ApiConstant.DELETE_POLL)
    suspend fun deletePoll(
        @Path("pollId") pollId: String
    ): Response<Any>

    @GET(ApiConstant.GET_ALL_ZAP_FOR_PROFILE)
    suspend fun getAllZapsForProfile(
        @Path("clubId") clubId: String,
        @Query("startToken") startToken: String?
    ): Response<ZapListForProfileResponse>


    @GET(ApiConstant.GET_ALL_ZAP_HOME)
    suspend fun getAllZapsForHome(
        @Query("limit") limit: Int,
        @Query("startToken") startToken: String,
    ): Response<ZapListForHome>

  @POST(ApiConstant.SET_USER_INTEREST_LIST)
    suspend fun setUserInterest(
      @Body setUserInterestRequest: SetUserInterestRequest
  ): Response<ResponseBody>


    @GET(ApiConstant.GET_ALL_ZAP_EXPLORE)
    suspend fun getAllZapsForExplore(
        @Query("limit") limit: Int,
        @Query("feedId") feedId: String,
        @Query("startToken") startToken: String,
    ): Response<ZapListForHome>

    @GET(ApiConstant.GET_PROFILE_LIST_FOR_SEARCH_TEXT)
    suspend fun getProfileListForSearchText(
        @Query("text") searchText: String,
    ): Response<SearchProfileResponse>

    @GET(ApiConstant.GET_ALL_ZAP_OPEN_EXPLORE)
    suspend fun getAllZapsForOpenExplore(
        @Query("limit") limit: Int,
        @Query("feedId") feedId: String,
        @Query("startToken") startToken: String,
    ): Response<ZapListForHome>

    @DELETE(ApiConstant.DELETE_ZAP)
    suspend fun deleteZap(
        @Path("zapId") zapId: String
    ): Response<ResponseBody>

    @GET(ApiConstant.GET_ALL_ZAP_FOR_ID)
    suspend fun getAllZapBackForZap(
        @Path("zapId") zapId: String
    ): Response<AllZapBackListResponse>

    @GET(ApiConstant.GET_ALL_ZAP_IN_DEPTH_OF_ZAP)
    suspend fun getAllZapInDepthOfZap(
        @Path("zapId") zapId: String
    ): Response<AllZapInDepthOfZapResponse>

    @GET(ApiConstant.GET_ALL_REACTIONS_ON_ZAP)
    suspend fun getAllReactionsOnZap(
        @Path("zapId") zapId: String
    ): Response<AllReactionsOnZapResponse>

    @POST(ApiConstant.POST_ZAP_REACTION)
    suspend fun postZapReaction(
        @Path("zapId") zapId: String,
        @Body postZapReactionRequest: PostZapReactionRequest
    ): Response<ZapReactionResponse>

    @DELETE(ApiConstant.POST_ZAP_REACTION)
    suspend fun deleteZapReaction(
        @Path("zapId") zapId: String,
    ): Response<ZapReactionResponse>

    @GET(ApiConstant.REMOVE_RECOMMEND_ZAP)
    suspend fun removeRecommendedZap(
        @Path("profileId") profileId: String,
        @Query("block") block: Boolean= true,
    ): Response<ResponseBody>

    @POST(ApiConstant.REMOVE_RECOMMEND_ZAP_CHAIN)
    suspend fun removeRecommendedZapChain(
        @Body request: RecommendLessRequestBody
    ): Response<ResponseBody>

    @POST(ApiConstant.UPDATE_CLUB_NOTIFICATION)
    suspend fun updateClubSubscription(
        @Path("clubId") clubId: String,
        @Body subscriptionType: ClubNotificationsRequest,
    ): Response<Any>

    @POST(ApiConstant.END_ROOM)
    suspend fun endRoom(
        @Path("roomId") roomId: String
    ): Response<Any>

    @GET(ApiConstant.GET_ROOM_STATS)
    suspend fun roomStats(
        @Path("roomId") roomId: String
    ): Response<RoomStatsResponse>


    @GET(ApiConstant.GET_MY_CLUBS)
    suspend fun getMyClubs(): Response<MyClubsResponse>

    @POST(FOLLOW_CLUB)
    suspend fun followClub(
        @Path("clubId") clubId: String,
        @Body followBody: FollowRequestBody,
    ): Response<FollowProfileResponse>

    @GET(ApiConstant.GET_ALL_NOTIFICATIONS)
    suspend fun getAllNotifications(
        @Query("read") read: Boolean,
    ): Response<InAppNotificationsResponse>

    @GET(ApiConstant.GET_FOLLOWERS)
    suspend fun getFollowers(
        @Path("clubId") clubId: String,
        @Query("page") index: Int,
        @Query("limit") limit: Int = 100
    ): Response<ClubMemberResponse>

    @GET(ApiConstant.GET_FOLLOWING)
    suspend fun getFollowing(
        @Path("clubId") clubId: String,
        @Query("page") index: Int,
        @Query("limit") limit: Int = 100
    ): Response<ClubMemberResponse>

    @GET(gg.turnip.streamer.network.remote.ApiConstant.ME_DATA)
    suspend fun getMeData(
        @Header("Token") accessToken: String,
        @Query("userCountry") userCountry: String,
        @Query("appsflyerId") appsflyerId : String
    ): Response<MeResponse>

    @GET(ApiConstant.GET_STICKERS)
    suspend fun getStickers(): Response<CustomZapAssetsResponse>

    @GET(ApiConstant.GET_OVERLAYS)
    suspend fun getOverlays(): Response<CustomZapAssetsResponse>

    @GET(ApiConstant.GET_REACTIONS)
    suspend fun getReactions(): Response<CustomZapReactionsResponse>

    @GET(ApiConstant.GET_ZAP_STATUS)
    suspend fun getZapStatus(
        @Path("zapId") zapId: String
    ): Response<ZapUploadStateResponse>

    @GET(ApiConstant.GET_FOLLOW_REQUESTS)
    suspend fun getFollowRequests(
        @Path("clubId") clubId: String,
    ): Response<FollowRequestsResponse>
    @GET(ApiConstant.GET_TAG_FEED_DETAILS)
    suspend fun getTagFeedDetails(
        @Path("tagId") tagId: String,
    ): Response<TagFeedDetailsResponse>

    @GET(ApiConstant.GET_TAG_FEED)
    suspend fun getTagFeed(
        @Path("tagId") tagId: String,
        @Query("startToken") startToken: String?
    ): Response<TagFeedResponse>


    @POST(ApiConstant.POST_FOLLOW_ACTION)
    suspend fun followAction(
        @Body followActionRequest: FollowActionRequest
    ): Response<FollowProfileActionResponse>

    @GET(ApiConstant.GET_FRIENDS_RECOMMENDED)
    suspend fun getRecommendedFriends(): Response<FollowRecommendationResponse>

    @POST(ApiConstant.ADD_BESTIES)
    suspend fun addBesties(@Body request: AddBestiesRequestBody): Response<ResponseBody>

    @GET(ApiConstant.INVITE_CONTACT_LIST)
    suspend fun getInviteContactList(): Response<InviteContactListResponse>

    @POST(ApiConstant.MARK_INVITED)
    suspend fun markInvitedForContact(
        @Body markInvitedRequest: MarkInvitedRequest
    ): Response<ResponseBody>
    @POST(ApiConstant.INVITE_ALL)
    suspend fun inviteAll(
    ): Response<ResponseBody>

    @POST(ApiConstant.POST_AI_ZAP)
    suspend fun posAiZap(@Body postAIZapRequest: PostAiZapRequestBody): Response<PostNewZapResponse>
}