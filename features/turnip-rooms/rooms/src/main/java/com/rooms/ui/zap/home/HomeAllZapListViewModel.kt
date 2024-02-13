package com.rooms.ui.zap.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.tunrip_mqtt.TurnipMqttAPI
import com.example.tunrip_mqtt.data.NewZapInfo
import com.google.gson.Gson
import com.rooms.network.data.clubdetail.ClubDetailsResponse
import com.rooms.network.data.zap.ZapListForHome
import com.rooms.network.remote.ApiClient
import com.rooms.ui.navcontainer.ZapContainerFragment.Companion.ZapFeedType
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.rooms.util.EXPLORE_WIDGET_FEED_INDEX
import com.rooms.util.RoomRemoteConfigHelper
import com.rooms.util.USER_INTEREST_WIDGET_CLICK_COUNT
import com.rooms.util.USER_INTEREST_WIDGET_EXPLORE_FEED_INDEX
import com.rooms.util.USER_INTEREST_WIDGET_IMPRESSION_COUNT
import com.rooms.util.USER_SELECTED_INTEREST_COUNT_CAP
import com.turnipstyle.util.RandomUtils
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.auth.util.Constants.EXPLORE_FEED_VISIT_COUNT
import gg.turnip.auth.util.Prefs
import gg.turnip.auth.util.UserUtil
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.remote.ApiConstant
import gg.turnip.streamer.network.remote.Cached
import gg.turnip.streamer.network.remote.FailedWithCachedData
import gg.turnip.streamer.network.remote.ResponseHandler
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.Config
import gg.turnip.streamer.utils.LiveEvent
import gg.turnip.streamer.utils.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import okhttp3.ResponseBody
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken
import org.eclipse.paho.client.mqttv3.MqttCallback
import org.eclipse.paho.client.mqttv3.MqttMessage
import kotlin.coroutines.CoroutineContext

private const val ZAP_FEED_PAGE_SIZE = 20

class HomeAllZapListViewModel(private val context: Application) : AndroidViewModel(context) {

    private var startTimeOfFeedView: Long?= 0L
    private var hasTrackedFeedViewInStateEvent: Boolean? = null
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
    private var exploreWidgetFeedIndex: Int? = null
    private var userInterestWidgetFeedIndex: Int? = null
    private var fetchedZapToken: String? = null
    private var fetchedZapFeedId: String? = null

    val _joinClubDetails = MutableLiveData<StatefulResult<ClubDetailsResponse>>()
    val joinClubDetails: LiveData<StatefulResult<ClubDetailsResponse>>
        get() = _joinClubDetails

    val newZapsInfo: MutableLiveData<MutableList<NewZapInfo>> = MutableLiveData()

    fun getFreshZapList(feedType: ZapFeedType){
        // if already showing cached feed and not internet available
        // then do nothing, and return
        if(isShowingCachedFeed() && RandomUtils.isInternetAvailable(context).not()){
            Config.showToast(
                "Hold up! Waiting for internet",
                context
            )
            return
        }
        when (feedType) {
            ZapFeedType.HOME -> {
                scope.launch {
                    ApiClient(context).getAllZapsForHome(
                        ZAP_FEED_PAGE_SIZE,
                        "",
                        _allZapList,
                        _nextPageZapList,
                        scope,
                        context
                    )
                }
            }
            ZapFeedType.EXPLORE -> {
                scope.launch {
                    ApiClient(context).getAllZapsForExplore(
                        ZAP_FEED_PAGE_SIZE,
                        "",
                        "",
                        _allZapList,
                        scope,
                        context
                    )
                }
            }

            else -> {}
        }
        return

    }

    fun getMoreZapsForExistingZapList(feedType: ZapFeedType) {
        Log.d("TESTINGG", "isShowingCachedFeed : ${isShowingCachedFeed()}")
        if(isShowingCachedFeed()){
           return getFreshZapList(feedType)
        }
        when (feedType) {
            ZapFeedType.HOME -> {
                scope.launch {
                    ApiClient(context).getNextPageZapsForHome(
                        ZAP_FEED_PAGE_SIZE,
                        fetchedZapToken ?: "",
                        _nextPageZapList, scope, context
                    )

                }
            }
            ZapFeedType.EXPLORE -> {
                scope.launch {
                    ApiClient(context).getNextPageZapsForExplore(
                        ZAP_FEED_PAGE_SIZE,
                        fetchedZapFeedId ?: "",
                        fetchedZapToken ?: "",
                        _nextPageZapList, scope, context
                    )
                }
            }

            else -> {}
        }
        return
    }


    fun shouldAddFooterItemOnFriendsFeed(feedType: ZapFeedType): Boolean {
        return !(allZapList.value is Cached ||
                allZapList.value is FailedWithCachedData ||
                feedType != ZapFeedType.HOME)
    }

    fun isShowingCachedFeed():Boolean{
        return allZapList.value is Cached || allZapList.value is FailedWithCachedData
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

    fun shouldAddGotoExploreWidgetOnFriendsFeed(): Boolean {
        val currentCount = Prefs.getInt(EXPLORE_FEED_VISIT_COUNT, 0)
        val thresholdCount =
            RoomRemoteConfigHelper.getLong(USER_INTEREST_WIDGET_IMPRESSION_COUNT)?.toInt() ?: 0
        if (currentCount >= thresholdCount) {
            return false
        }
        return true
    }

    fun addUserInterestWidgetImpressionCount() {
        val currentCount = Prefs.getInt(USER_INTEREST_WIDGET_IMPRESSION_COUNT, 0)
        Prefs.putInt(USER_INTEREST_WIDGET_IMPRESSION_COUNT, currentCount + 1)
    }

    fun addUserInterestWidgetClickCount() {
        val currentCount = Prefs.getInt(USER_INTEREST_WIDGET_CLICK_COUNT, 0)
        Prefs.putInt(USER_INTEREST_WIDGET_CLICK_COUNT, currentCount + 1)
    }

    fun getUserInterestWidgetImpressionCount(): Int {
        return Prefs.getInt(USER_INTEREST_WIDGET_IMPRESSION_COUNT, 0)
    }

    fun getUserInterestWidgetClickCount(): Int {
        return Prefs.getInt(USER_INTEREST_WIDGET_CLICK_COUNT, 0)
    }

    fun shouldAddUserInterestWidgetAsHeader(feedType: ZapFeedType): Boolean {
        val impressionCountThreshold =
            RoomRemoteConfigHelper.getLong(USER_INTEREST_WIDGET_IMPRESSION_COUNT)?.toInt() ?: 0
        val clickCountThreshold =
            RoomRemoteConfigHelper.getLong(USER_INTEREST_WIDGET_CLICK_COUNT)?.toInt() ?: 0
        val userInterestWidgetImpressionCount =
            Prefs.getInt(USER_INTEREST_WIDGET_IMPRESSION_COUNT, 0)
        val userInterestWidgetClickCount =
            Prefs.getInt(USER_INTEREST_WIDGET_CLICK_COUNT, 0)
        val userAlreadySelectedInterestCount =
            UserUtil.getUserSelectedInterestList(AuthPrefsUtil.getPrimaryClubId())?.size ?: 0
        return when (feedType) {
            ZapFeedType.EXPLORE, ZapFeedType.HOME -> {
                if (userAlreadySelectedInterestCount > 0) {
                    return false
                } else if (userInterestWidgetClickCount >= clickCountThreshold
                    || userInterestWidgetImpressionCount >= impressionCountThreshold
                ) {
                    return false
                }
                return true
            }
            else -> {
                false
                // do nothing as of now.
            }
        }

    }

    fun shouldAddUserInterestWidgetOnFeed(feedType: ZapFeedType): Boolean {
        val impressionCountThreshold =
            RoomRemoteConfigHelper.getLong(USER_INTEREST_WIDGET_IMPRESSION_COUNT)?.toInt() ?: 0
        val clickCountThreshold =
            RoomRemoteConfigHelper.getLong(USER_INTEREST_WIDGET_CLICK_COUNT)?.toInt() ?: 0
        val userInterestWidgetImpressionCount =
            Prefs.getInt(USER_INTEREST_WIDGET_IMPRESSION_COUNT, 0)
        val userInterestWidgetClickCount =
            Prefs.getInt(USER_INTEREST_WIDGET_CLICK_COUNT, 0)
        val userAlreadySelectedInterestCount =
            UserUtil.getUserSelectedInterestList(AuthPrefsUtil.getPrimaryClubId())?.size ?: 0
        val userSelectedInterestCountCap =
            RoomRemoteConfigHelper.getLong(USER_SELECTED_INTEREST_COUNT_CAP)?.toInt() ?: 0

        return when (feedType) {
            ZapFeedType.EXPLORE -> {
                if (userAlreadySelectedInterestCount >= userSelectedInterestCountCap) {
                    return false
                } else if (userInterestWidgetClickCount >= clickCountThreshold
                    || userInterestWidgetImpressionCount >= impressionCountThreshold
                ) {
                    return false
                }
                return true
            }
            else -> {
                false
                // do nothing as of now.
            }
        }

    }

    fun trackStartTimeOfFeedView(){
        this.startTimeOfFeedView = System.currentTimeMillis()
        hasTrackedFeedViewInStateEvent = false

    }

    fun trackFeedViewInStateEvent( feedType: String){
        if(hasTrackedFeedViewInStateEvent?.not()==true) {
            // in case when no cached feed was visible
            if(this.startTimeOfFeedView==0L){
                this.startTimeOfFeedView = System.currentTimeMillis()
            }
            hasTrackedFeedViewInStateEvent = true
            ZapEventTrackerHelper(context).trackFeedViewInStateEvent(startTimeOfFeedView, feedType)
        }
    }
    fun addExploreFeedVisitCount() {
        val currentCount = Prefs.getInt(EXPLORE_FEED_VISIT_COUNT, 0)
        val newCount = currentCount + 1
        Prefs.putInt(EXPLORE_FEED_VISIT_COUNT, newCount)

    }

    fun setExploreWidgetFeedIndex() {
        val index = RoomRemoteConfigHelper.getLong(EXPLORE_WIDGET_FEED_INDEX)
        this.exploreWidgetFeedIndex = index?.toInt()
    }

    fun setUserInterestWidgetFeedIndex() {
        val index = RoomRemoteConfigHelper.getLong(USER_INTEREST_WIDGET_EXPLORE_FEED_INDEX)
        this.userInterestWidgetFeedIndex = index?.toInt()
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
    fun getExploreWidgetFeedIndex() = exploreWidgetFeedIndex
    fun getUserInterestWidgetFeedIndex() = userInterestWidgetFeedIndex

    fun deleteZap(zapId: String) {
        scope.launch {
            StatefulResponseHandler(_deleteZapResponse) {
                ApiClient(context).deleteZap(zapId)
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
            Log.d("TESTINGG", "deliveryComplete: $token")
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