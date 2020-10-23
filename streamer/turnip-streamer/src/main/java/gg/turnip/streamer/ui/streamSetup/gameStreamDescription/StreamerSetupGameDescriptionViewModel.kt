package gg.turnip.streamer.ui.streamSetup.gameStreamDescription

import android.app.Application
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import gg.turnip.streamer.utils.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import gg.turnip.streamer.network.remote.*
import gg.turnip.streamer.ui.streamSetup.gameSelect.StreamDescParam
import gg.turnip.streamer.ui.streamSetup.gameSelect.ToBeDeleted
import gg.turnip.streamer.utils.ImageValidator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext


class StreamerSetupGameDescriptionViewModel(private val context: Application) :
    AndroidViewModel(context) {
    private val TAG = StreamerSetupGameDescriptionViewModel::class.java.simpleName

    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)
    private val repository = ApiClient(context)
    val gameDesc = MutableLiveData<StreamerGameDescResponse>()

    val uploadThumbnail: LiveData<StatefulResult<ToBeDeleted>>
        get() = _uploadThumbnail
    private val _uploadThumbnail = MutableLiveData<StatefulResult<ToBeDeleted>>()

    val selectedImageURI: LiveData<Uri>
        get() = _selectedImageURI
     val _selectedImageURI = MutableLiveData<Uri>()

    val readInternalStorageGranted: LiveData<Boolean>
        get() = _readInternalStorageGranted
     val _readInternalStorageGranted = MutableLiveData<Boolean>()



    fun gameDescription(streamDescParam: StreamDescParam) {
        Log.e(TAG, "--gameDescription")
        scope.launch(ApiConstant.context) {
            val data =
                ResponseHandler(repository.streamDescription(streamDescParam)).handleResponse(
                    context
                )
            gameDesc.postValue(data)
        }
    }

    fun uploadThumbnail(uri : Uri) {
        uri.let {

        }
        if (ImageValidator.validateThumbnailImageProperties(uri)) {
            val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                ImageDecoder.decodeBitmap(
                        ImageDecoder.createSource(
                                context.contentResolver,
                                uri
                        )
                )
            } else {
                MediaStore.Images.Media.getBitmap(context.contentResolver,
                        uri)
            }
            scope.launch(ApiConstant.context) {
                StatefulResponseHandler(_uploadThumbnail) { repository.uploadThumbnail() }.handleResponse(context)
            }
        } else {
            _uploadThumbnail.value = Failed(null, "",false)

        }
    }
}