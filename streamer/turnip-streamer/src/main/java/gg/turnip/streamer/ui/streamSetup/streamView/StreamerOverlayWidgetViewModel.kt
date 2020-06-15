package gg.turnip.streamer.ui.streamSetup.streamView

import android.graphics.Bitmap
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class StreamerOverlayWidgetViewModel : ViewModel() {

    var infoBarBitmap: Bitmap? = null

    private val _showCamera = MutableLiveData<Boolean>()
    val showCamera: LiveData<Boolean>
        get() = _showCamera

    private val _drawInfoBarBitmap = MutableLiveData<Boolean>()
    val drawInfoBarBitmap: LiveData<Boolean>
        get() = _drawInfoBarBitmap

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
        this@StreamerOverlayWidgetViewModel.infoBarBitmap = infoBarBitmap
        _drawInfoBarBitmap.value = true
    }
}
