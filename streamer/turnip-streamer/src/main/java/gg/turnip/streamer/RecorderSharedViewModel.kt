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

class RecorderSharedViewModel(private val context: Application) : AndroidViewModel(context),
    RecorderQualityDialog.RecorderQualityViewModelContract,
    RecorderBitrateDialog.RecorderBitrateViewModelContract,
    RecorderFrameRateDialog.RecorderFrameRateViewModelContract {
    private val TAG = RecorderSharedViewModel::class.java.simpleName


    var dataIntentForRecordingScreenCapture = Intent()

    val startRecording: LiveData<Boolean>
        get() = _startRecording
    val _startRecording = MutableLiveData<Boolean>()

    var selectedRecordQuality = MutableLiveData<StreamQualityModel>()
    var defaultRecorderQuality: StreamQualityModel =
        StreamQualityModel("1080p", "Needs 4 Mbps", false, false, false, 1080, 4096)
    var selectedBitrate = MutableLiveData<BitrateModel>()
    var defaultBitrate: BitrateModel = BitrateModel("6 Mpbs", 6f, false)
    var selectedFrameRate = MutableLiveData<FrameRateModel>()
    var defaultFrameRate = FrameRateModel("30 FPS", 30, false)

    var recordAudio: Boolean = true
    var recordMicAudio: Boolean = true
    var recordInternalAudio: Boolean = true
    var internalAudioFactor: Float = 1.0f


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
        selectedRecordQuality.value = defaultRecorderQuality
        selectedBitrate.value = defaultBitrate
        selectedFrameRate.value = defaultFrameRate
    }

    fun getRecorderQualityList(): List<StreamQualityModel> = recordQualityList
    fun getRecorderBitrateList(): List<BitrateModel> = bitrateList
    fun getRecorderFrameRateList(): List<FrameRateModel> = frameRateList

    fun getSelectedQuality(): StreamQualityModel? = selectedRecordQuality.value
    fun getSelectedBitrate(): BitrateModel? = selectedBitrate.value ?: defaultBitrate
    fun getSelectedFrameRate(): FrameRateModel? = selectedFrameRate.value
    override fun setSelectedQuality(quality: StreamQualityModel) {
        selectedRecordQuality.value = quality
    }

    override fun setSelectedBitrate(bitrate: BitrateModel) {
        selectedBitrate.value = bitrate
    }

    override fun setSelectedFrameRate(frameRate: FrameRateModel) {
        selectedFrameRate.value = frameRate
    }


}