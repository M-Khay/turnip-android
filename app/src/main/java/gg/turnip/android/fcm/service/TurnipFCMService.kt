package gg.turnip.android.fcm.service

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.graphics.drawable.Icon
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.text.SpannableString
import android.util.Log
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationCompat.CATEGORY_MESSAGE
import androidx.core.app.NotificationCompat.MessagingStyle
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.Person
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.rooms.network.remote.ApiConstant
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.turnipstyle.util.RandomUtils
import gg.turnip.android.R
import gg.turnip.android.network.ApiClient
import gg.turnip.android.network.data.SyncFCMTokenRequest
import gg.turnip.android.ui.home.HomeActivity
import gg.turnip.android.util.Constants
import gg.turnip.android.util.Constants.INITIATED_AT
import gg.turnip.auth.util.AuthUtils
import gg.turnip.streamer.data.InAppAction
import gg.turnip.streamer.network.remote.ResponseHandler
import gg.turnip.streamer.utils.Constants.ACTION
import gg.turnip.streamer.utils.Constants.MESSAGE_ID
import gg.turnip.streamer.utils.Constants.TITLE
import gg.turnip.streamer.utils.Prefs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext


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
            applicationContext.contentResolver, Settings.Secure.ANDROID_ID
        )
        val syncFCMTokenRequest = SyncFCMTokenRequest(token, deviceID)
        scope.launch(ApiConstant.context) {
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

            val profileThumbnailUrl = message.data["profileThumbnailUrl"]
            Glide.with(applicationContext).asBitmap()
                .load(profileThumbnailUrl)
                .into(object : CustomTarget<Bitmap>() {
                    override fun onResourceReady(
                        resource: Bitmap,
                        transition: com.bumptech.glide.request.transition.Transition<in Bitmap>?
                    ) {
                        showNotification(message, resource)
                    }

                    override fun onLoadCleared(placeholder: Drawable?) {
                    }
                })


        } catch (e: Exception) {
            Log.e(TAG, "sendNotification: ${e.localizedMessage}", e)
        }


    }

    @SuppressLint("MissingPermission")
    private fun showNotification(message: RemoteMessage, resource: Bitmap) {
        val title = message.data["title"]
        val description = message.data["description"]
        val action = message.data["action"]
        val groupID = message.data["groupId"]
        val profileId = message.data["profileId"]
        val body = message.data["body"]
        val profileThumbnailUrl = message.data["profileThumbnailUrl"]
        val deeplink =
            if (action == InAppAction.FOLLOW_REQUEST.action) message.data["profileId"] else message.data["zapId"]
                ?: message.data["deepLink"] ?: message.data["profileId"] ?: ""
        val replyToMessageId = message.data["messageId"]
        val intent = PendingIntent.getActivity(
            applicationContext,
            0,
            getIntentForAction(deeplink, action, title, message.messageId),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        logPNReceived(title ?: "", action, message.messageId ?: "")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            //conversation style in messaging style notification
            val person: Person =
                Person.Builder()
                    .setIcon(IconCompat.createWithResource(this, R.drawable.ic_turnip_profile))
                    .setName(title)
                    .setKey(Math.random().toString())
                    .build()

            val person2: android.app.Person =
                android.app.Person.Builder()
                    .setIcon(Icon.createWithAdaptiveBitmap(resource))
                    .setName(title + Math.random().toString())
                    .setKey(Math.random().toString())
                    .build()

            val shortcut =
                ShortcutInfo.Builder(this, ZAP_SHORTCUT_ID)
                    .setLongLived(true)
                    .setPerson(person2)
                    .setShortLabel(title.toString())
                    .setIntent(
                        (Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("https://www.mysite.example.com/")
                        ))
                    )
                    .setIcon(Icon.createWithAdaptiveBitmap(resource))
                    .build()
            (applicationContext.getSystemService(Context.SHORTCUT_SERVICE) as ShortcutManager).pushDynamicShortcut(
                shortcut)


            val text = "Emoji Message 😁"
            val messageArrivalTime = System.currentTimeMillis()

            val textMessage = NotificationCompat.MessagingStyle.Message(
                "Text Message 😁",
                messageArrivalTime,
                person
            )

            val imageMessage =
                NotificationCompat.MessagingStyle.Message("Text in image message", messageArrivalTime, person).also {
                    val resourceId = R.drawable.ic_sticker_from_gallery // foo drawable res
                    val imageUri = Uri.Builder()
                        .scheme(ContentResolver.SCHEME_ANDROID_RESOURCE)
                        .authority(resources.getResourcePackageName(resourceId))
                        .appendPath(resources.getResourceTypeName(resourceId))
                        .appendPath(resources.getResourceEntryName(resourceId))
                        .build()
                    it.setData("image/", imageUri)
                }


            val notificationMessage: NotificationCompat.MessagingStyle.Message =
                NotificationCompat.MessagingStyle.Message(
                    description, System.currentTimeMillis(), person
                )

            val summaryNotification = NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle(title)
                // Set content text to support devices running API level < 24.
                .setContentText("content: $description")
                .setLargeIcon(resource)
                .setSmallIcon(R.drawable.ic_turnip_small)
                // Build summary info into InboxStyle template.
                .setStyle(NotificationCompat.InboxStyle()
                    .addLine("Alex Faarborg Check this out")
                    .setSummaryText("summary: $description"))
                // Specify which group this notification belongs to.
                .setGroup(action)
                // Set this notification as the summary for the group.
                .setGroupSummary(true)
                .build()


            val notificationBuilder: NotificationCompat.Builder =
                NotificationCompat.Builder(this, Math.random().toString())
                    .setSmallIcon(R.drawable.ic_turnip_small) // notification icon
                    .setLargeIcon(resource)
                    .setCategory(Notification.CATEGORY_MESSAGE)
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                    .setShortcutId(ZAP_SHORTCUT_ID)
                    .setGroup(action)
                    .setShowWhen(true)
                    .setContentTitle("display name")

            val chatMessageStyle: MessagingStyle = MessagingStyle(person)

            chatMessageStyle
                .setConversationTitle("Hello title")
                .addMessage(textMessage)
                .addMessage(imageMessage)
//                .setGroupConversation(true)
                .setBuilder(notificationBuilder)




            val notificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager;

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channelId = CHANNEL_ID
                val channel = NotificationChannel(
                    channelId, "Watch Party Notification", NotificationManager.IMPORTANCE_DEFAULT
                )
                notificationManager.createNotificationChannel(channel)
                notificationBuilder.setChannelId(channelId)
            }

            NotificationManagerCompat.from(this).apply {
                notify(System.currentTimeMillis().toInt(), notificationBuilder.build())
                notify(groupID.hashCode(),summaryNotification)
                notify(   System.currentTimeMillis().toInt(), summaryNotification)
            }

        }

    }

    private fun getIntentForAction(
        deeplink: String?, action: String?, title: String?, messageId: String?
    ): Intent {
        val intent = Intent(applicationContext, HomeActivity::class.java)
        if (action == InAppAction.OPEN_ROOM.action || action == InAppAction.OPEN_ZAP.action || action == InAppAction.OPEN_PROFILE.action || action == InAppAction.FOLLOW_REQUEST.action) {
            intent.apply {
                deeplink?.let {
                    data = Uri.parse(it)
                }
                setAction(Intent.ACTION_MAIN)
                addCategory(Intent.CATEGORY_LAUNCHER)
                putExtra(INITIATED_AT, "PN")
                putExtra(ACTION, action)
                putExtra(TITLE, title)
                putExtra(MESSAGE_ID, messageId)
            }
        }
        return intent
    }

    private fun logPNReceived(title: String, action: String?, messageId: String) {
        val deviceId = RandomUtils.getUniqueDeviceId(this)
        ZapEventTrackerHelper(applicationContext).trackPNReceive(action, title, messageId, deviceId)
    }

    companion object {
        val ZAP_SHORTCUT_ID : String = "ZAP_SHORTCUT_ID"
        const val TAG = "TurnipFCMService"
        const val CHANNEL_ID_WATCH_PARTY = "12233"
        const val CHANNEL_ID = "TURNIP_APP_NOTIFICATION"
    }

}
