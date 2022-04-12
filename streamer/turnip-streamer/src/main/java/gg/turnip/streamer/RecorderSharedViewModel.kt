package gg.turnip.streamer

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import gg.turnip.streamer.ui.screenRecorder.bottomsheet.recorderFrameRate.FrameRateModel
import gg.turnip.streamer.ui.screenRecorder.bottomsheet.recorderFrameRate.RecorderFrameRateDialog
import gg.turnip.streamer.ui.screenRecorder.bottomsheet.recorderQuality.RecorderQualityDialog
import gg.turnip.streamer.ui.screenRecorder.bottomsheet.reocrderBitrate.BitrateModel
import gg.turnip.streamer.ui.screenRecorder.bottomsheet.reocrderBitrate.RecorderBitrateDialog
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamQuality.StreamQualityModel
import gg.turnip.streamer.utils.Prefs

class RecorderSharedViewModel(private val context: Application) : AndroidViewModel(context),
    RecorderQualityDialog.RecorderQualityViewModelContract,
    RecorderBitrateDialog.RecorderBitrateViewModelContract,
    RecorderFrameRateDialog.RecorderFrameRateViewModelContract {
    private val TAG = RecorderSharedViewModel::class.java.simpleName

    sealed class ScreenRecorderStateEvent {
        object DefaultState : ScreenRecorderStateEvent()
        object RecordingAudioStateUpdate : ScreenRecorderStateEvent()
    }

    var dataIntentForRecordingScreenCapture = Intent()

    val startRecording: LiveData<Boolean>
        get() = _startRecording
    val _startRecording = MutableLiveData<Boolean>()

    val stateEvent: MutableLiveData<ScreenRecorderStateEvent> = MutableLiveData(
        ScreenRecorderStateEvent.DefaultState
    )

    var selectedRecordQuality = MutableLiveData<StreamQualityModel>()
    var defaultRecorderQuality: StreamQualityModel =
        StreamQualityModel("1080p", "Needs 4 Mbps", false, false, false, 1080, 4096)
    var selectedBitrate = MutableLiveData<BitrateModel>()
    var defaultBitrate: BitrateModel = BitrateModel("6 Mpbs", 6f, false)
    var selectedFrameRate = MutableLiveData<FrameRateModel>()
    var defaultFrameRate = FrameRateModel("30 FPS", 30, false)

    var recordAudio: Boolean =
        Prefs.getBoolean(RecorderPreference.RECORDER_GLOBAL_AUDIO_SETTING.name, true)
        set(value) {
            Prefs.putBoolean(RecorderPreference.RECORDER_GLOBAL_AUDIO_SETTING.name, value)
            recorderAudioStateUpdate()
            field = value
        }
    var recordMicAudio: Boolean =
        Prefs.getBoolean(RecorderPreference.RECORDER_MIC_SETTING.name, true)
        set(value) {
            Prefs.putBoolean(RecorderPreference.RECORDER_MIC_SETTING.name, value)
            field = value
        }
    var recordInternalAudio: Boolean =
        Prefs.getBoolean(RecorderPreference.RECORDER_INTERNAL_AUDIO_SETTING.name, true)
        set(value) {
            Prefs.putBoolean(RecorderPreference.RECORDER_INTERNAL_AUDIO_SETTING.name, value)
            field = value
        }
    var internalAudioFactor: Float =
        Prefs.getFloat(RecorderPreference.RECORDER_INTERNAL_AUDIO_FACTOR_SETTING.name, 1.0f)
        set(value) {
            Prefs.putFloat(RecorderPreference.RECORDER_INTERNAL_AUDIO_FACTOR_SETTING.name, value)
            field = value
        }


    val recordQualityList = mutableListOf<StreamQualityModel>().apply {
        add(StreamQualityModel("240p", "Needs 500 Kbps", false, false, false, 240, 500))
        add(StreamQualityModel("360p", "Needs 700 Kbps", false, false, false, 360, 700))
        add(StreamQualityModel("480p", "Needs 1.5 Mbps", false, false, false, 480, 1526))
        add(StreamQualityModel("720p", "Needs 3 Mbps", false, false, false, 720, 3072))
        add(StreamQualityModel("1080p", "Needs 4 Mbps", false, false, false, 1080, 4096))
    }

    val bitrateList = mutableListOf<BitrateModel>().apply {
        add(BitrateModel("500 Kbps", 0.5f, false))
        add(BitrateModel("1 Mbps", 1.0f, false))
        add(BitrateModel("2.5 Mbps", 2.5f, false))
        add(BitrateModel("4 Mpbs", 4f, false))
        add(BitrateModel("6 Mpbs", 6f, false))
    }


    val frameRateList = mutableListOf<FrameRateModel>().apply {
        add(FrameRateModel("20 FPS", 20, false))
        add(FrameRateModel("30 FPS", 30, false))
        add(FrameRateModel("48 FPS", 48, false))
        add(FrameRateModel("50 FPS", 50, false))
        add(FrameRateModel("60 FPS", 60, false))
    }

    init {
        selectedRecordQuality.value = Prefs.getString(
            RecorderPreference.RECORDER_RESOLUTION_SETTING.name,
            defaultRecorderQuality.quality
        )?.let {
            getStreamQualityModel(
                it
            )
        } ?: defaultRecorderQuality
        selectedBitrate.value =
            Prefs.getFloat(RecorderPreference.RECORDER_BITRATE_SETTING.name)?.let {
                getBitrateModel(it)
            } ?: defaultBitrate

        selectedFrameRate.value = Prefs.getInt(RecorderPreference.RECORDER_FRAME_RATE_SETTING.name)?.let {
            getFrameRateModel(it)
        } ?: defaultFrameRate
    }

    fun recorderAudioStateUpdate() { stateEvent.value = ScreenRecorderStateEvent.RecordingAudioStateUpdate }
    fun getRecorderQualityList(): List<StreamQualityModel> = recordQualityList
    fun getRecorderBitrateList(): List<BitrateModel> = bitrateList
    fun getRecorderFrameRateList(): List<FrameRateModel> = frameRateList

    fun getSelectedQuality(): StreamQualityModel? = selectedRecordQuality.value
    fun getSelectedBitrate(): BitrateModel? = selectedBitrate.value ?: defaultBitrate
    fun getSelectedFrameRate(): FrameRateModel? = selectedFrameRate.value
    override fun setSelectedQuality(quality: StreamQualityModel) {
        selectedRecordQuality.value = quality
        Prefs.putString(RecorderPreference.RECORDER_RESOLUTION_SETTING.name, quality.quality)
    }

    override fun setSelectedBitrate(bitrate: BitrateModel) {
        selectedBitrate.value = bitrate
        Prefs.putFloat(RecorderPreference.RECORDER_BITRATE_SETTING.name, bitrate.bitrateValue)
    }

    override fun setSelectedFrameRate(frameRate: FrameRateModel) {
        selectedFrameRate.value = frameRate
        Prefs.putInt(RecorderPreference.RECORDER_FRAME_RATE_SETTING.name, frameRate.frameRateValue)
    }

    private fun getStreamQualityModel(quality: String): StreamQualityModel? =
        recordQualityList.find { it.quality == quality }


    private fun getBitrateModel(bitrateValue: Float): BitrateModel? =
        bitrateList.find { it.bitrateValue == bitrateValue }

    private fun getFrameRateModel(frameRateValue: Int) : FrameRateModel? = frameRateList.find { it.frameRateValue == frameRateValue }

    enum class RecorderPreference {
        RECORDER_RESOLUTION_SETTING,
        RECORDER_BITRATE_SETTING,
        RECORDER_FRAME_RATE_SETTING,
        RECORDER_GLOBAL_AUDIO_SETTING,
        RECORDER_INTERNAL_AUDIO_SETTING,
        RECORDER_INTERNAL_AUDIO_FACTOR_SETTING,
        RECORDER_MIC_SETTING
    }


}