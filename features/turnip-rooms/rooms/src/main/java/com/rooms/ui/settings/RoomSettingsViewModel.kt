package com.rooms.ui.settings

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.rooms.network.data.roomsettings.RoomImageUploadUrlRequest
import com.rooms.network.data.roomsettings.UpdateRoomInfoRequest
import com.rooms.network.data.roomsettings.UpdateRoomRequestBody
import com.rooms.network.remote.ApiClient
import com.rooms.ui.room.details.RoomAudioLobbyViewModel
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.data.overlay.GetOverlayUrlRequestBody
import gg.turnip.streamer.network.data.overlay.GetOverlayUrlResponse
import gg.turnip.streamer.network.remote.ApiConstant
import gg.turnip.streamer.network.remote.ResponseHandler
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.utils.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.io.File
import kotlin.coroutines.CoroutineContext

class RoomSettingsViewModel(val context: Application) : AndroidViewModel(context) {

    private val repository = ApiClient(context)
    private val coroutineContext: CoroutineContext get() = Job() + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    val uploadImageUrl: LiveData<GetOverlayUrlResponse> get() = _uploadImageUrl
    private val _uploadImageUrl: MutableLiveData<GetOverlayUrlResponse> = MutableLiveData()


    val imageUploadResult: LiveData<Boolean> get() = _imageUploadResult
    private val _imageUploadResult: MutableLiveData<Boolean> = MutableLiveData()



    //update room info
    private val _roomDetailsUpdateResponse: MutableLiveData<StatefulResult<Any>> =
        MutableLiveData()
    val roomDetailsUpdateResponse: LiveData<StatefulResult<Any>> get() = _roomDetailsUpdateResponse

    fun updateRoomDetails(roomId: String, context: Context, roomName : String, thumbnail : String?, privilegedChat :Boolean) {
        scope.launch(ApiConstant.context) {
            try{
                val data =
                    StatefulResponseHandler(_roomDetailsUpdateResponse) {
                        repository.updateRoomDetails(roomId,
                            UpdateRoomInfoRequest(UpdateRoomRequestBody("Room", roomName,thumbnail,privilegedChat))
                        )
                    }.handleResponse(
                        context
                    )
                Log.d(RoomAudioLobbyViewModel.TAG, data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : /api/v1/rooms/{roomId}")

            }

        }
    }

    fun getRoomImageUploadUrl(uploadUrlRequest: RoomImageUploadUrlRequest) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val result= ResponseHandler(repository.getUploadUrlForRoomImage(uploadUrlRequest)).handleResponse(context)
                if(result!=null){
                    _uploadImageUrl.postValue( result)
                }

            }catch (e :Exception){
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)?.logExceptionWithMessage(e,"API : /api/v1/streams/thumbnails")

            }
        }
    }
    fun uploadRoomImage(profilePicUploadUrl : String?, profilePic: File){
        viewModelScope.launch(Dispatchers.IO) {
            try {
                ResponseHandler(repository.uploadImageChat(profilePicUploadUrl?:"",profilePic)).handleResponse(context)?.let {
                    _imageUploadResult.postValue( true)
                }
            }catch (e :Exception){
                _imageUploadResult.postValue(false)
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)?.logExceptionWithMessage(e,"API : /api/v1/streams/thumbnails")

            }
        }
    }


}