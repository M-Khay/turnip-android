package gg.turnip.streamer.ui.user

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import gg.turnip.streamer.network.data.kyc.EarningsResponse
import gg.turnip.streamer.network.remote.ApiClient
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import okhttp3.ResponseBody
import kotlin.coroutines.CoroutineContext

class ProfileViewModel(private val context: Application) : AndroidViewModel(context) {
    private val repository = ApiClient(context)
    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)


    //update room info
    val _userEarnings: MutableLiveData<StatefulResult<EarningsResponse>> =
        MutableLiveData()
    private val userEarnings: LiveData<StatefulResult<EarningsResponse>> get() = _userEarnings


    //update room info
    private val _logoutResponse: MutableLiveData<StatefulResult<ResponseBody>> =
        MutableLiveData()
    val logoutResponse: LiveData<StatefulResult<ResponseBody>> get() = _logoutResponse
    //update room info
    private val _deleteProfileResponse: MutableLiveData<StatefulResult<ResponseBody>> =
        MutableLiveData()
    val deleteProfileResponse: LiveData<StatefulResult<ResponseBody>> get() = _deleteProfileResponse

    fun getUserEarnings() {
        scope.launch {
            StatefulResponseHandler(_userEarnings) {
                repository.getEarnings()
            }.handleResponse(
                context
            )
        }
    }


    fun logoutUser() {
        scope.launch {
            StatefulResponseHandler(_logoutResponse) {
                repository.logoutUser()
            }.handleResponse(
                context
            )
        }
    }

    fun deleteUserProfile(profileId: String){
        scope.launch {
            StatefulResponseHandler(_deleteProfileResponse) {
                repository.deleteProfile(profileId)
            }.handleResponse(
                context
            )
        }
    }

}