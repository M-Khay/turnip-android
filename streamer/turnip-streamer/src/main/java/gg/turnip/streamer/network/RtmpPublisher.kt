package gg.turnip.streamer.network

import android.media.MediaCodec
import net.ossrs.rtmp.ConnectCheckerRtmp
import net.ossrs.rtmp.FLVMuxerListener
import net.ossrs.rtmp.SrsFlvMuxer
import java.nio.ByteBuffer



// use this connectCheckerRtp , to get bitrate updates from either BitrateManager or directly from conectcheckerRtp

class RtmpPublisher(connectCheckerRtp: ConnectCheckerRtmp, muxerListener: FLVMuxerListener ) {
    private val TAG = RtmpPublisher::class.java.name

    private val srsFlvMuxer = SrsFlvMuxer(connectCheckerRtp,muxerListener)

    fun isConnected(): Boolean = srsFlvMuxer.isConnected

    fun connect(url: String, width: Int, height: Int, retries: Int) {
        srsFlvMuxer.setVideoResolution(width, height)
        setRetries(retries)
        srsFlvMuxer.start(url)
    }

    fun setRetries(retries: Int) {
        srsFlvMuxer.setReTries(retries)
    }

    fun close() {
        srsFlvMuxer.stop()
    }

    fun forceReconnect() {
        srsFlvMuxer.forceReconnect()
    }

    fun reconnect(): Boolean {
        return srsFlvMuxer.reConnect(1000)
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