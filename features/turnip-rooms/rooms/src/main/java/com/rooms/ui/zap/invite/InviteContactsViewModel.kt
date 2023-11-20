package com.rooms.ui.zap.invite

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.rooms.network.data.zap.ZapListForHome
import com.rooms.network.data.zap.invite.InviteContactList
import com.rooms.network.data.zap.invite.InviteContactListResponse
import com.rooms.network.remote.ApiClient
import gg.turnip.streamer.network.remote.StatefulResponseHandlerWithLiveEvent
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.utils.LiveEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

class InviteContactsViewModel(context: Application) : AndroidViewModel(context) {
    private val repository = ApiClient(context)
    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    private var _inviteContactList: MutableLiveData<StatefulResult<LiveEvent<InviteContactListResponse>>> =
        MutableLiveData()
    val inviteContactList: LiveData<StatefulResult<LiveEvent<InviteContactListResponse>>> get() = _inviteContactList
    var receivedInviteContactList: List<InviteContactList>? = null


    fun getInviteContactList( context: Context) {
        scope.launch {
            StatefulResponseHandlerWithLiveEvent(_inviteContactList) {
                repository.getInviteContactList()
            }.handleResponse(context)
        }
    }


}