package com.rooms.ui.zap

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.rooms.network.data.zap.PostZapBackRequest
import com.rooms.network.data.zap.ZapListForHome
import com.rooms.network.data.zap.ZapListForProfileResponse
import com.rooms.network.remote.ApiClient
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResponseHandlerWithLiveEvent
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.utils.LiveEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import okhttp3.ResponseBody
import kotlin.coroutines.CoroutineContext

class AllZapListFragmentViewModel (private val context: Application) : AndroidViewModel(context) {
    private val repository = ApiClient(context)
    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    val _allZapList: MutableLiveData<StatefulResult<LiveEvent<ZapListForProfileResponse>>> =
        MutableLiveData()
    val allZapList: LiveData<StatefulResult<LiveEvent<ZapListForProfileResponse>>> get() = _allZapList


    val _deleteZapResponse: MutableLiveData<StatefulResult<ResponseBody>> =
        MutableLiveData()
    val deleteZapResponse: LiveData<StatefulResult<ResponseBody>> get() = _deleteZapResponse



    fun getAllZapList( profileId: String) {
        scope.launch {
            StatefulResponseHandlerWithLiveEvent(_allZapList) {
                repository.getAllZapsForProfile(profileId)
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


    fun postZapBackFor(postZapBackRequest: PostZapBackRequest){

    }



}