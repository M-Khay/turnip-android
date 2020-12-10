package com.rooms.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import android.util.Log
import android.widget.RemoteViews
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleService
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.rooms.service.event.RoomEvent
import com.rooms.service.event.RoomRxBus
import com.turnip.rooms_api.RoomManager
import com.turnip.rooms_api.listener.RoomAPIListener

class RoomService : LifecycleService(), RoomAPIListener {

    private var notificationBuilder: NotificationCompat.Builder? = null
    private lateinit var notificationManager: NotificationManager
    private var mRoomManager: RoomManager? = null
    private lateinit var mChannelKey: String
    private lateinit var mChannelName: String
    private lateinit var mThumnailUrl: String
    private lateinit var mRoomId: String
    private lateinit var mNotificationView: RemoteViews
    private lateinit var mExpandedNotificationView: RemoteViews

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
        STOP_SERVICE,
        NOTIFICATION_ACTION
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
                mRoomManager?.unMuteAudio()
            }
            Action.SPEAKER_OFF.name -> {
                mRoomManager?.muteAudio()
            }
            Action.MUTE_MIC.name -> {
                mRoomManager?.muteMic()
            }
            Action.ENABLE_MIC.name -> {
                mRoomManager?.unMuteMic()
            }
        }
        return result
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
        if (!this::mNotificationView.isInitialized) {
            setUpNotification()
        } else {
            updateNotification()
        }
    }

    private fun setUpNotification() {
        notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        mNotificationView = RemoteViews(packageName, R.layout.room_notification)
        mExpandedNotificationView = RemoteViews(packageName,R.layout.room_notification_expanded)

        notificationBuilder = NotificationCompat.Builder(this,NOTIFICATION_CHANNEL_ID)
        setUpNotificationView()

        notificationBuilder?.let {
            val notification = it.setSmallIcon(R.drawable.ic_turnip_small)
                .setAutoCancel(false)
                .setOngoing(true)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setContentIntent(pendingIntentAppForeground())
                .setCustomContentView(mNotificationView)
                .setCustomBigContentView(mExpandedNotificationView)
                .setColor(ContextCompat.getColor(this, R.color.turnip_grey_darkest))
                .addAction(0,"LEAVE THE ROOM",pendingIntentLeaveRoom())
                .setStyle(NotificationCompat.DecoratedCustomViewStyle())
                .build()
            startForeground(NOTIFICATION, notification)
        }
    }

    private fun pendingIntentLeaveRoom() = PendingIntent.getService(this, 0, Intent(this, RoomService::class.java).apply {
            action = Action.LEAVE_ROOM.name
        }, PendingIntent.FLAG_UPDATE_CURRENT)


    // use this method to update the Notification's UI
    private fun updateNotification() {
        setUpNotificationView()
        notificationManager.notify(NOTIFICATION, notificationBuilder?.build())

    }


    private fun setUpNotificationView() {
        try {
            mNotificationView.setTextViewText(R.id.room_channel_name, mChannelName)
            mExpandedNotificationView.setTextViewText(R.id.room_channel_name, mChannelName)
            val bitmap = Glide.with(applicationContext)
                .asBitmap()
                .load(mThumnailUrl)
                .transform(RoundedCorners(16))
                .error(R.drawable.turnip_bubble_logo)
                .placeholder(R.drawable.turnip_bubble_logo)
                .submit(36, 36)
                .get()
            mNotificationView.setImageViewBitmap(R.id.notification_icon,bitmap)
            mExpandedNotificationView.setImageViewBitmap(R.id.notification_icon,bitmap)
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
        fireRoomEvent(true, userCountUpdate = true)
        showNotification()
    }

    override fun onLeaveChannel(elapsed: Int) {
        Log.d(TAG, "onLeaveChannel: ")
        fireRoomEvent(false, userCountUpdate = true)
        killService()
    }

    override fun onUserOffline(uId: Int, reason: String) {
        Log.d(TAG, "onUserOffline: ")
        fireRoomEvent(true,  userCountUpdate = true)
    }

    override fun onUserJoined(uId: Int, elapsed: Int) {
        Log.d(TAG, "onUserJoined: ")
        fireRoomEvent(true, userCountUpdate = true)
    }

    override fun onAudioSpeakerStateChanged() {
        Log.d(TAG, "onAudioSpeakerStateChanged: ")
        fireRoomEvent(true, userCountUpdate = false)
    }

    override fun onUserMuteStateChanged(uid: Int, state: Int) {
        Log.d(TAG, "onUserMuteStateChanged: uid $uid state $state")
        fireRoomEvent(true,userCountUpdate = false)
    }

    override fun onSpeakerInfoChanged() {
        Log.d(TAG, "onSpeakerInfoChanged: ")
        fireRoomEvent(true,userCountUpdate = false)
    }

    private fun fireRoomEvent(isJoined : Boolean, userCountUpdate : Boolean) {
        Log.d(TAG, "fireRoomEvent: isJoined $isJoined userCountUpdate $userCountUpdate channelName $mChannelName micOn ${mRoomManager?.isMicEnabled()}" )
        RoomRxBus.publish(
            RoomEvent(
                mChannelKey,
                isJoined = isJoined,
                userCountUpdate = userCountUpdate,
                speakerOn = mRoomManager?.isSpeakerEnabled() ?: true,
                micOn = mRoomManager?.isMicEnabled() ?: true,
                channelName = mChannelName,
                channelThumbnail = mThumnailUrl,
                userAudioState = mRoomManager?.getAudioState() ?: mapOf(),
                userAudioVolume = mRoomManager?.getAudioVolume() ?: mapOf()
            )
        )
    }


}