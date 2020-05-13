package gg.turnip.streamer.network

import android.media.MediaCodec
import net.ossrs.rtmp.ConnectCheckerRtmp
import net.ossrs.rtmp.SrsFlvMuxer
import java.nio.ByteBuffer


class RtmpPublisher(connectCheckerRtp: ConnectCheckerRtmp) {
    private val TAG = RtmpPublisher::class.java.name
    private val srsFlvMuxer = SrsFlvMuxer(connectCheckerRtp)

    fun connect(url: String, width: Int, height: Int) {
        srsFlvMuxer.setVideoResolution(width, height)
        srsFlvMuxer.start(url)
    }

    fun close() {
        srsFlvMuxer.stop()
    }

    fun writeAudio(data: ByteBuffer, info: MediaCodec.BufferInfo) {
        srsFlvMuxer.sendAudio(data, info)
    }

    fun writeVideo(data: ByteBuffer, info: MediaCodec.BufferInfo) {
        srsFlvMuxer.sendVideo(data, info)
    }

    fun setSpsPPs(sps: ByteBuffer, pps: ByteBuffer) {
        srsFlvMuxer.setSpsPPs(sps, pps)
    }

    fun setIsStereo(isStero: Boolean) {
        srsFlvMuxer.setIsStereo(isStero)
    }

    fun setSampleRate(sampleRate: Int) {
        srsFlvMuxer.setSampleRate(sampleRate)
    }
}