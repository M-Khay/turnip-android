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

    var _paginatedImageList: MutableLiveData<StatefulResult<LiveEvent<ImageSearchResponse>>> =
        MutableLiveData()
    val paginatedImageList: LiveData<StatefulResult<LiveEvent<ImageSearchResponse>>> get() = _paginatedImageList

    var job: Job? = null
    private var lastSearchedText: String = ""
    private var lastOffset : Int = 1


    fun getImageListForSearchText(searchText: String, offset : Int) {
        if (lastOffset == offset && lastSearchedText == searchText) {
            return
        }
        if (lastSearchedText != searchText) {
            lastOffset = offset
            lastSearchedText = searchText
            job?.cancel()
            job = scope.launch {
                StatefulResponseHandlerWithLiveEvent(_searchImageList) {
                    repository.getSearchResultForImage(searchText, limit = 10, offset = offset)
                }.handleResponse(context)
            }
        } else {
            job = scope.launch {
                StatefulResponseHandlerWithLiveEvent(_paginatedImageList) {
                    repository.getSearchResultForImage(searchText, limit = 10, offset = offset)
                }.handleResponse(context)
            }
        }
    }

    companion object {
        const val TAG = "ImageSearchViewModel"
    }

}