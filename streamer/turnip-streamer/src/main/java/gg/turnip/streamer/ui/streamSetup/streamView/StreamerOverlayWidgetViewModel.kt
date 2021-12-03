package gg.turnip.streamer.ui.streamSetup.streamView

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.*
import com.google.gson.Gson
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.db.CustomBanner
import gg.turnip.streamer.network.data.overlay.GetOverlayUrlRequestBody
import gg.turnip.streamer.network.data.overlay.GetOverlayUrlResponse
import gg.turnip.streamer.network.remote.ApiClient
import gg.turnip.streamer.network.remote.ResponseHandler
import gg.turnip.streamer.ui.streamSetup.streamView.model.StreamSelections
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Constants.STREAM_PREVIEW_SETTINGS
import gg.turnip.streamer.utils.Prefs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.lang.Exception

class StreamerOverlayWidgetViewModel(private val context: Application) : AndroidViewModel(context) {

    var infoBar: InfoBar? = null
    var customBanner: CustomBanner? = null
    var infobarUploadUrl: String? = null
    var overlayUpdated: Boolean = false
    private val repository = ApiClient(context)

    private val _showCamera = MutableLiveData<Boolean>(false)
    val showCamera: LiveData<Boolean>
        get() = _showCamera

    private val _showMic = MutableLiveData<Boolean>(true)
    val showMic: LiveData<Boolean>
        get() = _showMic

    private val _drawOverlayBannerBitmap = MutableLiveData<OverlayBannerType>()
    val drawOverlayBannerBitmap: LiveData<OverlayBannerType>
        get() = _drawOverlayBannerBitmap

    private val _clearOverlay = MutableLiveData<Boolean>()
    val clearOverlay: LiveData<Boolean>
        get() = _clearOverlay


    private val _createStream = MutableLiveData<Boolean>()
    val createStream: LiveData<Boolean>
        get() = _createStream

    private val _showLoader = MutableLiveData<Boolean>()
    val showLoader: LiveData<Boolean>
        get() = _showLoader

    private val _actionEvent = MutableLiveData<StreamerOverlayWidgetActionEvent>()
    val actionEvent: LiveData<StreamerOverlayWidgetActionEvent>
        get() = _actionEvent

    fun deleteOverlay(overlayUrl: String) {
        _showLoader.postValue(true)
        viewModelScope.launch(Dispatchers.IO) {
            try {
                ResponseHandler(repository.deleteOverlay(overlayUrl)).handleResponse(context)?.let {
                    _clearOverlay.postValue(true)
                }
            }catch (e :Exception){
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)?.logExceptionWithMessage(e,"API : /api/v1/streams/overlays/")
            }
                _showLoader.postValue(false)
        }
    }

    fun getOverlayInfo() {
        _actionEvent.postValue(StreamerOverlayWidgetActionEvent.FetchOverlayInfo)
    }

    fun fetchOverlayInfo() {
        _showLoader.postValue(true)
        viewModelScope.launch(Dispatchers.IO) {
            try {
                ResponseHandler(repository.getOverlayInfo()).handleResponse(context)?.let {
                    //TODO: handle API failure
                    infobarUploadUrl = it.data.uploadUrl
                    _showLoader.postValue(false)
                }
            }catch (e: java.lang.Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : /api/v1/streams/overlays")
            }
        }
    }


    fun uploadOverlay(bitmap: Bitmap) {
        infobarUploadUrl?.let {
            _actionEvent.postValue(
                StreamerOverlayWidgetActionEvent.UploadOverlay(it, bitmap)
            )
        }
    }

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
    fun drawInfoBarBanner(infoBar: InfoBar) {
        this@StreamerOverlayWidgetViewModel.infoBar = infoBar
        _drawOverlayBannerBitmap.value = OverlayBannerType.INFO_BAR_BANNER
    }

    fun drawCustomBanner(customBanner: CustomBanner) {
        this@StreamerOverlayWidgetViewModel.customBanner = customBanner
        _drawOverlayBannerBitmap.value = OverlayBannerType.CUSTOM_BANNER
    }

    fun saveSelections() {
        try {
            when(drawOverlayBannerBitmap.value){
                OverlayBannerType.INFO_BAR_BANNER-> Prefs.putString(STREAM_PREVIEW_SETTINGS, Gson().toJson(StreamSelections(_showMic.value,_showCamera.value, OverlayBannerType.INFO_BAR_BANNER, infoBar,null)))
                OverlayBannerType.CUSTOM_BANNER-> Prefs.putString(STREAM_PREVIEW_SETTINGS, Gson().toJson(StreamSelections(_showMic.value,_showCamera.value,OverlayBannerType.CUSTOM_BANNER, null,customBanner)))
                else -> Prefs.putString(STREAM_PREVIEW_SETTINGS, Gson().toJson(StreamSelections(_showMic.value,_showCamera.value,null, null,null)))
            }
        } catch (e :Exception) {
            Log.e("StreamerOverlayVM", "saveSelections: ${e.localizedMessage}")
        }
    }

    fun getDefaultInfoBar(): InfoBar? {
        try {
            if(infoBar == null) {
                val previousSettings = Prefs.getString(STREAM_PREVIEW_SETTINGS)
                val selections =
                    Gson().fromJson<StreamSelections>(previousSettings, StreamSelections::class.java)
                infoBar = selections.infoBar
            }
        } catch (e: Exception) {
        }

        return infoBar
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
            selections.overlayBannerType?.let {
                when(it){
                    OverlayBannerType.INFO_BAR_BANNER->{
                        infoBar = selections.infoBar
                        _drawOverlayBannerBitmap.value = OverlayBannerType.INFO_BAR_BANNER
                    }
                    OverlayBannerType.CUSTOM_BANNER->{
                        customBanner = selections.customBanner
                        _drawOverlayBannerBitmap.value = OverlayBannerType.CUSTOM_BANNER
                    }
                }

            }
        } catch (e : Exception) {
            Log.e("StreamerOverlayVM", "initPreset: ${e.localizedMessage}" )
        }
}

}

open class StreamerOverlayWidgetActionEvent {
    object FetchOverlayInfo : StreamerOverlayWidgetActionEvent()
    data class UploadOverlay(val url: String, val bitmap: Bitmap) : StreamerOverlayWidgetActionEvent()
}
