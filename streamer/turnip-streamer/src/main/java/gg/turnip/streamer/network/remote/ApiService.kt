package gg.turnip.streamer.network.remote

import gg.turnip.streamer.ui.streamSetup.gameSelect.GameSetupStreamOptionsResponse
import gg.turnip.streamer.ui.streamSetup.gameSelect.StreamDescParam
import gg.turnip.streamer.ui.streamSetup.gameSelect.StreamerGamesListResponse
import gg.turnip.streamer.ui.streamSetup.gameStreamDescription.StreamerGameDescResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST


interface ApiService {


    

    @GET(ApiConstant.STREAM_OPTIONS)
    suspend fun getStreamOptions(): Response<GameSetupStreamOptionsResponse>

    @POST(ApiConstant.GAME_DESCRIPTION)
    suspend fun gameDescription(
        @Body streamDescParam: StreamDescParam
    ): Response<StreamerGameDescResponse>


}