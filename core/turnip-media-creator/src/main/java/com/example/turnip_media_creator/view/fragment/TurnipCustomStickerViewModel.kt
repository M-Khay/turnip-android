package com.example.turnip_media_creator.view.fragment

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.turnip_media_creator.data.SearchedStickerResponse
import com.example.turnip_media_creator.network.ApiClient
import com.example.turnip_media_creator.network.StatefulResponseHandler
import com.example.turnip_media_creator.network.StatefulResult
import gg.turnip.streamer.utils.LiveEvent
import kotlinx.coroutines.*
import kotlin.coroutines.CoroutineContext

class TurnipCustomStickerViewModel(private val context: Application) : AndroidViewModel(context) {
    private val repository = ApiClient(context)
    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)
    private var lastSearchedText: String = ""
    var job: Job? = null

    var _searchedStickerList: MutableLiveData<StatefulResult<SearchedStickerResponse>> =
        MutableLiveData()
    val searchedStickerList: LiveData<StatefulResult<SearchedStickerResponse>> get() = _searchedStickerList

    var _selectedImageForSticker: MutableLiveData<Uri> =
        MutableLiveData()
    val selectedImageForSticker: LiveData<Uri> get() = _selectedImageForSticker

    fun getStickerListForKeyword(searchText: String) {
        if (lastSearchedText != searchText) {
            lastSearchedText = searchText
            job?.cancel()
            job = scope.launch {
                StatefulResponseHandler(_searchedStickerList) {
                    repository.getStickerListForKeyword(searchText)
                }.handleResponse(
                    context
                )
            }
        }
    }

    fun setSelectedImageForSticker(uri: Uri) {
        scope.launch {
            _selectedImageForSticker.postValue(uri)
        }
    }


}