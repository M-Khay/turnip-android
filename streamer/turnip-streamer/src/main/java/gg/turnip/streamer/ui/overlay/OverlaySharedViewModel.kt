package gg.turnip.streamer.ui.overlay

import android.os.SystemClock
import android.widget.Chronometer
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.overlay.expanded.footer.OverlayFooterPanelViewModel
import gg.turnip.streamer.utils.Log
import java.text.SimpleDateFormat
import java.util.*

class OverlaySharedViewModel {

    val controllerEvent: LiveData<OverlayFooterPanelViewModel.Controller>
        get() = _controllerEvent
    private val _controllerEvent = MutableLiveData<OverlayFooterPanelViewModel.Controller>()

    val streamStatus: LiveData<StreamStatus>
        get() = _streamStatus
    private val _streamStatus = MutableLiveData<StreamStatus>()
    private val internalAudioPercentage = MutableLiveData<Int>()
    val selectedBitrate : MutableLiveData<Int>
        get() = _selectedBitrate
    private val _selectedBitrate = MutableLiveData<Int>()

    var streamStartTime: String = ""

    enum class StreamStatus {
        LIVE,
        OFFLINE
    }

    fun handleEvent(event: OverlayFooterPanelViewModel.Controller) {
        _controllerEvent.postValue(event)
    }

    fun setStreamStatus(streaming: Boolean) {
        if (streaming) {
            _streamStatus.postValue(StreamStatus.LIVE)
        } else {
            _streamStatus.postValue(StreamStatus.OFFLINE)
        }
    }

    fun getInternalAudioObservable() = internalAudioPercentage

    fun showElapsedTime(chronometer: Chronometer) {
        try {
            val format = SimpleDateFormat("hh:mm:ss aa")
            val currentTime = format.format(Date())
            val date1 = format.parse(streamStartTime)
            val date2 = format.parse(currentTime)
            val mils = date2.time - date1.time
            val elapsedTime = SystemClock.elapsedRealtime() - mils
            if (mils > 3600000L)
                chronometer.format =
                    chronometer.context.resources.getString(R.string.stream_time_hour)
            else
                chronometer.format =
                    chronometer.context.resources.getString(R.string.stream_time_min)

            chronometer.base = (elapsedTime)
        } catch (e: Exception) {
            Log.e("Exception while showing stream elapsed time inside showElapsedTime()", e.message)
        }

        chronometer.start()
    }

    fun setInternalAudioPercentage(it: Int?) {
        internalAudioPercentage.postValue(it)
    }

    fun setSelectedBitrate(bitrate: Int?) {
        _selectedBitrate.postValue(bitrate)
    }


}