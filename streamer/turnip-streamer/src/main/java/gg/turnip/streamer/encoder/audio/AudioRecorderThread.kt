package gg.turnip.streamer.encoder.audio

import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.encoder.audio.MediaAudioEncoder.Companion.audioDataQueue
import java.nio.ByteBuffer

class AudioRecorderThread(private val startTime: Long) : Thread() {
    private val TAG = AudioRecorderThread::class.java.name
    data class AudioData(val data: ByteArray,val offset: Int, val bufferReadResult: Int, val pst: Long)
    companion object {
        const val SAMPLE_AUDIO_RATE_IN_HZ =
            44100  // 44.1[KHz] is only setting guaranteed to be available on all devices.
        private const val samplesPerFrame = 1024
        private const val framesPerBuffer = 2
        val bufferSize: Int by lazy {
            val calcBufferSize = samplesPerFrame * framesPerBuffer
            val minBufferSize =  AudioRecord
                .getMinBufferSize(
                    SAMPLE_AUDIO_RATE_IN_HZ,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
//            if (calcBufferSize < minBufferSize) { (minBufferSize/samplesPerFrame + 1) * framesPerBuffer * 2 } else calcBufferSize
            minBufferSize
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
                if (bufferReadResult in listOf<Int>(AudioRecord.ERROR_BAD_VALUE, AudioRecord.ERROR_INVALID_OPERATION)) {
                    Log.d(
                        TAG,
                        "Audio recording stopped as read result is $bufferReadResult"
                    )
                    break
                }

                val audioData = AudioData(
                    data,
                    0,
                    bufferReadResult,
                    (System.nanoTime() / 1000) - startTime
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