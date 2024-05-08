package gg.turnip.android.fcm.service

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationCompat.MessagingStyle
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.Person
import androidx.core.content.FileProvider
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import androidx.core.graphics.drawable.RoundedBitmapDrawable
import androidx.core.graphics.drawable.RoundedBitmapDrawableFactory
import com.appsflyer.AppsFlyerLib
import com.bumptech.glide.Glide
import com.bumptech.glide.request.FutureTarget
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
import gg.turnip.auth.util.Prefs
import gg.turnip.streamer.data.InAppAction
import gg.turnip.streamer.network.remote.ResponseHandler
import gg.turnip.streamer.utils.Constants.ACTION
import gg.turnip.streamer.utils.Constants.ANALYTICS
import gg.turnip.streamer.utils.Constants.DESCRIPTION
import gg.turnip.streamer.utils.Constants.MESSAGE_ID
import gg.turnip.streamer.utils.Constants.TITLE
import kotlinx.coroutines.*
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.*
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
        AppsFlyerLib.getInstance().updateServerUninstallToken(applicationContext, token);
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
            try {
                val data = ResponseHandler(
                    repository!!.syncFCMToken(syncFCMTokenRequest)
                ).handleResponse(baseContext)
                Log.d(TAG, "onNewToken Sent: $token")
            } catch (exception: Exception) {
                Log.d(TAG, "onNewToken sending exception occur: ${exception.message}")
            }

        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        Log.d(TAG, "onMessageReceived: ${message.data}")
        sendNotification(message)
        //super.onMessageReceived(message)
    }

    @Synchronized
    private fun sendNotification(message: RemoteMessage) {
        try {
            runBlocking {
                var primaryImageDownload: Deferred<Bitmap?>? = null
                var profileImageDownload: Deferred<Bitmap?>? = null
                val profileThumbnailUrl = message.data["profileThumbnailUrl"]
                val primaryAttachmentUrl = message.data["primaryAttachmentUrl"]

                primaryImageDownload = async {
                    primaryAttachmentUrl?.let {
                        downloadPrimaryAttachment(it)
                    }
                }
                profileImageDownload = async {
                    profileThumbnailUrl?.let {
                        downloadProfileImage(it)
                    }
                }
                primaryImageDownload?.await()
                profileImageDownload?.await()
                val profileImageBitmap: Bitmap? = profileImageDownload?.getCompleted()
                val primaryAttachmentBitmap: Bitmap? = primaryImageDownload?.getCompleted()
                val showNotificationResult = async {
                    showNotification(message, profileImageBitmap, primaryAttachmentBitmap)
                }
                primaryImageDownload = null
                profileImageDownload = null
                showNotificationResult.await()
            }
        } catch (e: Exception) {
            Log.e(TAG, "sendNotification: ${e.localizedMessage}", e)
        }
    }

    @Synchronized
    fun downloadProfileImage(profileThumbnailUrl: String): Bitmap? {
        try {
            val futureTarget: FutureTarget<Bitmap> = Glide.with(this)
                .asBitmap()
                .load(profileThumbnailUrl)
                .submit()

            val bitmap = futureTarget.get()
            val size = Math.max(bitmap.width, bitmap.height)
            val resizedBitmap = Bitmap.createScaledBitmap(bitmap, size, size, true);
            val roundedBitmapDrawable: RoundedBitmapDrawable =
                RoundedBitmapDrawableFactory.create(resources, resizedBitmap)
            return roundedBitmapDrawable.bitmap
        } catch (exception: Exception) {
            return null

        }
    }

    @Synchronized
    fun downloadPrimaryAttachment(primaryAttachmentUrl: String): Bitmap? {
        try {
            val futureTarget: FutureTarget<Bitmap> = Glide.with(this)
                .asBitmap()
                .load(primaryAttachmentUrl)
                .submit()
            return futureTarget.get()
        } catch (exception: Exception) {
            return null

        }
    }

    @Synchronized
    private fun saveDownloadedImageToTempFile(inContext: Context?, inImage: Bitmap): File {
        val tempFile = File.createTempFile(System.currentTimeMillis().toString(), ".png")
        val bytes = ByteArrayOutputStream()
        inImage.compress(Bitmap.CompressFormat.PNG, 100, bytes)
        val bitmapData = bytes.toByteArray()
        val fileOutPut = FileOutputStream(tempFile)
        fileOutPut.write(bitmapData)
        fileOutPut.flush()
        fileOutPut.close()
        return tempFile
    }

    @SuppressLint("MissingPermission")
    @Synchronized
    private fun showNotification(
        message: RemoteMessage,
        profileImageBitmap: Bitmap?,
        primaryAttachmentBitmap: Bitmap?
    ) {
        val title = message.data["title"]
        val description = message.data["description"]
        val action = message.data["action"]
        val groupID = message.data["groupId"]
        val analytics = message.data["analytics"]

        val notificationId = kotlin.random.Random.nextInt()
        val deeplink =
            if (action == InAppAction.FOLLOW_REQUEST.action) message.data["profileId"] else message.data["zapId"]
                ?: message.data["deepLink"] ?: message.data["profileId"] ?: ""
        val replyToMessageId = message.data["messageId"]

        val intent = PendingIntent.getActivity(
            applicationContext,
            notificationId,
            getIntentForAction(deeplink, action, title, message.messageId, description, analytics),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        logPNReceived(title ?: "_", action, message.messageId ?: "", description, analytics)
        val person: Person =
            Person.Builder()
                .setIcon(profileImageBitmap?.let { IconCompat.createWithAdaptiveBitmap(it) })
                .setName(title)
                .setKey(Math.random().toString())
                .build()
        val shortcut =
            ShortcutInfoCompat.Builder(this, ZAP_SHORTCUT_ID)
                .setLongLived(true)
                .setPerson(person)
                .setShortLabel(title.toString())
                .setIntent(
                    (Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://www.turnip.com/")
                    ))
                )
                .setIcon(profileImageBitmap?.let { IconCompat.createWithAdaptiveBitmap(it) })
                .build()
        ShortcutManagerCompat.pushDynamicShortcut(this, shortcut)

        val messageArrivalTime = System.currentTimeMillis()

        var textMessage: NotificationCompat.MessagingStyle.Message? = null
        textMessage = NotificationCompat.MessagingStyle.Message(
            description,
            messageArrivalTime,
            person
        )
        var imageMessage:
                NotificationCompat.MessagingStyle.Message? = null

        primaryAttachmentBitmap?.let {
            val file = saveDownloadedImageToTempFile(this, primaryAttachmentBitmap)
            val fileUri = FileProvider.getUriForFile(this, "gg.turnip.android.fileprovider", file)


            imageMessage =
                NotificationCompat.MessagingStyle.Message(
                    description,
                    messageArrivalTime,
                    person
                ).also {
                    it.setData("image/", fileUri)
                }
        }


        val notificationBuilder: NotificationCompat.Builder =
            NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_turnip_small) // notification icon
                .setLargeIcon(profileImageBitmap)
                .setCategory(Notification.CATEGORY_MESSAGE)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setShortcutId(ZAP_SHORTCUT_ID)
                .setGroup(groupID)
                .setShowWhen(true)
                .setAutoCancel(true)
                .setContentIntent(intent)
                .setContentTitle("display name")

        val summaryNotification = NotificationCompat.Builder(this, CHANNEL_ID)
//            .setContentTitle(title)
            // Set content text to support devices running API level < 24.
//            .setContentText("content: $description")
            .setLargeIcon(profileImageBitmap)
            .setSmallIcon(R.drawable.ic_turnip_small)
            .setStyle(
                NotificationCompat.InboxStyle()
//                    .addLine(title)
//                    .setSummaryText("")
            )
            .setGroup(groupID)
            .setGroupSummary(true)
            .build()


        val chatMessageStyle: MessagingStyle = MessagingStyle(person)
        chatMessageStyle
//            .setConversationTitle("Hello title")
            .addMessage(textMessage)
            .addMessage(imageMessage)
            .setGroupConversation(false)
            .setBuilder(notificationBuilder)


        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelId = CHANNEL_ID
            val channel = NotificationChannel(
                channelId, "Watch Party Notification", NotificationManager.IMPORTANCE_DEFAULT
            )
            notificationManager.createNotificationChannel(channel)
            notificationBuilder.setChannelId(channelId)
        }

        NotificationManagerCompat.from(this).apply {
            notify(notificationId, notificationBuilder.build())
            //notify(groupID.hashCode(), summaryNotification)
        }

        textMessage = null
        imageMessage = null

    }

    private fun getIntentForAction(
        deeplink: String?, action: String?, title: String?, messageId: String?, description: String?,
        analytics: String?
    ): Intent {
        val intent = Intent(applicationContext, HomeActivity::class.java)
        if (true || action == InAppAction.OPEN_ROOM.action || action == InAppAction.OPEN_ZAP.action || action == InAppAction.OPEN_PROFILE.action || action == InAppAction.FOLLOW_REQUEST.action) {
            intent.apply {
                deeplink?.let {
                    data = Uri.parse(it)
                }
                setAction(Intent.ACTION_MAIN)
                addCategory(Intent.CATEGORY_LAUNCHER)
                putExtra(INITIATED_AT, "PN")
                putExtra(ACTION, action ?: deeplink)
                putExtra(TITLE, title)
                putExtra(DESCRIPTION, description)
                putExtra(MESSAGE_ID, messageId)
                putExtra(ANALYTICS, analytics)
            }
        }
        return intent
    }

    private fun logPNReceived(
        title: String,
        action: String?,
        messageId: String,
        description: String?,
        analytics: String?
    ) {
        val deviceId = RandomUtils.getUniqueDeviceId(this)
        ZapEventTrackerHelper(applicationContext).trackPNReceive(
            action,
            title,
            messageId,
            deviceId,
            description,
            analytics
        )
    }

    companion object {
        val ZAP_SHORTCUT_ID: String = "ZAP_SHORTCUT_ID"
        const val TAG = "TurnipFCMService"
        const val CHANNEL_ID_WATCH_PARTY = "12233"
        const val CHANNEL_ID = "TURNIP_APP_NOTIFICATION"
    }

}
