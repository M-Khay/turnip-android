package gg.turnip.android

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ContentResolver
import android.content.Context
import android.database.Cursor
import android.os.Build
import android.provider.ContactsContract
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.lifecycle.*
import androidx.work.*
import com.example.rooms_ui.R
import gg.turnip.android.network.ApiClient
import gg.turnip.android.network.data.SyncUserContactRequest
import gg.turnip.android.network.data.TurnipContacts
import gg.turnip.streamer.network.remote.*
import kotlinx.coroutines.*
import okhttp3.ResponseBody

class ContactSyncWorker(
    val appContext: Context, params: WorkerParameters
) : CoroutineWorker(appContext, params), LifecycleOwner {

    private val notificationManager = appContext.getSystemService(NotificationManager::class.java)
    private val scope = CoroutineScope(coroutineContext)
    private val apiClient = ApiClient(appContext)
    var result: Deferred<Unit?>? = null
    val _contactList: MutableLiveData<StatefulResult<ResponseBody>> = MutableLiveData()
    val contactList: LiveData<StatefulResult<ResponseBody>> get() = _contactList
    private var finalWorkUpdate: Data? = null


    private val notificationBuilder =
        NotificationCompat.Builder(applicationContext, ContactSyncWorker.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_turnip_icon_rounded).setContentTitle("Syncing Contacts")
    private lateinit var lifecycleRegistry: LifecycleRegistry

    override suspend fun doWork(): Result {
        Log.d(TAG, "Syncing Contacts job started")
        createNotificationChannel()
        notificationBuilder.setContentTitle("Syncing Contacts")
        val notification = notificationBuilder.build()
        val foregroundInfo = ForegroundInfo(NOTIFICATION_ID, notification)
        setForeground(foregroundInfo)
        return getContactsAndSyncWithServer()
    }

    private suspend fun getContactsAndSyncWithServer(): Result {
        val nameList: ArrayList<TurnipContacts> = ArrayList()
        val cr: ContentResolver? = appContext.contentResolver
        val cur: Cursor? = cr?.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI, null, null, null, null
        )
        postUploadStatus(10)
        var result: ResponseBody? = null
        if ((cur?.count ?: 0) > 0) {
            while (cur != null && cur.moveToNext()) {
                try {
                    val idIndex = cur.getColumnIndex(ContactsContract.Contacts._ID)
                    val nameIndex = cur.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME)
                    val hasNumberIndex =
                        cur.getColumnIndex(ContactsContract.Contacts.HAS_PHONE_NUMBER)
                    val hasStarredIndex = cur.getColumnIndex(ContactsContract.Contacts.STARRED)
                    val normalizedNumberIndex =
                        cur.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NORMALIZED_NUMBER)
                    val numberIndex =
                        cur.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                    val userProfilePicIndex =
                        cur.getColumnIndex(ContactsContract.CommonDataKinds.Phone.PHOTO_THUMBNAIL_URI)
                    val userProfilePic =
                        cur.getString(userProfilePicIndex)
                    val id = cur.getString(idIndex)
                    val name = cur.getString(nameIndex)
                    var normalizedPhoneNo: String? = null
                    var phoneNo = ""
                    if (hasNumberIndex >= 0) {
                        normalizedPhoneNo = cur.getString(normalizedNumberIndex)
                        phoneNo = cur.getString(numberIndex)
                    }
                    val isStarred = cur.getInt(hasStarredIndex)
                    nameList.add(
                        TurnipContacts(
                            name, normalizedPhoneNo ?: phoneNo, isStarred == 1,userProfilePic.isNullOrEmpty().not()
                        )
                    )
                } catch (exception: Exception) {

                }
            }
            postUploadStatus(30)
            StatefulResponseHandler(_contactList) {
                apiClient.syncUserContacts(SyncUserContactRequest(nameList))
            }.handleResponse(appContext)
            Log.d(TAG, "result from api: ${result.toString()}")
            postUploadStatus(90)

        }
        cur?.close()
        return when (_contactList.value) {
            is Success<ResponseBody> -> {
                Result.success(workDataOf(ARG_PROGRESS to 100))
            }
            is Failed -> {
                Result.failure()
            }
            else -> {
                Result.failure()
            }
        }
//        return if (result != null) {
//            Result.success( workDataOf(ARG_PROGRESS to 200))
//        } else {
//            Result.failure()
//        }
    }


    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationChannel = notificationManager?.getNotificationChannel(
                CHANNEL_ID
            )
            if (notificationChannel == null) {
                notificationManager?.createNotificationChannel(
                    NotificationChannel(
                        CHANNEL_ID, TAG, NotificationManager.IMPORTANCE_LOW
                    )
                )
            }
        }
    }

    suspend fun postUploadStatus(completion: Int) {
        finalWorkUpdate = workDataOf(ARG_PROGRESS to completion)
        finalWorkUpdate?.let {
            setProgress(it)
        }
    }

    companion object {
        const val TAG = "ContactSyncWorker"
        const val NOTIFICATION_ID = 51
        const val CHANNEL_ID = "Contact Sync Job progress"
        const val ARG_PROGRESS = "Progress"
        const val WORK_ID = "work_"
        const val ARG_WORK_TYPE = "work_type"
        const val CONTACT_SYNC_FOR_RECOMMENDATION = "contact_sync_for_recommendation"

        fun buildRequest(tag: String): OneTimeWorkRequest {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            return OneTimeWorkRequest.Builder(ContactSyncWorker::class.java)
                .setConstraints(constraints)
                .addTag(tag)
                .build()

        }
    }

    override fun getLifecycle(): Lifecycle {
        return lifecycleRegistry
    }
}