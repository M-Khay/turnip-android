package gg.turnip.streamer.ui.streamSetup.bottomSheet.streamQuality

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import gg.turnip.streamer.encoder.video.Resolution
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
            "{\"quality\": \"240p\",\"network_req\":\". Needs 250 Kbps\" ,\"recommended\":false, \"value\":240},\n" +
            "{\"quality\": \"360p\",\"network_req\":\". Needs 500 Kbps\" ,\"recommended\":false, \"value\":360},\n" +
            "{\"quality\": \"480p\",\"network_req\":\". Needs 1 Mbps\" ,\"recommended\":true, \"value\":480},\n" +
            "{\"quality\": \"720p\",\"network_req\":\". Needs 1.5 Mbps\" ,\"recommended\":false, \"value\":720},\n" +
            "{\"quality\": \"1080p\",\"network_req\":\". Needs 2 Mbps\" ,\"recommended\":false, \"value\":1080}\n" +
            "]"
    var streamQualityList = MutableLiveData<ArrayList<StreamQualityModel>>()

    init {
        getStreamQualityOptions()
    }

    fun getMaxQuality() = context.resources.displayMetrics.run {
        val resolution = Resolution.streamResolution(this.widthPixels, this.heightPixels)
        resolution.screenHeight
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