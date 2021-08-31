package gg.turnip.screenRecorder.recorder

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.media.MediaCodec
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.provider.MediaStore
import android.provider.OpenableColumns
import gg.turnip.screenRecorder.util.Log
import java.io.File
import java.io.IOException
import java.lang.Exception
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
    var lastVideoPresentationTime: kotlin.Long = 0
    var lastAudioPresentationTime: kotlin.Long = 0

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
    private var startwriting = false

    init {
        setupMuxer()
    }

    private fun setupMuxer() {
        muxer = try {
//            val outputFile = File(
//                context.getExternalFilesDir(
//                    Environment.DIRECTORY_MOVIES
//                ).toString() + "/turnip", "Screen-record-" +
//                        Long.toHexString(System.currentTimeMillis()) + ".mp4"
//            )


//
            val folderName = "Turnip"
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {

                val contentResolver = context.contentResolver

                val contentValues = ContentValues().apply {

                    put(
                        MediaStore.MediaColumns.DISPLAY_NAME, "Screen-record-" +
                                Long.toHexString(System.currentTimeMillis()) + ".mp4"
                    )
                    put(
                        MediaStore.MediaColumns.RELATIVE_PATH,
                        Environment.DIRECTORY_DCIM + File.separator + folderName
                    )
//                put(MediaStore.MediaColumns.IS_PENDING, 1)
                }
//
                val uri =
                    contentResolver.insert(
                        MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                        contentValues
                    )
//            val imagePath = getImageFilePath(uri!!)
//            val filePath =
//                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM + File.separator + folderName)
//            val outputFile = File(filePath, "fileNamse1.mp4")
//                .toString()
//                    contentResolver.
                path = getImageFilePath(uri!!)
                contentResolver.openFile(uri!!, "wrt", null)?.use {
                    MediaMuxer(
                        it.fileDescriptor,
                        MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4
                    )
                }
            } else {
                val filePath =
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM + File.separator + folderName)
                        .toString()

                val outputFile = File(
                    filePath, "Screen-record-" +
                            Long.toHexString(System.currentTimeMillis()) + ".mp4"
                )

                if (outputFile.parentFile.exists().not()) {
                    outputFile.parentFile.mkdirs()
                }
                MediaMuxer(outputFile.canonicalPath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            }
//
        } catch (ioe: IOException) {
            throw java.lang.RuntimeException("MediaMuxer creation failed", ioe)
        }
    }

    fun getImageFilePath(uri: Uri): String? {
        var path: String? = null
        var cursor: Cursor? = context.contentResolver.query(uri, null, null, null, null)
        if (cursor != null) {
            cursor.moveToFirst()
            path = cursor.getString(cursor.getColumnIndex(MediaStore.Images.Media.DATA))
            cursor.close()
        }
        return path
    }

    fun getNameFromContentUri(context: Context, contentUri: Uri?): String? {
        val returnCursor: Cursor? =
            context.contentResolver.query(contentUri!!, null, null, null, null)
        val nameColumnIndex: Int? = returnCursor?.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        returnCursor?.moveToFirst()
        return returnCursor?.getString(nameColumnIndex!!)
    }

    private fun startRecordingProcessing() {
        if (!muxerRunning && isTrackIDsPresent()) {
            muxer?.start()
            muxerRunning = true
            startTime
            Log.d(TAG, "muxer started")
        }
    }

    private fun stopRecordingProcessing() {
        if (muxerRunning) {
//            contentValues?.clear()
//            contentValues?.put(MediaStore.Video.Media.IS_PENDING, 0)
//            context.contentResolver.update(createdVideoUri!!,contentValues,null,null)
            muxerRunning = false
            muxer?.apply {
                stop()
                release()
            }
            muxer = null
            Log.d(TAG, "muxer stopped")
        }
    }

    private fun isTrackIDsPresent(): Boolean {
        val atrackId = trackMap[TrackType.AUDIO] ?: -1
        val vtrackId = trackMap[TrackType.VIDEO] ?: -1

        return atrackId + vtrackId > -1
    }


    private  fun writeDataProcessing(data: RecorderData) {
        val RecorderDataCopy = data
        if (isTrackIDsPresent()) {
            // if tracks were not added at the time of starting, then recorder will not start. So we need to ensure that it is started before adding data
            startRecordingProcessing()
//            RecorderDataCopy.info.presentationTimeUs =
//                (((System.nanoTime() / 1000) - startTime)).toInt().toLong()
//            RecorderDataCopy.info.presentationTimeUs = ((System.currentTimeMillis()/1000) - startTime) +1000
//


            Log.d(
                TAG,
                "WritingData ${RecorderDataCopy.trackType.name} RecorderDataCopy |  pst: ${RecorderDataCopy.info.presentationTimeUs}"
            )
//
//            if (RecorderDataCopy.trackType == TrackType.VIDEO) {
                trackMap[RecorderDataCopy.trackType]?.let {
                    muxer?.writeSampleData(it, RecorderDataCopy.byteBuffer, RecorderDataCopy.info)
                }
//            } else if (RecorderDataCopy.trackType == TrackType.AUDIO) {

//                RecorderDataCopy.info.presentationTimeUs =
//                    ((((System.nanoTime()+3000000) / 1000) - startTime)).toInt().toLong()
//                if (RecorderDataCopy.info.presentationTimeUs > lastAudioPresentationTime) {
//                    Log.d(
//                        TAG,
//                        "writing ${RecorderDataCopy.trackType.name} RecorderDataCopy | size: ${RecorderDataCopy.info.size} | pst: ${RecorderDataCopy.info.presentationTimeUs} | offset: ${RecorderDataCopy.info.offset}"
//                    )
//                    try {
//                    if (startwriting) {
//                    trackMap[RecorderDataCopy.trackType]?.let {
//                        muxer?.writeSampleData(
//                            it,
//                            RecorderDataCopy.byteBuffer,
//                            RecorderDataCopy.info
//                        )
//                    }
//                    }catch ( e: Exception){
//
//                        Log.d("ERRRROR", e.printStackTrace().toString() + "  Message : " +e.localizedMessage)
//                        Log.d("ERRRROR", "LastAudioPresentationTime : $lastAudioPresentationTime , current presentationTIme: ${RecorderDataCopy.info.presentationTimeUs}")
//                    }
//                    lastAudioPresentationTime = RecorderDataCopy.info.presentationTimeUs
//                }
//            }
//            } else {
//
//                if (RecorderDataCopy.info.presentationTimeUs > lastVideoPresentationTime) {
//                    lastVideoPresentationTime = RecorderDataCopy.info.presentationTimeUs
//                    Log.d(
//                        TAG,
//                        "writing ${RecorderDataCopy.trackType.name} RecorderDataCopy | size: ${RecorderDataCopy.info.size} | pst: ${RecorderDataCopy.info.presentationTimeUs} | offset: ${RecorderDataCopy.info.offset}"
//                    )
//                    if (startwriting) {
//                    trackMap[RecorderDataCopy.trackType]?.let {
//                        muxer?.writeSampleData(it, RecorderDataCopy.byteBuffer, RecorderDataCopy.info)
//                    }
//                }
//            }
//                    }
//                }
//            }else{
//
//
//
//                Log.d(
//                    TAG,
//                    "writing ${data.trackType.name} data | size: ${data.info.size} | pst: ${data.info.presentationTimeUs} | offset: ${data.info.offset}"
//                )
//
//
//                if (startwriting) {
//                    trackMap[data.trackType]?.let {
//                        muxer?.writeSampleData(it, data.byteBuffer, data.info)
//                    }
//                }
//            }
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