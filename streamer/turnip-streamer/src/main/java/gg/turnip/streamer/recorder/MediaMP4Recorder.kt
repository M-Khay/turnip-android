package gg.turnip.streamer.recorder

import android.content.Context
import android.media.MediaCodec
import android.media.MediaFormat
import android.media.MediaMuxer
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.os.Message
import gg.turnip.streamer.utils.Log
import android.widget.Toast
import java.io.File
import java.io.IOException
import java.lang.Long
import java.nio.ByteBuffer


class MediaMP4Recorder(val context: Context, looper: Looper) : Handler(looper) {

    private val TAG = MediaMP4Recorder::class.java.name

    private var muxer: MediaMuxer? = null
    private var muxerRunning = false
    private var path: String? = null
    private val startTime by lazy {
        System.nanoTime() / 1000
    }

    data class RecorderData(
        val byteBuffer: ByteBuffer,
        val info: MediaCodec.BufferInfo,
        val trackType: TrackType
    )

    data class TrackData(val trackType: TrackType, val format: MediaFormat)

    enum class Action(val action: Int) {
        START(0),
        STOP(1),
        WRITE(3),
        ADD_TRACK(4),
    }

    enum class TrackType(val type: Int) {
        VIDEO(0),
        AUDIO(1)
    }

    private val trackMap = mutableMapOf(TrackType.VIDEO to -1, TrackType.AUDIO to -1)

    init {
        setupMuxer()
    }

    private fun setupMuxer() {
        muxer = try {
            val outputFile = File(
                context.getExternalFilesDir(
                    Environment.DIRECTORY_MOVIES
                ).toString() + "/turnip", "Screen-record-" +
                        Long.toHexString(System.currentTimeMillis()) + ".mp4"
            )
            if (!outputFile.parentFile.exists()) {
                outputFile.parentFile.mkdirs()
            }
            path = outputFile.absolutePath
            MediaMuxer(outputFile.canonicalPath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        } catch (ioe: IOException) {
            throw java.lang.RuntimeException("MediaMuxer creation failed", ioe)
        }
    }

    private fun startRecordingProcessing() {
        if (!muxerRunning && isTrackIDsPresent() ) {
            muxer?.start()
            muxerRunning = true
            startTime
            Log.d(TAG, "muxer started")
        }
    }

    private fun stopRecordingProcessing() {
        if (muxerRunning) {
            muxerRunning = false
            muxer?.apply {
                stop()
                release()
            }
            muxer = null
            Log.d(TAG, "muxer stopped")
        }
    }

    private fun isTrackIDsPresent() : Boolean {
        val atrackId = trackMap[TrackType.AUDIO] ?: -1
        val vtrackId = trackMap[TrackType.VIDEO] ?: -1
        return atrackId+vtrackId > -1
    }

    private fun writeDataProcessing(data: RecorderData) {
        if (isTrackIDsPresent()) {
            // if tracks were not added at the time of starting, then recorder will not start. So we need to ensure that it is started before adding data
            startRecordingProcessing()
//            data.info.presentationTimeUs = /**= 1000L */(System.nanoTime() / 1000) - startTime
            Log.d(TAG, "writing ${data.trackType.name} data | size: ${data.info.size} | pst: ${data.info.presentationTimeUs} | offset: ${data.info.offset }")
            trackMap[data.trackType]?.let {
                muxer?.writeSampleData(it, data.byteBuffer, data.info)
            }
        }
    }

    private fun addTrackProcessing(trackData: TrackData) {
            muxer?.addTrack(trackData.format).let { trackId ->
                if (trackId != null) trackMap[trackData.trackType] = trackId
            }
    }

    override fun handleMessage(msg: Message) {
        when (msg.what) {
            Action.START.action -> startRecordingProcessing()
            Action.ADD_TRACK.action -> addTrackProcessing(msg.obj as TrackData)
            Action.WRITE.action -> writeDataProcessing(msg.obj as RecorderData)
            Action.STOP.action -> stopRecordingProcessing()
        }
    }

    fun startRecording() {
        sendMessage(obtainMessage(Action.START.action))
    }

    fun addTrack(trackData: TrackData) {
        sendMessage(obtainMessage(Action.ADD_TRACK.action, trackData))
    }

    /**
     * Returns storage path
     */
    fun stopRecording(): String? {
        sendMessage(obtainMessage(Action.STOP.action))
        return path
    }

    fun writeData(recordData: RecorderData) {
        sendMessage(obtainMessage(Action.WRITE.action, recordData))
    }
}