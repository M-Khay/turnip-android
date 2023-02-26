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
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import com.example.rooms_ui.R
import com.rooms.worker.ImageAssetDownloadWorker
import gg.turnip.android.network.ApiClient
import gg.turnip.android.network.data.SyncUserContactRequest
import gg.turnip.android.network.data.TurnipContacts
import kotlinx.coroutines.*

class ContactSyncWorker(val appContext: Context,
                        params: WorkerParameters): CoroutineWorker(appContext, params) {

    private val notificationManager = appContext.getSystemService(NotificationManager::class.java)
    private val scope = CoroutineScope(coroutineContext)
    private  val apiClient = ApiClient(appContext)
    var result : Deferred<Unit?>? = null

    private val notificationBuilder = NotificationCompat.Builder(applicationContext, ContactSyncWorker.CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_turnip_icon_rounded)
        .setContentTitle("Syncing Contacts")
    
    override suspend fun doWork(): Result {
        Log.d(TAG, "Syncing Contacts job started")
        createNotificationChannel()
        notificationBuilder.setContentTitle("Syncing Contacts")
        val notification = notificationBuilder.build()
        val foregroundInfo = ForegroundInfo(NOTIFICATION_ID, notification)
        setForeground(foregroundInfo)
        withContext(Dispatchers.IO){
            getContactsAndSyncWithServer()
        }
        return Result.success()
    }

    private suspend fun getContactsAndSyncWithServer() {
        val nameList: ArrayList<TurnipContacts> = ArrayList()
        val cr: ContentResolver? = appContext.contentResolver
        val cur: Cursor? = cr?.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            null, null, null, null
        )
        if (cur?.count ?: 0 > 0) {
            while (cur != null && cur.moveToNext()) {
                val idIndex = cur.getColumnIndex(ContactsContract.Contacts._ID)
                val nameIndex = cur.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME)
                val hasNumberIndex =
                    cur.getColumnIndex(ContactsContract.Contacts.HAS_PHONE_NUMBER)
                val hasStarredIndex =
                    cur.getColumnIndex(ContactsContract.Contacts.STARRED)
                val numberIndex =
                    cur.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NORMALIZED_NUMBER)
                val hasEmailIndex = cur.getColumnIndex(ContactsContract.CommonDataKinds.Email.ADDRESS)
                if (idIndex >= 0 && nameIndex >= 0) {
                    val id = cur.getString(idIndex)
                    val name = cur!!.getString(nameIndex)
                    val email = cur!!.getString(hasEmailIndex)
                    if (cur.getInt(hasNumberIndex) > 0) {
                        val pCur = cr.query(
                            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                            null,
                            ContactsContract.CommonDataKinds.Phone.CONTACT_ID + " = ?",
                            arrayOf(id),
                            null
                        )
                        while (pCur!!.moveToNext()) {
                            val phoneNo = pCur.getString(
                                numberIndex
                            )
                            nameList.add(TurnipContacts(name, phoneNo,false))

                        }
                        pCur.close()
                    }
                }
            }
        }

        if (cur != null) {
            cur.close();
        }
        Log.d("retrivedContact", "${nameList}")
        nameList
        apiClient.syncUserContacts(SyncUserContactRequest(nameList))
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
}