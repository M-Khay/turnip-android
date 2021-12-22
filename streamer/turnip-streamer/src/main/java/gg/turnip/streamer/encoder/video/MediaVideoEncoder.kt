package gg.turnip.streamer.encoder.video

import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import gg.turnip.streamer.utils.Log
import android.view.Surface
import gg.turnip.streamer.network.RtmpPublisher
//import gg.turnip.screenRecorder.recorder.VideoRecorder

/**
 * Detail about bitrate and frame rate can be found at
 * https://www.ezs3.com/public/What_bitrate_should_I_use_when_encoding_my_video_How_do_I_optimize_my_video_for_the_web.cfm
 */
//TODO: This class will take RTMPStreamer object to stream content to it, will be calling in #onOutputBufferAvailable
class MediaVideoEncoder(
    private val width: Int,
    private val height: Int,
    private val rtmpPublisher: RtmpPublisher,
    private val presentationTimeStampOffset: Long
//    private val recorder: VideoRecorder? = null
) : MediaCodec.Callback() {
    private val TAG = MediaVideoEncoder::class.java.name
    private var timer = 1L

    enum class Resolutions(val value: Int) {
        R_320X240(240),
        R_480X270(270),
        R_1024X576(576),
        R_1280X720(720),
        R_1600x900(900),
        R_1920X1080(1080)
    }

    private val mimeTYPE = MediaFormat.MIMETYPE_VIDEO_AVC
    private val iFrameInterval = 2 // as recommended by twitch https://stream.twitch.tv/encoding/
    private val frameRate
        get() =  when (height) {
            Resolution.ResolutionValue.RESOLUTION_1440P.screenHeight,
            Resolution.ResolutionValue.RESOLUTION_1080P.screenHeight -> 60
            else -> 30
        }

    private var videoEncoder: MediaCodec? = null
    private var inputSurface: Surface? = null

    private fun calcBitRate(uploadSpeed: Int): Int {
        //TODO: get this data from Firebase config
//        return (0.25f * frameRate * width * height).toInt()
        var bitrate = when (height) {
            Resolution.ResolutionValue.RESOLUTION_1440P.screenHeight -> 12000000
            Resolution.ResolutionValue.RESOLUTION_1080P.screenHeight -> 8000000
            Resolution.ResolutionValue.RESOLUTION_720P.screenHeight -> 6000000
            Resolution.ResolutionValue.RESOLUTION_480P.screenHeight -> 2000000
            Resolution.ResolutionValue.RESOLUTION_360P.screenHeight -> 2000000
            Resolution.ResolutionValue.RESOLUTION_QVGA.screenHeight ->1000000
            else -> 1000000
        }

        return bitrate

//            if (mIncomingHeight >= 720) {
//                bitrate = 850000
//            } else if (mIncomingHeight >= 480) {
//                bitrate = 550000
//            } else if (mIncomingHeight >= 360) {
//                bitrate = 450000
//            } else if (mIncomingHeight >= 288) {
//                bitrate = 350000
//            } else if (mIncomingHeight >= 240) {
//                bitrate = 250000
//            } else  //if (mIncomingHeight >= 144)
//            {
//                bitrate = 100000
//            }
    }

    private fun createMediaFormat(): MediaFormat {
        val format = MediaFormat.createVideoFormat(mimeTYPE, width, height)
        format.setInteger(
            MediaFormat.KEY_COLOR_FORMAT,
            MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface
        )
        format.setInteger(MediaFormat.KEY_PROFILE, MediaCodecInfo.CodecProfileLevel.AVCProfileBaseline)
        format.setInteger(MediaFormat.KEY_LEVEL, MediaCodecInfo.CodecProfileLevel.AVCLevel13)
        format.setInteger(
            MediaFormat.KEY_BIT_RATE,
            calcBitRate(0)
        )
        format.setInteger(MediaFormat.KEY_FRAME_RATE, frameRate)
        format.setInteger(MediaFormat.KEY_CAPTURE_RATE, frameRate)
        format.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, iFrameInterval)
        format.setInteger(MediaFormat.KEY_INTRA_REFRESH_PERIOD, 10)
        format.setInteger(MediaFormat.KEY_CHANNEL_COUNT, 1)
        format.setInteger(MediaFormat.KEY_REPEAT_PREVIOUS_FRAME_AFTER, 1000000/frameRate)
        format.setInteger(MediaFormat.KEY_ROTATION, 90)
        return format
    }

    fun prepareEncoder(uploadSpeed: Int): Surface? {
        val format = createMediaFormat()
        videoEncoder = MediaCodec.createEncoderByType(mimeTYPE).apply {
            setCallback(this@MediaVideoEncoder)
            configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
        }
        inputSurface = videoEncoder?.createInputSurface()
        videoEncoder?.start()
        return inputSurface
    }

    fun stopEncoder() {
        videoEncoder?.run {
            stop()
            release()
        }
        videoEncoder = null
    }

    override fun onOutputBufferAvailable(
        codec: MediaCodec,
        index: Int,
        info: MediaCodec.BufferInfo
    ) {
        val pst = (System.nanoTime() / 1000) - presentationTimeStampOffset
        val byteArray = ByteArray(info.size)
        videoEncoder?.getOutputBuffer(index)?.apply {
            get(byteArray, info.offset, info.size)
            info.presentationTimeUs = pst
            rtmpPublisher.writeVideo(this, info)
//            recorder?.writeData(MediaMP4Recorder.RecorderData(this, info, MediaMP4Recorder.TrackType.VIDEO))
        }
        Log.d(
            TAG,
            "ByteArray: ${byteArray.size}, info Size: ${info.size}  time: ${pst} | ${Thread.currentThread().name}"
        )
//        AVSync.updatePst(info.presentationTimeUs)
//        rtmpPublisher.writeVideo(byteArray, info.size, info.presentationTimeUs)
        videoEncoder?.releaseOutputBuffer(index, false)
    }

    override fun onInputBufferAvailable(codec: MediaCodec, index: Int) {
//        TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
    }

    override fun onOutputFormatChanged(codec: MediaCodec, format: MediaFormat) {
        Log.d(
            TAG,
            "Video Encoder Output format changes width:${format.getInteger(MediaFormat.KEY_WIDTH)} height:${format.getInteger(MediaFormat.KEY_HEIGHT)}"
        )
        rtmpPublisher.setSpsPPs(format.getByteBuffer("csd-0")!!, format.getByteBuffer("csd-1")!!)
//        recorder?.apply {
//            addTrack(MediaMP4Recorder.TrackData(MediaMP4Recorder.TrackType.VIDEO, format))
//            startRecording()
//        }
    }

    override fun onError(codec: MediaCodec, e: MediaCodec.CodecException) {
//        TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
    }
}