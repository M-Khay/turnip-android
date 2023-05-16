package com.example.turnip_media_creator.view.bottomsheet

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.turnip_media_creator.network.ApiClient
import com.example.turnip_media_creator.network.data.SearchProfileForTagResponse
import gg.turnip.streamer.network.remote.StatefulResponseHandlerWithLiveEvent
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.utils.LiveEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

class SearchProfileForTagViewModel(context: Context) : ViewModel() {

    private val repository = ApiClient(context)
    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)
    var _profileList: MutableLiveData<StatefulResult<LiveEvent<SearchProfileForTagResponse>>> =
        MutableLiveData()
    val profileList: LiveData<StatefulResult<LiveEvent<SearchProfileForTagResponse>>> get() = _profileList
    var job: Job? = null
    private var lastSearchedText: String = ""
    fun getProfileListForSearchText(searchText: String, context: Context) {
        if (lastSearchedText != searchText) {
            lastSearchedText = searchText
            job?.cancel()
            job = scope.launch {
                StatefulResponseHandlerWithLiveEvent(_profileList) {
                    repository.getProfileListForSearchText(searchText)
                }.handleResponse(
                    context
                )
            }
        }
    }
}