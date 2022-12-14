package com.rooms.ui.zap.home

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import androidx.work.WorkInfo
import com.example.turnip_media_creator.data.CustomZapAssetsResponse
import com.rooms.network.data.zap.AllReactionsOnZapResponse
import com.rooms.network.data.zap.ZapBackUploadUrlRequest
import com.rooms.network.data.zap.reaction.PostZapReactionRequest
import com.rooms.network.data.zap.reaction.ZapReactionRequest
import com.rooms.network.data.zap.reaction.ZapReactionResponse
import com.rooms.network.data.zap.upload.ZapUploadStateResponse
import com.rooms.network.remote.ApiClient
import gg.turnip.streamer.network.remote.ResponseHandler
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResponseHandlerWithLiveEvent
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.utils.LiveEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

class HomeZapSharedViewModel(private val context: Application) : AndroidViewModel(context) {

    private val repository = ApiClient(context)
    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    private var lastPostedZapId: String? = null
    private val _zapReactionResponse: MutableLiveData<StatefulResult<ZapReactionResponse>> =
        MutableLiveData()
    val zapReactionResponse: LiveData<StatefulResult<ZapReactionResponse>> get() = _zapReactionResponse

    val _allReactionsOnZapResponse: MutableLiveData<StatefulResult<AllReactionsOnZapResponse>> =
        MutableLiveData()
    val allReactionsOnZapResponse: LiveData<StatefulResult<AllReactionsOnZapResponse>> get() = _allReactionsOnZapResponse

    val _customStickers : MutableLiveData<StatefulResult<CustomZapAssetsResponse>> = MutableLiveData()
    val customStickers : LiveData<StatefulResult<CustomZapAssetsResponse>> get() = _customStickers

    val _customOverlays : MutableLiveData<StatefulResult<CustomZapAssetsResponse>> = MutableLiveData()
    val customOverlays : LiveData<StatefulResult<CustomZapAssetsResponse>> get() = _customOverlays

    val _uploadStateResponse : MutableLiveData<StatefulResult<LiveEvent<ZapUploadStateResponse>>> = MutableLiveData()
    val uploadStateResponse : LiveData<StatefulResult<LiveEvent<ZapUploadStateResponse>>> get() = _uploadStateResponse

    var fetchedCustomAssets = false

    val uploadStatusData : MutableLiveData<UploadStatus?> = MutableLiveData(null)
    var fileUri : String? = null


    fun postZapReaction(zapId: String, reactionId: String) {
        scope.launch {
            StatefulResponseHandler(_zapReactionResponse) {
                repository.postZapReaction(
                    zapId,
                    PostZapReactionRequest(ZapReactionRequest(reactionId))
                )
            }.handleResponse(
                context
            )
        }

    }

    fun getAllReactionsOnZap(zapId: String) {
        scope.launch {
            StatefulResponseHandler(_allReactionsOnZapResponse) {
                repository.getAllReactionsOnZap(zapId)
            }.handleResponse(
                context
            )
        }

    }

    fun deleteZapReaction(zapId: String) {
        scope.launch {
            StatefulResponseHandler(_zapReactionResponse) {
                repository.deleteZapReaction(zapId)
            }.handleResponse(
                context
            )
        }

    }

    fun getCustomStickers() {
        scope.launch {
            StatefulResponseHandler(_customStickers) {
                repository.getStickers()
            }.handleResponse(
                context
            )
        }
    }

    fun getCustomOverlays() {
        scope.launch {
            StatefulResponseHandler(_customOverlays) {
                repository.getOverlays()
            }.handleResponse(
                context
            )
        }
    }

    fun getZapUploadRequest(zapBackUploadRequest: ZapBackUploadUrlRequest) {
        scope.launch {
            val response = ResponseHandler(
                repository.getUploadUrlForZapBack(zapBackUploadRequest)
            ).handleResponse(context)
        }
    }

    fun saveLastPostedZapId(id:String?){
        lastPostedZapId = id
    }

    fun getLastPostedZapId()= lastPostedZapId

    fun updateUploadState(status: UploadStatus?) {
        uploadStatusData.postValue(status)
    }

    fun getZapStatusForId(zapId: String) {
        viewModelScope.launch {
            val response = StatefulResponseHandlerWithLiveEvent (_uploadStateResponse) {
                repository.getZapStatus(zapId)
            }.handleResponse(context)
            Log.d(TAG, "getZapStatusForId: $response")
        }
    }

    companion object {
        const val TAG = "HomeZapSharedVM"
    }

}

data class UploadStatus(val state : WorkInfo.State, val progressPercentage : Int = 0, val zapId: String?, val fileUri : String? = null)