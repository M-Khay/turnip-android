package com.example.turnip_media_creator.network

import android.content.Context
import android.os.Build
import com.example.turnip_media_creator.BuildConfig
import com.example.turnip_media_creator.util.Config
import gg.turnip.auth.util.AuthUtils
import gg.turnip.auth.util.Constants
import gg.turnip.auth.util.Prefs
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class ApiClient(context: Context) {
    private lateinit var apiService: ApiService

    // private var testUrl = "https://7998ad8b-adbf-479c-a259-bd951a33c8bf.mock.pstmn.io/"
    private var baseUrl = "https://asphalt.turnip.gg"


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
                                Config.getVersionAndBuildNumber(context).first
                            )
                            .addHeader(
                                "Platform",
                                "Android"
                            )
                            .addHeader(
                                "Build-Number",
                                Config.getVersionAndBuildNumber(context).second
                            )
                            .addHeader(
                                "Unique-Device-Id",
                                Config.getUniqueDeviceId(context)
                            )
                            .addHeader("Accept-Language", Config.getDeviceLocale())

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
                }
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
}