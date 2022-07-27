package com.rooms.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.rooms.network.data.zap.AllZapInDepthOfZapResponse
import com.rooms.network.data.zap.ZapListForClubResponse
import com.rooms.network.remote.ApiClient
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import okhttp3.ResponseBody
import kotlin.coroutines.CoroutineContext

class HomeAllZapInDepthOfZapViewModel (private val context: Application) : AndroidViewModel(context) {

    private val repository = ApiClient(context)
    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)


    val _zapDepthResponse: MutableLiveData<StatefulResult<AllZapInDepthOfZapResponse>> =
        MutableLiveData()
    val zapDepthResponse: LiveData<StatefulResult<AllZapInDepthOfZapResponse>> get() = _zapDepthResponse


    fun getAllZapInDepthOf(zapId: String) {
        scope.launch {
            StatefulResponseHandler(_zapDepthResponse) {
                repository.getAllZapInDepthOf(zapId)
            }.handleResponse(
                context
            )
        }
    }
}