package com.rooms.network.remote

import android.graphics.Paint
import com.rooms.network.data.roomInvite.JoinRoomResponse
import com.rooms.network.data.roomInvite.RoomInviteResponse
import com.rooms.network.data.roomdetails.RoomDetailsResponse
import com.rooms.network.data.roomList.RoomsList
import com.rooms.network.data.roomList.RoomsListResponse
import gg.turnip.streamer.network.data.TurnipResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {

    @GET(ApiConstant.ROOMS_LIST)
    suspend fun getRoomsList(): Response<RoomsListResponse>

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

}
