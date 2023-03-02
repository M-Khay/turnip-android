package gg.turnip.android

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ContentResolver
import android.content.Context
import android.database.Cursor
import android.os.Build
import android.provider.ContactsContract
import android.util.Log
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.lifecycle.*
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import com.example.rooms_ui.R
import com.rooms.network.remote.data.MeResponse
import com.rooms.worker.ImageAssetDownloadWorker
import gg.turnip.android.network.ApiClient
import gg.turnip.android.network.data.SyncUserContactRequest
import gg.turnip.android.network.data.TurnipContacts
import gg.turnip.streamer.network.remote.ResponseHandler
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResponseHandlerWithLiveEvent
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.utils.LiveEvent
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
        withContext(Dispatchers.IO) {
            getContactsAndSyncWithServer()
        }
        wireObserver()
        return Result.success()
    }

    private fun wireObserver() {

    }

    private suspend fun getContactsAndSyncWithServer() {
        val nameList: ArrayList<TurnipContacts> = ArrayList()
        val cr: ContentResolver? = appContext.contentResolver
        val cur: Cursor? = cr?.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI, null, null, null, null
        )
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
                            name, normalizedPhoneNo ?: phoneNo, isStarred == 1
                        )
                    )
                } catch (exception: Exception) {
//                    withContext(Dispatchers.Main) {
//                        Toast.makeText(
//                            appContext,
//                            "Error fetching contact ${exception.message}",
//                            Toast.LENGTH_SHORT
//                        ).show()
//                    }
                }
            }
            nameList
            withContext(Dispatchers.Main) {
                Toast.makeText(
                    appContext, "Fetched ${nameList.size}", Toast.LENGTH_SHORT
                ).show()
            }

           val result =  ResponseHandler(apiClient.syncUserContacts(SyncUserContactRequest(nameList)))
                .handleResponse(appContext)

            withContext(Dispatchers.Main) {
                Toast.makeText(
                    appContext, "result ${   result.toString()}", Toast.LENGTH_LONG
                ).show()
            }

        }
        cur?.close()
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


    companion object {
        const val TAG = "ContactSyncWorker"
        const val NOTIFICATION_ID = 51
        const val CHANNEL_ID = "Contact Sync Job progress"
        const val ARG_PROGRESS = "Progress"
        const val ARG_WORK_TYPE = "work_type"
    }

    override fun getLifecycle(): Lifecycle {
        return lifecycleRegistry
    }
}