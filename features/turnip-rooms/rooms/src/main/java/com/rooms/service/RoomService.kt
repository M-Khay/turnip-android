package com.rooms.service

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.MutableLiveData
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.example.turnip_audio.TurnipAudioApi
import com.example.turnip_audio.data.RoomData
import com.example.turnip_audio.data.SpeakerData
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.gson.Gson
import com.rooms.appState.PusherEventListener
import com.rooms.database.ChatMessages
import com.rooms.database.TurnipRoomDatabaseClient
import com.rooms.network.data.pusher.RoomPusherEvent
import com.rooms.network.data.roomdetails.RoomDetailResponseProcessor
import com.rooms.network.data.roomdetails.RoomDetailsResponse
import com.rooms.network.data.roomdetails.RoomMemberInfo
import com.rooms.network.remote.ApiClient
import com.rooms.service.event.*
import com.rooms.ui.room.container.DEFAULT_MAX_ROOM_ITEMS
import com.rooms.util.Analytics
import com.rooms.util.AudioRoomCommonUtils.clientRole
import com.rooms.util.KEY_ROOM_MEMBER_MAX_ITEMS
import com.rooms.util.RoomPrefsUtil
import com.rooms.util.RoomRemoteConfigHelper
import com.turnip.rooms_api.RoomManager
import com.turnip.rooms_api.RoomManager.Companion.AGORA_CLIENT_ROLE_AUDIENCE
import com.turnip.rooms_api.listener.RoomAPIListener
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.chats_api.ChatsManagerApi
import gg.turnip.chats_api.data.Message
import gg.turnip.chats_api.data.UserInfo
import gg.turnip.chats_api.listener.ChatsApiListener
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.EventType
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.streamer.network.remote.ApiConstant
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Constants.LAST_NAME
import gg.turnip.streamer.utils.Constants.PROFILE_PIC
import gg.turnip.streamer.utils.Prefs
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers
import io.reactivex.rxjava3.disposables.Disposable
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext


class RoomService : LifecycleService(), RoomAPIListener, ChatsApiListener {

    private var notificationBuilder: NotificationCompat.Builder? = null
    private lateinit var notificationManager: NotificationManager
    private var mRoomManager: RoomManager? = null
    private var mChatsManager: ChatsManagerApi? = null
    private lateinit var mChannelKey: String
    private lateinit var mChannelName: String
    private lateinit var mThumnailUrl: String
    private lateinit var mRoomId: String
    private lateinit var mClubId: String
    private var mJoinMuted: Boolean = false
    private var imageBitmap: Bitmap? = null
    private var expandedNotification = true
    private var pusherEventDisposable: Disposable? = null

    private val coroutineContext: CoroutineContext get() = Job() + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)
    private var speakerNameLiveData: MutableLiveData<SpeakerData>? = MutableLiveData()
    private lateinit var repository: ApiClient
    private val _roomDetails: MutableLiveData<StatefulResult<RoomDetailsResponse>> =
        MutableLiveData()


    companion object {
        const val TAG = "RoomService"
        private val NOTIFICATION = SystemClock.uptimeMillis().toInt()
        private val NOTIFICATION_CHANNEL_ID = "${NOTIFICATION}_${R.string.channel_name}"
        const val ROOM_ID = "ROOM_ID"
        const val CLUB_ID = "CLUB_ID"
        const val AUTH_TOKEN = "AUTH"
        const val CHANNEL_KEY = "CHANNEL_KEY"
        const val CHANNEL_NAME = "CHANNEL_NAME"
        const val THUMBNAIL = "THUMBNAIL_URL"
        const val RTM_TOKEN = "RTM_TOKEN"
        const val MESSAGE_KEY = "MESSAGE_KEY"
        const val UID = "UID"
        const val JOIN_CHANNEL_MUTED = "JOIN_CHANNEL_MUTED"
        const val CLIENT_ROLE = "CLIENT_ROLE"
    }

    enum class  RoomAction {
        JOIN_ROOM,
        LEAVE_ROOM,
        ENABLE_MIC,
        MUTE_MIC,
        SPEAKER_ON,
        SPEAKER_OFF,
        REMOTE_AUDIO_OFF,
        REMOTE_AUDIO_ON,
        NOTIFICATION_EXPAND,
        JOIN_ROOM_FOR_ID
    }

    enum class ChatAction {
        SEND_MESSAGE
    }

    private val MEMBER_LIMIT = (RoomRemoteConfigHelper.getLong(KEY_ROOM_MEMBER_MAX_ITEMS) ?: DEFAULT_MAX_ROOM_ITEMS).toInt()

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "onCreate: ")
        mRoomManager = RoomManager(this, this)
        //mChatsManager = ChatsManager(this, this, Prefs.getInt(ROOM_UID).toString())
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            prepareNotificationChannel()
        }
        listenForRoomServiceEvents()

        repository = ApiClient(baseContext)

        _roomDetails.observe(this) {
            if (it is Success<RoomDetailsResponse>) {
                onRoomDetailsFetched(it)
            }
        }
    }


    private fun setChatUserAttributes() {
        mChatsManager?.setUserAttributes(
            Prefs.getString(Constants.FIRST_NAME), Prefs.getString(LAST_NAME), Prefs.getString(
                PROFILE_PIC
            )
        )
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        Log.d(TAG, "onStartCommand: ${intent?.action}")
        var result = Service.START_STICKY
        when (intent?.action) {

            RoomAction.JOIN_ROOM.name -> {
                if (mRoomManager?.isChannelAlreadyJoined() == true) {
                    imageBitmap = null
                }
                joinAudioChannel(intent)
            }
            RoomAction.LEAVE_ROOM.name -> {
                trackLeaveAudioLobbyEvent()
                result = Service.START_NOT_STICKY
                leaveChatChannel()
                mRoomManager?.leaveChannel()

            }
            RoomAction.SPEAKER_ON.name -> {
                mRoomManager?.setAudioSourceToSpeaker()
                updateNotification()
            }
            RoomAction.SPEAKER_OFF.name -> {
                mRoomManager?.setAudioSourceToEarpiece()
                updateNotification()
            }
            RoomAction.REMOTE_AUDIO_OFF.name -> {
                mRoomManager?.muteRemoteAudio()
                updateNotification()
            }
            RoomAction.REMOTE_AUDIO_ON.name -> {
                mRoomManager?.unMuteRemoteAudio()
                updateNotification()
            }
            RoomAction.MUTE_MIC.name -> {
                muteMic()
            }
            RoomAction.ENABLE_MIC.name -> {
                mRoomManager?.unMuteMic()
                updateNotification()
            }
            RoomAction.NOTIFICATION_EXPAND.name -> {
                expandedNotification = !expandedNotification
                showNotification()
            }
            ChatAction.SEND_MESSAGE.name -> {
                val data = intent.extras
                if (data != null) {
                    val receivedMessage = data.getString(MESSAGE_KEY, "")
                    sendChatMessage(Message(receivedMessage, System.currentTimeMillis()))
                }
            }
            RoomAction.JOIN_ROOM_FOR_ID.name -> {
                val data = intent.extras
                if (data != null) {
                    val roomId = data.getString(ROOM_ID, null)
                    roomId?.let {
                        fetchRoomDetails(roomId, baseContext)
                    }
                }
            }
        }
        return result
    }


    private fun listenForRoomServiceEvents() {
        RoomRxBus.listen(RoomServiceEvent::class.java).subscribe {
            when (it.eventType) {
                RoomServiceEventType.USER_VOLUME_CHANGED -> {
                    val userVolumeUpdate: UserVolumeUpdate =
                        Gson().fromJson(it.data, UserVolumeUpdate::class.java)
                    mRoomManager?.updateUserAudioVolume(
                        userVolumeUpdate.agoraId,
                        userVolumeUpdate.newVolume
                    )
                }
            }
        }
    }

    private fun muteMic() {
        mRoomManager?.muteMic()
        updateNotification()
    }

    private fun leaveChatChannel() {
        scope.launch {
            TurnipRoomDatabaseClient.instance.chatMessageDao().deleteAll()
        }
        mChatsManager?.leaveAndReleaseChannel()
    }

    //TODO 1 : from actual
    private fun joinAudioChannel(intent: Intent) {
        val data = intent.extras
        if (data != null && !(this::mChannelName.isInitialized && mChannelKey == data.getString(CHANNEL_KEY, "") && mRoomManager?.isChannelAlreadyJoined() == true)) {
            mChannelKey = data.getString(CHANNEL_KEY, "")
            mChannelName = data.getString(CHANNEL_NAME, "")
            mThumnailUrl = data.getString(THUMBNAIL, "")
            mRoomId = data.getString(ROOM_ID, "")
            mClubId = data.getString(CLUB_ID, "")
            mJoinMuted = data.getBoolean(JOIN_CHANNEL_MUTED, false)
            val authToken = data.getString(AUTH_TOKEN, "")
            val role = data.getInt(CLIENT_ROLE, AGORA_CLIENT_ROLE_AUDIENCE)
            joinChannel(authToken, data.getInt(UID, 0), role)
        }
    }

    //TODO 2
    private fun onRoomDetailsFetched(it: Success<RoomDetailsResponse>) {
        val data = it.data.data
        mChannelKey = data.agoraChannel
        mChannelName = data.name
        mThumnailUrl = data.thumbnailUrl
        mRoomId = data._id
        mClubId = data.club?._id ?: ""
        mJoinMuted = data.joinMuted
        val authToken = data.token
        joinChannel(authToken, RoomPrefsUtil.getUID(), clientRole(data))
    }

    private fun joinChannel(authToken: String, uid: Int, role: Int) {
        mRoomManager?.joinChannel(mChannelKey, authToken, uid, role)
        subscribeToPusherEvent()

    }

    private fun fetchRoomDetails(roomId: String?, context: Context) {
        scope.launch(ApiConstant.context) {
            try {
                val data =
                    StatefulResponseHandler(_roomDetails) {
                        repository.getRoomDetails(roomId)
                    }.handleResponse(
                        context,
                        listOf(RoomDetailResponseProcessor())
                    )
                gg.turnip.streamer.utils.Log.d("RoomsDetailsResponse", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : api/v1/rooms/{roomId}")

            }
        }
    }

    private fun joinChatChannel(intent: Intent) {

        val data = intent.extras
        if (data != null) {
            val mChannelName = data.getString(ROOM_ID, "")
            val rtmToken = data.getString(RTM_TOKEN, "")
            mChatsManager?.loginAndJoinChannel(
                mChannelName, rtmToken
            )
        }
    }

    private fun subscribeToPusherEvent() {
        pusherEventDisposable = PusherEventListener.getRoomPusherEventObservable()
            .subscribeOn(AndroidSchedulers.mainThread()).subscribe {
                onPusherEvent(it)
            }

    }

    private fun onPusherEvent(pusherEvent: RoomPusherEvent?) {
        pusherEvent?.let { it ->
            when (it.eventType) {
                EventType.KICK_ROOM.eventName -> {
                    onKickRoom(it)
                }
                EventType.MUTE_ROOM.eventName -> {
                    showToastMessage("You were muted in $mChannelName by the host")
                    mRoomManager?.muteMic()
                }
                EventType.CLUB_ROLE_CHANGE.eventName -> {
                    //
                }
                EventType.UPDATE_PUBLISHER.eventName -> {
                    mRoomManager?.changeUserRole(
                        if (it.payload?.publisher == true)
                            RoomManager.AGORA_CLIENT_ROLE_BROADCASTER
                        else
                            AGORA_CLIENT_ROLE_AUDIENCE
                    )
                    mRoomManager?.muteMic()
                }
                EventType.ROOM_TOGGLE_AUDIENCE.eventName -> {
                    val self =
                        it.payload?.members?.find { it.agoraUid == RoomPrefsUtil.getUID() }
                    mRoomManager?.changeUserRole(
                        if (self?.publisher == true)
                            RoomManager.AGORA_CLIENT_ROLE_BROADCASTER
                        else
                            AGORA_CLIENT_ROLE_AUDIENCE
                    )

                    if (self?.publisher == false)
                        mRoomManager?.muteMic()
                    else {
                        val state = mRoomManager?.isMicEnabled()
                        if (state == false) {
                            mRoomManager?.muteMic()
                        } else {
                            mRoomManager?.unMuteMic()
                        }
                    }
                }

                EventType.ROOM_TOGGLE_AUDIENCE_V2.eventName -> {
                    when (it.payload?.hasAudience) {
                        true -> {
                            val self = it.payload.speakers?.find { speakerId ->
                                speakerId == RoomPrefsUtil.getUID()
                            }
                            if (self == null) {
                                mRoomManager?.changeUserRole(AGORA_CLIENT_ROLE_AUDIENCE)
                                val state = mRoomManager?.isMicEnabled()
                                if (state == false) {
                                    mRoomManager?.muteMic()
                                } else {
                                    mRoomManager?.unMuteMic()
                                }
                            } else {
//                                mRoomManager?.changeUserRole(RoomManager.AGORA_CLIENT_ROLE_BROADCASTER)
//                                mRoomManager?.muteMic()
                            }
                        }
                        false -> {
                            mRoomManager?.changeUserRole(
                                RoomManager.AGORA_CLIENT_ROLE_BROADCASTER
                            )
                            val state = mRoomManager?.isMicEnabled()
                            if (state == false) {
                                mRoomManager?.muteMic()
                            } else {
                                mRoomManager?.unMuteMic()
                            }
                        }
                        else -> {

                        }
                    }

//                    mRoomManager?.changeUserRole(
//                        if(self?.publisher == true)
//                            RoomManager.AGORA_CLIENT_ROLE_BROADCASTER
//                        else
//                            RoomManager.AGORA_CLIENT_ROLE_AUDIENCE
//                    )
//
//                    if (self?.publisher == false)
//                        mRoomManager?.muteMic()
//                    else {
//                        val state = mRoomManager?.isMicEnabled()
//                        if(state == false){
//                            mRoomManager?.muteMic()
//                        }else{
//                            mRoomManager?.unMuteMic()
//                        }
//                    }
                }
                EventType.ROOM_UPDATE_MEMBERS.eventName -> {
//                    mRoomManager?.getUsersAudioOutputVolume()?.keys?.forEach {
//
//                    }
//                    mRoomManager?.updateUserAudioVolumeLocalState( )
//                    it.payload?.members?.forEach {
//
//
//                    }
                }
                else -> {
                    // do nothing
                }
            }
        }
    }

    private fun onKickRoom(it: RoomPusherEvent) {
        if (it.payload?._id == mRoomId) {
            Log.d("KickEVENT ", it.payload.toast ?: "Toast mesage was null")
            showToastMessage(
                it.payload.toast ?: "You were removed from $mChannelName by the host"
            )
            mRoomManager?.leaveChannel()
            //leaveChatChannel()
            AnalyticsApiImpl.trackOnFirebase(baseContext, Analytics.FA_LEAVE_ROOM, null)
            AnalyticsApiImpl.trackOnFacebook(baseContext, Analytics.FA_LEAVE_ROOM)
        }
    }

    private fun showToastMessage(message: String) {
        Handler(Looper.getMainLooper()).post {
            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        }
    }

    private fun setUpImageBitmap() {
        try {
            imageBitmap = Glide.with(applicationContext)
                .asBitmap()
                .load(mThumnailUrl)
                .transform(RoundedCorners(16))
                .error(R.drawable.turnip_bubble_logo)
                .placeholder(R.drawable.turnip_bubble_logo)
                .submit(36, 36)
                .get()
        } catch (e: java.lang.Exception) {
            Log.e(TAG, "setUpImageBitmap: ${e.localizedMessage}", e)
        }
    }


    private fun killService() {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipAudioApi::class.java)?.removeAudioSource()
        TurnipPlatformApiImpl.getApp().getAPI(TurnipAudioApi::class.java)?.removeSpeakerLiveData()
        speakerNameLiveData = null
        stopForeground(true)
        stopSelf()
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy: ")
        pusherEventDisposable?.dispose()
        mRoomManager?.onTerminate()
    }


    @RequiresApi(Build.VERSION_CODES.O)
    private fun prepareNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = getString(R.string.channel_name)
            val descriptionText = getString(R.string.channel_description)
            val importance = NotificationManager.IMPORTANCE_LOW
            val channel = NotificationChannel(NOTIFICATION_CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            // Register the channel with the system
            val notificationManager: NotificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun showNotification() {
        if (imageBitmap == null) {
            setUpNotification()
        } else {
            updateNotification()
        }
    }

    private fun setUpNotification() {
        notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationBuilder = NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
        setUpImageBitmap()
        //setUpNotificationView(true)

        notificationBuilder?.let { builder ->
            val notification = builder
                .setSmallIcon(R.drawable.ic_turnip_small)
                .setAutoCancel(false)
                .setOngoing(true)
                .setContentTitle(mChannelName)
                .setContentText(getString(R.string.tap_to_return_to_room))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntentAppForeground())
                .setLargeIcon(imageBitmap)
                .apply {
                    getActions()
                }
                .build()
            startForeground(NOTIFICATION, notification)
        }
    }

    private fun NotificationCompat.Builder.getActions() {
        addAction(
            NotificationCompat.Action(
                null,
                "LEAVE ROOM",
                getPendingIntentForAction(RoomAction.LEAVE_ROOM.name)
            )
        )

        addAction(
            NotificationCompat.Action(
                null,
                if (mRoomManager!!.isMicEnabled()) "MUTE" else "UNMUTE",
                getPendingIntentForAction
                    (if (mRoomManager!!.isMicEnabled()) RoomAction.MUTE_MIC.name else RoomAction.ENABLE_MIC.name)
            )
        )
        addAction(
            NotificationCompat.Action(
                null,
                if (mRoomManager!!.isRemoteAudioOn()) "AUDIO OFF" else "AUDIO ON",
                getPendingIntentForAction
                    (if (mRoomManager!!.isRemoteAudioOn()) RoomAction.REMOTE_AUDIO_OFF.name else RoomAction.REMOTE_AUDIO_ON.name)
            )
        )
    }


    private fun getPendingIntentForAction(actionType: String) =
        PendingIntent.getService(this, 0, Intent(this, RoomService::class.java).apply {
            action = actionType
        },PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)


    // use this method to update the Notification's UI
    @SuppressLint("RestrictedApi")
    private fun updateNotification() {
        if (this::notificationManager.isInitialized) {
            notificationBuilder?.mActions?.clear()
            notificationBuilder?.apply {
                getActions()
            }
            val notification = notificationBuilder?.build()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                notificationBuilder?.setSmallIcon(R.drawable.ic_turnip_small)
                notificationManager.notify(NOTIFICATION, notificationBuilder?.build())
            } else {
                notificationManager.notify(NOTIFICATION, notification)
            }
        }

    }

    private fun pendingIntentAppForeground(): PendingIntent? {
        val intent =
            Intent(applicationContext, Class.forName("gg.turnip.android.ui.home.HomeActivity"))
        intent.putExtra(ROOM_ID, mRoomId)
        intent.putExtra(CLUB_ID, mClubId)
        intent.putExtra(THUMBNAIL, mThumnailUrl)
        intent.putExtra(CHANNEL_NAME, mChannelName)
        intent.putExtra(CHANNEL_KEY, mChannelKey)
        return PendingIntent.getActivity(baseContext, 0, intent,PendingIntent.FLAG_IMMUTABLE or  PendingIntent.FLAG_UPDATE_CURRENT)
    }

    override fun onChannelJoinSuccess(metadata: String) {
        subscribeToChannelPusher()
        Log.d(TAG, "onChannelJoinSuccess: ")
        fireRoomEvent(true, updateType = RoomUpdateType.JOIN_CHANNEL)
        showNotification()
        setUpRawPlaybackAudio()
        if (mJoinMuted) {
            muteMic()
        }
    }

    private fun subscribeToChannelPusher() {
        PusherEventListener.subscribeToRoomEvent(mChannelKey)
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.subscribeToAudioRoomChild(
                mChannelKey,
                MEMBER_LIMIT,
                RoomPrefsUtil.getPrimaryClubId(),
                roomChildListener
            )
    }

    private fun setUpRawPlaybackAudio() {
        val bufferData = mRoomManager?.getByteBuffer()
        bufferData?.let {
            TurnipPlatformApiImpl.getApp().getAPI(TurnipAudioApi::class.java)
                ?.addAudioSourceBuffer(it)
        }
        speakerNameLiveData?.let {
            TurnipPlatformApiImpl.getApp().getAPI(TurnipAudioApi::class.java)
                ?.addSpeakerLiveData(it)
        }
    }

    override fun onLeaveChannel(elapsed: Int, leftChannel: String?) {
        Log.d(TAG, "onLeaveChannel: ")
        val isCurrentRoom = this::mChannelKey.isInitialized.not() || leftChannel == mChannelKey
        if (isCurrentRoom) {
            mRoomManager?.resetDefaults()
        }
        if (this::mChannelKey.isInitialized) {
            TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
                ?.unsubscribeToAudioRoomChild(mChannelKey,MEMBER_LIMIT,
                    RoomPrefsUtil.getPrimaryClubId(),roomChildListener)
            unSubscribeToChannelPusher()
            clearRoomInfo()
        }
        fireRoomEvent(false, RoomUpdateType.LEAVE_CHANNEL, channelKey = leftChannel)
        if (isCurrentRoom) {
            killService()
        }
    }

    private fun updateRoomInfo() {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipAudioApi::class.java)?.updateRoomInfo(
            RoomData(
                mChannelName, mThumnailUrl, mChannelKey, mRoomId,
                getMemberCount()
            )
        )
    }

    private fun clearRoomInfo() {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipAudioApi::class.java)?.updateRoomInfo(null)
    }

    private fun unSubscribeToChannelPusher() {
        PusherEventListener.unSubscribeToRoomEvent(mChannelKey)
    }

    override fun onUserOffline(uId: Int, reason: String) {
        Log.d(TAG, "onUserOffline: ")
        fireRoomEvent(true, RoomUpdateType.MEMBER_COUNT_CHANGE)
    }

    override fun onUserJoined(uId: Int, elapsed: Int) {
        Log.d(TAG, "onUserJoined: ")
        fireRoomEvent(true, RoomUpdateType.MEMBER_COUNT_CHANGE)
    }

    override fun onAudioSpeakerStateChanged() {
        Log.d(TAG, "onAudioSpeakerStateChanged: ")
        fireRoomEvent(true, RoomUpdateType.AUDIO_SOURCE_CHANGE)
    }

    override fun onUserMuteStateChanged(uid: Int, state: Int) {
        Log.d(TAG, "onUserMuteStateChanged: uid $uid state $state")
        fireRoomEvent(true, RoomUpdateType.MUTE_STATUS_CHANGE)
    }

    override fun onSpeakerInfoChanged() {
        Log.d(TAG, "onSpeakerInfoChanged: ")
        fireRoomEvent(isJoined = true, updateType = RoomUpdateType.AUDIO_INFO_CHANGE)
    }

    override fun onUserRoleChanged() {
        fireRoomEvent(isJoined = true, updateType = RoomUpdateType.ROLE_CHANGE)
    }

    override fun onProminentSpeakerChanged(uId: Int, volume: Int) {
        if (0 == uId) {
            speakerNameLiveData?.postValue(SpeakerData("You", "", volume, getMemberCount()))
            Log.d(TAG, "onProminentSpeakerChanged: self")
        } else if (-1 == uId) {
            speakerNameLiveData?.postValue(
                SpeakerData(
                    "" +
                            "", "", volume, getMemberCount()
                )
            )
            Log.d(TAG, "onProminentSpeakerChanged: none")
        } else {
                val member = publisherList.firstOrNull { it.agoraUid == uId }
                member?.let {
                    speakerNameLiveData?.postValue(
                        SpeakerData(
                            it.firstName,
                            it.profilePicUrl,
                            volume,
                            getMemberCount()
                        )
                    )
                }
        }
    }

    override fun onUserAudioOutputVolumeChanged() {
        Log.d(TAG, "onUserAudioOutputVolumeChanged ")
        fireRoomEvent(isJoined = true, updateType = RoomUpdateType.USER_VOLUME_CHANGE)
    }

    private fun fireRoomEvent(
        isJoined: Boolean,
        updateType: RoomUpdateType,
        channelKey: String? = null
    ) {
        mRoomManager?.let {
            val cKey = channelKey ?: if (this::mChannelKey.isInitialized) mChannelKey else ""
            val cName = if (this::mChannelName.isInitialized) mChannelName else ""
            RoomRxBus.publish(
                RoomEvent(
                    channelKey = cKey,
                    isJoined = isJoined,
                    updateType = updateType,
                    speakerOn = it.isSpeakerEnabled(),
                    micOn = it.isMicEnabled(),
                    channelName = cName,
                    channelThumbnail = if (this::mThumnailUrl.isInitialized) mThumnailUrl else "",
                    userAudioState = it.getAudioState(),
                    userAudioVolume = it.getAudioVolume(),
                    remoteAudioOn = it.isRemoteAudioOn(),
                    usersAudioOutputVolume = it.getUsersAudioOutputVolume(),
                    isPublisher = it.isPublisher()
                )
            )
            Log.d(
                TAG,
                "fireRoomEvent: isJoined $isJoined updateType $updateType channelName $cName channelKey $cKey" +
                        "micOn ${it.isMicEnabled()} remoteAudioOn ${it.isRemoteAudioOn()} speakerOn ${it.isSpeakerEnabled()}"
            )
        }

    }

    override fun onChatMessageReceived(message: Message?, userInfo: UserInfo?) {
        // save data into DB.
        TurnipRoomDatabaseClient.instance.chatMessageDao().insertNewMessage(
            ChatMessages(
                id = 0,
                roomId = mRoomId,
                message = message?.text,
                timeStamp = message?.timeStamp,
                profilePic = userInfo?.thumbnailImage,
                userName = userInfo?.firstName,
                pushKey = null,
                deleted = false
            )
        )
    }

    override fun clearLastChannelChats() {
        scope.launch {
            TurnipRoomDatabaseClient.instance.chatMessageDao().deleteAll()
        }
    }

    override fun onChatLoginSuccess() {
        setChatUserAttributes()
    }

    private fun sendChatMessage(message: Message?) {
        message?.let {
            mChatsManager?.sendChannelMessage(it)
            val userInfo = mChatsManager?.getUserAttributes()
            scope.launch {
                TurnipRoomDatabaseClient.instance.chatMessageDao().insertNewMessage(
                    ChatMessages(
                        id = 0,
                        roomId = mRoomId,
                        message = message.text,
                        timeStamp = message.timeStamp,
                        profilePic = userInfo?.thumbnailImage,
                        userName = userInfo?.firstName,
                        pushKey = null,
                        deleted = false
                    )
                )
            }
        }
    }

    val publisherList : MutableList<RoomMemberInfo> = mutableListOf()

    private val roomChildListener : ChildEventListener = object : ChildEventListener {
        override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
            val data = snapshot.getValue(RoomMemberInfo::class.java)
            if (data != null) {
                if (data.publisher) {
                    if (publisherList.indexOfFirst { it.agoraUid == data.agoraUid } == -1) {
                        publisherList.add(data)
                    }
                }
            }
        }

        override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {
            val data = snapshot.getValue(RoomMemberInfo::class.java)
            data?.let { info ->
                val indexP = publisherList.indexOfFirst { info.agoraUid == it.agoraUid }
                if (indexP > -1) {
                        publisherList[indexP] = info
                    } else {
                        publisherList.add(info)
                    }
                }
        }

        override fun onChildRemoved(snapshot: DataSnapshot) {
            val data = snapshot.getValue(RoomMemberInfo::class.java)
            data?.let { info ->
                if (info.publisher) {
                    val index = publisherList.indexOfFirst { info.agoraUid == it.agoraUid }
                    if (index > -1) {
                        publisherList.removeAt(index)
                    }
                }
            }
        }

        override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {
            gg.turnip.streamer.utils.Log.d(TAG, "onChildMoved:  $snapshot")             }

        override fun onCancelled(error: DatabaseError) {
            gg.turnip.streamer.utils.Log.d(TAG, "onCancelled: $error")
        }
    }

    private fun getMemberCount(): Int =
        if (publisherList.isNullOrEmpty()) mRoomManager!!.getMemberCount() else publisherList.size

    fun trackLeaveAudioLobbyEvent() {
        try {
            val properties = listOf<Property>(
                Property("club_id", mClubId),
                Property("room_id", mRoomId),
                Property("current_users", getMemberCount().toString()),
                Property("user_id", RoomPrefsUtil.getUserId())
            )
            AnalyticsApiImpl.trackOnFirebase(
                baseContext,
                Analytics.TA_LEAVE_AUDIO_LOBBY,
                properties
            )
        } catch (exception: java.lang.Exception) {
            AnalyticsApiImpl.trackOnFirebase(
                baseContext,
                Analytics.TA_LEAVE_AUDIO_LOBBY,
                null
            )
        }
    }
}

