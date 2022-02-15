package gg.turnip.android.recorder

import android.content.ContentValues
import android.database.Cursor
import android.media.MediaFormat
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.provider.MediaStore
import android.provider.MediaStore.MediaColumns.DISPLAY_NAME
import gg.turnip.android.recorder_api.RecorderCallbackListener
import gg.turnip.android.recorder_api.ScreenRecorderApi
import gg.turnip.android.recorder_api.ScreenRecorderApi.Companion.RECORD_FOLDER
import gg.turnip.screenRecorder.recorder.MediaRecorder
import java.io.File
import java.util.*

class ScreenRecorderApiImpl(val context: android.content.Context) : ScreenRecorderApi {
    private var recorder: MediaRecorder? = null
    private var currentRecordingFilePath: File? = null

    private fun getRecordingPath(): String? {
        val folderName = RECORD_FOLDER
        return if (false && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {

            val contentResolver = context.contentResolver

            val contentValues = ContentValues().apply {

                put(
                    MediaStore.Video.Media.DISPLAY_NAME, "Screen-record-" +
                            java.lang.Long.toHexString(System.currentTimeMillis()) + ".mp4"
                )
                put(
                    MediaStore.Video.Media.RELATIVE_PATH,
                    Environment.DIRECTORY_DCIM + File.separator + folderName
                )
                put(
                    MediaStore.Video.Media.MIME_TYPE,"video/mp4"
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
                filePath, "Turnip-Screen-record-" +
                        java.lang.Long.toHexString(System.currentTimeMillis()) + ".mp4"
            )

            currentRecordingFilePath = outputFile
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
                path = cursor.getString(cursor.getColumnIndex(MediaStore.Video.Media.DATA))
                cursor.close()
            }
        }
        return path
    }

    override fun initializeRecorder() {
        recorder = MediaRecorder()
    }

    override fun startRecorder(callbackListener: RecorderCallbackListener) {
        recorder?.startRecord(getRecordingPath(), callbackListener)
    }

    override fun setVideoFormat(videoFormat: MediaFormat?) {
        recorder?.setVideoFormat(videoFormat)
    }

    override fun setAudioFormat(audioFormat: MediaFormat?) {
        recorder?.setAudioFormat(audioFormat)
    }

    override fun writeAudio(
        audioBuffer: java.nio.ByteBuffer,
        audioInfo: android.media.MediaCodec.BufferInfo
    ) {
        recorder?.recordAudio(audioBuffer, audioInfo)
    }

    override fun writeVideo(
        videoBuffer: java.nio.ByteBuffer,
        videoInfo: android.media.MediaCodec.BufferInfo
    ) {
        recorder?.recordVideo(videoBuffer, videoInfo)
    }

    override fun stopRecorder() {
        recorder?.stopRecord()
        currentRecordingFilePath?.let {
            MediaScannerConnection.scanFile(context, arrayOf(it.toString()),
                Array<String>(1) { "video/mp4" }, null
            )
        }
    }

    override fun isRecording(): Boolean = recorder?.isRecording ?: false
    override fun isRecordingStopped(): Boolean = recorder?.isRunning != true

    override fun pauseRecorder() {
        recorder?.pauseRecord()
    }

    override fun resumeRecorder() {
        recorder?.resumeRecord()
    }
}