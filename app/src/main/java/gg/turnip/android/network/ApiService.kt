package gg.turnip.android.network

import com.rooms.network.data.zap.EditFeatureRequest
import gg.turnip.android.network.data.EditFeatureResponse
import gg.turnip.android.network.data.SyncFCMTokenRequest
import gg.turnip.android.network.data.UserLocationFromIPResponse
import gg.turnip.android.util.ApiConstant
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.Url

interface ApiService {

    @POST(ApiConstant.SYNC_FCM_TOKEN)
    suspend fun syncFCMToken(
        @Body fcmTokenRequest: SyncFCMTokenRequest
    ): Response<ResponseBody>


    @POST(ApiConstant.ENABLE_FEATURE)
    suspend fun enabledFeature(
        @Body request: EditFeatureRequest
    ): Response<EditFeatureResponse>


    @GET
    suspend fun getUserLocationUsingIPService(
        @Url serviceUrl:String,
    ):Response<UserLocationFromIPResponse>
}

