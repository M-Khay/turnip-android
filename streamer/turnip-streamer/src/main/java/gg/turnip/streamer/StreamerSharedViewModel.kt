package gg.turnip.streamer

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import gg.turnip.streamer.ui.streamSetup.gameSelect.Games
import gg.turnip.streamer.ui.streamSetup.gameSelect.StreamDescParam

class StreamerSharedViewModel(context: Application) : AndroidViewModel(context) {

    //TODO: remove it, this is only for testing
    private val rtmpUrlList = arrayListOf<String>(
        "rtmp://52.38.143.196:1935/turnip_medialive/primary",
        "rtmp://13.233.238.200/live/ydtest",
        "rtmp://3.6.223.76:1935/live/ydtest11",
        "rtmp://3.7.63.83:1935/live/ydtest"
    )

    private val _startStream = MutableLiveData<Boolean>()
    val startStream: LiveData<Boolean>
        get() = _startStream

    private val _isStreaming = MutableLiveData<Boolean>()

    val rtmpUrl: String
        get() = rtmpUrlList[2]

    fun isStreaming(state: Boolean) {
        _isStreaming.value = state
    }

    fun checkIsStreaming(): Boolean = _isStreaming.value ?: false

    fun startStream() {
        _startStream.value = true
    }

     var streamDescParam = MutableLiveData<StreamDescParam>()
     var sharedGames = MutableLiveData<ArrayList<Games>>()




}