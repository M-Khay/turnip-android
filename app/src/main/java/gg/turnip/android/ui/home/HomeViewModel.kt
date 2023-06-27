package gg.turnip.android.ui.home

import android.app.Activity
import android.app.Application
import android.content.Context
import android.media.MediaScannerConnection
import android.os.Environment
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.work.workDataOf
import com.example.turnip_media_creator.network.ResponseHandler
import com.rooms.network.remote.ApiClient
import com.rooms.network.remote.ApiConstant
import com.rooms.network.remote.data.FacebookAuthParam
import com.rooms.network.remote.data.GoogleAuthParam
import com.rooms.network.remote.data.MeResponse
import com.rooms.worker.FileDownloadWorker
import gg.turnip.android.network.data.EditFeatureResponse
import gg.turnip.android.network.data.SyncFCMTokenRequest
import gg.turnip.android.network.data.UserLocationFromIPResponse
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResponseHandlerWithLiveEvent
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.utils.LiveEvent
import gg.turnip.auth.util.UserUtil
import kotlinx.coroutines.*
import okhttp3.ResponseBody
import java.io.File
import java.io.FileOutputStream
import java.lang.Exception
import java.lang.Long
import kotlin.coroutines.CoroutineContext

class HomeViewModel(val app: Application) : AndroidViewModel(app) {

    private val repository = ApiClient(app)
    private val homeRepository = gg.turnip.android.network.ApiClient(app)
    private val coroutineContext: CoroutineContext get() = SupervisorJob() + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)
    private var _zapResponse: MutableLiveData<StatefulResult<EditFeatureResponse>> =
        MutableLiveData()
    val zapResponse: MutableLiveData<StatefulResult<EditFeatureResponse>> = _zapResponse
    val syncFirebaseToken: MutableLiveData<StatefulResult<ResponseBody>> = MutableLiveData()
    val _meResponse: MutableLiveData<StatefulResult<LiveEvent<MeResponse>>> = MutableLiveData()
    val meResponse: LiveData<StatefulResult<LiveEvent<MeResponse>>> get() = _meResponse
    var meDataSaved = MutableLiveData<Boolean?>()

//    val overlayFile =
//        app.filesDir.toString() + "Turnip"
    val outputFileName = "Turnip-Intro-Video-" + ".mp4"

    val outputFile =   File(app.filesDir, outputFileName)



    fun syncGoogleAccessToken(
        token: String,
        createAccountIfNotExist: Boolean = true,
        activity: Activity
    ) {
        scope.launch(ApiConstant.context) {
            StatefulResponseHandlerWithLiveEvent(_meResponse) {
                repository.googleAuth(GoogleAuthParam(token), createAccountIfNotExist)
            }.handleResponse(activity)
        }
    }

    fun syncFBAccessToken(
        token: String,
        createAccountIfNotExist: Boolean = true,
        activity: Activity
    ) {
        scope.launch(ApiConstant.context) {
            StatefulResponseHandlerWithLiveEvent(_meResponse) {
                repository.facebookAuth(FacebookAuthParam(token), createAccountIfNotExist)
            }.handleResponse(activity)
        }
    }

    fun syncFCMToken(fcmTokenRequest: SyncFCMTokenRequest, activity: Activity) {
        scope.launch(ApiConstant.context) {
            val data = StatefulResponseHandler(syncFirebaseToken) {
                homeRepository.syncFCMToken(fcmTokenRequest)
            }.handleResponse(activity)

        }
    }

    fun updateOnMeDataSaved(saved: Boolean) {
        meDataSaved.postValue(saved)

    }

    /*
    fun updateZapEnabled(activity: Activity) {
        scope.launch(ApiConstant.context) {
            StatefulResponseHandler(_zapResponse) {
                homeRepository.enabledFeature(EditFeatureRequest(true))
            }.handleResponse(activity)
        }
    }*/

    fun getMeData(accessToken: String, context: Context) {
        scope.launch(ApiConstant.context) {
            StatefulResponseHandlerWithLiveEvent(_meResponse) {
                repository.getMeData(accessToken, UserUtil.getUserCountry(context))
            }.handleResponse(context)
        }
    }

    fun downloadIntroVideo(context: Context, fileUrl: String) {

        scope.launch(ApiConstant.context) {
            fileUrl.let {
                gg.turnip.streamer.network.remote.ResponseHandler(
                    repository.downloadFile(
                        it.split("?")?.get(0)
                    )
                ).handleResponse(
                    context
                )?.let {
                    saveImageToDevice(context, it, "mp4")
                }
            }
        }
    }

    suspend fun saveImageToDevice(context: Context, body: ResponseBody, extension: String) {


        if (outputFile.exists()) {
            return
        }
        Log.d("FileDownloading", "$ started ${outputFile.path}")
        val inputStream = body.byteStream()
        val fileOut = FileOutputStream(outputFile)
        fileOut.use { output ->
            val buffer = ByteArray(4 * 1024)
            var read: Int
            while (inputStream.read(buffer).also { read = it } != -1) {
                output.write(buffer, 0, read)
            }
            output.flush()
        }
        Log.d("FileDownloading", "$ commpleted ${outputFile.toURI()}")

    }

    fun getDownloadedFile(): File {
        return outputFile

    }


}