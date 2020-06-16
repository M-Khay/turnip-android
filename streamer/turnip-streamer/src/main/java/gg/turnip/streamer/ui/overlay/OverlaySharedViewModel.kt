package gg.turnip.streamer.ui.overlay

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import gg.turnip.streamer.ui.overlay.expanded.footer.OverlayFooterPanelViewModel

class OverlaySharedViewModel {

    val controllerEvent: LiveData<OverlayFooterPanelViewModel.Controller>
        get() = _controllerEvent
    private val _controllerEvent = MutableLiveData<OverlayFooterPanelViewModel.Controller>()

    val streamStatus: LiveData<StreamStatus>
        get() = _streamStatus
    private val _streamStatus = MutableLiveData<StreamStatus>()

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


}