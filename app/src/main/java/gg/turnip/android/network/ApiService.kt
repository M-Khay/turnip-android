package gg.turnip.android.network

import gg.turnip.android.network.data.SyncFCMTokenRequest
import gg.turnip.android.util.ApiConstant
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {

    @POST(ApiConstant.SYNC_FCM_TOKEN)
    suspend fun syncFCMToken(
        @Body fcmTokenRequest: SyncFCMTokenRequest
    ): Response<ResponseBody>

}

