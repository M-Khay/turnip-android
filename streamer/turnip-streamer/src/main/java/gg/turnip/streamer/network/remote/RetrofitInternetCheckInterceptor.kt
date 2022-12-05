package gg.turnip.streamer.network.remote

import android.os.Build
import androidx.annotation.RequiresApi
import okhttp3.Interceptor
import okhttp3.Response

class RetrofitInternetCheckInterceptor : Interceptor {
    @RequiresApi(Build.VERSION_CODES.M)
    override fun intercept(chain: Interceptor.Chain): Response {
        if (!InternetService.isOnline()) {
            throw NetworkException()
        } else {
            return chain.proceed(chain.request())
        }
    }


    class NetworkException: java.io.IOException() {
        override fun getLocalizedMessage(): String {
            return "No network available."
        }
    }
}