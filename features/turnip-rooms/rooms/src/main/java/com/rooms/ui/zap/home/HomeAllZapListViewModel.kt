package com.rooms.ui.zap.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.rooms.network.data.zap.ZapListForHome
import com.rooms.network.remote.ApiClient
import com.rooms.ui.navcontainer.ZapContainerFragment.Companion.ZapFeedType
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

class HomeAllZapListViewModel(private val context: Application) : AndroidViewModel(context) {

    private val repository = ApiClient(context)
    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    var _allZapList: MutableLiveData<StatefulResult<LiveEvent<ZapListForHome>>> =
        MutableLiveData()
    val allZapList: LiveData<StatefulResult<LiveEvent<ZapListForHome>>> get() = _allZapList

    val _nextPageZapList: MutableLiveData<StatefulResult<ZapListForHome>> =
        MutableLiveData()
    val nextPageZapList: LiveData<StatefulResult<ZapListForHome>> get() = _nextPageZapList


    val _deleteZapResponse: MutableLiveData<StatefulResult<ResponseBody>> =
        MutableLiveData()
    val deleteZapResponse: LiveData<StatefulResult<ResponseBody>> get() = _deleteZapResponse

    private var fetchedZapListSize : Int = 0
    private var fetchedZapToken : String? =null
    private var fetchedZapFeedId : String? =null



    fun getFreshZapList(feedType: ZapFeedType) {
        when(feedType){
            ZapFeedType.HOME->{
                scope.launch {
                    StatefulResponseHandlerWithLiveEvent(_allZapList) {
                        repository.getAllZapsForHome(10,"")
                    }.handleResponse(
                        context
                    )
                }
            }
            ZapFeedType.EXPLORE->{
                scope.launch {
                    StatefulResponseHandlerWithLiveEvent(_allZapList) {
                        repository.getAllZapsForExplore(10,"","")
                    }.handleResponse(
                        context
                    )
                }
            }
//            ZapFeedType.OPEN_EXPLORE->{
//                scope.launch {
//                    StatefulResponseHandler(_allZapList) {
//                        repository.getAllZapsForOpenExplore(10,"","")
//                    }.handleResponse(
//                        context
//                    )
//                }
//            }
        }


    }


    fun getMoreZapsForExistingZapList(feedType: ZapFeedType) {
        when(feedType){
            ZapFeedType.HOME->{
                scope.launch {
                    StatefulResponseHandler(_nextPageZapList) {
                        repository.getAllZapsForHome(10,fetchedZapToken?:"")
                    }.handleResponse(
                        context
                    )
                }
            }
            ZapFeedType.EXPLORE->{
                scope.launch {
                    StatefulResponseHandler(_nextPageZapList) {
                        repository.getAllZapsForExplore(10,fetchedZapFeedId?:"",fetchedZapToken?:"")
                    }.handleResponse(
                        context
                    )
                }
            }
//            ZapFeedType.OPEN_EXPLORE->{
//                scope.launch {
//                    StatefulResponseHandler(_nextPageZapList) {
//                        repository.getAllZapsForOpenExplore(10,fetchedZapFeedId?:"",fetchedZapToken?:"")
//                    }.handleResponse(
//                        context
//                    )
//                }
//            }

        }


    }

    fun setFetchedZapListMeta(fetchedZapListSize:Int, fetchedZapToken:String, fetchedZapFeedId:String?){
        this.fetchedZapListSize = fetchedZapListSize
        this.fetchedZapToken = fetchedZapToken
        this. fetchedZapFeedId = fetchedZapFeedId
    }


    fun updateFetchedZapListMeta(fetchedZapListSize:Int, fetchedZapToken:String?, fetchedZapFeedId:String?){
        this.fetchedZapListSize += fetchedZapListSize
        this.fetchedZapToken = fetchedZapToken
        this. fetchedZapFeedId = fetchedZapFeedId
    }


    fun getLastFetchedZapListSize()= fetchedZapListSize

    fun deleteZap(zapId: String) {
        scope.launch {
            StatefulResponseHandler(_deleteZapResponse) {
                repository.deleteZap(zapId)
            }.handleResponse(
                context
            )
        }
    }

}