package com.rooms.ui.zap.zapBack

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.rooms.network.data.zap.AllZapBackListResponse
import com.rooms.network.remote.ApiClient
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import okhttp3.ResponseBody
import kotlin.coroutines.CoroutineContext

class AllZapBackListViewModel (private val context: Application) : AndroidViewModel(context) {
    private val repository = ApiClient(context)
    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    //update room info
    val _allZapBackList: MutableLiveData<StatefulResult<AllZapBackListResponse>> =
        MutableLiveData()
    val allZapBackList: LiveData<StatefulResult<AllZapBackListResponse>> get() = _allZapBackList

    val _deleteZapResponse: MutableLiveData<StatefulResult<ResponseBody>> =
        MutableLiveData()
    val deleteZapResponse: LiveData<StatefulResult<ResponseBody>> get() = _deleteZapResponse


    fun getAllZapBackForZap( zapId: String) {
        scope.launch {
            StatefulResponseHandler(_allZapBackList) {
                repository.getAllZapBackForZap(zapId)
            }.handleResponse(
                context
            )
        }

    }

    fun deleteZap(zapId:String){
        scope.launch {
            StatefulResponseHandler(_deleteZapResponse) {
                repository.deleteZap(zapId)
            }.handleResponse(
                context
            )
        }
    }

}