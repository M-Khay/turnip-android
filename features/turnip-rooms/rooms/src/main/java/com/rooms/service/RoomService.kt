package com.rooms.service

import android.annotation.SuppressLint
import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import android.os.SystemClock
import android.util.Log
import android.view.View
import android.widget.RemoteViews
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleService
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.rooms.service.event.RoomEvent
import com.rooms.service.event.RoomRxBus
import com.turnip.rooms_api.RoomManager
import com.turnip.rooms_api.listener.RoomAPIListener
import java.lang.StringBuilder


class RoomService : LifecycleService(), RoomAPIListener {

    private var notificationBuilder: NotificationCompat.Builder? = null
    private lateinit var notificationManager: NotificationManager
    private var mRoomManager: RoomManager? = null
    private lateinit var mChannelKey: String
    private lateinit var mChannelName: String
    private lateinit var mThumnailUrl: String
    private lateinit var mRoomId: String
    private lateinit var mBigNotificationView: RemoteViews
    private lateinit var mCustomNotificationView: RemoteViews
    private var imageBitmap : Bitmap? = null

    private var expandedNotification = true



    companion object {
        const val TAG = "RoomService"
        private val NOTIFICATION = SystemClock.uptimeMillis().toInt()
        private val NOTIFICATION_CHANNEL_ID = "${NOTIFICATION}_${R.string.channel_name}"
        const val ROOM_ID = "ROOM_ID"
        const val AUTH_TOKEN = "AUTH"
        const val CHANNEL_KEY = "CHANNEL_KEY"
        const val CHANNEL_NAME = "CHANNEL_NAME"
        const val THUMBNAIL = "THUMBNAIL_URL"
        const val UID = "UID"
    }

    enum class Action {
        JOIN_ROOM,
        LEAVE_ROOM,
        ENABLE_MIC,
        MUTE_MIC,
        SPEAKER_ON,
        SPEAKER_OFF,
        REMOTE_AUDIO_OFF,
        REMOTE_AUDIO_ON,
        STOP_SERVICE,
        NOTIFICATION_ACTION,
        NOTIFICATION_EXPAND
    }

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "onCreate: ")
        mRoomManager = RoomManager(this, this);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            prepareNotificationChannel()
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        Log.d(TAG, "onStartCommand: ${intent?.action}")

        var result = Service.START_STICKY
        when (intent?.action) {

            Action.JOIN_ROOM.name -> {
                val data = intent.extras
                if (data != null) {
                    mChannelKey = data.getString(CHANNEL_KEY, "")
                    mChannelName = data.getString(CHANNEL_NAME, "")
                    mThumnailUrl = data.getString(THUMBNAIL, "")
                    mRoomId = data.getString(ROOM_ID,"")
                    mRoomManager?.joinChannel(
                        mChannelKey, data.getString(
                            AUTH_TOKEN, ""
                        ), data.getInt(UID, 0)
                    )
                }
            }
            Action.LEAVE_ROOM.name -> {
                result = Service.START_NOT_STICKY
                mRoomManager?.leaveChannel()
            }
            Action.STOP_SERVICE.name -> {
                result = Service.START_NOT_STICKY
                mRoomManager?.leaveChannel()
                killService()
            }
            Action.SPEAKER_ON.name -> {
                mRoomManager?.setAudioSourceToSpeaker()
                updateNotification()
            }
            Action.SPEAKER_OFF.name -> {
                mRoomManager?.setAudioSourceToEarpiece()
                updateNotification()
            }
            Action.REMOTE_AUDIO_OFF.name -> {
                mRoomManager?.muteRemoteAudio()
                updateNotification()
            }
            Action.REMOTE_AUDIO_ON.name -> {
                mRoomManager?.unMuteRemoteAudio()
                updateNotification()
            }
            Action.MUTE_MIC.name -> {
                mRoomManager?.muteMic()
                updateNotification()
            }
            Action.ENABLE_MIC.name -> {
                mRoomManager?.unMuteMic()
                updateNotification()
            }
            Action.NOTIFICATION_EXPAND.name -> {
                expandedNotification = !expandedNotification
                showNotification()
            }
        }
        return result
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
        } catch (e : java.lang.Exception) {
            Log.e(TAG, "setUpImageBitmap: ${e.localizedMessage}",e )
        }
    }


    private fun killService() {
        stopForeground(true)
        stopSelf()
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy: ")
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
        if (!this::mBigNotificationView.isInitialized) {
            setUpNotification()
        } else {
            updateNotification()
        }
    }

    private fun setUpNotification() {
        notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        mBigNotificationView = RemoteViews(packageName, R.layout.room_notification_expanded)
        mCustomNotificationView = RemoteViews(packageName, R.layout.room_notification)

        notificationBuilder = NotificationCompat.Builder(this,NOTIFICATION_CHANNEL_ID)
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
                getPendingIntentForAction(Action.LEAVE_ROOM.name)
            )
        )
        addAction(
            NotificationCompat.Action(
                null,
                if (mRoomManager!!.isMicEnabled()) "MUTE" else "UNMUTE",
                getPendingIntentForAction
                    (if (mRoomManager!!.isMicEnabled()) Action.MUTE_MIC.name else Action.ENABLE_MIC.name)
            )
        )
        addAction(
            NotificationCompat.Action(
                null,
                if (mRoomManager!!.isMicEnabled()) "AUDIO OFF" else "AUDIO ON",
                getPendingIntentForAction
                    (if (mRoomManager!!.isRemoteAudioOn()) Action.REMOTE_AUDIO_OFF.name else Action.REMOTE_AUDIO_ON.name)
            )
        )
    }

    private fun isAboveAndroid9(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
    }

    private fun getPendingIntentForAction(actionType : String) = PendingIntent.getService(this, 0, Intent(this, RoomService::class.java).apply {
        action = actionType
    }, PendingIntent.FLAG_UPDATE_CURRENT)


    // use this method to update the Notification's UI
    @SuppressLint("RestrictedApi")
    private fun updateNotification() {
        if (this::notificationManager.isInitialized) {
            notificationBuilder?.mActions?.clear()
            notificationBuilder?.apply {
                getActions()
            }
            notificationManager.notify(NOTIFICATION, notificationBuilder?.build())
        }

    }


    private fun setUpNotificationView(updateSmallView : Boolean) {
        try {
            if (updateSmallView) {
                mCustomNotificationView.setTextViewText(R.id.room_channel_name, mChannelName)
                if (imageBitmap != null) {
                    mCustomNotificationView.setImageViewBitmap(R.id.notification_icon,imageBitmap)

                }
            }
            if (isAboveAndroid9()) {
                mBigNotificationView.setTextViewText(R.id.room_channel_name, mChannelName)
                if (imageBitmap != null) {
                    mBigNotificationView.setImageViewBitmap(R.id.notification_icon, imageBitmap)
                }
                mBigNotificationView.setOnClickPendingIntent(
                    R.id.leave_room,
                    getPendingIntentForAction(Action.LEAVE_ROOM.name)
                )
                mBigNotificationView.setOnClickPendingIntent(
                    R.id.expand_notification,
                    getPendingIntentForAction(Action.NOTIFICATION_EXPAND.name)
                )
                mBigNotificationView.setViewVisibility(
                    R.id.notification_actions,
                    if (expandedNotification) View.VISIBLE else View.GONE
                )
                mBigNotificationView.setImageViewResource(
                    R.id.expand_notification,
                    if (expandedNotification) R.drawable.ic_chevron_up else R.drawable.chevron_down
                )
                mBigNotificationView.setTextViewText(
                    R.id.toggle_mic,
                    if (mRoomManager!!.isMicEnabled()) "MUTE" else "UNMUTE"
                )
                mBigNotificationView.setOnClickPendingIntent(
                    R.id.toggle_mic,
                    getPendingIntentForAction(if (mRoomManager!!.isMicEnabled()) Action.MUTE_MIC.name else Action.ENABLE_MIC.name)
                )
                mBigNotificationView.setTextViewText(
                    R.id.toggle_speaker,
                    if (mRoomManager!!.isRemoteAudioOn()) "AUDIO OFF" else "AUDIO ON"
                )
                mBigNotificationView.setOnClickPendingIntent(
                    R.id.toggle_speaker,
                    getPendingIntentForAction(if (mRoomManager!!.isRemoteAudioOn()) Action.REMOTE_AUDIO_OFF.name else Action.REMOTE_AUDIO_ON.name)
                )
            }
        } catch (e : Exception) {
            Log.e(TAG, "setUpNotificationView: ${e.localizedMessage}", e)
        }

    }

    private fun pendingIntentAppForeground() : PendingIntent? {
        val intent = Intent(applicationContext, Class.forName("gg.turnip.android.ui.home.HomeActivity"))
        intent.putExtra(ROOM_ID,mRoomId)
        intent.putExtra(THUMBNAIL,mThumnailUrl)
        intent.putExtra(CHANNEL_NAME,mChannelName)
        return PendingIntent.getActivity(baseContext,0, intent,PendingIntent.FLAG_UPDATE_CURRENT)
    }

    override fun onChannelJoinSuccess(metadata: String) {
        Log.d(TAG, "onChannelJoinSuccess: ")
        fireRoomEvent(true, userConfigUpdate = false)
        showNotification()
    }

    override fun onLeaveChannel(elapsed: Int, leftChannel: String?) {
        Log.d(TAG, "onLeaveChannel: ")
        fireRoomEvent(false, userConfigUpdate = true, channelKey = leftChannel)
        if (leftChannel == mChannelKey) {
            killService()
        }
    }

    override fun onUserOffline(uId: Int, reason: String) {
        Log.d(TAG, "onUserOffline: ")
        fireRoomEvent(true,  userConfigUpdate = false)
    }

    override fun onUserJoined(uId: Int, elapsed: Int) {
        Log.d(TAG, "onUserJoined: ")
        fireRoomEvent(true, userConfigUpdate = false)
    }

    override fun onAudioSpeakerStateChanged() {
        Log.d(TAG, "onAudioSpeakerStateChanged: ")
        fireRoomEvent(true, userConfigUpdate = true)
    }

    override fun onUserMuteStateChanged(uid: Int, state: Int) {
        Log.d(TAG, "onUserMuteStateChanged: uid $uid state $state")
        fireRoomEvent(true,userConfigUpdate = false)
    }

    override fun onSpeakerInfoChanged() {
        Log.d(TAG, "onSpeakerInfoChanged: ")
        fireRoomEvent(isJoined = true,userConfigUpdate = false)
    }

    private fun fireRoomEvent(isJoined : Boolean, userConfigUpdate : Boolean, channelKey : String? = null) {
        mRoomManager?.let {
            RoomRxBus.publish(
                RoomEvent(
                    channelKey = channelKey ?: if (this::mChannelKey.isInitialized) channelKey else ""  ,
                    isJoined = isJoined,
                    userConfigUpdate = userConfigUpdate,
                    speakerOn = it.isSpeakerEnabled(),
                    micOn = it.isMicEnabled(),
                    channelName = if (this::mChannelName.isInitialized) mChannelName else "",
                    channelThumbnail = if (this::mThumnailUrl.isInitialized) mThumnailUrl else "",
                    userAudioState = it.getAudioState(),
                    userAudioVolume = it.getAudioVolume(),
                    remoteAudioOn = it.isRemoteAudioOn()
                )
            )
            Log.d(TAG, "fireRoomEvent: isJoined $isJoined userConfigUpdate $userConfigUpdate channelName $mChannelName channelKey $channelKey"  +
                    "micOn ${it.isMicEnabled()} remoteAudioOn ${it.isRemoteAudioOn()} speakerOn ${it.isSpeakerEnabled()}" )
        }

    }


}