package gg.turnip.streamer.infobar

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Environment
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import gg.turnip.streamer.network.remote.ApiClient
import gg.turnip.streamer.network.remote.ResponseHandler
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Prefs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.RequestBody
import okhttp3.ResponseBody
import java.io.File
import java.io.FileOutputStream
import java.net.URI

class InfoBarModel(val apiClient: ApiClient, val context: Context) {
    var isCustomOverlay: Boolean = false
    var overlayUrl: String? = null

    private val overlayFile =
        File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "turnip_overlay.png")
    private val _downloadInProgress = MutableLiveData<Boolean>(false)
    private val _uploadInProgress = MutableLiveData<Boolean>(false)

    val downloadInProgress: LiveData<Boolean>
        get() = _downloadInProgress
    val uploadInProgress: LiveData<Boolean>
        get() = _uploadInProgress

    suspend fun downloadOverlay() {
        overlayUrl?.let {
            _downloadInProgress.postValue(true)
            ResponseHandler(apiClient.downloadOverlay(it)).handleResponse(context)?.let {
                writeOverlayToDisc(it)
            } ?: _downloadInProgress.postValue(false)
            //TODO: show user that download failed
        }
    }
    fun setCustomOverlayUri() {
        if (isCustomOverlay) {
            Prefs.putString(Constants.CUSTOM_BANNER_URI, overlayFile.toURI().toString())
        }
    }

    private fun writeOverlayToDisc(body: ResponseBody) {
        clearOverlay()
        val inputStream = body.byteStream()
        val fileOut = FileOutputStream(overlayFile)
        fileOut.use {
            output ->
            val buffer = ByteArray(4 *1024)
            var read: Int
            while (inputStream.read(buffer).also { read = it } != -1) {
                output.write(buffer, 0, read)
            }
            output.flush()
        }
        _downloadInProgress.postValue(false)
    }

    fun writeOverlayToDisc(overlay: Bitmap): File? {
        var file: File? = null
        clearOverlay()

        file = try {
            val fileOut = FileOutputStream(overlayFile)
            overlay.compress(Bitmap.CompressFormat.PNG, 100, fileOut)
            fileOut.flush()
            fileOut.close()
            overlayFile
        } catch (e: Exception) {
            null
        }
        return file
    }

    /**
     * Removes the Overlay stored on the device
     */
    fun clearOverlay() {
        if(overlayFile.exists()) {
            overlayFile.delete()
        }
    }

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
        writeOverlayToDisc(bitmap)?.let {
            ResponseHandler(apiClient.uploadOverlay(url, it)).handleResponse(context)?.let {
                //TODO: upload successfull
                overlayUrl = url
            }
        }
    }
}