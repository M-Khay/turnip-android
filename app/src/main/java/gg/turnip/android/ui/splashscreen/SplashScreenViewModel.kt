package gg.turnip.android.ui.splashscreen

import android.app.Activity
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.rooms.network.remote.ApiConstant
import gg.turnip.android.network.ApiClient
import gg.turnip.android.network.data.onboarding.OnboardingVersionResponse
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import okhttp3.ResponseBody
import kotlin.coroutines.CoroutineContext

class SplashScreenViewModel(val app: Application) : AndroidViewModel(app) {
    private val homeRepository = ApiClient(app)
    private val coroutineContext: CoroutineContext get() = SupervisorJob() + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)
    val onboardingVersionResponse: MutableLiveData<StatefulResult<OnboardingVersionResponse>> = MutableLiveData()

    fun getOnboardingVersionForUser(activity:Activity){
        scope.launch(ApiConstant.context) {
            val data = StatefulResponseHandler(onboardingVersionResponse) {
                homeRepository.getOnboardingVersionForUser()
            }.handleResponse(activity)

        }
    }


}