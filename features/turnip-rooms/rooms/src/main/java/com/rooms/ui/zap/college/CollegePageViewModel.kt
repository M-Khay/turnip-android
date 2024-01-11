package com.rooms.ui.zap.college

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.rooms.network.data.zap.ZapListForHome
import com.rooms.network.data.zap.tagFeed.TagFeedDetailsResponse
import com.rooms.network.data.zap.tagFeed.TagFeedResponse
import com.rooms.network.remote.ApiClient
import gg.turnip.streamer.network.remote.StatefulResponseHandlerWithLiveEvent
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.utils.LiveEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

class CollegePageViewModel(private val context: Application) : AndroidViewModel(context) {
    private val repository = ApiClient(context)
    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    var _allZapList: MutableLiveData<StatefulResult<LiveEvent<ZapListForHome>>> =
        MutableLiveData()
    val allZapList: LiveData<StatefulResult<LiveEvent<ZapListForHome>>> get() = _allZapList

    val _nextPageZapList: MutableLiveData<StatefulResult<LiveEvent<ZapListForHome>>> =
        MutableLiveData()
    val nextPageZapList: LiveData<StatefulResult<LiveEvent<ZapListForHome>>> get() = _nextPageZapList

    val _tagFeedDetails: MutableLiveData<StatefulResult<LiveEvent<TagFeedDetailsResponse>>> =
        MutableLiveData()
    val tagFeedDetails: LiveData<StatefulResult<LiveEvent<TagFeedDetailsResponse>>> get() = _tagFeedDetails

    val _tagFeed: MutableLiveData<StatefulResult<LiveEvent<TagFeedResponse>>> =
        MutableLiveData()
    val tagFeed: LiveData<StatefulResult<LiveEvent<TagFeedResponse>>> get() = _tagFeed

    val _tagFeedNextPage: MutableLiveData<StatefulResult<LiveEvent<TagFeedResponse>>> =
        MutableLiveData()
    val tagFeedNextPage: LiveData<StatefulResult<LiveEvent<TagFeedResponse>>> get() = _tagFeedNextPage

    private var fetchedZapToken: String = ""
    private var fetchedZapFeedId: String? = null


    fun getTagFeedDetails(tagId: String, context: Context) {
        scope.launch {
            StatefulResponseHandlerWithLiveEvent(_tagFeedDetails) {
                ApiClient(context).getTagFeedDetails(tagId)
            }.handleResponse(context)
        }
    }


    fun getTagFeed(tagId: String,context: Context){
        scope.launch {
            StatefulResponseHandlerWithLiveEvent(_tagFeed) {
                ApiClient(context).getTagFeed(tagId,"0")
            }.handleResponse(context)
        }
    }

    fun getTagFeedNextPage( tagId: String,nextToken :String,context: Context){
        scope.launch {
            StatefulResponseHandlerWithLiveEvent(_tagFeedNextPage) {
                ApiClient(context).getTagFeed(tagId,nextToken)
            }.handleResponse(context)
        }
    }

    fun setLastFetchedZapToken( token:String?){
        fetchedZapToken = token?:""
    }
    fun getLastFetchedZapToken() = fetchedZapToken



}