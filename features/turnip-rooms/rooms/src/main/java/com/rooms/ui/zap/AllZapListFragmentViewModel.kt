package com.rooms.ui.zap

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.rooms.network.data.zap.PostZapBackRequest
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

class AllZapListFragmentViewModel (private val context: Application) : AndroidViewModel(context) {
    private val repository = ApiClient(context)
    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    val _allZapList: MutableLiveData<StatefulResult<ZapListForClubResponse>> =
        MutableLiveData()
    val allZapList: LiveData<StatefulResult<ZapListForClubResponse>> get() = _allZapList


    val _deleteZapResponse: MutableLiveData<StatefulResult<ResponseBody>> =
        MutableLiveData()
    val deleteZapResponse: LiveData<StatefulResult<ResponseBody>> get() = _deleteZapResponse



    fun getAllZapList( clubId: String) {
        scope.launch {
            StatefulResponseHandler(_allZapList) {
                repository.getAllZapsForClub(clubId)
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