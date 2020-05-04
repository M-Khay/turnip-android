package gg.turnip.streamer.encoder.audio

import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.util.Log
import gg.turnip.streamer.encoder.audio.MediaAudioEncoder.Companion.audioDataQueue

class AudioRecorderThread(private val startTime: Long) : Thread() {
    private val TAG = AudioRecorderThread::class.java.name
    data class AudioData(val data: ByteArray, val bufferReadResult: Int, val pst: Long)
    companion object {
        const val SAMPLE_AUDIO_RATE_IN_HZ =
            44100  // 44.1[KHz] is only setting guaranteed to be available on all devices.
        val bufferSize: Int by lazy {
            AudioRecord
                .getMinBufferSize(
                    SAMPLE_AUDIO_RATE_IN_HZ,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
        }
    }

    private var audioRecord: AudioRecord? = null
    private var recording = false

    override fun run() {
        //Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO);
        var bufferReadResult: Int

        audioRecord = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            SAMPLE_AUDIO_RATE_IN_HZ, AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT, bufferSize
        )

        //TODO: divide byte buffersize to 2 to make it short buffer
//        val audioData: Array<ByteArray> = Array(1000) { ByteArray(bufferSize) }
        Log.d(
            TAG,
            "thread running"
        )
        audioRecord?.apply {
            startRecording()
            var data: ByteArray = ByteArray(bufferSize)
            recording = true

            while (recording) {
                bufferReadResult = read(
                    data,
                    0,
                    bufferSize
                )
                Log.d(
                    TAG,
                    "BufferReadResult: ${bufferReadResult}"
                )
                if (bufferReadResult <= 0)
                    break

                val audioData = AudioData(
                    data,
                    bufferReadResult,
                    System.currentTimeMillis() - startTime
                )
                audioDataQueue.offer(audioData)
                Log.d(
                    TAG,
                    "Queuing data ByteArray: ${data.size} | Queue size: ${audioDataQueue.size}| pst: ${audioData.pst}  startTime: ${startTime}| ${Thread.currentThread().name}"
                )
            }
        }
    }

    fun stopAudioRecording() {
        if (audioRecord != null && audioRecord?.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
            recording = false
            audioRecord?.apply {
                Log.d(
                    TAG,
                    "Stopping the recording"
                )
                stop()
                release()
            }
            audioRecord = null
        }
    }


}