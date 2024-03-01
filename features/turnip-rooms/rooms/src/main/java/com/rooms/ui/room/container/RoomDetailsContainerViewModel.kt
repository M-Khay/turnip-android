package com.rooms.ui.room.container

import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Handler
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.tunrip_mqtt.TurnipMqttAPI
import com.example.tunrip_mqtt.data.RoomMetaData
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.gson.Gson
import com.rooms.firebaseDatabase.data.PollInfoData
import com.rooms.firebaseDatabase.data.UserOption
import com.rooms.firebaseDatabase.data.WatchPartyResponse
import com.rooms.network.data.editroom.EditAudioLobbySettingsRequest
import com.rooms.network.data.editroom.EditChatSettingsRequest
import com.rooms.network.data.editroom.HostNoteData
import com.rooms.network.data.editroom.UpdateHostNote
import com.rooms.network.data.registration.DoRegistrationResponse
import com.rooms.network.data.registration.DoRoomRegistrationRequest
import com.rooms.network.data.registration.RoomRegistrationResponseDetails
import com.rooms.network.data.roomdetails.RoomDetailsResponse
import com.rooms.network.data.roomdetails.RoomInfo
import com.rooms.network.data.roomdetails.RoomMemberInfo
import com.rooms.network.data.roomdetails.RoomState
import com.rooms.network.data.roomdetails.RoomStatsResponse
import com.rooms.network.data.watchparty.CreateWatchPartyRequest
import com.rooms.network.remote.ApiClient
import com.rooms.service.event.RoomEvent
import com.rooms.service.event.RoomRxBus
import com.rooms.util.KEY_ROOM_MEMBER_MAX_ITEMS
import com.rooms.util.RoomRemoteConfigHelper
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.App
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.realtime.firebaseDatabase.data.RoomChatSettings
import gg.turnip.realtime.firebaseDatabase.data.WatchPartyPlayerInfo
import gg.turnip.streamer.network.remote.ApiConstant
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.ResponseBody
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken
import org.eclipse.paho.client.mqttv3.MqttCallback
import org.eclipse.paho.client.mqttv3.MqttMessage
import kotlin.coroutines.CoroutineContext

const val DEFAULT_MAX_ROOM_ITEMS = 100

class RoomDetailsContainerViewModel(val context: Application) : AndroidViewModel(context) {

    private val repository = ApiClient(context)
    private val coroutineContext: CoroutineContext get() = Job() + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    private val _roomDetails: MutableLiveData<StatefulResult<RoomDetailsResponse>> =
        MutableLiveData()
    val roomDetails: LiveData<StatefulResult<RoomDetailsResponse>> get() = _roomDetails

    var delayedFetch: Boolean = false

    private val _roomDeleteResponse: MutableLiveData<StatefulResult<Any>> =
        MutableLiveData()
    val roomDeleteResponse: LiveData<StatefulResult<Any>> get() = _roomDeleteResponse

    val _roomRegistrationResponse: MutableLiveData<StatefulResult<DoRegistrationResponse>> =
        MutableLiveData()
    val roomRegistrationResponse: LiveData<StatefulResult<DoRegistrationResponse>> get() = _roomRegistrationResponse

    private val _hostNote: MutableLiveData<StatefulResult<Any>> =
        MutableLiveData()
    val hostNote: LiveData<StatefulResult<Any>> get() = _hostNote

    private val _roomRegistrationDetails: MutableLiveData<StatefulResult<RoomRegistrationResponseDetails>> =
        MutableLiveData()
    val roomRegistrationDetails: LiveData<StatefulResult<RoomRegistrationResponseDetails>> get() = _roomRegistrationDetails

    private val _audioLobbySetting: MutableLiveData<StatefulResult<RoomDetailsResponse>> =
        MutableLiveData()
    val audioLobbySetting: LiveData<StatefulResult<RoomDetailsResponse>> get() = _audioLobbySetting

    private val _chatSettings: MutableLiveData<StatefulResult<RoomDetailsResponse>> =
        MutableLiveData()
    val chatSettings: LiveData<StatefulResult<RoomDetailsResponse>> get() = _chatSettings

    val roomStatusEvent: MutableLiveData<RoomEvent> = MutableLiveData()

    val watchPartyFirebaseDBData: MutableLiveData<WatchPartyResponse?> = MutableLiveData()
//    val roomFirebaseDBData: MutableLiveData<RoomInfoResponse> = MutableLiveData()

    private val _onlineMemberCount = MutableStateFlow<Int>(0)
    val onlineMemberCount: StateFlow<Int> = _onlineMemberCount

    //member remove
    private val _memberRemoveResponse: MutableLiveData<StatefulResult<Any>> =
        MutableLiveData()
    val memberRemoveResponse: LiveData<StatefulResult<Any>> get() = _memberRemoveResponse


    //member ban
    private val _memberBanResponse: MutableLiveData<StatefulResult<ResponseBody>> =
        MutableLiveData()
    val memberBanResponse: LiveData<StatefulResult<ResponseBody>> get() = _memberBanResponse

    //add watch party
    private val _addWatchPartyResponse: MutableLiveData<StatefulResult<Any>> =
        MutableLiveData()
    val addWatchPartyResponse: LiveData<StatefulResult<Any>> get() = _addWatchPartyResponse

    //end room
    private val _endRoomResponse: MutableLiveData<StatefulResult<Any>> =
        MutableLiveData()
    val endRoomResponse: LiveData<StatefulResult<Any>> get() = _endRoomResponse

    //room stats
    private val _getRoomStatsResponse: MutableLiveData<StatefulResult<RoomStatsResponse>> =
        MutableLiveData()
    val getRoomStatsResponse: LiveData<StatefulResult<RoomStatsResponse>> get() = _getRoomStatsResponse

    private val pollsList: MutableList<PollInfoData> = mutableListOf()

    val roomPollsInfo: MutableLiveData<MutableList<PollInfoData>> = MutableLiveData()

    val roomMemberCountLiveData: MutableLiveData<Int> = MutableLiveData()

    val MEMBER_LIMIT = (RoomRemoteConfigHelper.getLong(KEY_ROOM_MEMBER_MAX_ITEMS)
        ?: DEFAULT_MAX_ROOM_ITEMS).toInt()

    val chatSlowModeValue: MutableLiveData<Boolean> = MutableLiveData()
    val privilegedChatModeValue: MutableLiveData<Boolean> = MutableLiveData()
    val postingLinksAllowed: MutableLiveData<Boolean> = MutableLiveData()
    val roomStatusEndedValue: MutableLiveData<Boolean> = MutableLiveData()
    val chatSettingsValue: MutableLiveData<RoomChatSettings> = MutableLiveData()

    fun onCreate() {
        listenForRoomEvents()
    }

    fun doRoomRegistration(
        roomRegistrationRequest: DoRoomRegistrationRequest,
        context: Context
    ) {
        scope.launch(com.rooms.network.remote.ApiConstant.context) {
            try {
                val data =
                    StatefulResponseHandler(_roomRegistrationResponse) {
                        repository.doRoomRegistration(roomRegistrationRequest)
                    }.handleResponse(
                        context
                    )
                Log.d("RoomsDetailsResponse", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : api/v1/order/")

            }
        }
    }

    fun getRoomDetails(roomId: String?, activity: Activity) {
        if (delayedFetch) {
            delayedFetch = false
            Handler().postDelayed({ fetchRoomDetails(roomId, activity) }, 500)
        } else {
            fetchRoomDetails(roomId, activity)
        }
    }

    fun fetchRoomDetails(roomId: String?, activity: Activity) {
        scope.launch(ApiConstant.context) {
            try {
                val data =
                    StatefulResponseHandler(_roomDetails) {
                        repository.getRoomDetails(roomId)
                    }.handleResponse(
                        activity
                    )
                //cache
                Log.d("RoomsDetailsResponse", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : api/v1/rooms/{roomId}")

            }
        }
    }

    fun updateRoomDetails(roomDetailsResponse: RoomDetailsResponse) {
        _roomDetails.value = Success(roomDetailsResponse, false)
    }

    fun updateNoteFromHost(context: Context, text: String, roomId: String) {
        scope.launch(ApiConstant.context) {
            try {
                val data =
                    StatefulResponseHandler(_hostNote) {
                        repository.updateHostNote(roomId, UpdateHostNote(HostNoteData(text)))
                    }.handleResponse(
                        context
                    )
                Log.d("HostNoteResponse", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : /api/v1/rooms/{roomId}")

            }
        }
    }

    fun getRoomRegistrationDetails(context: Context, roomId: String) {
        scope.launch(ApiConstant.context) {
            try {
                val data =
                    StatefulResponseHandler(_roomRegistrationDetails) {
                        repository.getRoomRegistrationEntries(roomId)
                    }.handleResponse(
                        context
                    )
                Log.d("RoomRegistrationResponse", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(
                        e,
                        "API :/api/v1/rooms/{roomId}/registration/responses"
                    )

            }
        }
    }

    private fun listenForRoomEvents() {
        RoomRxBus.listen(RoomEvent::class.java).subscribe {
            onNewRoomEvent(it)
        }
    }

    private fun onNewRoomEvent(it: RoomEvent) {
        roomStatusEvent.postValue(it)
    }

    fun deleteRoom(roomId: String, context: Activity) {
        scope.launch(ApiConstant.context) {
            try {
                val data =
                    StatefulResponseHandler(_roomDeleteResponse) {
                        repository.deleteRoom(roomId)
                    }.handleResponse(
                        context
                    )
                Log.d("RoomsDetailsResponse", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : /api/v1/rooms/{roomId}/members")

            }
        }
    }

    fun editAudioLobbySettings(
        roomId: String,
        context: Context,
        editAudioLobbySettingsRequest: EditAudioLobbySettingsRequest
    ) {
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

    fun editChatRoomSettings(roomId: String, editChatSettingsRequest: EditChatSettingsRequest) {
        scope.launch(ApiConstant.context) {
            try {
                StatefulResponseHandler(_chatSettings) {
                    repository.toggleSlowModeForChats(roomId, editChatSettingsRequest)
                }.handleResponse(
                    context
                )
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : api/v1/clubs/{clubId}")

            }
        }
    }

    fun createWatchParty(roomID: String, url: String, title: String) {
        scope.launch(ApiConstant.context) {
            try {
                val data =
                    StatefulResponseHandler(_addWatchPartyResponse) {
                        repository.createWatchParty(roomID, CreateWatchPartyRequest(url, title))
                    }.handleResponse(
                        context
                    )
                Log.d("createWatchParty", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : api/v1/rooms/$roomID/watchParty")
            }
        }
    }

    fun deleteWatchParty(roomID: String) {
        scope.launch(ApiConstant.context) {
            try {
                val data =
                    StatefulResponseHandler(_addWatchPartyResponse) {
                        repository.deleteWatchParty(roomID)
                    }.handleResponse(
                        context
                    )
                Log.d("deleteWatchParty", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : api/v1/rooms/$roomID/watchParty")
            }
        }
    }

    private val watchPartyListener: ValueEventListener = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            try {
                Log.d(TAG, "onWatchPartyDataChange:  $snapshot")
                val data: WatchPartyResponse? = snapshot.getValue(WatchPartyResponse::class.java)
                watchPartyFirebaseDBData.postValue(data)
            } catch (e: Exception) {
                Log.e(TAG, "onWatchPartyDataChange: ${e.localizedMessage}", e)
            }
        }

        override fun onCancelled(error: DatabaseError) {
            Log.e(TAG, "Can't listen to query $error", error.toException())
        }
    }


    private val pollsListener: ChildEventListener = object : ChildEventListener {

        override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
            try {
                val data: PollInfoData? = snapshot.getValue(PollInfoData::class.java)
                data?.let {
                    pollsList.add(data)
                    roomPollsInfo.postValue(pollsList)
                    populateSelectedResponseForPollId(
                        data._id,
                        data.club,
                        data.room,
                        AuthPrefsUtil.getPrimaryClubId()
                    )
                }
                Log.d(TAG, "onPollAdded:  $data")
            } catch (e: Exception) {
                Log.e(TAG, "onPollAdded: ${e.localizedMessage}", e)
            }
        }

        override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {
            try {
                val data: PollInfoData? = snapshot.getValue(PollInfoData::class.java)
                data?.let { info ->
                    val pollIndex = pollsList.indexOfFirst { it._id == info._id }
                    if (pollIndex > -1) {
                        info.userResponse = pollsList[pollIndex].userResponse
                        pollsList[pollIndex] = info
                    }
                    roomPollsInfo.postValue(pollsList)
                    populateSelectedResponseForPollId(
                        data._id,
                        data.club,
                        data.room,
                        AuthPrefsUtil.getPrimaryClubId()
                    )
                }
                Log.d(TAG, "onPollDataChange:  $data")
            } catch (e: Exception) {
                Log.e(TAG, "onPollDataChange: ${e.localizedMessage}", e)
            }
        }

        override fun onChildRemoved(snapshot: DataSnapshot) {
            try {
                val data: PollInfoData? = snapshot.getValue(PollInfoData::class.java)
                data?.let { info ->
                    val pollIndex = pollsList.indexOfFirst { it._id == info._id }
                    if (pollIndex > -1) {
                        pollsList.removeAt(pollIndex)
                    }
                    roomPollsInfo.postValue(pollsList)
                }
                Log.d(TAG, "onPollRemoved:  $data")
            } catch (e: Exception) {
                Log.e(TAG, "onPollRemoved: ${e.localizedMessage}", e)
            }
        }

        override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {
            Log.e(TAG, "onChildMoved: not handled for Polls")
        }

        override fun onCancelled(error: DatabaseError) {
            Log.e(TAG, "Can't listen to query $error", error.toException())
        }
    }


    private fun populateSelectedResponseForPollId(
        _id: String,
        club: String,
        room: String,
        uid: String
    ) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.getPollResponseForUser(
                _id, club, room,
                uid
            ) { data ->
                try {
                    data.result?.getValue(UserOption::class.java)?.let { info ->
                        pollsList.find { it._id == _id }?.userResponse = info
                        roomPollsInfo.postValue(pollsList)
                    }
                } catch (e: java.lang.Exception) {
                    Log.e(TAG, "populateSelectedResponseForPollId: ", e)
                }
            }
    }

    var membersEventListener: MembersEventListener? = null

    fun subscribeToFirebaseDB(
        channelKey: String?,
        clubId: String?,
        roomId: String?,
        eventListener: MembersEventListener
    ) {
        membersEventListener = eventListener
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.subscribeToAudioRoomChild(
                channelKey, MEMBER_LIMIT, AuthPrefsUtil.getPrimaryClubId(), roomChildListener
            )
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.subscribeToWatchParty(channelKey, watchPartyListener)
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.subscribeRoomToMemberCount(channelKey, memberCountListener)
    }

    fun subscribeToPolls(roomId: String?, clubId: String?) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.subscribeToPolls(roomId, clubId, pollsListener)
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.subscribeToChatSettings(roomId, clubId, chatSettingsListener)
    }

    fun unSubscribeToPolls(roomId: String?, clubId: String?) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.unSubscribeToPolls(roomId, clubId, pollsListener)
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.unsubscribeToChatSettings(roomId, clubId, chatSettingsListener)
    }

    fun unsubscribeToFirebase(channelKey: String?, clubId: String?, roomId: String?) {
        Log.d(TAG, "unsubscribeToFirebase: ")
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.unsubscribeToAudioRoomChild(
                channelKey,
                MEMBER_LIMIT,
                AuthPrefsUtil.getPrimaryClubId(),
                roomChildListener
            )
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.unsubscribeToWatchParty(channelKey, watchPartyListener)
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.unSubscribeRoomToMemberCount(channelKey, memberCountListener)
    }

    fun updateWatchPartyPlayerInfo(roomId: String, playerInfo: WatchPartyPlayerInfo) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.updatePlayerInfo(roomId, playerInfo)
    }

    fun getMembersCount(): Int =
        if (roomMemberCountLiveData.value ?: 0 > MEMBER_LIMIT) roomMemberCountLiveData.value!! else publisherList.size + audienceList.size

    val publisherList: MutableList<RoomMemberInfo> = mutableListOf()
    val audienceList: MutableList<RoomMemberInfo> = mutableListOf()

    private val memberCountListener: ValueEventListener = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            snapshot.getValue(Int::class.java)?.let {
                roomMemberCountLiveData.postValue(it)
            }
        }

        override fun onCancelled(error: DatabaseError) {
            Log.e(TAG, "onCancelled: memberCountListener failed")
        }

    }

    private val roomChildListener: ChildEventListener = object : ChildEventListener {
        override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
            val data = snapshot.getValue(RoomMemberInfo::class.java)
            if (data != null) {
                Log.d(TAG, "onChildAdded: $data")
                if (data.publisher) {
                    if (publisherList.indexOfFirst { it.agoraUid == data.agoraUid } == -1) {
                        publisherList.add(data)
                    }
                } else {
                    if (audienceList.indexOfFirst { it.agoraUid == data.agoraUid } == -1) {
                        audienceList.add(data)
                    }
                }
                membersEventListener?.onMemberJoined(data)
            }
        }

        override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {
            val data = snapshot.getValue(RoomMemberInfo::class.java)
            data?.let { info ->
                Log.d(TAG, "onChildChanged: $info")
                val indexP = publisherList.indexOfFirst { info.agoraUid == it.agoraUid }
                val indexA = audienceList.indexOfFirst { info.agoraUid == it.agoraUid }
                if (indexP > -1) {
                    if (data.publisher) {
                        publisherList[indexP] = info
                        membersEventListener?.onMemberUpdated(info)
                    } else {
                        publisherList.removeAt(indexP)
                        membersEventListener?.onMemberLeft(info)
                        audienceList.add(info)
                        membersEventListener?.onMemberJoined(info)
                    }
                } else if (indexA > -1) {
                    if (data.publisher) {
                        audienceList.removeAt(indexA)
                        membersEventListener?.onMemberLeft(info)
                        publisherList.add(info)
                        membersEventListener?.onMemberJoined(info)
                    } else {
                        audienceList[indexA] = info
                        membersEventListener?.onMemberUpdated(info)
                    }
                } else if (data.publisher) {
                    publisherList.add(info)
                    membersEventListener?.onMemberJoined(info)
                } else {
                    audienceList.add(info)
                    membersEventListener?.onMemberJoined(info)

                }
            }
        }

        override fun onChildRemoved(snapshot: DataSnapshot) {
            val data = snapshot.getValue(RoomMemberInfo::class.java)
            data?.let { info ->
                Log.d(TAG, "onChildRemoved: $info")
                if (info.agoraUid == AuthPrefsUtil.getUID()) {
                    return
                }
                if (info.publisher) {
                    val index = publisherList.indexOfFirst { info.agoraUid == it.agoraUid }
                    if (index > -1) {
                        publisherList.removeAt(index)
                    }
                } else {
                    val index = audienceList.indexOfFirst { info.agoraUid == it.agoraUid }
                    if (index > -1) {
                        audienceList.removeAt(index)
                    }
                }
                membersEventListener?.onMemberLeft(info)
            }
        }

        override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {
            Log.d(TAG, "onChildMoved:  $snapshot")
        }

        override fun onCancelled(error: DatabaseError) {
            Log.d(TAG, "onCancelled: $error")
        }
    }

    fun removeMember(roomId: String, userId: String, context: Context) {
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


    fun banMember(roomId: String, userId: String, context: Context) {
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

    fun endRoom(roomId: String, context: Context) {
        scope.launch(ApiConstant.context) {
            try {
                val data =
                    StatefulResponseHandler(_endRoomResponse) {
                        repository.endRoom(roomId)
                    }.handleResponse(
                        context
                    )
                Log.d("End Room response", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : /api/v1/rooms/$roomId/end")

            }
        }
    }

    fun getRoomStats(roomId: String, context: Context) {
        scope.launch(ApiConstant.context) {
            try {
                StatefulResponseHandler(_getRoomStatsResponse) {
                    repository.roomStats(roomId)
                }.handleResponse(
                    context
                )
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : /api/v1/rooms/$roomId/stats")

            }
        }
    }

    fun isPollsAdded(): Boolean {
        return pollsList.isNotEmpty()
    }

    fun shouldOpenPollView(): Boolean {
        val data = pollsList.firstOrNull { it.userResponse.option == "" }
        return data != null
    }

    fun updateRoomData(it: RoomInfo) {
        _roomDetails.postValue(Success(RoomDetailsResponse(it), false))
    }

    fun subscribeToRoomMetaData(context: Context, clubId: String, roomId: String) {

        App.getAPI(TurnipMqttAPI::class.java)?.subscribeForRoomMetaData(
            context = context,
            userName = AuthPrefsUtil.getPrimaryClubName(),
            token = AuthPrefsUtil.getUserToken(),
            roomId,
            object : MqttCallback {
                override fun connectionLost(cause: Throwable?) {
                    Log.d(TAG, "subscribeToRoomMetaData connection lost")
                }

                override fun messageArrived(topic: String?, message: MqttMessage?) {

                    Log.d(TAG, "topic: $topic | messageArrived: $message")

                    try {
                        val messageData = message.toString()
                        val data = Gson().fromJson(messageData, RoomMetaData::class.java)
                        Log.d(TAG, "topic: $topic | messageArrivedData: $data")
                        _onlineMemberCount.value = data.online
                    } catch (e: Exception) {
                        Log.e(TAG, "messageArrived: ", e)
                    }
                }

                override fun deliveryComplete(token: IMqttDeliveryToken?) {
                    Log.d(TAG, "subscribeToRoomMetaData deliveryComplete")
                }
            }
        )
    }

    fun unSubscribeToRoomMetaData(clubId: String, roomId: String) {
        App.getAPI(TurnipMqttAPI::class.java)?.unSubscribeForRoomMetaData(roomId)
    }

    private val chatSettingsListener: ValueEventListener = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {

            val value = snapshot.getValue(RoomChatSettings::class.java)
            value?.let {
                chatSettingsValue.value = it
                chatSlowModeValue.value =
                    chatSettingsValue.value?.slowModeChatInterval?.equals(0)?.not() ?: false
                privilegedChatModeValue.value = chatSettingsValue.value?.privilegedChat ?: false
                postingLinksAllowed.value = chatSettingsValue.value?.linksAllowed ?: true
                if (value?.status == RoomState.ENDED.value) {
                    roomStatusEndedValue.postValue(true)
                }
                Log.d(
                    TAG,
                    "ChatModerationForLink Event Listener onChildChanged:  $snapshot value $value"
                )
            }

        }

        override fun onCancelled(error: DatabaseError) {
            Log.e(
                TAG,
                "ChatModerationForLink  Event Listener  Can't listen to query $error",
                error.toException()
            )
        }

    }

    companion object {
        const val TAG = "RoomDetailsContainerVM"
    }

    interface MembersEventListener {
        fun onMemberJoined(memberInfo: RoomMemberInfo)
        fun onMemberLeft(memberInfo: RoomMemberInfo)
        fun onMemberUpdated(memberInfo: RoomMemberInfo)
    }
}