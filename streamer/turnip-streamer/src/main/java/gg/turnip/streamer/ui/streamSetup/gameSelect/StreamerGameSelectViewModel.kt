package gg.turnip.streamer.ui.streamSetup.gameSelect

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.remote.ApiClient
import gg.turnip.streamer.network.remote.ApiConstant
import gg.turnip.streamer.network.remote.ResponseHandler
import gg.turnip.streamer.utils.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext


class StreamerGameSelectViewModel(private val context: Application) : AndroidViewModel(context) {
    private val TAG = StreamerGameSelectViewModel::class.java.simpleName

    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)
    private val repository = ApiClient(context)
    val gamesList = MutableLiveData<ArrayList<StreamerGamesListResponse>>()
    val moodBeforeGame = MutableLiveData<GameSetupStreamOptionsResponse>()

    init {
        getGameStreamOptions()
    }

    private fun getGameStreamOptions() {
        Log.e(TAG, "--getGameStreamOptions")
    try{
        scope.launch(ApiConstant.context) {
            ResponseHandler(repository.getStreamOptions()).handleResponse(context)
            ?.let {
                moodBeforeGame.postValue(it)
            }
        }
    }catch (e :Exception){
        TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)?.logExceptionWithMessage(e,"API : api/v1/streams/options")
    }
    }


}