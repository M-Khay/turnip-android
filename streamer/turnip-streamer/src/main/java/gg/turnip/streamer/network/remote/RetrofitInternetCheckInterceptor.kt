package gg.turnip.streamer.network.remote

import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.annotation.RequiresApi
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.auth.util.AuthUtils
import okhttp3.Interceptor
import okhttp3.Response
import kotlin.reflect.KFunction1

class RetrofitInternetCheckInterceptor(val context: Context, val noInternetFunction: KFunction1<String, Unit>?) : Interceptor {

    @RequiresApi(Build.VERSION_CODES.M)
    override fun intercept(chain: Interceptor.Chain): Response {
        if (!InternetService.isOnline()) {
            Handler(Looper.getMainLooper()).post {
                Toast.makeText(context,"Hold up! Waiting for internet ⏳",Toast.LENGTH_LONG).show()
            }
            noInternetFunction?.invoke(chain.request().url().toString())
            throw NetworkException()
        } else {
            val request = chain.request().newBuilder()
            val shouldAddHeaders = isAuthenticatedRequest(chain.request().url().toString())
            if (shouldAddHeaders && AuthUtils.isUserTokenPresent()) {
                request.addHeader(
                    "Authorization", "Bearer ${AuthPrefsUtil.getUserToken()}"
                )
            }

            val clubToken = AuthPrefsUtil.getPrimaryClubToken()
            if (shouldAddHeaders && clubToken.isNotEmpty()) {
                request.addHeader(
                    "x-profile", clubToken
                )
            }
            return chain.proceed(request.build())
        }
    }

    fun isAuthenticatedRequest(url : String) : Boolean = when {
        url.contains(".turnip.gg/")  -> true
        else -> false
    }

    class NetworkException: java.io.IOException() {
        override fun getLocalizedMessage(): String {
            return "No network available."
        }
    }
}