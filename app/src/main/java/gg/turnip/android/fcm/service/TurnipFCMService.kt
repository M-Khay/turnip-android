package gg.turnip.android.fcm.service

import android.app.PendingIntent
import android.content.Intent
import android.provider.Settings
import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.rooms.network.remote.ApiConstant
import gg.turnip.android.network.ApiClient
import gg.turnip.android.network.data.SyncFCMTokenRequest
import gg.turnip.android.ui.home.HomeActivity
import gg.turnip.android.util.Constants
import gg.turnip.streamer.network.remote.ResponseHandler
import gg.turnip.auth.util.AuthUtils
import gg.turnip.streamer.utils.Prefs
import kotlinx.coroutines.*
import kotlin.coroutines.CoroutineContext
import android.app.NotificationManager

import android.content.Context

import android.media.RingtoneManager
import android.net.Uri
import androidx.core.app.NotificationCompat
import com.example.rooms_ui.R
import java.lang.Exception
import android.app.NotificationChannel

import android.os.Build
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.turnipstyle.util.RandomUtils
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.android.util.Constants.ATTRIBUTION_ROOM_LINK
import gg.turnip.android.util.Constants.INITIATED_AT
import gg.turnip.streamer.data.InAppAction
import gg.turnip.streamer.utils.Constants.ACTION
import gg.turnip.streamer.utils.Constants.MESSAGE_ID
import gg.turnip.streamer.utils.Constants.TITLE

class TurnipFCMService : FirebaseMessagingService() {

    private var repository: ApiClient? = null
    private val coroutineContext: CoroutineContext get() = Job() + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // send token to server if user is logged in
        if (Prefs.getString(Constants.FCM_TOKEN) != token && AuthUtils.isUserTokenPresent()) {
            sendRegistrationToServer(token)
        }
        Log.d(TAG, "onNewToken: $token")
    }

    private fun sendRegistrationToServer(token: String) {
        Log.d(TAG, "onNewToken Sending: $token")
        repository = ApiClient(baseContext)
        val deviceID = Settings.Secure.getString(
            applicationContext.contentResolver,
            Settings.Secure.ANDROID_ID
        )
        val syncFCMTokenRequest = SyncFCMTokenRequest(token, deviceID)
        scope.launch (ApiConstant.context) {
            val data = ResponseHandler(
                repository!!.syncFCMToken(syncFCMTokenRequest)
            ).handleResponse(baseContext)
            Log.d(TAG, "onNewToken Sent: $token")
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        Log.d(TAG, "onMessageReceived: ${message.data}")
        sendNotification(message)
        //super.onMessageReceived(message)
    }

    private fun sendNotification(message: RemoteMessage) {
        try {
            val title = message.data["title"]
            val body = message.data["description"]
            val action = message.data["action"]
            val deeplink =  if (action == InAppAction.FOLLOW_REQUEST.action) message.data["profileId"] else message.data["zapId"] ?: message.data["deepLink"] ?: message.data["profileId"] ?: ""
            val replyToMessageId = message.data["messageId"]

//            AnalyticsApiImpl.trackOnFirebase(applicationContext,Constants.TRACK_PN_RECEIVED, listOf(
//                Property(ATTRIBUTION_ROOM_LINK,deeplink ?: ""),
//                Property("reply", (!replyToMessageId.isNullOrEmpty()).toString()),
//            ))
            logPNReceived(title ?:"",action,message.messageId ?: "")

            val intent =  PendingIntent.getActivity(applicationContext, 0,
            getIntentForAction(deeplink, action,title,message.messageId),PendingIntent.FLAG_IMMUTABLE or  PendingIntent.FLAG_UPDATE_CURRENT)

        val defaultSoundUri: Uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val notificationBuilder: NotificationCompat.Builder = NotificationCompat.Builder(this,CHANNEL_ID_WATCH_PARTY )
            .setSmallIcon(R.drawable.ic_turnip_small)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setSound(defaultSoundUri)
            .setContentIntent(intent)

            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager;

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channelId = CHANNEL_ID
                val channel = NotificationChannel(
                    channelId,
                    "Watch Party Notification",
                    NotificationManager.IMPORTANCE_DEFAULT
                )
                notificationManager.createNotificationChannel(channel)
                notificationBuilder.setChannelId(channelId)
            }

            notificationManager.notify(System.currentTimeMillis().toInt() /* ID of notification */, notificationBuilder.build())

        } catch (e: Exception) {
            Log.e(TAG, "sendNotification: ${e.localizedMessage}", e)
        }


    }

    private fun getIntentForAction(
        deeplink: String?,
        action: String?,
        title: String?,
        messageId: String?
    ) : Intent {
        val intent = Intent(applicationContext, HomeActivity::class.java)
        if (action == InAppAction.OPEN_ROOM.action ||
            action == InAppAction.OPEN_ZAP.action ||
            action == InAppAction.OPEN_PROFILE.action ||
            action == InAppAction.FOLLOW_REQUEST.action) {
            intent.apply {
                deeplink?.let {
                    data = Uri.parse(it)
                }
                setAction(Intent.ACTION_MAIN)
                addCategory(Intent.CATEGORY_LAUNCHER)
                putExtra(INITIATED_AT,"PN")
                putExtra(ACTION,action)

                putExtra(TITLE,title)
                putExtra(MESSAGE_ID,messageId)
            }
        }
        return intent
    }

    private fun logPNReceived(title : String, action: String?, messageId: String) {
        val deviceId = RandomUtils.getUniqueDeviceId(this)
        ZapEventTrackerHelper(applicationContext).trackPNReceive(action,title,messageId,deviceId)
    }

    companion object {
        const val TAG = "TurnipFCMService"
        const val CHANNEL_ID_WATCH_PARTY = "12233"
        const val CHANNEL_ID = "WATCH_PARTY_NOTIFY"
    }

}
