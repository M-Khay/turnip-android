package gg.turnip.streamer.ui.streamSetup.gameStreamDescription

import android.app.Application
import android.net.Uri
import gg.turnip.streamer.utils.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import gg.turnip.streamer.network.remote.ApiClient
import gg.turnip.streamer.network.remote.ApiConstant
import gg.turnip.streamer.network.remote.ResponseHandler
import gg.turnip.streamer.ui.streamSetup.gameSelect.StreamDescParam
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

    val showLoader: LiveData<Boolean>
        get() = _showLoader
    private val _showLoader = MutableLiveData<Boolean>()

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


}