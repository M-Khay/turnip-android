package com.rooms.ui.room.details

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.rooms.network.data.audioLobby.ChangeRoomReactionRequest
import com.rooms.network.data.audioLobby.ChangeUserAudioLobbyRoleRequest
import com.rooms.network.data.clubsettings.UpdateClubDetailsRequest
import com.rooms.network.data.roomdetails.RaiseHandRequestBody
import com.rooms.network.data.roomdetails.RoomMembersResponse
import com.rooms.network.data.roomsettings.UpdateRoomInfoRequest
import com.rooms.network.data.roomsettings.UpdateRoomRequestBody
import com.rooms.network.data.watchparty.CreateWatchPartyRequest
import com.rooms.network.remote.ApiClient
import com.rooms.service.event.RoomEvent
import com.rooms.service.event.RoomRxBus
import com.rooms.ui.bottomSheetDialog.AUDIO_SOURCE
import com.rooms.ui.bottomSheetDialog.AudioSource
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.realtime.firebaseDatabase.data.WatchPartyPlayerInfo
import gg.turnip.streamer.network.remote.ApiConstant
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.Prefs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import okhttp3.ResponseBody
import kotlin.coroutines.CoroutineContext

class RoomAudioLobbyViewModel(val context: Application) : AndroidViewModel(context) {

    private val repository = ApiClient(context)
    private val coroutineContext: CoroutineContext get() = Job() + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    private val _roomMembers: MutableLiveData<StatefulResult<RoomMembersResponse>> =
        MutableLiveData()
    val roomMembers: LiveData<StatefulResult<RoomMembersResponse>> get() = _roomMembers


    //member remove
    private val _memberRemoveResponse: MutableLiveData<StatefulResult<Any>> =
        MutableLiveData()
    val memberRemoveResponse: LiveData<StatefulResult<Any>> get() = _memberRemoveResponse


    //member ban
    private val _memberBanResponse: MutableLiveData<StatefulResult<ResponseBody>> =
        MutableLiveData()
    val memberBanResponse: LiveData<StatefulResult<ResponseBody>> get() = _memberBanResponse

    //member role change
    private val _memberRoleChangeResponse: MutableLiveData<StatefulResult<ResponseBody>> =
        MutableLiveData()
    val memberRoleChangeResponse: LiveData<StatefulResult<ResponseBody>> get() = _memberRoleChangeResponse

    //update room info
    private val _roomDetailsUpdateResponse: MutableLiveData<StatefulResult<Any>> =
        MutableLiveData()
    val roomDetailsUpdateResponse: LiveData<StatefulResult<Any>> get() = _roomDetailsUpdateResponse

    //raise Hand
    private val _memberRaiseHandResponse: MutableLiveData<StatefulResult<Any>> =
        MutableLiveData()
    val memberRaiseHandResponse: LiveData<StatefulResult<Any>> get() = _memberRaiseHandResponse

    //update Reaction
    private val _roomReactionResponse: MutableLiveData<StatefulResult<Any>> =
        MutableLiveData()
    val roomReactionResponse: LiveData<StatefulResult<Any>> get() = _roomReactionResponse

    val roomStatusEvent: MutableLiveData<RoomEvent> = MutableLiveData()

    var audioSource: AudioSource = AudioSource.SPEAKER

    var reaction : String? = null

    init {
        Log.d(TAG, " viewModel created")
    }

    fun onCreate() {
        listenForRoomEvents()
    }

    fun onDestroy() {

    }

    private fun listenForRoomEvents() {
        RoomRxBus.listen(RoomEvent::class.java).subscribe {
            onNewRoomEvent(it)
        }
    }

    private fun onNewRoomEvent(it: RoomEvent) {
        roomStatusEvent.postValue(it)
    }

    fun fetchMemberList(roomId: String, context: Context) {
        scope.launch(ApiConstant.context) {
            try{
            val data =
                StatefulResponseHandler(_roomMembers) {
                    repository.getRoomMembers(roomId)
                }.handleResponse(
                    context
                )
            Log.d("RoomMemberList", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : /api/v1/rooms/{roomId}/members")

            }
        }
    }

    fun audioSourceChanged(source : AudioSource) {
        audioSource = source
        saveLastSelectedAudioSource(audioSource)
    }

    private fun saveLastSelectedAudioSource(audioSource: AudioSource) {
        Prefs.putString(AUDIO_SOURCE, audioSource.name)
    }



    fun removeMember(roomId: String,userId: String, context: Context) {
        scope.launch(ApiConstant.context) {
            try {
                val data =
                    StatefulResponseHandler(_memberRemoveResponse) {
                        repository.removeUserFromRoom(roomId, userId)
                    }.handleResponse(
                        context
                    )
                Log.d("RoomsDetailsResponse", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : /api/v1/rooms/{roomId}/members/{userId}")

            }
        }
    }


    fun banMember(roomId : String,userId: String, context: Context) {
        scope.launch(ApiConstant.context) {
            try {
                val data =
                    StatefulResponseHandler(_memberBanResponse) {
                        repository.banUserFromRoom(roomId, userId)
                    }.handleResponse(
                        context
                    )
                Log.d("Memeber Ban response", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : /api/v1/rooms/{roomId}/members/{userId}")

            }
        }
    }


    fun muteMember(roomId: String, userId: String, context: Context) {
        scope.launch(ApiConstant.context) {
            try{
            val data =
                StatefulResponseHandler(_memberRemoveResponse) {
                    repository.muteUserInRoom(roomId,userId)
                }.handleResponse(
                    context
                )
            Log.d(TAG, data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : /api/v1/rooms/{roomId}/members/{userId}")

            }
        }
    }

    fun changeMemberRole(roomId: String, userId: String, changeUserAudioLobbyRoleRequest: ChangeUserAudioLobbyRoleRequest,context: Context) {
        scope.launch(ApiConstant.context) {
            try {
                val data =
                    StatefulResponseHandler(_memberRoleChangeResponse) {
                        repository.changeUserAudioLobbyRole(
                            roomId,
                            userId,
                            changeUserAudioLobbyRoleRequest
                        )
                    }.handleResponse(
                        context
                    )
                Log.d(TAG, data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : /api/v1/rooms/{roomId}/members/{memberId}/publisher")

            }
        }
    }

    fun updateRoomDetails(roomId: String,context: Context, roomName : String, thumbnail : String) {
        scope.launch(ApiConstant.context) {
            try{
            val data =
                StatefulResponseHandler(_roomDetailsUpdateResponse) {
                    repository.updateRoomDetails(roomId,UpdateRoomInfoRequest(UpdateRoomRequestBody("Room", roomName,thumbnail)))
                }.handleResponse(
                    context
                )
            Log.d(TAG, data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : /api/v1/rooms/{roomId}")

            }

        }
    }

    fun raiseHandForRoom(enable : Boolean,roomId: String, context: Context) {
        scope.launch(ApiConstant.context) {
            try {
                val data =
                    StatefulResponseHandler(_memberRaiseHandResponse) {
                        repository.raiseHandForRoom(roomId, RaiseHandRequestBody(enable))
                    }.handleResponse(
                        context
                    )
                Log.d(TAG, data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : Raise Hand")
            }
        }
    }

    fun updateRole(clubId: String, userId: String, request: UpdateClubDetailsRequest,context: Context) {
        scope.launch(ApiConstant.context) {
            try{
                val data =
                    StatefulResponseHandler(_memberRemoveResponse) {
                        repository.makeUserAsAdmin(clubId,userId,request)
                    }.handleResponse(
                        context
                    )
                Log.d("updateRole", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : /api/v1/clubs/{clubId}/members/{memberId}/roles")

            }
        }
    }

    fun addReactionForRoom(roomID: String, reaction: String) {
        this.reaction = reaction
        scope.launch(ApiConstant.context) {
            try{
                val data =
                    StatefulResponseHandler(_roomReactionResponse) {
                        repository.updateRoomReaction(roomID, ChangeRoomReactionRequest(reaction))
                    }.handleResponse(
                        context
                    )
                Log.d("updateReaction", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : api/v1/rooms/$roomID/interaction")

            }
        }
    }

    companion object {
        const val TAG = "RoomAudioLobbyViewModel"
    }
}