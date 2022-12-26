package gg.turnip.android.ui.home

import android.app.Activity
import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.rooms.network.data.zap.EditFeatureRequest
import com.rooms.network.remote.ApiClient
import com.rooms.network.remote.ApiConstant
import com.rooms.network.remote.data.FacebookAuthParam
import com.rooms.network.remote.data.GoogleAuthParam
import com.rooms.network.remote.data.MeResponse
import gg.turnip.android.network.data.EditFeatureResponse
import gg.turnip.android.network.data.SyncFCMTokenRequest
import gg.turnip.android.network.data.UserLocationFromIPResponse
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.remote.ResponseHandler
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.utils.UserUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import okhttp3.ResponseBody
import kotlin.coroutines.CoroutineContext

class HomeViewModel(val app: Application) : AndroidViewModel(app) {

    private val repository = ApiClient(app)
    private val homeRepository = gg.turnip.android.network.ApiClient(app)
    private val coroutineContext: CoroutineContext get() = Job() + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)
    private val _meResponse: MutableLiveData<StatefulResult<MeResponse>> = MutableLiveData()
    private var _zapResponse: MutableLiveData<StatefulResult<EditFeatureResponse>> = MutableLiveData()
    val zapResponse: MutableLiveData<StatefulResult<EditFeatureResponse>> =_zapResponse
    val syncFirebaseToken: MutableLiveData<StatefulResult<ResponseBody>> = MutableLiveData()
    val meResponse: LiveData<StatefulResult<MeResponse>> get() = _meResponse
    var meDataSaved = MutableLiveData<Boolean?>()
    val userLocationServiceResponse: MutableLiveData<StatefulResult<UserLocationFromIPResponse>> = MutableLiveData()
     val USER_LOCATION_REQUEST_QUERY = "http://ip-api.com/json/?fields=country,city,status,region,continent,proxy,query,asname,countryCode"

    fun syncGoogleAccessToken(token: String, activity: Activity) {
        scope.launch(ApiConstant.context) {
            StatefulResponseHandler(_meResponse) {
                repository.googleAuth(GoogleAuthParam(token))
            }.handleResponse(activity)
        }
    }

    fun syncFBAccessToken(token: String, activity: Activity) {
        scope.launch(ApiConstant.context) {
            StatefulResponseHandler(_meResponse) {
                repository.facebookAuth(FacebookAuthParam(token))
            }.handleResponse(activity)
        }
    }

    fun syncFCMToken(fcmTokenRequest: SyncFCMTokenRequest, activity: Activity) {
        scope.launch(ApiConstant.context) {
            val data = StatefulResponseHandler(syncFirebaseToken) {
            homeRepository.syncFCMToken(fcmTokenRequest)
        }.handleResponse(activity)

        }
    }


    fun updateOnMeDataSaved(saved: Boolean){
        meDataSaved.postValue(saved)

    }

    fun updateZapEnabled(activity : Activity) {
        scope.launch(ApiConstant.context) {
            StatefulResponseHandler(_zapResponse) {
                homeRepository.enabledFeature(EditFeatureRequest(true))
            }.handleResponse(activity)
        }
    }

    fun getMeData(accessToken: String, context : Context ) {
        scope.launch(ApiConstant.context) {
            StatefulResponseHandler(_meResponse) {
                repository.getMeData(accessToken, UserUtil.getUserCountry(context))
            }.handleResponse(context)
        }
    }

    fun getUserLocationUsingIPService( context : Context ){
        scope.launch(ApiConstant.context) {
            StatefulResponseHandler(userLocationServiceResponse) {
                homeRepository.getUserLocationUsingIPService(USER_LOCATION_REQUEST_QUERY)
            }.handleResponse(context)
        }
    }
}