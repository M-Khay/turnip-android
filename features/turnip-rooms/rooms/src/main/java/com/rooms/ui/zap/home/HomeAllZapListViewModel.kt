package com.rooms.ui.zap.home

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.tunrip_mqtt.TurnipMqttAPI
import com.example.tunrip_mqtt.data.NewZapInfo
import com.google.gson.Gson
import com.rooms.network.data.clubdetail.ClubDetailsResponse
import com.rooms.network.data.clubdetail.FollowState
import com.rooms.network.data.zap.Profile
import com.rooms.network.data.zap.RecommendedProfileListResponse
import com.rooms.network.data.zap.ZapListForHome
import com.rooms.network.data.zap.feed.RecommendedProfileIndexes
import com.rooms.network.remote.ApiClient
import com.rooms.ui.navcontainer.ZapContainerFragment.Companion.ZapFeedType
import com.rooms.util.RECOMMENDED_PROFILE_FEED_INDEXES
import com.rooms.util.RoomRemoteConfigHelper
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.remote.*
import gg.turnip.streamer.utils.LiveEvent
import gg.turnip.streamer.utils.Log
import kotlinx.coroutines.*
import okhttp3.ResponseBody
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken
import org.eclipse.paho.client.mqttv3.MqttCallback
import org.eclipse.paho.client.mqttv3.MqttMessage
import kotlin.coroutines.CoroutineContext

private const val ZAP_FEED_PAGE_SIZE = 10

class HomeAllZapListViewModel(private val context: Application) : AndroidViewModel(context) {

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


    val _deleteZapResponse: MutableLiveData<StatefulResult<ResponseBody>> =
        MutableLiveData()
    val deleteZapResponse: LiveData<StatefulResult<ResponseBody>> get() = _deleteZapResponse

    private var fetchedZapListSize: Int = 0
    private var recommendationProfileListIndex: List<Int>? = null
    private var fetchedZapToken: String? = null
    private var fetchedZapFeedId: String? = null

    val _joinClubDetails = MutableLiveData<StatefulResult<ClubDetailsResponse>>()
    val joinClubDetails: LiveData<StatefulResult<ClubDetailsResponse>>
        get() = _joinClubDetails

    val newZapsInfo: MutableLiveData<MutableList<NewZapInfo>> = MutableLiveData()


    fun getFreshZapList(feedType: ZapFeedType) {
        when (feedType) {
            ZapFeedType.HOME -> {
                scope.launch {
                    StatefulResponseHandlerWithLiveEvent(_allZapList) {
                        repository.getAllZapsForHome(ZAP_FEED_PAGE_SIZE, "")
                    }.handleResponse(
                        context
                    )
                }
            }
            ZapFeedType.EXPLORE -> {
                scope.launch {
                    StatefulResponseHandlerWithLiveEvent(_allZapList) {
                        repository.getAllZapsForExplore(ZAP_FEED_PAGE_SIZE, "", "")
                    }.handleResponse(
                        context
                    )
                }
            }
        }


    }


    fun getMoreZapsForExistingZapList(feedType: ZapFeedType) {
        when (feedType) {
            ZapFeedType.HOME -> {
                scope.launch {
                    StatefulResponseHandlerWithLiveEvent(_nextPageZapList) {
                        repository.getAllZapsForHome(ZAP_FEED_PAGE_SIZE, fetchedZapToken ?: "")
                    }.handleResponse(
                        context
                    )
                }
            }
            ZapFeedType.EXPLORE -> {
                scope.launch {
                    StatefulResponseHandlerWithLiveEvent(_nextPageZapList) {
                        repository.getAllZapsForExplore(
                            ZAP_FEED_PAGE_SIZE,
                            fetchedZapFeedId ?: "",
                            fetchedZapToken ?: ""
                        )
                    }.handleResponse(
                        context
                    )
                }
            }
        }
    }

    fun setFetchedZapListMeta(
        fetchedZapListSize: Int,
        fetchedZapToken: String?,
        fetchedZapFeedId: String?,
    ) {
        this.fetchedZapListSize += fetchedZapListSize
        this.fetchedZapToken = fetchedZapToken
        this.fetchedZapFeedId = fetchedZapFeedId

    }

    fun setRecommendationProfileListIndexes(){
        val indexes =  RoomRemoteConfigHelper.getString(RECOMMENDED_PROFILE_FEED_INDEXES)
       val recommendedProfileIndexes =  Gson().fromJson(indexes,RecommendedProfileIndexes::class.java)
        this.recommendationProfileListIndex = recommendedProfileIndexes.positions
    }

    fun joinInvitedClub(inviteCode: String) {
        scope.launch(ApiConstant.context) {
            val data =
                ResponseHandler(repository.joinInvitedClub(inviteCode)).handleResponse(context)
            data?.let {
                _joinClubDetails.postValue(Success(data as ClubDetailsResponse, false))
            }
        }
    }


    fun getLastFetchedZapListSize() = fetchedZapListSize
    fun getLastFetchedZapToken() = fetchedZapToken
    fun getRecommendationProfileListIndex() = recommendationProfileListIndex

    fun deleteZap(zapId: String) {
        scope.launch {
            StatefulResponseHandler(_deleteZapResponse) {
                repository.deleteZap(zapId)
            }.handleResponse(
                context
            )
        }
    }

    private val newZapCallback: MqttCallback = object : MqttCallback {
        override fun connectionLost(cause: Throwable?) {
            Log.d(TAG, "connectionLost: mqtt $cause")
        }

        override fun messageArrived(topic: String?, message: MqttMessage?) {
            Log.d(TAG, "topic: $topic | messageArrived: $message")
            try {
                val messageData = message.toString()
                val data = Gson().fromJson(messageData, NewZapInfo::class.java)
                val currentNewZaps: MutableList<NewZapInfo> = newZapsInfo.value ?: mutableListOf()
                currentNewZaps.add(data)
                newZapsInfo.postValue(currentNewZaps)
                Log.d(TAG, "messageArrived: $data")
            } catch (e: Exception) {
                Log.e(TAG, "messageArrived: ", e)
            }
        }

        override fun deliveryComplete(token: IMqttDeliveryToken?) {
            Log.d(TAG, "deliveryComplete: $token")
        }

    }

    fun subscribeForNewZapsMqtt() {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipMqttAPI::class.java)
            ?.subscribeForNewZaps(AuthPrefsUtil.getPrimaryClubId(), newZapCallback)
    }

    fun unSubscribeForNewZapsMqtt() {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipMqttAPI::class.java)
            ?.unSubscribeForNewZaps(AuthPrefsUtil.getPrimaryClubId())
    }

    companion object {
        const val TAG = "HomeAllZapListViewModel"
    }

}