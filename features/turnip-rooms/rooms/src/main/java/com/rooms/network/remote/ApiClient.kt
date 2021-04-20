package com.rooms.network.remote

import android.content.Context
import com.example.rooms_ui.BuildConfig
import com.facebook.stetho.okhttp3.StethoInterceptor
import com.rooms.network.data.editroom.EditRoomInfoRequest
import com.rooms.network.data.registration.CreateRoomRegistrationRequest
import com.rooms.network.data.registration.DoRoomRegistrationRequest
import com.rooms.network.data.registration.EndRegistrationRequest
import com.rooms.network.data.registration.UpdateItemPriceRequest
import com.rooms.network.data.roomsettings.UpdateRoomInfoRequest
import com.rooms.network.remote.data.CreateNewClubRequest
import com.rooms.network.remote.data.CreateNewRoomRequest
import com.rooms.network.remote.data.FacebookAuthParam
import com.rooms.network.remote.data.GoogleAuthParam
import gg.turnip.streamer.utils.AuthUtils
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class ApiClient(context: Context) {
    private lateinit var apiService: ApiService

    // private var testUrl = "https://7998ad8b-adbf-479c-a259-bd951a33c8bf.mock.pstmn.io/"
    private var prodUrl = "https://asphalt.turnip.gg"
    private var devUrl = "https://fortnite.turnip.gg"


    init {
        val retrofit = initRetrofit(context)
        initServices(retrofit)
    }

    private fun initRetrofit(context: Context): Retrofit {
        val interceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        val client = OkHttpClient.Builder()
            .connectTimeout(10000, TimeUnit.SECONDS) //10 sec - test
            .readTimeout(10000, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .apply {
                networkInterceptors().add(
                    Interceptor { chain ->
                        val original = chain.request()
                        val requestBuilder = original.newBuilder()
                            .method(original.method(), original.body())
                        if (AuthUtils.isUserTokenPresent()) {
                            requestBuilder.addHeader(
                                "Authorization", "Bearer ${AuthUtils.getAccessToken()}"
                            )
                        }
                        val request = requestBuilder.build()
                        chain.proceed(request)
                    })
                if (BuildConfig.DEBUG) {
                    addInterceptor(interceptor)
                    addNetworkInterceptor(StethoInterceptor())
                }
//                addInterceptor(ConnectivityAwareClient(context))
            }
        return Retrofit.Builder().baseUrl(if (BuildConfig.DEBUG) devUrl else prodUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .client(client.build())
            .build()
    }


    private fun initServices(retrofit: Retrofit?) {
        if (retrofit != null)
            apiService = retrofit.create(ApiService::class.java)
    }

    suspend fun getRoomsList() = apiService.getRoomsList()

    suspend fun getRoomsHomeList() = apiService.getRoomsHomeList()

    suspend fun getPersonalRoomList() = apiService.getPersonalRoomList()

    suspend fun getRoomDetails(roomId: String?) = apiService.getRoomDetails(roomId)

    suspend fun addOrEditRoomInfo(editRoomInfoRequest: EditRoomInfoRequest, roomId: String) =
        apiService.addOrEditRoomInfo(roomId, editRoomInfoRequest)

    suspend fun getClubDetails(clubId: String) = apiService.getClubDetails(clubId)

    suspend fun getRoomMembers(roomId: String) = apiService.getRoomMembers(roomId)

    suspend fun getClubMembers(clubId: String) = apiService.getClubMembers(clubId)

    suspend fun createNewRoom(createNewRoomRequest: CreateNewRoomRequest) =
        apiService.createNewRoom(createNewRoomRequest)

    suspend fun createNewClub(createNewClubRequest: CreateNewClubRequest) =
        apiService.createNewClub(createNewClubRequest)

    suspend fun deleteRoom(roomId: String) = apiService.deleteRoom(roomId)

    suspend fun deleteClub(clubId: String) = apiService.deleteClub(clubId)

    suspend fun getInvitedRoomDetails(roomId: String) = apiService.getInvitedRoomDetails(roomId)

    suspend fun joinInvitedRoom(roomId: String) = apiService.joinInvitedRoom(roomId)

    suspend fun joinInvitedClub(clubId: String) = apiService.joinInvitedClub(clubId)

    suspend fun googleAuth(auth: GoogleAuthParam) = apiService.googleAuth(auth)

    suspend fun facebookAuth(auth: FacebookAuthParam) = apiService.facebookAuth(auth)

    suspend fun removeUserFromRoom(roomId: String, userId: String) =
        apiService.removeUserFromRoom(roomId, userId)

    suspend fun removeUserFromClub(clubId: String, userId: String) =
        apiService.removeUserFromClub(clubId, userId)

    suspend fun updateRoomDetails(roomId: String, updateRoomInfoRequest: UpdateRoomInfoRequest) =
        apiService.updateRoomDetails(roomId, updateRoomInfoRequest)

    suspend fun updateClubDetails(clubId: String, updateClubInfoRequest: UpdateRoomInfoRequest) =
        apiService.updateClubDetails(clubId, updateClubInfoRequest)

    suspend fun muteUserInRoom(roomId: String, userId: String) =
        apiService.muteUserInRoom(roomId, userId)

    suspend fun leaveClub(clubId: String) = apiService.leaveClub(clubId)
    suspend fun createRoomRegistration(roomId: String?,createRoomRegistrationRequest: CreateRoomRegistrationRequest) = apiService.createRoomRegistration(roomId,createRoomRegistrationRequest)
    suspend fun getAllRegistrationFields() = apiService.getAllRegistrationFields()
    suspend fun doRoomRegistration(roomRegistrationRequest: DoRoomRegistrationRequest) = apiService.doRoomRegistration(roomRegistrationRequest)
    suspend fun endRoomRegistration(endRegistrationRequest: EndRegistrationRequest, roomId: String) = apiService.endRoomRegistration(roomId,endRegistrationRequest)
    suspend fun updateRoomPrice(roomId: String,request: UpdateItemPriceRequest) = apiService.updateRoomPrice(roomId,request)

}


