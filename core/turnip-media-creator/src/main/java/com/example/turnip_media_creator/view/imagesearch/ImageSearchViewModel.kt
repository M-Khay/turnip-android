package com.example.turnip_media_creator.view.imagesearch

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.turnip_media_creator.network.*
import com.example.turnip_media_creator.network.data.ImageSearchResponse
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

class ImageSearchViewModel(val context : Application) : AndroidViewModel(context) {

    private val repository = ApiClient(context)
    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    var _searchImageList: MutableLiveData<StatefulResult<LiveEvent<ImageSearchResponse>>> =
        MutableLiveData()
    val searchImageList: LiveData<StatefulResult<LiveEvent<ImageSearchResponse>>> get() = _searchImageList

    var job: Job? = null
    private var lastSearchedText: String = ""


    fun getImageListForSearchText(searchText: String) {
        if (lastSearchedText != searchText) {
            lastSearchedText = searchText
            job?.cancel()
            job = scope.launch {
                StatefulResponseHandlerWithLiveEvent(_searchImageList) {
                    repository.getSearchResultForImage(searchText, limit = 24, offset = 10)
                }.handleResponse(context)
            }
        }
    }

    companion object {
        const val TAG = "ImageSearchViewModel"
    }

}