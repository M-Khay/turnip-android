package gg.turnip.streamer.ui.streamSetup.streamView

import android.content.Context
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.gson.Gson
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.streamer.ui.streamSetup.streamView.model.StreamSelections
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Constants.STREAM_PREVIEW_SETTINGS
import gg.turnip.streamer.utils.Prefs
import gg.turnip.streamer.utils.ui.SelectableRoundedImageView.TAG
import java.lang.Exception

class StreamerOverlayWidgetViewModel : ViewModel() {

    var infoBar: InfoBar? = null

    private val _showCamera = MutableLiveData<Boolean>(true)
    val showCamera: LiveData<Boolean>
        get() = _showCamera

    private val _showMic = MutableLiveData<Boolean>(true)
    val showMic: LiveData<Boolean>
        get() = _showMic

    private val _drawInfoBarBitmap = MutableLiveData<Boolean>()
    val drawInfoBarBitmap: LiveData<Boolean>
        get() = _drawInfoBarBitmap

    private val _createStream = MutableLiveData<Boolean>()
    val createStream: LiveData<Boolean>
        get() = _createStream


    fun shouldCreateStream(createStream:Boolean) {
        _createStream.postValue(createStream)
    }


    fun isCameraPermissionGranted(granted: Boolean) {
        if (!granted) {
            _showCamera.value = granted
        }
    }

    fun isAudioPermissionGranted(granted: Boolean) {
        if (!granted) {
            _showMic.value = granted
        }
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

    fun saveSelections() {
        try {
            Prefs.putString(STREAM_PREVIEW_SETTINGS, Gson().toJson(StreamSelections(_showMic.value,_showCamera.value, infoBar)))
        } catch (e :Exception) {
            Log.e("StreamerOverlayVM", "saveSelections: ${e.localizedMessage}")
        }
    }

    fun initPreset() {
        val previousSettings = Prefs.getString(STREAM_PREVIEW_SETTINGS)
        try {

            val selections =
                Gson().fromJson<StreamSelections>(previousSettings, StreamSelections::class.java)
            selections.camEnabled?.let {
                _showCamera.value = selections.camEnabled
            }
            selections.micEnabled?.let {
                _showMic.value = selections.micEnabled
            }
            selections.infoBar?.let {
                infoBar = selections.infoBar
                _drawInfoBarBitmap.value = true
            }
        } catch (e : Exception) {
            Log.e("StreamerOverlayVM", "initPreset: ${e.localizedMessage}" )
        }
}
}
