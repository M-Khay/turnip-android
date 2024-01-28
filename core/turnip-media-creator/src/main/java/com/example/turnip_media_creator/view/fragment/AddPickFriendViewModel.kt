package com.example.turnip_media_creator.view.fragment

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.turnip_media_creator.network.ApiClient
import com.example.turnip_media_creator.network.data.ContactList
import com.example.turnip_media_creator.network.data.SelectFriendContactList
import gg.turnip.streamer.network.remote.StatefulResponseHandlerWithLiveEvent
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.utils.LiveEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

class AddPickFriendViewModel (context: Application) : AndroidViewModel(context) {

    private val repository = ApiClient(context)
    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)


    private var _inviteContactList: MutableLiveData<StatefulResult<LiveEvent<SelectFriendContactList>>> =
        MutableLiveData()
    val inviteContactList: LiveData<StatefulResult<LiveEvent<SelectFriendContactList>>> get() = _inviteContactList

    var receivedInviteContactList: List<ContactList>? = null

    init {
        Log.d("AddPickFriendViewModel", "init: ")
    }


    fun getSelectContactList(context: Context) {
        scope.launch {
            StatefulResponseHandlerWithLiveEvent(_inviteContactList) {
                repository.getInviteContactList()
            }.handleResponse(context)
        }
    }


}