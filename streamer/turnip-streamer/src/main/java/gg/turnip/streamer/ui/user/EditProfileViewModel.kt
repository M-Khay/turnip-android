package gg.turnip.streamer.ui.user

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.data.UpdateUserRequest
import gg.turnip.streamer.network.data.overlay.GetOverlayUrlRequestBody
import gg.turnip.streamer.network.data.overlay.GetOverlayUrlResponse
import gg.turnip.streamer.network.remote.ApiClient
import gg.turnip.streamer.network.remote.ResponseHandler
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.ui.streamSetup.gameSelect.StreamMeDataResponse
import gg.turnip.streamer.utils.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.io.File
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

    val uploadImageUrl : LiveData<GetOverlayUrlResponse> get() = _uploadImageUrl
    private val _uploadImageUrl : MutableLiveData<GetOverlayUrlResponse> = MutableLiveData()

    val imageUploadResult : LiveData<Boolean> get() = _imageUploadResult
    private val _imageUploadResult : MutableLiveData<Boolean> = MutableLiveData()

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

    fun getProfileImageUploadUrl(uploadUrlRequest: GetOverlayUrlRequestBody) {
            viewModelScope.launch(Dispatchers.IO) {
                try {
                    val result= ResponseHandler(repository.getUploadUrl(uploadUrlRequest)).handleResponse(context)
                    if(result!=null){
                        _uploadImageUrl.postValue( result)
                    }

                }catch (e :Exception){
                    TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)?.logExceptionWithMessage(e,"API : /api/v1/streams/thumbnails")

                }
            }
        }

    fun uploadProfileImage(profilePicUploadUrl : String?, profilePic: File){
        viewModelScope.launch(Dispatchers.IO) {
            try {
                ResponseHandler(repository.uploadImage(profilePicUploadUrl?:"",profilePic)).handleResponse(context)?.let {
                    _imageUploadResult.postValue( true)
                }
            }catch (e :Exception){
                    _imageUploadResult.postValue(false)
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)?.logExceptionWithMessage(e,"API : /api/v1/streams/thumbnails")

            }
        }
    }
}