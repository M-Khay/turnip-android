package com.rooms.ui.customView

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.rooms.network.data.clubsettings.UpdateClubBannerRequest
import com.rooms.network.data.clubsettings.UpdateClubBannerRequestBody
import com.rooms.network.data.editClub.ClubBannerUploadUrlRequest
import com.rooms.network.data.editroom.RoomBannerUploadUrlRequest
import com.rooms.network.data.editroom.UpdateRoomBannerRequest
import com.rooms.network.data.roomsettings.UpdateRoomInfoRequest
import com.rooms.network.data.roomsettings.UpdateRoomRequestBody
import com.rooms.network.remote.ApiClient
import com.rooms.ui.room.details.RoomAudioLobbyViewModel
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.data.overlay.GetOverlayUrlResponse
import gg.turnip.streamer.network.remote.*
import gg.turnip.streamer.utils.LiveEvent
import gg.turnip.streamer.utils.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.io.File
import kotlin.coroutines.CoroutineContext

class TurnipBannerViewModel (val context: Application) : AndroidViewModel(context) {

    private val repository = ApiClient(context)
    private val coroutineContext: CoroutineContext get() = Job() + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    val bannerUploadResult: LiveData<Boolean?>get() = _bannerUploadResult

     var _bannerUploadResult: MutableLiveData<Boolean?> = MutableLiveData()

     val _updateRoomBannerResponse: MutableLiveData<StatefulResult<LiveEvent<Any>>> =
        MutableLiveData()
    val updateRoomBannerResponse: LiveData<StatefulResult<LiveEvent<Any>>> get() = _updateRoomBannerResponse


    val _updateClubBannerResponse: MutableLiveData<StatefulResult<LiveEvent<Any>>> =
        MutableLiveData()
    var updateClubBannerResponse: MutableLiveData<StatefulResult<LiveEvent<Any>>>  = MutableLiveData()


    private val _removeRoomBannerResponse: MutableLiveData<StatefulResult<Any>> =
        MutableLiveData()
    val removeRoomBannerResponse: LiveData<StatefulResult<Any>> get() = _removeRoomBannerResponse


    private val _removeClubBannerResponse: MutableLiveData<StatefulResult<Any>> =
        MutableLiveData()
    val removeClubBannerResponse: LiveData<StatefulResult<Any>> get() = _removeClubBannerResponse



    val uploadImageUrl : LiveData<StatefulResult<LiveEvent<GetOverlayUrlResponse>>> get() = _uploadImageUrl
    private val _uploadImageUrl : MutableLiveData<StatefulResult<LiveEvent<GetOverlayUrlResponse>>> = MutableLiveData()

    fun getClubBannerUploadUrl(uploadUrlRequest: ClubBannerUploadUrlRequest) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                StatefulResponseHandlerWithLiveEvent(_uploadImageUrl){repository.getUploadUrlForClubBanner(uploadUrlRequest)}.handleResponse(context)


            }catch (e :Exception){
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)?.logExceptionWithMessage(e,"API : /api/v1/streams/thumbnails")

            }
        }
    }

    fun getRoomBannerUploadUrl(uploadUrlRequest: RoomBannerUploadUrlRequest) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                StatefulResponseHandlerWithLiveEvent(_uploadImageUrl){repository.getUploadUrlForRoomBanner(uploadUrlRequest)}.handleResponse(context)

            }catch (e :Exception){
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)?.logExceptionWithMessage(e,"API : /api/v1/streams/thumbnails")

            }
        }
    }

    fun uploadBanner(profilePicUploadUrl : String?, profilePic: File){
        viewModelScope.launch(Dispatchers.IO) {
            try {

              val data =  ResponseHandler(repository.uploadImageChat(profilePicUploadUrl?:"",profilePic)).handleResponse(context)?.let {
                    _bannerUploadResult?.postValue( true)
                }
                if(data==null){
                    _bannerUploadResult?.postValue( false)
                }
            }catch (e :Exception){
                _bannerUploadResult?.postValue(false)
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)?.logExceptionWithMessage(e,"API : /api/v1/streams/thumbnails")

            }
        }
    }

    fun updateRoomBanner(roomId: String, context: Context, updateRoomBannerRequest: UpdateRoomBannerRequest) {
        scope.launch(ApiConstant.context) {
            try{
                val data =
                    StatefulResponseHandlerWithLiveEvent(_updateRoomBannerResponse) {
                        repository.updateRoomBanner(roomId,
                            updateRoomBannerRequest)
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

    fun updateClubBanner(clubId: String, context: Context, updateClubBannerRequest : UpdateClubBannerRequest) {
        scope.launch(ApiConstant.context) {
            try{
                val data =
                    StatefulResponseHandlerWithLiveEvent(updateClubBannerResponse) {
                        repository.updateClubBanner(clubId = clubId,
                            updateClubBannerRequest)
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

    fun removeRoomBanner(roomId: String, context: Context, updateRoomBannerRequest: UpdateRoomBannerRequest) {
        scope.launch(ApiConstant.context) {
            try{
                val data =
                    StatefulResponseHandler(_removeRoomBannerResponse) {
                        repository.updateRoomBanner(roomId,
                            updateRoomBannerRequest)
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

    fun removeClubBanner(clubId: String, context: Context, updateClubBannerRequest : UpdateClubBannerRequest) {
        scope.launch(ApiConstant.context) {
            try{
                val data =
                    StatefulResponseHandler(_removeClubBannerResponse) {
                        repository.updateClubBanner(clubId = clubId,
                            updateClubBannerRequest)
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


}