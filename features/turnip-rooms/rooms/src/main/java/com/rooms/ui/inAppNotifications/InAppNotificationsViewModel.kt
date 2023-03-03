package com.rooms.ui.inAppNotifications

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.rooms.network.data.notificaton.FollowRequestsResponse
import com.rooms.network.data.notificaton.InAppNotificationsResponse
import com.rooms.network.remote.ApiClient
import com.rooms.ui.auditLogs.AuditLogsViewModel
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.remote.ApiConstant
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.utils.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

class InAppNotificationsViewModel(val context: Application) : AndroidViewModel(context){


    private val repository = ApiClient(context)
    private val coroutineContext: CoroutineContext get() = Job() + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    private val _allNotifications: MutableLiveData<StatefulResult<InAppNotificationsResponse>> =
        MutableLiveData()
    val allNotifications: LiveData<StatefulResult<InAppNotificationsResponse>> get() = _allNotifications

    private val _allFollowRequest: MutableLiveData<StatefulResult<FollowRequestsResponse>> =
        MutableLiveData()
    val allFollowRequest: LiveData<StatefulResult<FollowRequestsResponse>> get() = _allFollowRequest

    fun fetchAllNotifications() {
        scope.launch(ApiConstant.context) {
            try{
                val data =
                    StatefulResponseHandler(_allNotifications) {
                        repository.getAllNotifications(read = true)
                    }.handleResponse(
                        context
                    )
                Log.d("fetchAllNotifications", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : fetchAllNotifications")

            }
        }
    }

    fun fetchAllFollowRequest(clubId : String) {
        scope.launch(ApiConstant.context) {
            try{
                val data =
                    StatefulResponseHandler(_allFollowRequest) {
                        repository.getFollowRequests(clubId)
                    }.handleResponse(
                        context
                    )
                Log.d("fetchAllFollowRequest", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : fetchAllFollowRequest")

            }
        }
    }
}