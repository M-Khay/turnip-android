package com.rooms.network.remote

import com.rooms.network.data.roomdetails.RoomDetailsResponse
import com.rooms.ui.main.RoomsList
import com.rooms.ui.main.RoomsListResponse
import gg.turnip.streamer.ui.streamSetup.gameSelect.GameSetupStreamOptionsResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface ApiService {

    @GET(ApiConstant.ROOMS_LIST)
    suspend fun getRoomsList(): Response<RoomsList>

    @GET(ApiConstant.ROOM_DETAILS)
    suspend fun getRoomDetails(
        @Path("roomId") roomId: String
    ) : Response<RoomDetailsResponse>

}
