package gg.turnip.android.recorder

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.media.*
import android.media.projection.MediaProjection
import android.net.Uri
import android.os.*
import android.provider.MediaStore
import android.util.Log
import androidx.annotation.RequiresApi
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

class RecorderManager(val context: Context, val callbackListener: CallbackListener) {

    val TAG = RecorderManager::class.java.name

    private val recorderThread = HandlerThread("Recording Thread")
    private val mainHandler = Handler(Looper.getMainLooper())


    private var internalAudioRecord: AudioRecord? = null
    private var micAudioRecord: AudioRecord? = null
    private var videoRecorder: VideoRecorder? = null

    private var INTERNAL_AUDIO_FILE_PATH: String? = null
    private var MIC_AUDIO_FILE_PATH: String? = null
    private var VIDEO_FILE_PATH: String? = null


    var internalAudioFileOutputStream: FileOutputStream? = null
    var micAudioFileOutputStream: FileOutputStream? = null

    private var sampleRate = 44100 //hz
    private val audioFormat = AudioFormat.ENCODING_PCM_16BIT
    private var channel = AudioFormat.CHANNEL_IN_STEREO
    private val source = MediaRecorder.AudioSource.MIC
    private val isStereo = false
    private var recording = false


    fun initializeRecorderManager(mediaProjection: MediaProjection){
        createInternalMicrophone(mediaProjection, sampleRate, isStereo)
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



    fun startAudioRecording() {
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
//            if (file != null) {
            internalAudioFileOutputStream?.close()
//
//            }
        }
        internalAudioThread.start()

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
//            if (file != null) {
            micAudioFileOutputStream?.close()
//
//            }
        }

        micAudioRecordThread.start()    }

    fun stopRecording() {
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
                    Environment.DIRECTORY_DCIM + File.separator + "Turnip Audio"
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
            INTERNAL_AUDIO_FILE_PATH = getFileFromUri(uriInternalAudio!!,context)

            val file = File(INTERNAL_AUDIO_FILE_PATH)
            internalAudioFileOutputStream = file.outputStream()

        } /*else createMicrophone(sampleRate, isStereo, false, false);*/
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
        val contentValuesInternalAudio = ContentValues().apply {
            put(
                MediaStore.MediaColumns.DISPLAY_NAME, micFileName
            )
            put(
                MediaStore.MediaColumns.RELATIVE_PATH,
                Environment.DIRECTORY_DCIM + File.separator + "Turnip Audio"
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

    }



    private fun mergeAndSaveRecording() {
        internalAudioFileOutputStream?.close()

        internalAudioFileOutputStream = null

        val saveFileThread = Thread {
//        val micAudioFilePath = extractAudioFromVidoe(SAVEPATH!!)
            Log.d(TAG, "MergePcmFile caled")
            val finalMergedFile = mergeAudioFiles(MIC_AUDIO_FILE_PATH!!,INTERNAL_AUDIO_FILE_PATH!!,context)
            Log.d(TAG, "MergePcmFile Successful")

            Log.d(TAG, "PCMToMp4convertor called")

            val contentResolver = context.contentResolver

            val contentValues = ContentValues().apply {

                put(
                    MediaStore.MediaColumns.DISPLAY_NAME, "Merged-Audio-FILE" +
                            java.lang.Long.toHexString(System.currentTimeMillis())
                )
                put(
                    MediaStore.MediaColumns.RELATIVE_PATH,
                    Environment.DIRECTORY_DCIM + File.separator + "Turnip Audio"
                )
            }

            val uri =
                contentResolver.insert(
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                    contentValues
                )
            val dstMediaPath = getFileFromUri(uri!!,context)

            val convertedFilePath = PCMToMp4Convertor().convertFile(finalMergedFile, dstMediaPath)
            Log.d(TAG, "PCMToMp4convertor successful")

            Log.d(TAG, "Muxing called")
            FileUtil.mergeMp4Files(context,convertedFilePath,VIDEO_FILE_PATH!!)
            Log.d(TAG, "Muxing successful")
            mainHandler.post {
                callbackListener.onRecordingSaved()
            }


        }
        saveFileThread.start()
    }
    private fun getPcmBufferSize(): Int {
        val pcmBufSize =
            AudioRecord.getMinBufferSize(sampleRate, channel, AudioFormat.ENCODING_PCM_16BIT)
        return pcmBufSize * 5
    }



}