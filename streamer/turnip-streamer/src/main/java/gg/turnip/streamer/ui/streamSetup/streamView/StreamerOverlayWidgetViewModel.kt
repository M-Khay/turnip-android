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

    private val _showMic = MutableLiveData<Boolean>()
    val showMic: LiveData<Boolean>
        get() = _showMic

    private val _drawInfoBarBitmap = MutableLiveData<Boolean>()
    val drawInfoBarBitmap: LiveData<Boolean>
        get() = _drawInfoBarBitmap

    private val _createStream = MutableLiveData<Boolean>()
    val createStream: LiveData<Boolean>
        get() = _createStream

    init {
//        _showCamera.postValue(true)
        _createStream.postValue(true)
    }

    fun isCameraPermissionGranted(granted: Boolean) {
        _showCamera.value = granted
    }

    fun isAudioPermissionGranted(granted: Boolean) {
        _showMic.value = granted
    }

    fun toggleCamera() {
        _showCamera.value = when (_showCamera.value) {
            true -> false
            else -> true
        }
    }

    fun drawInfoBar(infoBarBitmap: Bitmap) {
        InfoBarBitmapPool.bitmap = infoBarBitmap
        this@StreamerOverlayWidgetViewModel.infoBarBitmap = infoBarBitmap
        _drawInfoBarBitmap.value = true
    }
}
