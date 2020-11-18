package com.rooms.network.remote

import com.rooms.ui.main.RoomsList
import com.rooms.ui.main.RoomsListResponse
import gg.turnip.streamer.ui.streamSetup.gameSelect.GameSetupStreamOptionsResponse
import retrofit2.Response
import retrofit2.http.GET

interface ApiService {

    @GET(ApiConstant.ROOMS_LIST)
    suspend fun getRoomsList(): Response<RoomsList>

}
