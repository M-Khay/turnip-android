package com.rooms.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Build
import android.os.SystemClock
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleService
import com.bumptech.glide.Glide
import com.example.rooms_ui.R
import com.rooms.service.event.RoomEvent
import com.rooms.service.event.RoomRxBus
import com.turnip.rooms_api.RoomManager
import com.turnip.rooms_api.listener.RoomAPIListener

class RoomService : LifecycleService(), RoomAPIListener {

    private var notificationBuilder: NotificationCompat.Builder? = null
    private var mRoomManager: RoomManager? = null
    private lateinit var mChannelKey: String
    private lateinit var mChannelName: String
    private lateinit var mThumnailUrl: String

    companion object {
        const val TAG = "RoomService"
        private val NOTIFICATION = SystemClock.uptimeMillis().toInt()
        private val NOTIFICATION_CHANNEL_ID = "${NOTIFICATION}_${R.string.channel_name}"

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
                    mRoomManager?.joinChannel(
                        mChannelKey, data.getString(
                            AUTH_TOKEN, ""
                        ), data.getInt(UID, 0)
                    )
                }
            }
            Action.LEAVE_ROOM.name -> {
                mRoomManager?.leaveChannel()
            }
            Action.STOP_SERVICE.name -> {
                result = Service.START_NOT_STICKY
                stopSelf()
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
        notificationBuilder = NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
        val iconBitMap = Glide.with(this).asBitmap().load(mThumnailUrl).into(24,24).get()
        notificationBuilder?.let {
            val notification = it
                .setSmallIcon(R.drawable.ic_turnip_small)
                .setContentTitle(mChannelName)
                .setContentText("Tap to return to your room")
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setContentIntent(getPendingIntentForAction(Action.NOTIFICATION_ACTION))
                .setAutoCancel(false)
                .setOngoing(true)
                .setColor(ContextCompat.getColor(this, R.color.colorPrimary))
                .setLargeIcon(iconBitMap)
                .apply {
                    if (mRoomManager?.isChannelJoined() == true) {
                        addAction(
                            NotificationCompat.Action(
                                R.drawable.pause,
                                getString(R.string.leave),
                                getPendingIntentForAction(Action.LEAVE_ROOM)
                            )
                        )
                    } else {
                        addAction(
                            NotificationCompat.Action(
                                R.drawable.play,
                                getString(R.string.join),
                                getPendingIntentForAction(Action.JOIN_ROOM)
                            )
                        )
                    }
                }
                .addAction(
                    NotificationCompat.Action(
                        R.drawable.pause,
                        getString(R.string.kill),
                        getPendingIntentForAction(Action.STOP_SERVICE)
                    )
                )
                .build()

            with(NotificationManagerCompat.from(this)) {
                startForeground(NOTIFICATION, notification)
                notify(NOTIFICATION, notification)
            }
        }
    }

    private fun getPendingIntentForAction(actionType: Action) =
        PendingIntent.getService(this, 0, Intent(this, RoomService::class.java).apply {
            action = actionType.name
        }, PendingIntent.FLAG_UPDATE_CURRENT)

    override fun onChannelJoinSuccess(metadata: String) {
        Log.d(TAG, "onChannelJoinSuccess: ")
        showNotification()
        RoomRxBus.publish(
            RoomEvent(
                mChannelKey, true,
                userCountUpdate = true,
                speakerOn = mRoomManager!!.isSpeakerEnabled(),
                micOn = mRoomManager!!.isMicEnabled(),
                channelName = mChannelName,
                channelThumbnail = mThumnailUrl
            )
        )
    }

    override fun onLeaveChannel(elapsed: Int) {
        Log.d(TAG, "onLeaveChannel: ")
        showNotification()
        RoomRxBus.publish(
            RoomEvent(
                mChannelKey, false,
                userCountUpdate = true,
                speakerOn = mRoomManager!!.isSpeakerEnabled(),
                micOn = mRoomManager!!.isMicEnabled(),
                channelName = mChannelName,
                channelThumbnail = mThumnailUrl
            )
        )
    }

    override fun onUserOffline(uId: Int, reason: String) {
        Log.d(TAG, "onUserOffline: ")
        RoomRxBus.publish(
            RoomEvent(
                mChannelKey, true,
                userCountUpdate = true,
                speakerOn = mRoomManager!!.isSpeakerEnabled(),
                micOn = mRoomManager!!.isMicEnabled(),
                channelName = mChannelName,
                channelThumbnail = mThumnailUrl
            )
        )
    }

    override fun onUserJoined(uId: Int, elapsed: Int) {
        Log.d(TAG, "onUserJoined: ")
        RoomRxBus.publish(
            RoomEvent(
                mChannelKey, true,
                userCountUpdate = true,
                speakerOn = mRoomManager!!.isSpeakerEnabled(),
                micOn = mRoomManager!!.isMicEnabled(),
                channelName = mChannelName,
                channelThumbnail = mThumnailUrl
            )
        )
    }

    override fun onAudioSpeakerStateChanged() {
        Log.d(TAG, "onAudioSpeakerStateChanged: ")
        RoomRxBus.publish(
            RoomEvent(
                mChannelKey, true,
                userCountUpdate = false,
                speakerOn = mRoomManager!!.isSpeakerEnabled(),
                micOn = mRoomManager!!.isMicEnabled(),
                channelName = mChannelName,
                channelThumbnail = mThumnailUrl
            )
        )
    }


}