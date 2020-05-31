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


class StreamQualityViewModel(private val context: Application) : AndroidViewModel(context) {
    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)
    private val repository = ApiClient(context)
    private val streamQualityJson = "[\n" +
            "{\"quality\": \"240p\",\"network_req\":\"(needs 1 Mbps)\" ,\"recommended\":false},\n" +
            "{\"quality\": \"360p\",\"network_req\":\"(needs 500 Kbps)\" ,\"recommended\":false},\n" +
            "{\"quality\": \"480p\",\"network_req\":\"(needs 250 Kbps)\" ,\"recommended\":true},\n" +
            "{\"quality\": \"720p\",\"network_req\":\"(needs 1.5 Mbps)\" ,\"recommended\":false},\n" +
            "{\"quality\": \"1080p\",\"network_req\":\"(needs 2 Mbps)\" ,\"recommended\":false}\n" +
            "]"
    var streamQualityList = MutableLiveData<ArrayList<StreamQualityModel>>()

    init {
        getStreamQualityOptions()
    }

    private fun getStreamQualityOptions() {
        CoroutineScope(Dispatchers.IO).launch {
            val list: ArrayList<StreamQualityModel> = Gson().fromJson(
                streamQualityJson,
                object : TypeToken<List<StreamQualityModel>>() {}.type
            )
            Log.e("------", list.toString())
            streamQualityList.postValue(list)

        }
    }


}