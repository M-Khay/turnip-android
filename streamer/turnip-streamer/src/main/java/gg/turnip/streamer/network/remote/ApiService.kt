package gg.turnip.streamer.network.remote

import gg.turnip.streamer.ui.streamSetup.gameSelect.GameSetupStreamOptionsResponse
import gg.turnip.streamer.ui.streamSetup.gameSelect.StreamerGamesListResponse
import retrofit2.Response
import retrofit2.http.*


interface ApiService {


    @GET(ApiConstant.GAME_LIST)
    suspend fun getGamesList(): Response<ArrayList<StreamerGamesListResponse>>

    @GET(ApiConstant.STREAM_OPTIONS)
    suspend fun getStreamOptions(): Response<GameSetupStreamOptionsResponse>


}