package com.example.turnip_media_creator.network

import android.content.Context
import android.os.Build
import com.example.remote_configs.impl.TurnipRemoteConfigsApi
import com.example.turnip_media_creator.BuildConfig
import com.example.turnip_media_creator.network.data.SubscribeProRequest
import com.example.turnip_media_creator.network.data.ValidateCoverRequest
import com.facebook.stetho.okhttp3.StethoInterceptor
import com.turnipstyle.util.RandomUtils.getDeviceLocale
import com.turnipstyle.util.RandomUtils.getUniqueDeviceId
import com.turnipstyle.util.RandomUtils.getVersionAndBuildNumber
import gg.turnip.auth.util.AuthUtils
import gg.turnip.auth.util.Constants
import gg.turnip.auth.util.Prefs
import gg.turnip.platform.TurnipPlatformApiImpl
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class ApiClient(val context: Context) {

    private lateinit var apiService: ApiService

    // private var testUrl = "https://7998ad8b-adbf-479c-a259-bd951a33c8bf.mock.pstmn.io/"
    private var baseUrl =
        if (BuildConfig.DEBUG && false) "https://fortnite.turnip.gg/" else "https://asphalt.turnip.gg"


    init {
        val retrofit = initRetrofit(context)
        initServices(retrofit)
    }

    private fun initRetrofit(context: Context): Retrofit {
        val interceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY

        }

        val buildNumberVersion = getVersionAndBuildNumber(context)
        val client = OkHttpClient.Builder()
            .connectTimeout(10000, TimeUnit.SECONDS) //10 sec - test
            .retryOnConnectionFailure(true)
            .readTimeout(10000, TimeUnit.SECONDS)
            .apply {
                networkInterceptors().add(
                    Interceptor { chain ->
                        val original = chain.request()
                        val requestBuilder = original.newBuilder()
                            .method(original.method(), original.body())
                            .addHeader("OS", Build.VERSION.RELEASE)
                            .addHeader(
                                "App-Version",
                                buildNumberVersion.first
                            )
                            .addHeader(
                                "Platform",
                                "Android"
                            )
                            .addHeader("x-api-key",
                                TurnipPlatformApiImpl.getApp().getAPI(
                                    TurnipRemoteConfigsApi::class.java)?.getConfigs()?.getString("android_x_api_secret_key") ?: "")
                            .addHeader(
                                "Build-Number",
                                buildNumberVersion.second
                            )
                            .addHeader(
                                "Unique-Device-Id",
                                getUniqueDeviceId(context)
                            )
                            .addHeader("Accept-Language", getDeviceLocale())
                        if (Prefs.getString(Constants.PRIMARY_CLUB_TOKEN).isNotEmpty()) {
                            requestBuilder.addHeader(
                                "x-profile",
                                Prefs.getString(Constants.PRIMARY_CLUB_TOKEN)
                            )
                        }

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
                //addInterceptor(RetrofitInternetCheckInterceptor(context))
            }
        return Retrofit.Builder().baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .client(client.build())
            .build()
    }


    private fun initServices(retrofit: Retrofit?) {
        if (retrofit != null)
            apiService = retrofit.create(ApiService::class.java)
    }

    suspend fun getProfileListForSearchText(text:String) = apiService.getProfileListForSearchText(text)
    suspend fun getSearchResultForImage(search : String, limit : Int, offset : Int) = apiService.getSearchResultForImage(search,limit,offset)

    suspend fun downloadFile(fileUrl: String) = apiService.downloadFile(fileUrl)


    suspend fun getStickerListForKeyword(searchText:String) = apiService.getStickerListForKeyword(searchText)

    suspend fun getInviteContactList() = apiService.getFriendContactList()
    suspend fun getCoverCategoryListForCoverClass(coverClassId: String,nextToken:String) = apiService.getCoverCategoryListForCoverClass(coverClassId,nextToken)
    suspend fun getCoverListForCoverCategory(categoryId: String,nextToken:String, pageSize : Int) = apiService.getCoverListForCoverCategory(categoryId,nextToken, pageSize)
    suspend fun getCoverDetailsFor(coverId: String) = apiService.getCoverDetails(coverId)



    suspend fun proSubscribed( request : SubscribeProRequest) = apiService.proSubscribed(request)

    suspend fun getSkuForType(type : String) = apiService.getSkuForType(type)

    suspend fun validateCover(request: ValidateCoverRequest) = apiService.validateCover(request)


}