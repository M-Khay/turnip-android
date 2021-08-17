package gg.turnip.streamer.encoder.audio

import android.os.Handler
import android.os.Looper
import android.os.Message
import gg.turnip.streamer.encoder.MediaEncoderHandler
import gg.turnip.streamer.network.RtmpPublisher
import gg.turnip.screenRecorder.recorder.MediaMP4Recorder

class AudioEncoderHandler(
    private val rtmpPublisher: RtmpPublisher,
    private val presentationTime: Long,
    looper: Looper,
    private val recorder: MediaMP4Recorder
) :
    Handler(looper), MediaEncoderHandler {
    private var encoder: MediaAudioEncoder? = null

    override fun handleMessage(msg: Message) {
        when (msg.what) {
            MediaEncoderHandler.Action.START_ENCODING.action -> setUpMediaRecorderAndStartRecording()
            MediaEncoderHandler.Action.STOP_ENCODING.action -> stopEncoder()
        }
    }

    private fun setUpMediaRecorderAndStartRecording() {
        encoder = MediaAudioEncoder(rtmpPublisher, presentationTime, recorder).apply {
            prepareEncoder()
        }
    }

    private fun stopEncoder() {
        encoder?.stopRecording()
    }

    override fun startEncoding() =
        sendMessage(obtainMessage(MediaEncoderHandler.Action.START_ENCODING.action))

    override fun stopEncoding() =
        sendMessage(obtainMessage(MediaEncoderHandler.Action.STOP_ENCODING.action))
}