package com.rooms.ui.profile.search

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.rooms.network.data.profile.SearchProfileResponse
import com.rooms.network.data.search.FollowRecommendationResponse
import com.rooms.network.remote.ApiClient
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResponseHandlerWithLiveEvent
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.utils.LiveEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

class ProfileSearchViewModel(private val context: Application) : AndroidViewModel(context) {
    private val repository = ApiClient(context)
    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    var _profileList: MutableLiveData<StatefulResult<LiveEvent<SearchProfileResponse>>> =
        MutableLiveData()
    val profileList: LiveData<StatefulResult<LiveEvent<SearchProfileResponse>>> get() = _profileList

    var _recommendationList: MutableLiveData<StatefulResult<FollowRecommendationResponse>> =
        MutableLiveData()
    val recommendationList: LiveData<StatefulResult<FollowRecommendationResponse>> get() = _recommendationList

    var job: Job? = null
    private var lastSearchedText: String = ""
    fun getProfileListForSearchText(searchText: String) {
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

    fun getRecommendedFriends() {
        scope.launch {
            StatefulResponseHandler(_recommendationList) {
                repository.getRecommendedFriends()
            }.handleResponse(
                context
            )
        }
    }


}