package com.example.turnip_media_creator.view.activity

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.turnip_media_creator.data.CoverDetailsResponse
import com.example.turnip_media_creator.data.CustomZapAssetsResponse
import com.example.turnip_media_creator.network.ApiClient
import com.example.turnip_media_creator.network.StatefulResponseHandler
import com.example.turnip_media_creator.network.StatefulResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

class AICoverCreatorViewModel (val context: Application) : AndroidViewModel(context) {

    private val repository = ApiClient(context)
    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)


    private var _coverDetails: MutableLiveData<StatefulResult<CoverDetailsResponse>> =
        MutableLiveData()
    val coverDetails: LiveData<StatefulResult<CoverDetailsResponse>> get() = _coverDetails

    val _customStickers: MutableLiveData<gg.turnip.streamer.network.remote.StatefulResult<CustomZapAssetsResponse>> =
        MutableLiveData()
    val customStickers: LiveData<gg.turnip.streamer.network.remote.StatefulResult<CustomZapAssetsResponse>> get() = _customStickers

    fun getCoverDetails(coverId:String,context:Context){
        scope.launch {
            StatefulResponseHandler(_coverDetails) {
                repository.getCoverDetailsFor(coverId)
            }.handleResponse(context)
        }
    }

    fun getCustomStickers() {
        scope.launch {
            gg.turnip.streamer.network.remote.StatefulResponseHandler(_customStickers) {
                repository.getStickers()
            }.handleResponse(
                context
            )
        }
    }

}