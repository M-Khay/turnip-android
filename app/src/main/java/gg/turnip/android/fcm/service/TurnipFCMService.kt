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
import android.os.Environment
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
import androidx.core.net.toUri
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
import gg.turnip.streamer.data.InAppAction
import gg.turnip.streamer.network.remote.ResponseHandler
import gg.turnip.streamer.utils.Constants.ACTION
import gg.turnip.streamer.utils.Constants.MESSAGE_ID
import gg.turnip.streamer.utils.Constants.TITLE
import gg.turnip.streamer.utils.Prefs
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

            var primaryImageDownload: Deferred<Bitmap?>? = null
            var profileImageDownload: Deferred<Bitmap?>? = null
            val profileThumbnailUrl = message.data["profileThumbnailUrl"]
            val primaryAttachmentUrl = message.data["primaryAttachmentUrl"]

            scope.launch {
                profileImageDownload = async {
                    profileThumbnailUrl?.let {
                        downloadProfileImage(profileThumbnailUrl)
                    }
                }
                primaryImageDownload = async {
                    primaryAttachmentUrl?.let {
                        downloadPrimaryAttachment(it)
                    }
                }
                primaryImageDownload?.await()
                profileImageDownload?.await()
                val profileImageBitmap: Bitmap? = profileImageDownload?.getCompleted()
                val primaryAttachmentBitmap: Bitmap? = primaryImageDownload?.getCompleted()
                showNotification(message, profileImageBitmap, primaryAttachmentBitmap)
                primaryImageDownload = null
                profileImageDownload = null

            }


        } catch (e: Exception) {
            Log.e(TAG, "sendNotification: ${e.localizedMessage}", e)
        }


    }

    suspend fun downloadProfileImage(profileThumbnailUrl: String): Bitmap? {
        val futureTarget: FutureTarget<Bitmap> = Glide.with(this)
            .asBitmap()
            .load(profileThumbnailUrl)
            .submit()
        val bitmap =  futureTarget.get()

        val size = Math.max(bitmap.width,bitmap.height)
        val resizedBitmap =  Bitmap.createScaledBitmap(bitmap, size, size, true);
        val roundedBitmapDrawable: RoundedBitmapDrawable = RoundedBitmapDrawableFactory.create(resources, resizedBitmap)
        return roundedBitmapDrawable.bitmap
//        val output = Bitmap.createBitmap(
//            bitmap.width,
//            bitmap.height, Bitmap.Config.ARGB_8888
//        )
//        val canvas = Canvas(output)
//
//        val color = -0xbdbdbe
//        val paint = Paint()
//        val rect = Rect(0, 0, bitmap.getWidth(), bitmap.getHeight())
//
//        paint.setAntiAlias(true)
//        canvas.drawARGB(0, 0, 0, 0)
//        paint.setColor(color)
//        // canvas.drawRoundRect(rectF, roundPx, roundPx, paint);
//        // canvas.drawRoundRect(rectF, roundPx, roundPx, paint);
//        canvas.drawCircle(
//            (bitmap.getWidth() / 3).toFloat(), (bitmap.getHeight() / 2).toFloat(),
//            (bitmap.getWidth() / 3).toFloat(), paint
//        )
//        paint.setXfermode(PorterDuffXfermode(PorterDuff.Mode.SRC_IN))
//        canvas.drawBitmap(bitmap, rect, rect, paint)
//        //Bitmap _bmp = Bitmap.createScaledBitmap(output, 60, 60, false);
//        //return _bmp;
//        //Bitmap _bmp = Bitmap.createScaledBitmap(output, 60, 60, false);
//        //return _bmp;
//        return output
//        return futureTarget.get()
//        Log.d(TAG, " PROFILE IMAGE THREAD : SLEEPING")
//        Thread.sleep(10000)
//        Log.d(TAG, "PROFILE IMAGE THREAD : AWAKE ")
        /* Glide.with(applicationContext).asBitmap()
             .load(profileThumbnailUrl)
             .into(object : CustomTarget<Bitmap>() {
                 override fun onResourceReady(
                     resource: Bitmap,
                     transition: com.bumptech.glide.request.transition.Transition<in Bitmap>?
                 ) {
                     profileImageBitmap = resource
                     Log.d(TAG, " PROFILE IMAGE THREAD : SLEEPING")
                     Thread.sleep(10000)
                     Log.d(TAG, "PROFILE IMAGE THREAD : AWAKE ")
                 }

                 override fun onLoadCleared(placeholder: Drawable?) {
                 }
             })
 */
    }

    suspend fun downloadPrimaryAttachment(primaryAttachmentUrl: String): Bitmap {

        val futureTarget: FutureTarget<Bitmap> = Glide.with(this)
            .asBitmap()
            .load(primaryAttachmentUrl)
            .submit()
        return futureTarget.get()
//        primaryAttachmentBitmap?.let {
//            saveBitmapToInternalStorage(this@TurnipFCMService, it)
//        }

    }

    private fun resize(image: Bitmap, maxWidth: Int, maxHeight: Int): Bitmap? {
        var image = image
        return if (maxHeight > 0 && maxWidth > 0) {
            val width = image.width
            val height = image.height
            val ratioBitmap = width.toFloat() / height.toFloat()
            val ratioMax = maxWidth.toFloat() / maxHeight.toFloat()
            var finalWidth = maxWidth
            var finalHeight = maxHeight
            if (ratioMax > ratioBitmap) {
                finalWidth = (maxHeight.toFloat() * ratioBitmap).toInt()
            } else {
                finalHeight = (maxWidth.toFloat() / ratioBitmap).toInt()
            }
            image = Bitmap.createScaledBitmap(image, finalWidth, finalHeight, true)
            image
        } else {
            image
        }
    }

    private fun getImageUri(inContext: Context?, inImage: Bitmap): File {

//        val tempFile = File(this.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "temp.png")
        val tempFile = File.createTempFile( System.currentTimeMillis().toString(), ".png")
        val bytes = ByteArrayOutputStream()
        inImage.compress(Bitmap.CompressFormat.PNG, 100, bytes)
        val bitmapData = bytes.toByteArray()
        val fileOutPut = FileOutputStream(tempFile)
        fileOutPut.write(bitmapData)
        fileOutPut.flush()
        fileOutPut.close()
        return tempFile
    }

//    fun getImageUri(inContext: Context?, inImage: Bitmap): Uri? {
//        val bytes = ByteArrayOutputStream()
//        inImage.compress(Bitmap.CompressFormat.JPEG, 100, bytes)
//        val path = MediaStore.Images.Media.insertImage(
//            this@TurnipFCMService.getContentResolver(),
//            inImage,
//            UUID.randomUUID().toString() + ".png",
//            "drawing"
//        )
//        return Uri.parse(path)
//    }

    /*   private fun saveBitmapToInternalStorage(context: Context, bitmap: Bitmap): File {
           primaryAttachmentFileName = "${UUID.randomUUID()}.jpg"
           context.openFileOutput(primaryAttachmentFileName, Context.MODE_PRIVATE).use { fos ->
               bitmap.compress(Bitmap.CompressFormat.JPEG, 80, fos)
               fos.flush()
               fos.close()
           }
           return File(context.filesDir, primaryAttachmentFileName)
       }*/

    @SuppressLint("MissingPermission")
    private fun showNotification(
        message: RemoteMessage,
        profileImageBitmap: Bitmap?,
        primaryAttachmentBitmap: Bitmap?
    ) {
        Log.d(TAG, " showing notification")

        val title = message.data["title"]
        val description = message.data["description"]
        val action = message.data["action"]
        val groupID = message.data["groupId"]
        val profileId = message.data["profileId"]
        val body = message.data["body"]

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

        Log.d(TurnipFCMService.TAG, "groupId : $groupID")
        logPNReceived(title ?: "", action, message.messageId ?: "")
//      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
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

        var textMessage : NotificationCompat.MessagingStyle.Message? = null
        textMessage = NotificationCompat.MessagingStyle.Message(
            description,
            messageArrivalTime,
            person
        )
        val   fiel = getImageUri(this,primaryAttachmentBitmap!!)
        val fileUri = FileProvider.getUriForFile(this,"gg.turnip.android.fileprovider",fiel)
        var imageMessage:
                NotificationCompat.MessagingStyle.Message? = null

        primaryAttachmentBitmap.let {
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
            .setContentTitle(title)
            // Set content text to support devices running API level < 24.
            .setContentText("content: $description")
            .setLargeIcon(profileImageBitmap)
            .setSmallIcon(R.drawable.ic_turnip_small)
            // Build summary info into InboxStyle template.
            .setStyle(
                NotificationCompat.InboxStyle()
//                    .addLine(title)
//                    .setSummaryText("Heelo")
            )
            // Specify which group this notification belongs to.
            .setGroup(groupID)
            // Set this notification as the summary for the group.
            .setGroupSummary(true)

            .build()


        val chatMessageStyle: MessagingStyle = MessagingStyle(person)

        chatMessageStyle
//            .setConversationTitle("Hello title")
            .addMessage(textMessage)
            .addMessage(imageMessage)
//            .setGroupConversation(true)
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
            notify(System.currentTimeMillis().toInt(), notificationBuilder.build())
            notify(groupID.hashCode(), summaryNotification)
        }

        textMessage = null
        imageMessage = null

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
        val ZAP_SHORTCUT_ID: String = "ZAP_SHORTCUT_ID"
        const val TAG = "TurnipFCMService"
        const val CHANNEL_ID_WATCH_PARTY = "12233"
        const val CHANNEL_ID = "TURNIP_APP_NOTIFICATION"
    }

}
