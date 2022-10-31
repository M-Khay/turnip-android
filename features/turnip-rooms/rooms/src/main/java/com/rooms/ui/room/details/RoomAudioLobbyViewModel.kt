package com.rooms.ui.room.details

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.tunrip_mqtt.TurnipMqttAPI
import com.example.tunrip_mqtt.data.ReactionsDataReceived
import com.google.gson.Gson
import com.rooms.network.data.audioLobby.ChangeUserAudioLobbyRoleRequest
import com.rooms.network.data.clubsettings.UpdateClubDetailsRequest
import com.rooms.network.data.roomdetails.RaiseHandRequestBody
import com.rooms.network.data.roomdetails.RoomMembersResponse
import com.rooms.network.remote.ApiClient
import com.rooms.service.event.RoomEvent
import com.rooms.service.event.RoomRxBus
import com.rooms.ui.bottomSheetDialog.AUDIO_SOURCE
import com.rooms.ui.bottomSheetDialog.AudioSource
import com.rooms.util.RoomPrefsUtil
import com.rooms.util.RoomPrefsUtil.getPrimaryClubId
import com.rooms.util.RoomPrefsUtil.getUserToken
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.remote.ApiConstant
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.Prefs
import kotlinx.coroutines.*
import okhttp3.ResponseBody
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken
import org.eclipse.paho.client.mqttv3.MqttCallback
import org.eclipse.paho.client.mqttv3.MqttMessage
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

    //member role change
    private val _memberRoleChangeResponse: MutableLiveData<StatefulResult<ResponseBody>> =
        MutableLiveData()
    val memberRoleChangeResponse: LiveData<StatefulResult<ResponseBody>> get() = _memberRoleChangeResponse

    //raise Hand
    private val _memberRaiseHandResponse: MutableLiveData<StatefulResult<Any>> =
        MutableLiveData()
    val memberRaiseHandResponse: LiveData<StatefulResult<Any>> get() = _memberRaiseHandResponse

    //update Reaction
    private val _roomReactionResponse: MutableLiveData<StatefulResult<Any>> =
        MutableLiveData()
    val roomReactionResponse: LiveData<StatefulResult<Any>> get() = _roomReactionResponse

    val roomStatusEvent: MutableLiveData<RoomEvent> = MutableLiveData()

    val audioReactionsData: MutableLiveData<ReactionsDataReceived> = MutableLiveData()

    var audioSource: AudioSource = AudioSource.SPEAKER

    init {
        Log.d(TAG, " viewModel created")
    }

    fun onCreate() {
        listenForRoomEvents()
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

    fun addReactionForRoom(clubId: String, roomId: String, reaction: String) {
        publishReaction(clubId,roomId,reaction)
//        scope.launch(ApiConstant.context) {
//            try{
//                val data =
//                    StatefulResponseHandler(_roomReactionResponse) {
//                        repository.updateRoomReaction(roomID, ChangeRoomReactionRequest(reaction))
//                    }.handleResponse(
//                        context
//                    )
//                Log.d("updateReaction", data.toString())
//            } catch (e: Exception) {
//                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
//                    ?.logExceptionWithMessage(e, "API : api/v1/rooms/$roomID/interaction")
//
//            }
//        }
    }

    private val reactionsCallback : MqttCallback = object : MqttCallback {
        override fun connectionLost(cause: Throwable?) {
            Log.d(TAG, "connectionLost: mqtt $cause")
        }

        override fun messageArrived(topic: String?, message: MqttMessage?) {

            Log.d(TAG, "topic: $topic | messageArrived: $message")
            try {
                val messageData = message.toString()
                val data = Gson().fromJson(messageData, ReactionsDataReceived::class.java)
                audioReactionsData.postValue(data)
                Log.d(TAG, "messageArrived: $data")
            } catch (e : Exception) {
                Log.e(TAG, "messageArrived: ", e)
            }
        }

        override fun deliveryComplete(token: IMqttDeliveryToken?) {
            Log.d(TAG, "deliveryComplete: $token")
        }

    }

    fun subscribeForLobbyReactions(clubId: String, roomID: String) {
            TurnipPlatformApiImpl.getApp().getAPI(TurnipMqttAPI::class.java)?.subscribeForRoomReacts(
                context, RoomPrefsUtil.getPrimaryClubName(),
                getUserToken(), roomID, clubId,reactionsCallback)
    }

    fun unSubscribeToLobbyReactions(clubId: String,roomId: String) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipMqttAPI::class.java)?.unSubscribeForAudioRoomReactions(roomId, clubId)
    }

    private fun publishReaction(clubId: String, roomId: String, reaction: String) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipMqttAPI::class.java)?.publishReaction(clubId,roomId,reaction,
            getPrimaryClubId()
        )
    }

    companion object {
        const val TAG = "RoomAudioLobbyViewModel"
    }
}