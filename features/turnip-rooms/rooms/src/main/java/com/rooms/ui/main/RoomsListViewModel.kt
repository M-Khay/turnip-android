package com.rooms.ui.main

import android.app.Application
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.rooms.database.ClubIcons
import com.rooms.database.RoomIcons
import com.rooms.database.TurnipRoomDatabaseClient
import com.rooms.network.data.clubdetail.ClubDetailsResponse
import com.rooms.network.data.roomInvite.JoinRoomResponse
import com.rooms.network.data.roomInvite.RoomInviteResponse
import gg.turnip.auth.network.data.MyClubsResponse
import com.rooms.network.data.roomhome.Club
import com.rooms.network.data.roomhome.RoomsHomeResponse
import com.rooms.network.remote.ApiClient
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.remote.*
import gg.turnip.streamer.utils.LiveEvent
import gg.turnip.streamer.utils.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

class RoomsListViewModel(private val context: Application) : AndroidViewModel(context) {

    private var repository = ApiClient(context)
    private val roomDatabase = TurnipRoomDatabaseClient.instance
    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    var userOwnedClubList = mutableListOf<Club>()

    val _roomsHomeList = MutableLiveData<StatefulResult<LiveEvent<RoomsHomeResponse>>>()
    val roomsHomeList: LiveData<StatefulResult<LiveEvent<RoomsHomeResponse>>>
        get() = _roomsHomeList

    val _invitedRoomDetails = MutableLiveData<StatefulResult<RoomInviteResponse>>()
    val invitedRoomDetails: LiveData<StatefulResult<RoomInviteResponse>>
        get() = _invitedRoomDetails

    val _joinRoomDetails = MutableLiveData<StatefulResult<JoinRoomResponse>>()
    val joinRoomDetails: LiveData<StatefulResult<JoinRoomResponse>>
        get() = _joinRoomDetails

    private val _getMyClubs = MutableLiveData<StatefulResult<MyClubsResponse>>()
    val getMyClubs: LiveData<StatefulResult<MyClubsResponse>>
        get() = _getMyClubs

    private val _linkSilentlyJoinSuccess = MutableLiveData<Boolean>()
    val linkSilentlyJoinSuccess: LiveData<Boolean>
        get() = _linkSilentlyJoinSuccess

    private val _joinClubDetails = MutableLiveData<StatefulResult<ClubDetailsResponse>>()
    val joinClubDetails: LiveData<StatefulResult<ClubDetailsResponse>>
        get() = _joinClubDetails

    fun getRoomsHomeList(activity: FragmentActivity) {
        scope.launch(ApiConstant.context) {
            try {
                val data =
                    StatefulResponseHandlerWithLiveEvent(_roomsHomeList) { repository.getRoomsHomeList() }.handleResponse(
                        activity
                    )
                Log.d("RoomsListResponse", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : api/v1/rooms/home")

            }
        }
    }

    fun getInvitedRoomDetails(inviteCode: String) {
        scope.launch(ApiConstant.context) {
            val data =
                ResponseHandler(repository.getInvitedRoomDetails(inviteCode)).handleResponse(context)
            data?.let {
                _invitedRoomDetails.postValue(Success(data, false))
            }
        }
    }

    fun joinInvitedRoom(inviteCode: String) {
        scope.launch(ApiConstant.context) {
            val data =
                ResponseHandler(repository.joinInvitedRoom(inviteCode)).handleResponse(context)
            data?.let {
                _joinRoomDetails.postValue(Success(it, false))
            }
        }
    }

    fun joinInvitedClub(inviteCode: String) {
        scope.launch(ApiConstant.context) {
            val data =
                ResponseHandler(repository.joinInvitedClub(inviteCode)).handleResponse(context)
            data?.let {
                _joinClubDetails.postValue(Success(data, false))
            }
        }
    }

    fun joinInvitedClubSilently(inviteCode: String) {
        scope.launch(ApiConstant.context) {
            val data =
                ResponseHandler(repository.joinInvitedClub(inviteCode)).handleResponse(context)
            data?.let {
                _linkSilentlyJoinSuccess.postValue(true)
            }
        }
    }

    fun joinInvitedRoomSilently(inviteCode: String) {
        scope.launch(ApiConstant.context) {
            val data =
                ResponseHandler(repository.joinInvitedRoom(inviteCode)).handleResponse(context)
            data?.let {
                _linkSilentlyJoinSuccess.postValue(true)
            }
        }
    }

    fun getMyClubs() {
        scope.launch(ApiConstant.context) {
            try{
                val data =
                    StatefulResponseHandler(_getMyClubs) {
                        repository.getMyClubs()
                    }.handleResponse(
                        context
                    )
                Log.d("getMyClubs", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : getMyClubs")
            }
        }
    }


    //TODO
// Refactor code
// build live data pattern to get live data value only once.
    fun clearLastInvitedClubDetails() {
        _joinClubDetails.postValue(Failed(null, null, false))
    }

    fun saveClubIconsListInDB(clubIconsList: List<ClubIcons>) {
        scope.launch {
            roomDatabase.clubIconsDao().deleteAll()
            TurnipRoomDatabaseClient.instance.clubIconsDao().insertClubIconsContent(clubIconsList)

        }
    }

    fun saveRoomIconsListInDB(roomIconsList: List<RoomIcons>) {
        scope.launch {

            roomDatabase.roomIconsDao().deleteAll()
            roomDatabase.roomIconsDao().insertRoomIconsContent(roomIconsList)
        }
    }

    fun saveOwnedClubList(ownedClubList: List<Club>) {
        this.userOwnedClubList = ownedClubList.toMutableList()
    }


    fun getOwnedClubList(): List<Club> {
        return userOwnedClubList
    }

    fun reInitializeApiClient() {
        repository = ApiClient(context)
    }
}