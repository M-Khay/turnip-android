package gg.turnip.streamer.ui.user

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import gg.turnip.streamer.network.remote.ApiClient
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import okhttp3.ResponseBody
import kotlin.coroutines.CoroutineContext

class ProfileViewModel (private val context: Application) : AndroidViewModel(context) {
    private val repository = ApiClient(context)
    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)


    //update room info
    val _userEarnings: MutableLiveData<StatefulResult<ResponseBody>> =
        MutableLiveData()
    private  val userEarnings: LiveData<StatefulResult<ResponseBody>> get() = _userEarnings

    fun getUserEarnings(){
        scope.launch {
            StatefulResponseHandler(_userEarnings) {
                repository.getEarnings()
            }.handleResponse(
                context
            )
        }
    }

}