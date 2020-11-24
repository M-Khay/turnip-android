package gg.turnip.android.ui.home

import android.app.Activity
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.rooms.network.remote.ApiClient
import com.rooms.network.remote.ApiConstant
import com.rooms.network.remote.data.FacebookAuthParam
import com.rooms.network.remote.data.GoogleAuthParam
import com.rooms.network.remote.data.MeData
import com.rooms.network.remote.data.MeResponse
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Prefs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

class HomeViewModel(val app: Application) : AndroidViewModel(app) {

    private val repository = ApiClient(app)
    private val coroutineContext: CoroutineContext get() = Job() + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)
    private val _meResponse : MutableLiveData<StatefulResult<MeResponse>> = MutableLiveData()
    val meResponse : LiveData<StatefulResult<MeResponse>> get() = _meResponse

    fun syncGoogleAccessToken(token : String, activity: Activity) {
        scope.launch(ApiConstant.context) {
            StatefulResponseHandler(_meResponse){
                repository.googleAuth(GoogleAuthParam(token))
            }.handleResponse(activity)
        }
    }

    fun syncFBAccessToken(token : String, activity: Activity) {
        scope.launch(ApiConstant.context) {
            StatefulResponseHandler(_meResponse){
                repository.facebookAuth(FacebookAuthParam(token))
            }.handleResponse(activity)
        }
    }


}