package gg.turnip.streamer.encoder.video

import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.util.Log
import android.view.Surface
import gg.turnip.streamer.network.RtmpPublisher
import java.util.logging.Handler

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
) : MediaCodec.Callback() {
    private val TAG = MediaVideoEncoder::class.java.name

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
    private val frameRate = 30
    private var videoEncoder: MediaCodec? = null
    private var inputSurface: Surface? = null

    private fun calcBitRate(uploadSpeed: Int): Int {
        //TODO: get this data from Firebase config
        var bitrate = when (height) {
            in 0..Resolutions.R_320X240.value -> 250000
            in Resolutions.R_320X240.value..Resolutions.R_480X270.value -> 400000
            in Resolutions.R_480X270.value..Resolutions.R_1024X576.value -> 1500000
            in Resolutions.R_1024X576.value..Resolutions.R_1280X720.value -> 4000000
            in Resolutions.R_1280X720.value..Resolutions.R_1600x900.value -> 8000000
            else -> 14000000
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
        val format = MediaFormat.createVideoFormat(mimeTYPE, 640, 480)
        format.setInteger(
            MediaFormat.KEY_COLOR_FORMAT,
            MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface
        )
        format.setInteger(
            MediaFormat.KEY_BIT_RATE,
            1200000
        )
        format.setInteger(MediaFormat.KEY_FRAME_RATE, frameRate)
        format.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, iFrameInterval)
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
        val byteArray = ByteArray(info.size)
        videoEncoder?.getOutputBuffer(index)?.apply {
            get(byteArray, info.offset, info.size)
        }
        val pst = (System.currentTimeMillis() - presentationTimeStampOffset) * 1000
        Log.d(
            TAG,
            "ByteArray: ${byteArray.size}, info Size: ${info.size}  time: ${pst} | ${Thread.currentThread().name}"
        )
        rtmpPublisher.writeVideo(byteArray, info.size, pst)
        videoEncoder?.releaseOutputBuffer(index, false)
    }

    override fun onInputBufferAvailable(codec: MediaCodec, index: Int) {
//        TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
    }

    override fun onOutputFormatChanged(codec: MediaCodec, format: MediaFormat) {
//        TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
    }

    override fun onError(codec: MediaCodec, e: MediaCodec.CodecException) {
//        TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
    }
}