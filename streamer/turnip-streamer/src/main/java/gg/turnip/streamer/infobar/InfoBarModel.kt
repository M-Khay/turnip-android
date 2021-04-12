package gg.turnip.streamer.infobar

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Environment
import androidx.core.net.toUri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.remote.ApiClient
import gg.turnip.streamer.network.remote.ResponseHandler
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Prefs
import okhttp3.ResponseBody
import java.io.File
import java.io.FileOutputStream
import java.net.URI

class InfoBarModel(val apiClient: ApiClient, val context: Context) {
    companion object {
        enum class DownloadState {
            DOWNLOADING,
            DOWNLOAD_SUCCESS,
            DOWNLOAD_FAILURE
        }

    }

    var isCustomOverlay: Boolean = false
    var overlayUrl: String? = null

    val overlayFile =
        File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "turnip_overlay.png")
    private val _overlayDownloadState =
        MutableLiveData<DownloadState>(DownloadState.DOWNLOAD_SUCCESS)
    private val _uploadInProgress = MutableLiveData<Boolean>(false)

    val overlayDownloadState: LiveData<DownloadState>
        get() = _overlayDownloadState
    val uploadInProgress: LiveData<Boolean>
        get() = _uploadInProgress

    suspend fun downloadOverlay() {
        overlayUrl?.let {
            try {
                _overlayDownloadState.postValue(DownloadState.DOWNLOADING)
                ResponseHandler(apiClient.downloadOverlay(it)).handleResponse(context)?.let {
                    writeOverlayToDisc(it)
                } ?: _overlayDownloadState.postValue(DownloadState.DOWNLOAD_FAILURE)
                //TODO: show user that download failed
            }catch (e: java.lang.Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : Download Overlaay $overlayUrl")
            }
        }
    }

//    fun setCustomOverlayUri() {
//        if (isCustomOverlay) {
//            Prefs.putString(Constants.CUSTOM_BANNER_URI, overlayFile.toURI().toString())
//        }
//    }

    fun deleteCustomOverlayUri() {
        if (isCustomOverlay) {
            Prefs.putString(Constants.CUSTOM_BANNER_URI, "")
        }
    }

    private fun writeOverlayToDisc(body: ResponseBody) {
//        clearOverlay()
        if (overlayFile.exists()) {
            overlayFile.delete()
        }
        val inputStream = body.byteStream()
        val fileOut = FileOutputStream(overlayFile)
        fileOut.use { output ->
            val buffer = ByteArray(4 * 1024)
            var read: Int
            while (inputStream.read(buffer).also { read = it } != -1) {
                output.write(buffer, 0, read)
            }
            output.flush()
        }
        Prefs.putString(Constants.CUSTOM_BANNER_URI, overlayFile.toUri().toString())

        _overlayDownloadState.postValue(DownloadState.DOWNLOAD_SUCCESS)
    }

     fun writeOverlayToDisc(overlay: Bitmap): File? {
        var file: File? = null
//        clearOverlay()
         if (overlayFile.exists()) {
             overlayFile.delete()
         }
        file = try {
            val fileOut = FileOutputStream(overlayFile)
            overlay.compress(Bitmap.CompressFormat.PNG, 100, fileOut)
            fileOut.flush()
            fileOut.close()
            overlayFile
        } catch (e: Exception) {
            TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                ?.logException(e)
            null
        }
//         Prefs.putString(Constants.CUSTOM_BANNER_URI, file?.toUri().toString())

         return file
    }
//
//    /**
//     * Removes the Overlay stored on the device
//     */
//    fun clearOverlay() {
//        if (overlayFile.exists()) {
//            overlayFile.delete()
//            Prefs.putString(Constants.CUSTOM_BANNER_URI, "")
//        }
//    }

    /**
     * Returns the URI mapping to Overlay stored in Apps internal Storage
     * If not found it returns null
     */
    fun getOverlayURI(): URI? = if (overlayFile.exists()) overlayFile.toURI() else null

    private fun readOverlayFromDisc(): Bitmap? {
        var bitmap: Bitmap? = null
        if (overlayFile.exists()) {
            bitmap = BitmapFactory.decodeFile(overlayFile.path)
        }
        return bitmap
    }

    suspend fun uploadOverlay(url: String, bitmap: Bitmap) {
        _uploadInProgress.postValue(true)
        writeOverlayToDisc(bitmap)?.let {
            try {
                ResponseHandler(apiClient.uploadImage(url, it)).handleResponse(context)?.let {
                    //TODO: upload successfull
                    overlayUrl = url
                }
            } catch (e: java.lang.Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : Upload Image $url")
            }
        }
        _uploadInProgress.postValue(false)
    }
}