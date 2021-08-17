package gg.turnip.streamer.encoder.audio

import android.media.*
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.encoder.audio.AudioRecorderThread.Companion.bufferSize
import gg.turnip.streamer.network.RtmpPublisher
import gg.turnip.screenRecorder.recorder.MediaMP4Recorder
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.BlockingQueue


class MediaAudioEncoder(
    private val rtmpPublisher: RtmpPublisher,
    private val presentationTimeStampOffset: Long,
    private val recorder: MediaMP4Recorder? = null
) {
    private val TAG = MediaAudioEncoder::class.java.name
    companion object {
        private const val QUEUE_SIZE = 1000
        val audioDataQueue: BlockingQueue<AudioRecorderThread.AudioData> =
            ArrayBlockingQueue<AudioRecorderThread.AudioData>(QUEUE_SIZE)
    }

    private val mimeType = MediaFormat.MIMETYPE_AUDIO_AAC

    private val channelCount = 1
    private val bitRate = 128000
    private var timer = 1L
//    private val smaplesPerFrame = 1024 // AAC, bytes/frame/channel
//    private val framesPerBuffer = 25 // AAC, frame/buffer/sec

    private var audioEncoder: MediaCodec? = null

    private var audioRecorderThread: AudioRecorderThread? = null

    private fun configureMediaFormat() = MediaFormat.createAudioFormat(
        mimeType,
        AudioRecorderThread.SAMPLE_AUDIO_RATE_IN_HZ,
        channelCount
    ).apply {
        setInteger(
            MediaFormat.KEY_AAC_PROFILE,
            MediaCodecInfo.CodecProfileLevel.AACObjectLC
        )
        setInteger(
            MediaFormat.KEY_CHANNEL_MASK,
            AudioFormat.CHANNEL_IN_MONO
        )
        setInteger(MediaFormat.KEY_BIT_RATE, bitRate)
        setInteger(MediaFormat.KEY_CHANNEL_COUNT, 1)
        setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, bufferSize)
    }

    fun prepareEncoder() {
        audioEncoder = MediaCodec.createEncoderByType(mimeType).apply {
            setCallback(object : MediaCodec.Callback() {
                override fun onOutputBufferAvailable(
                    codec: MediaCodec,
                    index: Int,
                    info: MediaCodec.BufferInfo
                ) {
                    val byteArray = ByteArray(info.size)
                    /*val pst = (System.nanoTime() / 1000) - presentationTimeStampOffset
                    info.presentationTimeUs = pst*/
                    audioEncoder?.getOutputBuffer(index)?.apply {
//                        get(byteArray, info.offset, info.size)
                        rtmpPublisher.writeAudio(this, info)
//                        recorder?.writeData(MediaMP4Recorder.RecorderData(this, info, MediaMP4Recorder.TrackType.AUDIO))
                    }
                    Log.d(
                        TAG,
                        "OutputBuffer -> ByteArray: ${byteArray.size}, info Size: ${info.size}  time: ${info.presentationTimeUs} | ${Thread.currentThread().name}"
                    )
//                    rtmpPublisher.writeAudio(byteArray, info.size, info.presentationTimeUs)
//                    AVSync.updatePst(info.presentationTimeUs)
                    audioEncoder?.releaseOutputBuffer(index, false)
                }

                override fun onInputBufferAvailable(codec: MediaCodec, index: Int) {
                    //fill buffer with data
                    Log.d(
                        TAG,
                        "Inputbuffer -> Queue size: ${audioDataQueue.size} | ${Thread.currentThread().name}"
                    )
                    val audioData = audioDataQueue.take()
                    Log.d(
                        TAG,
                        "Inputbuffer -> Buffer size: ${audioData?.data?.size
                            ?: null} | ${Thread.currentThread().name}"
                    )
                    var size = 0
                    var pst = 0L
                    var offset = 0
                    audioData?.let {
                        val encoderInputBuffer = audioEncoder?.getInputBuffer(index)
                        encoderInputBuffer?.put(audioData.data)
                        size = it.data.size
                        pst = it.pst
                        offset = it.offset
                        Log.d(
                            TAG,
                            "Inputbuffer -> Buffer size: ${size} | pst: ${pst}  | offset: ${offset} | ${Thread.currentThread().name}"
                        )
//                        audioEncoder?.queueInputBuffer(index, 0, it.data.size, it.pst, 0);
                    }
                    audioEncoder?.queueInputBuffer(index, 0, size, pst, 0);
                }

                override fun onOutputFormatChanged(codec: MediaCodec, format: MediaFormat) {
//                    recorder?.apply {
//                        addTrack(MediaMP4Recorder.TrackData(MediaMP4Recorder.TrackType.AUDIO, format))
//                        startRecording()
//                    }
                }

                override fun onError(codec: MediaCodec, e: MediaCodec.CodecException) {
//                    TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
                }
            })
            configure(configureMediaFormat(), null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            start()
            startRecording()
        }
    }

    private fun startRecording() {
        audioRecorderThread = AudioRecorderThread(presentationTimeStampOffset).apply {
            start()
        }
    }

    fun stopRecording() {
        audioEncoder?.apply {
            stop()
            release()
        }
        audioDataQueue.clear()
        audioEncoder = null
        audioRecorderThread?.stopAudioRecording()
        audioRecorderThread = null
    }
}