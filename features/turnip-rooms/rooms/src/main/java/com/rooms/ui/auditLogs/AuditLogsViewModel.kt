package com.rooms.ui.auditLogs

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.rooms.network.data.audit.AuditDataResponse
import com.rooms.network.remote.ApiClient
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

class AuditLogsViewModel(val context: Application) : AndroidViewModel(context) {

    private val repository = ApiClient(context)
    private val coroutineContext: CoroutineContext get() = Job() + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    private val _auditLogs: MutableLiveData<StatefulResult<AuditDataResponse>> =
        MutableLiveData()
    val auditLogs: LiveData<StatefulResult<AuditDataResponse>> get() = _auditLogs


    fun getAuditLogs(id: String, page : Int) {
        scope.launch(ApiConstant.context) {
            try{
                val data =
                    StatefulResponseHandler(_auditLogs) {
                        repository.fetchAuditLogsRoom(id,page,PAGE_ITEM_LIMIT)
                    }.handleResponse(
                        context
                    )
                Log.d("getAuditLogs", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : getAuditLogs")

            }
        }
    }

    fun getAuditLogsClub(id: String, page : Int) {
        scope.launch(ApiConstant.context) {
            try{
                val data =
                    StatefulResponseHandler(_auditLogs) {
                        repository.fetchAuditLogsClub(id,page,PAGE_ITEM_LIMIT)
                    }.handleResponse(
                        context
                    )
                Log.d("getAuditLogs", data.toString())
            } catch (e: Exception) {
                Log.e(TAG, "getAuditLogsClub: ",e )
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : getAuditLogs ")

            }
        }
    }

    companion object {
        const val TAG = "AuditLogsViewModel"
        const val PAGE_ITEM_LIMIT = 20
    }

}