package gg.turnip.streamer.ui.streamSetup.gameStreamDescription

import android.Manifest
import android.app.Activity
import android.app.Application
import android.util.Log
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import gg.turnip.streamer.network.remote.ApiClient
import gg.turnip.streamer.network.remote.ApiConstant
import gg.turnip.streamer.network.remote.ResponseHandler
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Prefs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

class StreamSetupViewModel(private val context: Application) : AndroidViewModel(context) {
    private val TAG = StreamSetupViewModel::class.java.simpleName

    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)
    private val repository = ApiClient(context)

    var googleAuthResponse = MutableLiveData<StreamerGoogleAuthResponseX>()
    var fbAuthResponse = MutableLiveData<StreamerFBAuthResponseX>()
    var googleAuthToken = MutableLiveData<String>()
    var fbAuthToken = MutableLiveData<String>()
    val permissionsToAsk = listOf<String>(
        Manifest.permission.CAMERA,
        Manifest.permission.RECORD_AUDIO,
        Manifest.permission.WRITE_EXTERNAL_STORAGE
    )


    fun googleAuth(streamerGoogleAuthParam: StreamerGoogleAuthParam,activity: FragmentActivity) {
        scope.launch(ApiConstant.context) {
            val data =
                ResponseHandler(repository.googleAuth(streamerGoogleAuthParam)).handleResponse(
                    activity
                )
            googleAuthResponse.postValue(data)

            if (data != null) {
                Prefs.putString(Constants.ACCESS_TOKEN, data.data.accessToken)
            }
        }
    }


    fun facebookAuth(streamerFBAuthParam: StreamerFBAuthParam,activity: FragmentActivity) {
        scope.launch(ApiConstant.context) {
            val data =
                ResponseHandler(repository.faceBookAuth(streamerFBAuthParam)).handleResponse(
                    activity
                )
            fbAuthResponse.postValue(data)
            if (data != null) {
                Prefs.putString(Constants.ACCESS_TOKEN, data.data.accessToken)
                Log.e(TAG, data.toString())
            }
        }
    }

}