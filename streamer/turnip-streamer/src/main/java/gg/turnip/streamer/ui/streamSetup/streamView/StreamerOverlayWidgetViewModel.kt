package gg.turnip.streamer.ui.streamSetup.streamView

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.streamer.utils.Constants

class StreamerOverlayWidgetViewModel : ViewModel() {

    var infoBar: InfoBar? = null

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

    fun shouldCreateStream(createStream: Boolean) {
        _createStream.postValue(createStream)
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

    fun toggleCamera(context: Context) {

        _showCamera.value = when (_showCamera.value) {
            true -> false
            else -> true
        }
        when (_showCamera.value) {
            true -> AnalyticsApiImpl.track(
                context,
                Constants.TRACK_CAMERA_ON + Constants.TRACK_STREAM_PREVIEW
            )
            else -> AnalyticsApiImpl.track(
                context,
                Constants.TRACK_CAMERA_OFF + Constants.TRACK_STREAM_PREVIEW
            )
        }


    }

    fun toggleMic(context: Context) {
        _showMic.value = when (_showMic.value) {
            true -> false
            else -> true
        }

        when (_showMic.value) {
            true -> AnalyticsApiImpl.track(
                context,
                Constants.TRACK_MIC_ON + Constants.TRACK_STREAM_PREVIEW
            )
            else -> AnalyticsApiImpl.track(
                context,
                Constants.TRACK_MIC_OFF + Constants.TRACK_STREAM_PREVIEW
            )
        }

    }

    fun drawInfoBar(infoBar: InfoBar) {
        this@StreamerOverlayWidgetViewModel.infoBar = infoBar
        _drawInfoBarBitmap.value = true
    }
}
