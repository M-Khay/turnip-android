package gg.turnip.streamer.ui.streamSetup.streamView

import android.graphics.Bitmap
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class StreamerOverlayWidgetViewModel : ViewModel() {

    private val _showCamera = MutableLiveData<Boolean>()
    val showCamera: LiveData<Boolean>
        get() = _showCamera

    private val _infoBarBitmap = MutableLiveData<Bitmap>()
    val infoBarBitmap: LiveData<Bitmap>
        get() = _infoBarBitmap

    init {
        _showCamera.value = true
    }

    fun toggleCamera() {
        _showCamera.value = when (_showCamera.value) {
            true -> false
            else -> true
        }
    }

    fun drawInfoBar(infoBarBitmap: Bitmap) {
        _infoBarBitmap.value = infoBarBitmap
    }
}
