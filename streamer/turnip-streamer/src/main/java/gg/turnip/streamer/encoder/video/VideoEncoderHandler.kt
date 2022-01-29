package gg.turnip.streamer.encoder.video

import android.os.Handler
import android.os.Looper
import android.os.Message
import gg.turnip.streamer.encoder.MediaEncoderHandler
import gg.turnip.streamer.network.RtmpPublisher
//import gg.turnip.screenRecorder.recorder.VideoRecorder
import gg.turnip.streamer.screenCapture.ScreenCaptureManager

class VideoEncoderHandler(
    private val screenCaptureManager: ScreenCaptureManager?,
    private val dimensions: ScreenCaptureManager.ProjectionDimensions,
    private val rtmpPublisher: RtmpPublisher,
    private val presentationTime: Long,
    looper: Looper
//    private val recorder: VideoRecorder
) : Handler(looper), MediaEncoderHandler {
    private var encoder: MediaVideoEncoder? = null

    override fun handleMessage(msg: Message) {
        when (msg.what) {
            MediaEncoderHandler.Action.START_ENCODING.action -> startCapture()
            MediaEncoderHandler.Action.STOP_ENCODING.action -> stopCapture()
        }
    }

    private fun startCapture() {
//        encoder =
//            MediaVideoEncoder(dimensions.width, dimensions.height, rtmpPublisher, presentationTime, recorder).apply {
//                prepareEncoder(0)?.let { surface ->
//                    screenCaptureManager?.capture(surface,dimensions.width, dimensions.height)
//                }
//            }
    }

    private fun stopCapture() {
        encoder?.stopEncoder()
        screenCaptureManager?.stopCapture()
    }

    override fun startEncoding() =
        sendMessage(obtainMessage(MediaEncoderHandler.Action.START_ENCODING.action))

    override fun stopEncoding() =
        sendMessage(obtainMessage(MediaEncoderHandler.Action.STOP_ENCODING.action))

}