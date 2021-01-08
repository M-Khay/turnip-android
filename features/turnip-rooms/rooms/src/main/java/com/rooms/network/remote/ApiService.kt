package com.rooms.network.remote

import com.rooms.network.data.clubdetail.ClubDetailsResponse
import com.rooms.network.data.roomhome.RoomsHomeResponse
import com.rooms.network.data.roomInvite.JoinRoomResponse
import com.rooms.network.data.roomInvite.RoomInviteResponse
import com.rooms.network.data.roomdetails.RoomDetailsResponse
import com.rooms.network.data.roomList.RoomsListResponse
import com.rooms.network.remote.data.FacebookAuthParam
import com.rooms.network.remote.data.GoogleAuthParam
import com.rooms.network.remote.data.MeResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {


    @GET(ApiConstant.ROOMS_LIST)
    suspend fun getRoomsList(): Response<RoomsListResponse>

    @GET(ApiConstant.ROOMS_HOME)
    suspend fun getRoomsHomeList(): Response<RoomsHomeResponse>

    @GET(ApiConstant.INVITE_DETAILS)
    suspend fun getInvitedRoomDetails(
        @Path("inviteCode") inviteCode: String
    ): Response<RoomInviteResponse>

    @POST(ApiConstant.JOIN_ROOM)
    suspend fun joinInvitedRoom(
        @Path("inviteCode") inviteCode: String
    ): Response<JoinRoomResponse>


    @GET(ApiConstant.ROOM_DETAILS)
    suspend fun getRoomDetails(
        @Path("roomId") roomId: String
    ): Response<RoomDetailsResponse>

    @GET(ApiConstant.CLUB_DETAILS)
    suspend fun getClubDetails(
        @Path("clubId") roomId: String
    ): Response<ClubDetailsResponse>

    @POST(ApiConstant.GOOGLE_AUTH)
    suspend fun googleAuth(
        @Body streamerGoogleAuthParam: GoogleAuthParam
    ): Response<MeResponse>

    @POST(ApiConstant.FACEBOOK_AUTH)
    suspend fun facebookAuth(
        @Body streamerFBAuthParam: FacebookAuthParam
    ): Response<MeResponse>

}
