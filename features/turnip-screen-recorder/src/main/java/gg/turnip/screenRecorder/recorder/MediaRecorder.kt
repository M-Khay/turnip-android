package gg.turnip.screenRecorder.recorder

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.media.MediaCodec
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import gg.turnip.screenRecorder.util.CodecUtil
import gg.turnip.screenRecorder.recorder.RtpConstants.IDR
import java.io.File
import kotlin.experimental.and


class MediaRecorder(val context: Context) {
    var status: Status = Status.STOPPED
        private set
    private var mediaMuxer: MediaMuxer? = null
    private var videoFormat: MediaFormat? = null
    private var audioFormat: MediaFormat? = null
    private var videoTrack: Int = -1
    private var audioTrack: Int = -1
    private var listener: Listener? = null

    //Pause/Resume
    private var pauseMoment: Long = 0
    private var pauseTime: Long = 0
    private val videoInfo: android.media.MediaCodec.BufferInfo =
        android.media.MediaCodec.BufferInfo()
    private val audioInfo: android.media.MediaCodec.BufferInfo =
        android.media.MediaCodec.BufferInfo()
    private var videoMime: String = CodecUtil.H264_MIME
    private var isOnlyAudio: Boolean = false
    private var isOnlyVideo: Boolean = false

    enum class Status {
        STARTED, STOPPED, RECORDING, PAUSED, RESUMED
    }

    interface Listener {
        fun onStatusChange(status: Status?)
    }

    private fun getRecordingPath(): String? {
        val folderName = "Turnip Video"
        return if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {

            val contentResolver = context.contentResolver

            val contentValues = ContentValues().apply {

                put(
                    MediaStore.MediaColumns.DISPLAY_NAME, "Screen-record-" +
                            java.lang.Long.toHexString(System.currentTimeMillis()) + ".mp4"
                )
                put(
                    MediaStore.MediaColumns.RELATIVE_PATH,
                    Environment.DIRECTORY_DCIM + File.separator + folderName
                )
            }

            val uri = contentResolver.insert(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                contentValues
            )
            getImageFilePath(uri)
        } else {
            val filePath =
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM + File.separator + folderName)
                    .toString()

            val outputFile = File(
                filePath, "Screen-record-" +
                        java.lang.Long.toHexString(System.currentTimeMillis()) + ".mp4"
            )

            if (outputFile.parentFile.exists().not()) {
                outputFile.parentFile.mkdirs()
            }
            outputFile.canonicalPath
        }
    }

    private fun getImageFilePath(uri: Uri?): String? {
        var path: String? = null
        uri?.run {
            var cursor: Cursor? = context.contentResolver.query(this, null, null, null, null)
            if (cursor != null) {
                cursor.moveToFirst()
                path = cursor.getString(cursor.getColumnIndex(MediaStore.Images.Media.DATA))
                cursor.close()
            }
        }
        return path
    }

    fun startRecord(listener: Listener? = null) {
        getRecordingPath()?.let { path ->
            mediaMuxer = MediaMuxer(path, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            this.listener = listener
            status = Status.STARTED
            listener?.onStatusChange(status)
            if (isOnlyAudio && audioFormat != null) init()
        } ?: throw Exception("Unable to create recording file")
    }

    fun stopRecord() {
        status = Status.STOPPED
        if (mediaMuxer != null) {
            try {
                mediaMuxer?.stop()
                mediaMuxer?.release()
            } catch (ignored: java.lang.Exception) {
            }
        }
        mediaMuxer = null
        videoTrack = -1
        audioTrack = -1
        pauseMoment = 0
        pauseTime = 0
        listener?.onStatusChange(status)
    }

    fun setVideoMime(videoMime: String) {
        this.videoMime = videoMime
    }

    val isRunning: Boolean
        get() = (status == Status.STARTED
                ) || (status == Status.RECORDING
                ) || (status == Status.RESUMED
                ) || (status == Status.PAUSED)
    val isRecording: Boolean
        get() {
            return status == Status.RECORDING
        }

    fun resetFormats() {
        videoFormat = null
        audioFormat = null
    }

    fun pauseRecord() {
        if (status == Status.RECORDING) {
            pauseMoment = System.nanoTime() / 1000
            status = Status.PAUSED
            listener?.onStatusChange(status)
        }
    }

    fun resumeRecord() {
        if (status == Status.PAUSED) {
            pauseTime += System.nanoTime() / 1000 - pauseMoment
            status = Status.RESUMED
            listener?.onStatusChange(status)
        }
    }

    private fun isKeyFrame(videoBuffer: java.nio.ByteBuffer): Boolean {
        val header: ByteArray = ByteArray(5)
        videoBuffer.duplicate().get(header, 0, header.size)
        return (videoMime == CodecUtil.H264_MIME) && (header[4] and 0x1F).toInt() == IDR
    }

    private fun write(
        track: Int,
        byteBuffer: java.nio.ByteBuffer,
        info: MediaCodec.BufferInfo
    ) {
        try {
            mediaMuxer?.writeSampleData(track, byteBuffer, info)
        } catch (e: java.lang.IllegalStateException) {
            android.util.Log.i(TAG, "Write error", e)
        } catch (e: java.lang.IllegalArgumentException) {
            android.util.Log.i(TAG, "Write error", e)
        }
    }

    private fun init() {
        mediaMuxer?.apply {
            if (!isOnlyVideo) audioTrack = audioFormat?.let { addTrack(it) } ?: -1
            mediaMuxer?.start()
            status = Status.RECORDING
            listener?.onStatusChange(status)
        }
    }

    fun recordVideo(
        videoBuffer: java.nio.ByteBuffer,
        videoInfo: android.media.MediaCodec.BufferInfo
    ) {
        if ((status == Status.STARTED) && (videoFormat != null) && (audioFormat != null || isOnlyVideo)) {
            if (videoInfo.flags == MediaCodec.BUFFER_FLAG_KEY_FRAME || isKeyFrame(videoBuffer)) {
                videoTrack = videoFormat?.let { mediaMuxer?.addTrack(it) } ?: -1
                init()
            }
        } else if (status == Status.RESUMED && ((videoInfo.flags == MediaCodec.BUFFER_FLAG_KEY_FRAME
                    || isKeyFrame(videoBuffer)))
        ) {
            status = Status.RECORDING
            listener?.onStatusChange(status)
        }
        if (status == Status.RECORDING) {
            updateFormat(this.videoInfo, videoInfo)
            write(videoTrack, videoBuffer, this.videoInfo)
        }
    }

    fun recordAudio(
        audioBuffer: java.nio.ByteBuffer,
        audioInfo: android.media.MediaCodec.BufferInfo
    ) {
        if (status == Status.RECORDING) {
            updateFormat(this.audioInfo, audioInfo)
            write(audioTrack, audioBuffer, this.audioInfo)
        }
    }

    fun setVideoFormat(videoFormat: MediaFormat?, isOnlyVideo: Boolean) {
        this.videoFormat = videoFormat
        this.isOnlyVideo = isOnlyVideo
    }

    fun setAudioFormat(audioFormat: MediaFormat?, isOnlyAudio: Boolean) {
        this.audioFormat = audioFormat
        this.isOnlyAudio = isOnlyAudio
        if (isOnlyAudio && (status == Status.STARTED)
        ) {
            init()
        }
    }

    fun setVideoFormat(videoFormat: MediaFormat?) {
        setVideoFormat(videoFormat, false)
    }

    fun setAudioFormat(audioFormat: MediaFormat?) {
        setAudioFormat(audioFormat, false)
    }

    //We can't reuse info because could produce stream issues
    private fun updateFormat(
        newInfo: android.media.MediaCodec.BufferInfo,
        oldInfo: android.media.MediaCodec.BufferInfo
    ) {
        newInfo.flags = oldInfo.flags
        newInfo.offset = oldInfo.offset
        newInfo.size = oldInfo.size
        newInfo.presentationTimeUs = oldInfo.presentationTimeUs - pauseTime
    }

    companion object {
        private const val TAG: String = "MediaRecorder"
    }
}
