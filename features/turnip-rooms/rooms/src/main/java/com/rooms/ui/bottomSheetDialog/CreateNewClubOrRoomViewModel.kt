package com.rooms.ui.bottomSheetDialog

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.rooms.network.data.clubdetail.ClubDetailsResponse
import com.rooms.network.data.createroom.CreateRoomResponse
import com.rooms.network.data.roomList.Room
import com.rooms.network.remote.ApiClient
import com.rooms.network.remote.data.CreateNewClub
import com.rooms.network.remote.data.CreateNewClubRequest
import com.rooms.network.remote.data.CreateNewRoom
import com.rooms.network.remote.data.CreateNewRoomRequest
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

class CreateNewClubOrRoomViewModel(private val context: Application) :
    AndroidViewModel(context) {


    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)
    private val repository = ApiClient(context)

    val createNewRoom: LiveData<StatefulResult<CreateRoomResponse>>
        get() = _createNewRoom
    private val _createNewRoom = MutableLiveData<StatefulResult<CreateRoomResponse>>()

    val createNewClub: LiveData<StatefulResult<ClubDetailsResponse>>
        get() = _createNewClub
    private val _createNewClub = MutableLiveData<StatefulResult<ClubDetailsResponse>>()

    fun createNewRoom(createNewRoom: CreateNewRoom) {
        scope.launch {
            StatefulResponseHandler(_createNewRoom) {
                repository.createNewRoom(createNewRoomRequest = CreateNewRoomRequest(createNewRoom))
            }.handleResponse(
                context
            )
        }
    }

    fun createNewClub(createNewClub: CreateNewClub) {
        scope.launch {
            StatefulResponseHandler(_createNewClub) {
                repository.createNewClub(createNewClubRequest = CreateNewClubRequest(createNewClub))
            }.handleResponse(
                context
            )
        }
    }

    fun resetCreateNewClubState() {
        _createNewClub.value = Loading(true)

    }

    fun resetCreateNewRoomState() {
        _createNewRoom.value = Loading(true)

    }
}