package com.rooms.ui.zap.home

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.tunrip_mqtt.TurnipMqttAPI
import com.example.tunrip_mqtt.data.NewZapInfo
import com.example.tunrip_mqtt.data.ReactionsDataReceived
import com.google.gson.Gson
import com.rooms.network.data.clubdetail.ClubDetailsResponse
import com.rooms.network.data.zap.RecommendedProfileListResponse
import com.rooms.network.data.zap.ZapListForHome
import com.rooms.network.remote.ApiClient
import com.rooms.ui.navcontainer.ZapContainerFragment.Companion.ZapFeedType
import com.rooms.ui.room.details.RoomAudioLobbyViewModel
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.remote.*
import gg.turnip.streamer.utils.LiveEvent
import gg.turnip.streamer.utils.Log
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.withLock
import okhttp3.ResponseBody
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken
import org.eclipse.paho.client.mqttv3.MqttCallback
import org.eclipse.paho.client.mqttv3.MqttMessage
import kotlin.coroutines.CoroutineContext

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

    val _recommendedProfileListForFollow: MutableLiveData<RecommendedProfileListResponse> =
        MutableLiveData()
    val recommendedProfileListForFollow: LiveData<RecommendedProfileListResponse> get() = _recommendedProfileListForFollow

    val _deleteZapResponse: MutableLiveData<StatefulResult<ResponseBody>> =
        MutableLiveData()
    val deleteZapResponse: LiveData<StatefulResult<ResponseBody>> get() = _deleteZapResponse

    //follow club
    private val _followRecommendedProfileResponse: MutableLiveData<StatefulResult<Any>> =
        MutableLiveData()
    val followRecommendedProfileResponse: LiveData<StatefulResult<Any>> get() = _followRecommendedProfileResponse

    private val _removeRecommendedProfileResponse: MutableLiveData<StatefulResult<ResponseBody>> =
        MutableLiveData()
    val removeRecommendedProfileResponse: LiveData<StatefulResult<ResponseBody>> get() = _removeRecommendedProfileResponse

    private var fetchedZapListSize: Int = 0
    private var recommendationProfileListIndex: Int? = null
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
                        repository.getAllZapsForHome(10, "")
                    }.handleResponse(
                        context
                    )
                }
            }
            ZapFeedType.EXPLORE -> {
                scope.launch {
                    StatefulResponseHandlerWithLiveEvent(_allZapList) {
                        repository.getAllZapsForExplore(10, "", "")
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
                        repository.getAllZapsForHome(10, fetchedZapToken ?: "")
                    }.handleResponse(
                        context
                    )
                }
            }
            ZapFeedType.EXPLORE -> {
                scope.launch {
                    StatefulResponseHandlerWithLiveEvent(_nextPageZapList) {
                        repository.getAllZapsForExplore(
                            10,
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

    fun followRecommendedProfile(profileId: String, follow: Boolean, context: Context) {
        scope.launch(ApiConstant.context) {
            try {
                val data =
                    StatefulResponseHandler(_followRecommendedProfileResponse) {
                        repository.followClub(profileId, follow)
                    }.handleResponse(
                        context
                    )
                Log.d("follow club response", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : follow club")

            }
        }
    }

    fun removeRecommendedProfile(profileId: String, context: Context) {
        scope.launch {
            StatefulResponseHandler(_removeRecommendedProfileResponse) {
                repository.removeRecommendedZap(profileId)
            }.handleResponse(
                context
            )
        }

    }


    fun setFetchedZapListMeta(
        fetchedZapListSize: Int,
        fetchedZapToken: String?,
        fetchedZapFeedId: String?,
        recommendationProfileListIndex: Int?
    ) {
        this.fetchedZapListSize += fetchedZapListSize
        this.fetchedZapToken = fetchedZapToken
        this.fetchedZapFeedId = fetchedZapFeedId
        this.recommendationProfileListIndex = recommendationProfileListIndex

    }

    fun getRecommendedProfilesForHomeFeed() {
        scope.launch {
            val data = ResponseHandler(
                repository.getRecommendedProfileListForFollow()
            ).handleResponse(
                context
            )
            data?.let {
                _recommendedProfileListForFollow.postValue(it)
            }
        }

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