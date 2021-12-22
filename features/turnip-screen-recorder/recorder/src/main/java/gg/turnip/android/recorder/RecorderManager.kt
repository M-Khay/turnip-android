/*
package gg.turnip.android.recorder

import android.content.ContentValues
import android.content.Context
import android.media.*
import android.media.projection.MediaProjection
import android.os.*
import android.provider.MediaStore
import android.util.Log
import gg.turnip.android.recorder.util.AudioPostProcessEffect
import gg.turnip.android.recorder.util.FileUtil
import gg.turnip.android.recorder.util.FileUtil.getFileFromUri
import gg.turnip.android.recorder.util.FileUtil.mergeAudioFiles
import gg.turnip.android.recorder.util.PCMToMp4Convertor
import gg.turnip.android.recorder_api.CallbackListener
import gg.turnip.android.recorder_api.data.RecorderData
import gg.turnip.android.recorder_api.data.TrackData
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.App
import java.io.File
import java.io.FileOutputStream
import java.lang.Long

class RecorderManager(val context: Context, val callbackListener: CallbackListener) :
    PCMToMp4Convertor.ProgressUpdater {

    val TAG = RecorderManager::class.java.name

    private val recorderThread = HandlerThread("Recording Thread")
    private val mainHandler = Handler(Looper.getMainLooper())


    private var internalAudioRecord: AudioRecord? = null
    private var micAudioRecord: AudioRecord? = null
    private var videoRecorder: VideoRecorder? = null

    private var INTERNAL_AUDIO_FILE_PATH: String? = null
    private var MIC_AUDIO_FILE_PATH: String? = null
    private var VIDEO_FILE_PATH: String? = null

    private var AUDIO_FILE_DIR : String? = null

    var internalAudioFileOutputStream: FileOutputStream? = null
    var micAudioFileOutputStream: FileOutputStream? = null

    private var sampleRate = 44100 //hz
    private val audioFormat = AudioFormat.ENCODING_PCM_16BIT
    private var channel = AudioFormat.CHANNEL_IN_STEREO
    private val source = MediaRecorder.AudioSource.MIC
    private val isStereo = false

    private var recording = false
    private var isRecordingStopped = false

    private var recordAudio: Boolean = true
    private var recordMicAudio: Boolean = true
    private var recordInternalAudio: Boolean = true
    private var internalAudioFactor:Float = 1.0f



    fun initializeRecorderManager(mediaProjection: MediaProjection?) {
        mediaProjection?.let {
            createInternalMicrophone(mediaProjection, sampleRate, isStereo)
        }
        createMicRecorder()
    }

    fun startVideoRecording() {
        recording = true
        recorderThread.start()
        videoRecorder = VideoRecorder(
            context,
            recorderThread.looper
        ).apply { startRecording() }
    }


    fun startAudioRecording(
        recordAudio: Boolean,
        recordInternalAudio: Boolean,
        recordMicAudio: Boolean,
        internalAudioFactor: Float
    ) {
        recording = true
        this.recordAudio = recordAudio
        this.recordInternalAudio = recordInternalAudio
        this.recordMicAudio = recordMicAudio
        this.internalAudioFactor = internalAudioFactor
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val internalAudioThread = Thread {
                val BUFFER_SIZE = 2 * AudioRecord.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_IN_STEREO,
                    AudioFormat.ENCODING_PCM_16BIT
                );
                val buffer = ByteArray(BUFFER_SIZE)
                internalAudioRecord?.startRecording()


                while (recording) {
                    synchronized(internalAudioFileOutputStream!!) {
                        val read = internalAudioRecord?.read(buffer, 0, buffer.size)
                        internalAudioFileOutputStream?.write(buffer, 0, read!!)
                    }

                }
                internalAudioRecord?.stop()
                internalAudioRecord?.release()
                internalAudioFileOutputStream?.close()
            }
            if (recordInternalAudio)
                internalAudioThread.start()

        }
        val micAudioRecordThread = Thread {

            val BUFFER_SIZE = 2 * AudioRecord.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_IN_STEREO,
                AudioFormat.ENCODING_PCM_16BIT
            );
            val buffer = ByteArray(BUFFER_SIZE)
            micAudioRecord?.startRecording()

            while (recording) {
                synchronized(micAudioFileOutputStream!!) {
                    val read = micAudioRecord?.read(buffer, 0, buffer.size)
                    micAudioFileOutputStream?.write(buffer, 0, read!!)
                }

            }
            micAudioRecord?.stop()
            micAudioRecord?.release()
            micAudioFileOutputStream?.close()
        }

        if (recordMicAudio)
            micAudioRecordThread.start()
    }

    fun stopRecording() {
        isRecordingStopped = true
        recording = false
        VIDEO_FILE_PATH = videoRecorder?.stopRecording()
        mergeAndSaveRecording()

    }

    fun addVideoTrack(trackData: TrackData) {
        videoRecorder?.addTrack(trackData)
    }

    fun onNewVideoDataAvailable(data: RecorderData) {
        videoRecorder?.writeData(recordData = data)
    }


    private fun createInternalMicrophone(
        mediaProjection: MediaProjection,
        sampleRate: Int,
        isStereo: Boolean
    ) {
        //TODO: Check user preference, if selected and Android 10+ then record internal audio
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                createInternalMicrophone(
                    AudioPlaybackCaptureConfiguration.Builder(mediaProjection)
                        .addMatchingUsage(AudioAttributes.USAGE_GAME)
                        .addMatchingUsage(AudioAttributes.USAGE_MEDIA)
                        .addMatchingUsage(AudioAttributes.USAGE_UNKNOWN)
                        .addMatchingUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                        .addMatchingUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION_SIGNALLING)
                        .build(), sampleRate, isStereo
                )
            } catch (e: UnsupportedOperationException) {
                e.printStackTrace()
//                track(context, Constants.Analytics.UNABLE_TO_INITIALIZE_INTERNAL_AUDIO)
                App.getAPI(TurnipCrashReportingApi::class.java)!!.logException(e)
            }
        }
    }

    fun createInternalMicrophone(
        config: AudioPlaybackCaptureConfiguration?,
        sampleRate: Int,
        isStereo: Boolean
    ) {
        val folderName = "Audio"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            this.sampleRate = sampleRate
            if (isStereo) channel = AudioFormat.CHANNEL_IN_MONO
            internalAudioRecord = AudioRecord.Builder()
                .setAudioPlaybackCaptureConfig(config!!)
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(audioFormat)
                        .setSampleRate(sampleRate)
                        .setChannelMask(channel)
                        .build()
                )
                .setBufferSizeInBytes(getPcmBufferSize())
                .build()
            val chl = if (isStereo) "Stereo" else "Mono"
            Log.i(TAG, "Internal microphone created, " + sampleRate + "hz, " + chl)
            val audioPostProcessEffect =
                AudioPostProcessEffect(internalAudioRecord?.audioSessionId ?: 0)
            audioPostProcessEffect.enableEchoCanceler()
            audioPostProcessEffect.enableNoiseSuppressor()
            audioPostProcessEffect.enableAutoGainControl()

            val contentResolver = context.contentResolver
            val fileName = "Internal-Audio-record-" +
                    java.lang.Long.toHexString(System.currentTimeMillis())
            val contentValuesInternalAudio = ContentValues().apply {
                put(
                    MediaStore.MediaColumns.DISPLAY_NAME, fileName
                )
                put(
                    MediaStore.MediaColumns.RELATIVE_PATH,
                    Environment.DIRECTORY_DCIM + File.separator + folderName
                )
//                put(
//                    MediaStore.MediaColumns.MIME_TYPE, MediaFormat.MIMETYPE_AUDIO_RAW
//
//                )
            }
            val uriInternalAudio =
                contentResolver.insert(
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                    contentValuesInternalAudio
                )
            INTERNAL_AUDIO_FILE_PATH = getFileFromUri(uriInternalAudio!!, context)

            val file = File(INTERNAL_AUDIO_FILE_PATH)
            internalAudioFileOutputStream = file.outputStream()

        }
//        else {
//            val filePath =
//                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM + File.separator + folderName)
//                    .toString()
//
//            val outputFile = File(
//                filePath, "Internal-Audio-record-" +
//                        Long.toHexString(System.currentTimeMillis()) + ".mp4"
//            )
//
//            if (outputFile.parentFile.exists().not()) {
//                outputFile.parentFile.mkdirs()
//            }
//
//            INTERNAL_AUDIO_FILE_PATH = filePath + File.separator + outputFile.name
//            internalAudioFileOutputStream = outputFile.outputStream()
//
//        }
    }

    fun createMicRecorder() {
        micAudioRecord = AudioRecord(
            MediaRecorder.AudioSource.MIC, sampleRate, channel, audioFormat,
            getPcmBufferSize()
        )
        val audioPostProcessEffect = AudioPostProcessEffect(micAudioRecord?.audioSessionId ?: 0)
        audioPostProcessEffect.enableEchoCanceler()
        audioPostProcessEffect.enableNoiseSuppressor()
        audioPostProcessEffect.enableAutoGainControl()

        val contentResolver = context.contentResolver

        val micFileName = "Mic-Audio-record-" +
                java.lang.Long.toHexString(System.currentTimeMillis())
        val folderName = "Audio"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {


            val contentValuesInternalAudio = ContentValues().apply {
                put(
                    MediaStore.MediaColumns.DISPLAY_NAME, micFileName
                )
                put(
                    MediaStore.MediaColumns.RELATIVE_PATH,
                    Environment.DIRECTORY_DCIM + File.separator + folderName
                )

            }
            val uriMicAudio =
                contentResolver.insert(
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                    contentValuesInternalAudio
                )

            val micAudioFileLocation = getFileFromUri(uriMicAudio!!, context)

            MIC_AUDIO_FILE_PATH = micAudioFileLocation

            val file = File(MIC_AUDIO_FILE_PATH)
            micAudioFileOutputStream = file.outputStream()
        } else {

            val filePath =
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM + File.separator + folderName)
                    .toString()

            val outputFile = File(
                filePath, "Mic-Audio-record-" +
                        Long.toHexString(System.currentTimeMillis()) + ".mp4"
            )

            if (outputFile.parentFile.exists().not()) {
                outputFile.parentFile.mkdirs()
            }

            MIC_AUDIO_FILE_PATH = filePath + File.separator + outputFile.name
            micAudioFileOutputStream = outputFile.outputStream()

        }

    }


    private fun mergeAndSaveRecording() {

        val saveFileThread = Thread {
            val contentResolver = context.contentResolver
            var convertedFilePath: String? = null
            var dstMediaPath: String? = null
            val folderName: String = "Audio"
            mainHandler.post {
                callbackListener.onRecordingSavingProgress(10)
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {

                val contentValues = ContentValues().apply {

                    put(
                        MediaStore.MediaColumns.DISPLAY_NAME, "Merged-Audio-FILE" +
                                java.lang.Long.toHexString(System.currentTimeMillis())
                    )
                    put(
                        MediaStore.MediaColumns.RELATIVE_PATH,
                        Environment.DIRECTORY_DCIM + File.separator + folderName
                    )
                }

                val uri =
                    contentResolver.insert(
                        MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                        contentValues
                    )
                dstMediaPath = getFileFromUri(uri!!, context)
            } else {

                val filePath =
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM + File.separator + folderName)
                        .toString()

                val outputFile = File(
                    filePath, "Mic-Audio-record-" +
                            Long.toHexString(System.currentTimeMillis()) + ".mp4"
                )

                if (outputFile.parentFile.exists().not()) {
                    outputFile.parentFile.mkdirs()
                }

                dstMediaPath = filePath + File.separator + outputFile.name

            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                Log.d(TAG, "MergePcmFile caled")
                when (recordAudio) {
                    true -> {
                        if (recordInternalAudio && recordMicAudio) {
                            val finalMergedFile =
                                mergeAudioFiles(
                                    MIC_AUDIO_FILE_PATH!!,
                                    INTERNAL_AUDIO_FILE_PATH!!,
                                    context,
                                    internalAudioFactor
                                )
                            mainHandler.post {
                                callbackListener.onRecordingSavingProgress(30)
                            }

                            Log.d(TAG, "MergePcmFile Successful")
                            Log.d(TAG, "PCMToMp4convertor called")


                            convertedFilePath =
                                PCMToMp4Convertor().convertFile(finalMergedFile, dstMediaPath, this)
                            FileUtil.mergeMp4Files(context, convertedFilePath, VIDEO_FILE_PATH!!)

                        } else {
                            if (recordInternalAudio) {
                                convertedFilePath =
                                    PCMToMp4Convertor().convertFile(
                                        INTERNAL_AUDIO_FILE_PATH,
                                        dstMediaPath,
                                        this
                                    )
                                callbackListener.onRecordingSavingProgress(80)
                                FileUtil.mergeMp4Files(
                                    context,
                                    convertedFilePath,
                                    VIDEO_FILE_PATH!!
                                )
                            }
                            if (recordMicAudio) {

                                convertedFilePath =
                                    PCMToMp4Convertor().convertFile(
                                        MIC_AUDIO_FILE_PATH,
                                        dstMediaPath,
                                        this
                                    )
                                callbackListener.onRecordingSavingProgress(80)

                                FileUtil.mergeMp4Files(
                                    context,
                                    convertedFilePath,
                                    VIDEO_FILE_PATH!!
                                )
                            }


                        }
                    }
                    false -> {

                        FileUtil.mergeMp4Files(context, null, VIDEO_FILE_PATH!!)

                    }
                }

                callbackListener.onRecordingSavingProgress(80)


            } else {
                when (recordAudio) {
                    true -> {
                        if(recordMicAudio) {
                            convertedFilePath =
                                PCMToMp4Convertor().convertFile(
                                    MIC_AUDIO_FILE_PATH,
                                    dstMediaPath,
                                    this
                                )
                        } else{
                            convertedFilePath = null
                        }
                        callbackListener.onRecordingSavingProgress(80)

                    }
                    false -> {
                        convertedFilePath = null

                    }
                }

                FileUtil.mergeMp4Files(context, convertedFilePath, VIDEO_FILE_PATH!!)

            }
//            FileUtil.mergeMp4Files(context, convertedFilePath, VIDEO_FILE_PATH!!)
            Log.d(TAG, "Muxing successful")


            mainHandler.post {
                callbackListener.onRecordingSavingProgress(100)
                callbackListener.onRecordingSaved()

            }


        }
        saveFileThread.start()
    }

    fun deleteRecursive(fileOrDirectory: File) {
        if (fileOrDirectory.isDirectory) {
            for (child in fileOrDirectory.listFiles()) {
                deleteRecursive(child)
            }
        }
        fileOrDirectory.delete()
    }

    private fun getPcmBufferSize(): Int {
        val pcmBufSize =
            AudioRecord.getMinBufferSize(sampleRate, channel, AudioFormat.ENCODING_PCM_16BIT)
        return pcmBufSize * 5
    }

    fun isRecording() = recording

    fun isRecordingStopped() = isRecordingStopped
    override fun update(progress: Int) {
        mainHandler.post {
            callbackListener.onRecordingSavingProgress(progress)
        }
    }


}*/
