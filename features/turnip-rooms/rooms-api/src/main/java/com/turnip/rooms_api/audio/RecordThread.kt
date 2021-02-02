package com.turnip.rooms_api.audio

import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import io.agora.rtc.RtcEngine

class RecordThread internal constructor(var rtcEngine: RtcEngine) : Thread() {
    private val audioRecord: AudioRecord
    private val buffer: ByteArray
    private var stopped = false

    // Starts audio capture. Reads and sends the captured frames until audio capture stops.
    override fun run() {
        try {
            // Start audio recording
            audioRecord.startRecording()
            while (!stopped) {
                // Reads the captured audio frames
                val result = audioRecord.read(buffer, 0, buffer.size)
                if (result >= 0) {
                    // Sends the captured audio frames to the SDK
                    rtcEngine.pushExternalAudioFrame(
                            buffer, System.currentTimeMillis());
                } else {
                    // logRecordError(result);
                }
                //Log.e(TAG, "Data size:" + result);
            }
            audioRecord.release()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun stopRecording() {
        stopped = true
    }


    companion object {
        const val DEFAULT_SAMPLE_RATE = 44100
        const val DEFAULT_CHANNEL_COUNT = 1
        const val DEFAULT_CHANNEL_CONFIG = AudioFormat.CHANNEL_IN_STEREO
    }

    init {
        val bufferSize = AudioRecord.getMinBufferSize(
            DEFAULT_SAMPLE_RATE, DEFAULT_CHANNEL_CONFIG,
            AudioFormat.ENCODING_PCM_16BIT
        )
        audioRecord = AudioRecord(
            MediaRecorder.AudioSource.MIC, DEFAULT_SAMPLE_RATE, DEFAULT_CHANNEL_COUNT,
            AudioFormat.ENCODING_PCM_16BIT, bufferSize
        )
        buffer = ByteArray(bufferSize)
    }
}