package com.rooms.ui.club.zap

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.rooms.network.data.editroom.EditRoomInfoRequest
import com.rooms.network.data.roomdetails.RoomDetailsResponse
import com.rooms.network.data.zap.ZapDetails
import com.rooms.network.data.zap.ZapListForClubResponse
import com.rooms.network.remote.ApiClient
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

class AllZapListFragmentViewModel (private val context: Application) : AndroidViewModel(context) {
    private val repository = ApiClient(context)
    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    //update room info
    val _allZapList: MutableLiveData<StatefulResult<ZapListForClubResponse>> =
        MutableLiveData()
    val allZapList: LiveData<StatefulResult<ZapListForClubResponse>> get() = _allZapList


    fun getAllZapList( clubId: String) {
        scope.launch {
            StatefulResponseHandler(_allZapList) {
                repository.getAllZapsForClub(clubId)
            }.handleResponse(
                context
            )
        }

    }



}