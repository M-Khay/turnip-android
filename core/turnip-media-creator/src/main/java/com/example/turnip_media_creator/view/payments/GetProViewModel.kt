package com.example.turnip_media_creator.view.payments

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.turnip_media_creator.network.ApiClient
import com.example.turnip_media_creator.network.LiveEvent
import com.example.turnip_media_creator.network.StatefulResponseHandler
import com.example.turnip_media_creator.network.StatefulResponseHandlerWithLiveEvent
import com.example.turnip_media_creator.network.StatefulResult
import com.example.turnip_media_creator.network.data.SKUResponseData
import com.example.turnip_media_creator.network.data.SubscribeProRequest
import com.example.turnip_media_creator.network.data.SubscribeProResponse
import com.example.turnip_media_creator.network.data.ValidateCoverRequest
import com.example.turnip_media_creator.network.data.ValidateCoverRequestBody
import com.example.turnip_media_creator.network.data.ValidateCoverResponse
import com.google.gson.JsonObject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

class GetProViewModel (context: Application) : AndroidViewModel(context) {

    private val repository = ApiClient(context)
    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)


    private var _updateProSubscription: MutableLiveData<StatefulResult<LiveEvent<SubscribeProResponse>>> =
        MutableLiveData()
    val updateProSubscription: LiveData<StatefulResult<LiveEvent<SubscribeProResponse>>> get() = _updateProSubscription

    private var _SkuResponse: MutableLiveData<StatefulResult<SKUResponseData>> =
        MutableLiveData()
    val SkuResponse: LiveData<StatefulResult<SKUResponseData>> get() = _SkuResponse

    private var _validateCoverData: MutableLiveData<StatefulResult<LiveEvent<ValidateCoverResponse>>> =
        MutableLiveData()
    val validateCoverData: LiveData<StatefulResult<LiveEvent<ValidateCoverResponse>>> get() = _validateCoverData

    init {
        Log.d("GetProViewModel", ": initialized")
    }

    fun updateProSubscription(context: Context, product: JsonObject) {
        scope.launch {
            StatefulResponseHandlerWithLiveEvent(_updateProSubscription) {
                repository.proSubscribed(SubscribeProRequest(product))
            }.handleResponse(context)
        }
    }

    fun getSkuForType(context: Context,type : String) {
        scope.launch {
            StatefulResponseHandler(_SkuResponse) {
                repository.getSkuForType(type)
            }.handleResponse(context)
        }
    }

    fun validateCover(context: Context, coverId : String) {
        scope.launch {
            StatefulResponseHandlerWithLiveEvent(_validateCoverData) {
                repository.validateCover(ValidateCoverRequest(ValidateCoverRequestBody(coverId)))
            }.handleResponse(context)
        }
    }
}