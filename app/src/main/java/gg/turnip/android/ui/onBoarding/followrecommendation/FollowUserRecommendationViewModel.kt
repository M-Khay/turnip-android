package gg.turnip.android.ui.onBoarding.followrecommendation

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.rooms.network.remote.data.MeResponse
import gg.turnip.android.network.ApiClient
import gg.turnip.android.network.data.onboarding.RecommendedProfileResponse
import gg.turnip.android.util.ApiConstant
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.utils.LiveEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

class FollowUserRecommendationViewModel(val app: Application) : AndroidViewModel(app) {

    private val repository = ApiClient(app)
    private val coroutineContext: CoroutineContext get() = SupervisorJob() + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)
    private val _recommendedProfiles: MutableLiveData<StatefulResult<RecommendedProfileResponse>> = MutableLiveData()
    val recommendedProfiles: LiveData<StatefulResult<RecommendedProfileResponse>> get() = _recommendedProfiles

    fun getFollowUserRecommendation(context :Context){
        scope.launch(ApiConstant.context) {
            StatefulResponseHandler(_recommendedProfiles){
                repository.getRecommendedProfiles()
            }.handleResponse(context)
        }
    }
}