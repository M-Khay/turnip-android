package gg.turnip.streamer.ui.streamSetup.gameOverlayWidget

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class StreamerOverlayWidgetViewModel : ViewModel() {

    private val _showCamera = MutableLiveData<Boolean>()
    val showCamera: LiveData<Boolean>
        get() = _showCamera

    init {
        _showCamera.value = true
    }

    fun toggleCamera() {
        _showCamera.value = when (_showCamera.value) {
            true -> false
            else -> true
        }
    }
}
