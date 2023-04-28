package com.rooms.ui.club.setting

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.rooms.network.data.clubdetail.ClubDetailsResponse
import com.rooms.network.data.clubdetail.Details
import com.rooms.network.data.clubsettings.ClubDescription
import com.rooms.network.data.clubsettings.ClubImageUploadUrlRequest
import com.rooms.network.data.clubsettings.UpdateClubInfoRequest
import com.rooms.network.data.clubsettings.UpdateClubRequestBody
import com.rooms.network.remote.ApiClient
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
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

class ClubSettingsViewModel(val context: Application) : AndroidViewModel(context) {

    private val repository = ApiClient(context)
    private val coroutineContext: CoroutineContext get() = Job() + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    val uploadImageUrl: LiveData<GetOverlayUrlResponse> get() = _uploadImageUrl
    private val _uploadImageUrl: MutableLiveData<GetOverlayUrlResponse> = MutableLiveData()


    val imageUploadResult: LiveData<Boolean> get() = _imageUploadResult
    private val _imageUploadResult: MutableLiveData<Boolean> = MutableLiveData()

    //update room info
    private val _clubDetailsUpdateResponse: MutableLiveData<StatefulResult<ClubDetailsResponse>> =
        MutableLiveData()
    val clubDetailsUpdateResponse: LiveData<StatefulResult<ClubDetailsResponse>> get() = _clubDetailsUpdateResponse


    fun updateClubDetails(
        clubId: String,
        context: Context,
        roomName: String,
        thumbnail: String?,
        private: Boolean?,
        details:ClubDescription
    ) {
        scope.launch(ApiConstant.context) {
            try {
                val data =
                    StatefulResponseHandler(_clubDetailsUpdateResponse) {
                        repository.updateClubDetails(
                            clubId,
                            UpdateClubInfoRequest(
                                UpdateClubRequestBody(
                                    "Club",
                                    roomName,
                                    thumbnail,
                                    private,
                                    details = details
                                )
                            )
                        )
                    }.handleResponse(
                        context
                    )
                Log.d("updateRoomDetails", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : /api/v1/clubs/{clubId}")

            }
        }
    }

    fun getClubImageUploadUrl(uploadUrlRequest: ClubImageUploadUrlRequest) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val result =
                    ResponseHandler(repository.getUploadUrlForClubImage(uploadUrlRequest)).handleResponse(
                        context
                    )
                if (result != null) {
                    _uploadImageUrl.postValue(result!!)
                }

            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : /api/v1/streams/thumbnails")

            }
        }
    }

    fun uploadClubImage(profilePicUploadUrl: String?, profilePic: File) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                ResponseHandler(
                    repository.uploadImageChat(
                        profilePicUploadUrl ?: "",
                        profilePic
                    )
                ).handleResponse(context)?.let {
                    _imageUploadResult.postValue(true)
                }
            } catch (e: Exception) {
                _imageUploadResult.postValue(false)
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : /api/v1/streams/thumbnails")
            }
        }
    }
}