package gg.turnip.streamer.ui.user

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import gg.turnip.streamer.network.data.UpdateUserRequest
import gg.turnip.streamer.network.remote.ApiClient
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.ui.streamSetup.gameSelect.StreamMeDataResponse
import gg.turnip.streamer.utils.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

class EditProfileViewModel(private val context: Application) : AndroidViewModel(context) {
    private val repository = ApiClient(context)
    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)


    //update user profile info
    private val _updatedUser: MutableLiveData<StatefulResult<StreamMeDataResponse>> =
        MutableLiveData()
    val updatedUser: LiveData<StatefulResult<StreamMeDataResponse>> get() = _updatedUser

    fun updateUserProfile(updateUserRequest: UpdateUserRequest) {
        try {
            scope.launch {
                StatefulResponseHandler(_updatedUser) {
                    repository.updateUserProfile(updateUserRequest)
                }.handleResponse(
                    context
                )
            }
        } catch (e: Exception) {
            Log.e("Error", e.message!!)
        }
    }
}