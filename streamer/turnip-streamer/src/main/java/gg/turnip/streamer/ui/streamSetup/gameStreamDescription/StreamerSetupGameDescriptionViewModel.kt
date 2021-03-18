package gg.turnip.streamer.ui.streamSetup.gameStreamDescription

import android.app.Application
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.remote.*
import gg.turnip.streamer.ui.streamSetup.gameSelect.StreamDescParam
import gg.turnip.streamer.utils.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import okhttp3.ResponseBody
import java.io.File
import java.io.FileOutputStream
import kotlin.coroutines.CoroutineContext


class StreamerSetupGameDescriptionViewModel(private val context: Application) :
    AndroidViewModel(context) {
    private val TAG = StreamerSetupGameDescriptionViewModel::class.java.simpleName


    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)
    private val repository = ApiClient(context)
    val gameDesc = MutableLiveData<StreamerGameDescResponse>()

    private val thumbnailFile =
        File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "turnip_thumbnail.png")
    var thumbnailUploadUrl: String? = null

    val existingThumbnailUrl: LiveData<String>
        get() = _existingThumbnailUrl
    private val _existingThumbnailUrl = MutableLiveData<String>()

    val uploadThumbnail: LiveData<StatefulResult<ResponseBody>>
        get() = _uploadThumbnail
    private val _uploadThumbnail = MutableLiveData<StatefulResult<ResponseBody>>()

    val selectedImageURI: LiveData<Uri>
        get() = _selectedImageURI
    val _selectedImageURI = MutableLiveData<Uri>()

    val readInternalStorageGranted: LiveData<Boolean>
        get() = _readInternalStorageGranted
    val _readInternalStorageGranted = MutableLiveData<Boolean>()

    val thumbnailDrawable : LiveData<Drawable>
        get() = _thumbnailDrawable

    private val _thumbnailDrawable = MutableLiveData<Drawable>()

    fun setThumbnailDrawable(drawable: Drawable?){
        _thumbnailDrawable.value = drawable
    }

    fun gameDescription(streamDescParam: StreamDescParam) {
        Log.e(TAG, "--gameDescription")
        try{
        scope.launch(ApiConstant.context) {
            val data =
                ResponseHandler(repository.streamDescription(streamDescParam)).handleResponse(
                    context
                )
            gameDesc.postValue(data)
        }
        }catch (e : java.lang.Exception){
            TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)?.logExceptionWithMessage(e,"API : api/v1/streams/suggestions")

        }
    }

    fun uploadThumbnail(uri: Uri) {
        val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            ImageDecoder.decodeBitmap(
                ImageDecoder.createSource(
                    context.contentResolver,
                    uri
                )
            )
        } else {
            MediaStore.Images.Media.getBitmap(
                context.contentResolver,
                uri
            )
        }
        writeOverlayToDisc(bitmap)
        scope.launch(ApiConstant.context) {
            try {
                thumbnailUploadUrl?.let {
                    StatefulResponseHandler(_uploadThumbnail) {
                        repository.uploadImage(
                            it,
                            thumbnailFile
                        )
                    }.handleResponse(context)
                }
            }catch (e: java.lang.Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : Upload Image $thumbnailUploadUrl")
            }
        }
    }


    fun fetchThumbnailUploadUrl() {
        if (thumbnailUploadUrl == null) {
            viewModelScope.launch(Dispatchers.IO) {
                try {
                    ResponseHandler(repository.getThumbnailInfo()).handleResponse(context)?.let {
                        thumbnailUploadUrl = it.data.uploadUrl
                        _existingThumbnailUrl.postValue(it.data.thumbnailUrl)
                    }
                }catch (e :Exception){
                    TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)?.logExceptionWithMessage(e,"API : /api/v1/streams/thumbnails")

                }
            }
        }
    }

    fun deleteThumbnail(thumbnailUrl: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                ResponseHandler(repository.deleteThumbnail(thumbnailUrl)).handleResponse(context)
                    ?.let {
                        _existingThumbnailUrl.postValue(null)
                    }
            }catch (e :Exception){
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)?.logExceptionWithMessage(e,"API : /api/v1/streams/thumbnails/")

            }
        }
    }

    fun writeOverlayToDisc(overlay: Bitmap): File? {
        var file: File? = null
        clearOverlay()

        file = try {
            val fileOut = FileOutputStream(thumbnailFile)
            overlay.compress(Bitmap.CompressFormat.PNG, 100, fileOut)
            fileOut.flush()
            fileOut.close()
            thumbnailFile
        } catch (e: Exception) {
            null
        }
        return file
    }

    fun clearOverlay() {
        if (thumbnailFile.exists()) {
            thumbnailFile.delete()
        }
    }
}