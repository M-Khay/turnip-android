package gg.turnip.streamer.ui.overlay.expanded.footer

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.squareup.moshi.Moshi
import gg.turnip.platform.utils.TurnipEvent
import gg.turnip.streamer.ui.overlay.OverlaySharedViewModel
import gg.turnip.streamer.ui.overlay.expanded.panel.OverlayViewModel
import gg.turnip.streamer.utils.Log

class OverlayFooterPanelViewModel(
    moshi: Moshi,
    micOn: Boolean,
    cameraOn: Boolean,
    screenShareOn: Boolean,
    val streamOn: () -> Boolean,
    internalAudioFactor: Int,
    selectedBitrateFactor: Int
) : OverlayViewModel {

    val totalViewers: LiveData<Int>
        get() = _totalViewers
    private val _totalViewers = MutableLiveData<Int>()

    val currentViewers: LiveData<Int>
        get() = _currentViewers
    private val _currentViewers = MutableLiveData<Int>()

    val streaming: LiveData<Boolean>
        get() = _streaming
    private val _streaming = MutableLiveData<Boolean>()

    val controllerEvent: LiveData<Controller>
        get() = _controllerEvent
    private val _controllerEvent = MutableLiveData<Controller>()

    private val adapter = moshi.adapter(StatsEntity::class.java)
    private val internalAudioPercentage = MutableLiveData<TurnipEvent<Int>>(TurnipEvent<Int>(internalAudioFactor))

    private val selectedBitrate = MutableLiveData<Int>()
    private val selectedBitrateFactor = selectedBitrateFactor

    private var totalViewersCount = 0
    private var currentViewersCount = 0

    var micOn = micOn
    var cameraOn = cameraOn
    var screenShareOn = screenShareOn
//    var streamOn = streamOn()

    enum class Controller {
        MUTE_MICE,
        UNMUTE_MICE,
        CAMERA_ON,
        CAMERA_OFF,
        SCREENSHARE_ON,
        SCREENSHARE_OFF,
        STOP_STREAM,
        START_STREAM,
        FORCE_RECONNECT
    }

    fun getInternalAudioPercentage() = internalAudioPercentage
    fun getSelectedBitrateFactor() = selectedBitrateFactor
    fun getSelectedBitrate() = selectedBitrate

    fun setActionViewsInitState(streamCamera: Boolean, streamAudio: Boolean, screenShare: Boolean) {
        cameraOn = streamCamera
        micOn = streamAudio
        screenShareOn = screenShare
    }

    fun toggleMic() {
        _controllerEvent.postValue(if (micOn) Controller.MUTE_MICE else Controller.UNMUTE_MICE)
        micOn = !micOn
    }

    fun toggleCamera() {
        _controllerEvent.postValue(if (cameraOn) Controller.CAMERA_OFF else Controller.CAMERA_ON)
        cameraOn = !cameraOn
    }


    fun toggleScreenShare() {
        _controllerEvent.postValue(if (screenShareOn) Controller.SCREENSHARE_OFF else Controller.SCREENSHARE_ON)
        screenShareOn = !screenShareOn
    }

    fun forceReconnect() {
        _controllerEvent.postValue(Controller.FORCE_RECONNECT)
    }

    fun toggleStream() {
        _controllerEvent.postValue(if (streamOn()) Controller.STOP_STREAM else Controller.START_STREAM)
    }

    fun streamStatusUpdated(status: OverlaySharedViewModel.StreamStatus) {
        _streaming.postValue(status == OverlaySharedViewModel.StreamStatus.LIVE)
    }

    fun setInternalSoundFactor(percentage: Int?) {
        Log.e("Internal Audio", "Updating Audio ${this::class.java.canonicalName} to ${percentage}")
        percentage?.let {  internalAudioPercentage.value = TurnipEvent<Int>(it) }
    }

    fun setNewSelectedBitRate(newBitrate: Int) {
        selectedBitrate.postValue(newBitrate)
    }

    override fun setupInitialValue() {
        _totalViewers.postValue(totalViewersCount)
        _currentViewers.postValue(currentViewersCount)
    }

    override suspend fun parseJSON(data: String) {
        adapter.fromJson(data)?.let {
            totalViewersCount = it.payload?.totalViewers ?: 0
            _totalViewers.postValue(it.payload?.totalViewers ?: 0)

            currentViewersCount = it.payload?.currentViewers ?: 0
            _currentViewers.postValue(it.payload?.currentViewers ?: 0)
        }
    }

    override suspend fun parseJSON(data: String, context: Context) {
        TODO("Not yet implemented")
    }
}