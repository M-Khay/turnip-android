package gg.turnip.streamer

import android.content.Context
import android.media.MediaCodec
import android.media.MediaFormat
import android.os.HandlerThread
import android.widget.Toast
import gg.turnip.streamer.camera.TurnipCameraManager
import gg.turnip.streamer.encoder.video.Resolution
import gg.turnip.streamer.encoder2.Frame
import gg.turnip.streamer.encoder2.audio.AudioEncoder
import gg.turnip.streamer.encoder2.audio.GetAacData
import gg.turnip.streamer.encoder2.input.audio.GetMicrophoneData
import gg.turnip.streamer.encoder2.input.audio.MicrophoneManager
import gg.turnip.streamer.encoder2.video.FormatVideoEncoder
import gg.turnip.streamer.encoder2.video.GetVideoData
import gg.turnip.streamer.encoder2.video.VideoEncoder
import gg.turnip.streamer.network.RtmpPublisher
import gg.turnip.streamer.recorder.MediaMP4Recorder
import gg.turnip.streamer.screenCapture.ScreenCaptureManager
import net.ossrs.rtmp.ConnectCheckerRtmp
import java.nio.ByteBuffer

class StreamManager(private val connectCheckerRtmp: ConnectCheckerRtmp) {
    private var streaming = false
    private val rtmpPublisher = RtmpPublisher(connectCheckerRtmp)
    private var screenCaptureManager: ScreenCaptureManager? = null
    private var recorder: MediaMP4Recorder? = null

    private val microphoneData = GetMicrophoneData { frame -> audioEncoder2.inputPCMData(frame) }
    private val microphoneManager: MicrophoneManager = MicrophoneManager(microphoneData)
    private val recorderThread = HandlerThread("Recording Thread").apply { start() }

    private val videoData = object : GetVideoData {
        override fun onSpsPps(sps: ByteBuffer, pps: ByteBuffer) {
            if (streaming) rtmpPublisher.setSpsPPs(sps, pps)
        }

        override fun onSpsPpsVps(sps: ByteBuffer, pps: ByteBuffer, vps: ByteBuffer?) {
            if (streaming) rtmpPublisher.setSpsPPs(sps, pps)
        }

        override fun getVideoData(h264Buffer: ByteBuffer, info: MediaCodec.BufferInfo) {
            if (streaming) rtmpPublisher.writeVideo(h264Buffer, info)
            recorder?.writeData(
                MediaMP4Recorder.RecorderData(
                    h264Buffer,
                    info,
                    MediaMP4Recorder.TrackType.VIDEO
                )
            )
        }

        override fun onVideoFormat(mediaFormat: MediaFormat) {
            recorder?.addTrack(
                MediaMP4Recorder.TrackData(
                    MediaMP4Recorder.TrackType.VIDEO,
                    mediaFormat
                )
            )
        }
    }
    private val videoEncoder2: VideoEncoder = VideoEncoder(videoData)


    private val audioData = object : GetAacData {
        override fun getAacData(aacBuffer: ByteBuffer, info: MediaCodec.BufferInfo) {
            if (streaming) rtmpPublisher.writeAudio(aacBuffer, info)
            recorder?.writeData(
                MediaMP4Recorder.RecorderData(
                    aacBuffer,
                    info,
                    MediaMP4Recorder.TrackType.AUDIO
                )
            )
        }

        override fun onAudioFormat(mediaFormat: MediaFormat) {
            recorder?.addTrack(
                MediaMP4Recorder.TrackData(
                    MediaMP4Recorder.TrackType.AUDIO,
                    mediaFormat
                )
            )
        }
    }
    private val audioEncoder2: AudioEncoder = AudioEncoder(audioData)

    private fun prepareAudio(
        bitrate: Int, sampleRate: Int, isStereo: Boolean, echoCanceler: Boolean,
        noiseSuppressor: Boolean
    ): Boolean {
        microphoneManager.createMicrophone(screenCaptureManager?.mediaProjection, sampleRate, isStereo, echoCanceler, noiseSuppressor)
        rtmpPublisher.setIsStereo(isStereo)
        rtmpPublisher.setSampleRate(sampleRate)
        return audioEncoder2.prepareAudioEncoder(
            bitrate, sampleRate, isStereo,
            microphoneManager.maxInputSize
        )
    }

    private fun prepareVideo(
        width: Int,
        height: Int,
        fps: Int,
        bitrate: Int,
        rotation: Int,
        dpi: Int
    ): Boolean {
        return videoEncoder2.prepareVideoEncoder(
            width, height, fps, bitrate, rotation, true, 2,
            FormatVideoEncoder.SURFACE, -1, -1
        )
    }

    private fun prepareEncoder(dimensions: ScreenCaptureManager.ProjectionDimensions): Boolean =
        prepareVideo(
            dimensions.width,
            dimensions.height,
            30,
            Resolution.gtBitrate(dimensions.height),
            0,
            dimensions.density
        ) &&
                prepareAudio(64 * 1024, 44100, true, true, true)


    fun startStreaming(
        rtmpUrl: String,
        dimensions: ScreenCaptureManager.ProjectionDimensions,
        screenCaptureManager: ScreenCaptureManager?,
        cameraManager: TurnipCameraManager?
    ) : Boolean {
        this@StreamManager.screenCaptureManager = screenCaptureManager
        if (prepareEncoder(dimensions)) {
            streaming = true
            videoEncoder2.start()
            audioEncoder2.start()
            //TODO: use videoEncoder2.inputSurface in OpenGl.addMediaCodecSurface()
            //TODO: pass in OpenGl surface 1 instead of videoEncoder2.inputSurface
            screenCaptureManager?.capture(videoEncoder2.inputSurface)
            //TODO: pass in OpenGl surface 2 and uncomment
//            cameraManager?.streamCamera(openGlSurface)
            microphoneManager.start()
            recorder = MediaMP4Recorder(connectCheckerRtmp as Context, recorderThread.looper).apply { startRecording() }
            rtmpPublisher.connect(rtmpUrl, videoEncoder2.width, videoEncoder2.height)
        }
        return streaming
    }

    fun stopStreaming(): String? {
        streaming = false
        microphoneManager.stop()
        videoEncoder2.stop()
        audioEncoder2.stop()
        screenCaptureManager?.stopCapture()
        rtmpPublisher.close()
        return recorder?.stopRecording()
    }
}