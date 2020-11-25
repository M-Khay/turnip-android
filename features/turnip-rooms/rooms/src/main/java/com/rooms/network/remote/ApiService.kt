package com.rooms.network.remote

import com.rooms.network.data.roomdetails.RoomDetailsResponse
import com.rooms.network.remote.data.FacebookAuthParam
import com.rooms.network.remote.data.GoogleAuthParam
import com.rooms.network.remote.data.MeResponse
import com.rooms.ui.main.RoomsList
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {

    @GET(ApiConstant.ROOMS_LIST)
    suspend fun getRoomsList(): Response<RoomsList>

    @GET(ApiConstant.ROOM_DETAILS)
    suspend fun getRoomDetails(
        @Path("roomId") roomId: String
    ) : Response<RoomDetailsResponse>

    @POST(ApiConstant.GOOGLE_AUTH)
    suspend fun googleAuth(
        @Body streamerGoogleAuthParam: GoogleAuthParam
    ): Response<MeResponse>

    @POST(ApiConstant.FACEBOOK_AUTH)
    suspend fun facebookAuth(
        @Body streamerFBAuthParam: FacebookAuthParam
    ): Response<MeResponse>

}
