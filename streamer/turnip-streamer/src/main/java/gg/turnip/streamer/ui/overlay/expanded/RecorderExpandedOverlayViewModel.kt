package gg.turnip.streamer.ui.overlay.expanded

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import gg.turnip.streamer.ui.overlay.expanded.footer.OverlayFooterPanelViewModel
import gg.turnip.streamer.utils.Log

class RecorderExpandedOverlayViewModel(micState: MicState, recordingState: RecorderExpandedOverlay.RecordingState) {
    val controllerEvent: LiveData<OverlayFooterPanelViewModel.Controller>
        get() = _controllerEvent
    private val _controllerEvent = MutableLiveData<OverlayFooterPanelViewModel.Controller>()

    private val currentMicState: MicState = micState
    private var currentRecordingState: RecorderExpandedOverlay.RecordingState = recordingState

    fun toggleMic() {
        _controllerEvent.postValue(when(currentMicState) {
            MicState.MUTE -> OverlayFooterPanelViewModel.Controller.RECORDER_UNMUTE_MIC
            MicState.UNMUTE -> OverlayFooterPanelViewModel.Controller.RECORDER_MUTE_MIC
        } )
    }

    fun pauseOrResumeRecording() {
        _controllerEvent.postValue(
            when (currentRecordingState) {
                RecorderExpandedOverlay.RecordingState.RECORDING -> {
                    Log.d("REcorder", "State in ViewModel ${currentRecordingState.name} to ${RecorderExpandedOverlay.RecordingState.PAUSE}")
                    currentRecordingState = RecorderExpandedOverlay.RecordingState.PAUSE
                    OverlayFooterPanelViewModel.Controller.RECORDER_PAUSE
                }
                RecorderExpandedOverlay.RecordingState.PAUSE -> {
                    Log.d("REcorder", "State in ViewModel ${currentRecordingState.name} to ${RecorderExpandedOverlay.RecordingState.RECORDING}")
                    currentRecordingState = RecorderExpandedOverlay.RecordingState.RECORDING
                    OverlayFooterPanelViewModel.Controller.RECORDER_RESUME
                }
            }
        )
    }

    fun stopRecording() {
        _controllerEvent.postValue(OverlayFooterPanelViewModel.Controller.RECORDER_STOP)
    }
}

enum class MicState {
    MUTE,
    UNMUTE
}
