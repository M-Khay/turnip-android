package gg.turnip.streamer.network.remote

import gg.turnip.streamer.ui.streamSetup.gameSelect.GamesListResponse
import retrofit2.Response
import retrofit2.http.*


interface ApiService {


    @GET(ApiConstant.GAME_LIST)
    suspend fun getGamesList(): Response<ArrayList<GamesListResponse>>


}