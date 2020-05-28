package gg.turnip.streamer.ui.streamSetup.gameStreamDescription

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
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

     fun gameDescription(streamDescParam: StreamDescParam) {
        Log.e(TAG, "--gameDescription")

        scope.launch(ApiConstant.context) {
            val data =
                ResponseHandler(repository.streamDescription(streamDescParam)).handleResponse(context)
            if (data != null) {
                gameDesc.postValue(data)
                Log.e(TAG, data.toString())

            }
        }
    }


}