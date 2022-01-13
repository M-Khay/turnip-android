package gg.turnip.android.fcm.service

import android.provider.Settings
import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.rooms.network.remote.ApiConstant
import gg.turnip.android.network.ApiClient
import gg.turnip.android.network.data.SyncFCMTokenRequest
import gg.turnip.android.util.Constants
import gg.turnip.streamer.network.remote.ResponseHandler
import gg.turnip.streamer.utils.AuthUtils
import gg.turnip.streamer.utils.Prefs
import kotlinx.coroutines.*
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
        super.onMessageReceived(message)
        Log.d(TAG, "onMessageReceived: ${message.data}")
    }


    companion object {
        const val TAG = "TurnipFCMService"
    }

}