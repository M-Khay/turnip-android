package gg.turnip.streamer.network.remote

import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.annotation.RequiresApi
import okhttp3.Interceptor
import okhttp3.Response

class RetrofitInternetCheckInterceptor(val context: Context) : Interceptor {

    @RequiresApi(Build.VERSION_CODES.M)
    override fun intercept(chain: Interceptor.Chain): Response {
        if (!InternetService.isOnline()) {
            Handler(Looper.getMainLooper()).post {
                Toast.makeText(context,"Hold up! Waiting for internet ⏳",Toast.LENGTH_SHORT).show()
            }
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