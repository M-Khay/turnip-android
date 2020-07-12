package gg.turnip.streamer.ui.streamSetup.bottomSheet.streamQuality

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import gg.turnip.streamer.network.remote.ApiClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext


class StreamMoreGameViewModel(private val context: Application) : AndroidViewModel(context) {
    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)
    private val repository = ApiClient(context)
    var streamGamesList = MutableLiveData<ArrayList<StreamQualityModel>>()

    init {
        getStreamGames()
    }

    private fun getStreamGames() {
 /*       CoroutineScope(Dispatchers.IO).launch {
            val list: ArrayList<StreamQualityModel> = Gson().fromJson(
                streamQualityJson,
                object : TypeToken<List<StreamQualityModel>>() {}.type
            )
            Log.e("------", list.toString())
            streamGamesList.postValue(list)

        }*/
    }


}