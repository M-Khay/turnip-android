package com.rooms.ui.room.details

import android.app.Application
import android.content.Context
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.firebase.database.*
import com.google.gson.Gson
import com.rooms.firebaseDatabase.data.RoomInfoResponse
import com.rooms.network.data.audioLobby.ChangeRoomReactionRequest
import com.rooms.network.data.audioLobby.ChangeUserAudioLobbyRoleRequest
import com.rooms.network.data.clubsettings.UpdateClubDetailsRequest
import com.rooms.network.data.editroom.EditAudioLobbySettingsRequest
import com.rooms.network.data.roomdetails.RaiseHandRequestBody
import com.rooms.network.data.roomdetails.RoomDetailsResponse
import com.rooms.network.data.roomdetails.RoomMembersResponse
import com.rooms.network.data.roomsettings.UpdateRoomInfoRequest
import com.rooms.network.data.roomsettings.UpdateRoomRequestBody
import com.rooms.network.remote.ApiClient
import com.rooms.service.event.RoomEvent
import com.rooms.service.event.RoomRxBus
import com.rooms.ui.bottomSheetDialog.AUDIO_SOURCE
import com.rooms.ui.bottomSheetDialog.AudioSource
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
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

private val RoomAudioLobbyViewModel.valueEventListener: ValueEventListener
    get() = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            try {
                val data: RoomInfoResponse? = snapshot.getValue(RoomInfoResponse::class.java)
                    roomFirebaseDBData.postValue(data)
                Log.d(RoomAudioLobbyViewModel.TAG, "onDataChange: members ${data?.members}")
            } catch (e: Exception) {
                Log.e(RoomAudioLobbyViewModel.TAG, "onDataChange: ${e.localizedMessage}", e)
            }

        }

        override fun onCancelled(error: DatabaseError) {
            Log.e(RoomAudioLobbyViewModel.TAG, "Can't listen to query $error", error.toException())
        }
    }

class RoomAudioLobbyViewModel(val context: Application) : AndroidViewModel(context) {

    private val repository = ApiClient(context)
    private val coroutineContext: CoroutineContext get() = Job() + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    private val _audioLobbySetting: MutableLiveData<StatefulResult<RoomDetailsResponse>> =
        MutableLiveData()
    val audioLobbySetting: LiveData<StatefulResult<RoomDetailsResponse>> get() = _audioLobbySetting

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

    val roomFirebaseDBData: MutableLiveData<RoomInfoResponse> = MutableLiveData()

    var audioSource: AudioSource = AudioSource.SPEAKER

    init {
        Log.d(TAG, " viewModel created")
    }

    fun onCreate() {
        val currentState = RoomRxBus.getLatestValue()
        if (currentState is RoomEvent) {
            onNewRoomEvent(currentState)
        }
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

//    fun getRoomDetails(roomId: String?, activity: Activity) {
//        scope.launch(ApiConstant.context) {
//            val data =
//                StatefulResponseHandler(_roomDetails) {
//                    repository.getRoomDetails(roomId)
//                }.handleResponse(
//                    activity
//                )
//            Log.d("RoomsDetailsResponse", data.toString())
//        }
//    }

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

    fun editAudioLobbySettings(roomId: String,context: Context, editAudioLobbySettingsRequest : EditAudioLobbySettingsRequest) {
        scope.launch(ApiConstant.context) {
            try {
                val data =
                    StatefulResponseHandler(_audioLobbySetting) {
                        repository.editAudioLobbySettings(roomId, editAudioLobbySettingsRequest)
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

    fun subscribeToFirebaseDB(channelKey: String?) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)?.subscribeToAudioRoom(context,channelKey,valueEventListener)
    }


    fun unsubscribeToFirebase(channelKey: String?) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)?.unsubscribeToAudioRoom(context,channelKey,valueEventListener)
    }

    fun addReactionForRoom(roomID: String, reaction: String) {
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
        const val TAG = "RoomDetailsViewModel"
    }
}