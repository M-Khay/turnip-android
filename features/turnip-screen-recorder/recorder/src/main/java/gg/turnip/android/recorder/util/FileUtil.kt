package gg.turnip.android.recorder.util

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaMuxer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import java.io.File
import java.io.FileInputStream
import java.io.FileNotFoundException
import java.io.IOException
import java.lang.Long
import java.nio.ByteBuffer

object FileUtil {
    val TAG = FileUtil::class.java.name
    fun mergeAudioFiles(
        micAudioFilePath: String,
        internalAudioFilePath: String,
        context: Context,
        internalAudioFactor:Float
    ): String {
        val micInputfile: File = File(micAudioFilePath)
        var micInputStream: FileInputStream? = null

        try {
            micInputStream = FileInputStream(micInputfile)
        } catch (e: FileNotFoundException) {
            e.printStackTrace()
        }

        val interalAudioFile: File = File(internalAudioFilePath)
        var internalAudioStream: FileInputStream? = null

        try {
            internalAudioStream = FileInputStream(interalAudioFile)
        } catch (e: FileNotFoundException) {
            e.printStackTrace()
        }


        val contentResolver = context.contentResolver
        val fileName = "Final-Audio-record-" +
                java.lang.Long.toHexString(System.currentTimeMillis())
        val contentValuesInternalAudio = ContentValues().apply {
            put(
                MediaStore.MediaColumns.DISPLAY_NAME, fileName
            )
            put(
                MediaStore.MediaColumns.RELATIVE_PATH,
                Environment.DIRECTORY_DCIM + File.separator + "Turnip Audio"
            )
        }
        val finalFileUri = contentResolver.insert(
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            contentValuesInternalAudio
        )

        val finalFileLocation = getFileFromUri(finalFileUri!!, context)

        val Final_AUDIO_FILE = finalFileLocation

        val file = File(Final_AUDIO_FILE)
        val finalAudioOutputStream = file.outputStream()
        var micBytesRead: Int? = 0
        var internalBytesRead: Int? = 0
        val micBuffer = ByteArray(1024 * 1024)
        val internalBuffer = ByteArray(1024 * 1024)
        var outputBuffer = ByteArray(2048 * 2048)

        while (true) {
            micBytesRead = micInputStream?.read(micBuffer, 0, micBuffer.size)
            internalBytesRead = internalAudioStream?.read(internalBuffer, 0, internalBuffer.size)

            if (internalBytesRead != null && micBytesRead != null) {
                if (micBytesRead < 0 || internalBytesRead < 0) {
                    break
                }
            }
            outputBuffer = PCMUtil.mixBuffers(micBuffer, internalBuffer, 1.0)

            finalAudioOutputStream?.write(outputBuffer)
        }

        finalAudioOutputStream?.close()

        micInputStream?.close()
        internalAudioStream?.close()

        return Final_AUDIO_FILE!!
    }

    fun mergeMp4Files(context: Context, audioFilePath: String?, videoFilePath: String) {
        try {
            var dstMediaPath: String? = null
            val folderName = "Turnip Screen Recording"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {

                val contentResolver = context.contentResolver
                val contentValues = ContentValues().apply {
                    put(
                        MediaStore.MediaColumns.DISPLAY_NAME, "Final-record-file" +
                                java.lang.Long.toHexString(System.currentTimeMillis()) + ".mp4"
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
//            val afdd: FileDescriptor? =
//                contentResolver.openFile(uri!!, "wrt", null)?.fileDescriptor
                dstMediaPath = getFileFromUri(uri!!, context)

            } else {
                val filePath =
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM + File.separator + folderName)
                        .toString()

                val outputFile = File(
                    filePath, "Final-record-file" +
                            Long.toHexString(System.currentTimeMillis()) + ".mp4"
                )

                if (outputFile.parentFile.exists().not()) {
                    outputFile.parentFile.mkdirs()
                }

                dstMediaPath = filePath + File.separator + outputFile.name

            }
            val videoExtractor = MediaExtractor()
            videoExtractor.setDataSource(videoFilePath!!)


            val audioExtractor = MediaExtractor()
            audioFilePath?.let {
                audioExtractor.setDataSource(audioFilePath)
            }

//            Log.d(TAG, "Video Extractor Track Count " + videoExtractor.trackCount)
//            Log.d(TAG, "Audio Extractor Track Count " + audioExtractor.trackCount)

            val muxer = MediaMuxer(dstMediaPath!!, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)

            videoExtractor.trackCount

            videoExtractor.selectTrack(0)
            var videoFormat = videoExtractor.getTrackFormat(0)
            var videoTrack = muxer.addTrack(videoFormat)


            var audioTrack :Int? = null
            audioFilePath?.let {

                audioExtractor.selectTrack(0)
                val audioFormat = audioExtractor.getTrackFormat(0)
                audioTrack = muxer.addTrack(audioFormat)
            }


            var sawEOS = false
            var frameCount = 0
            val offset = 100
            val sampleSize = 1024 * 1024

            val videoBuf = ByteBuffer.allocate(sampleSize)
            val videoAudioBuf = ByteBuffer.allocate(sampleSize)
            val audioBuf = ByteBuffer.allocate(sampleSize)

            val videoBufferInfo: MediaCodec.BufferInfo = MediaCodec.BufferInfo()
            val videoAudioBufferInfo: MediaCodec.BufferInfo = MediaCodec.BufferInfo()
            val audioBufferInfo: MediaCodec.BufferInfo = MediaCodec.BufferInfo()
            var mixedAudioBufferInfo: MediaCodec.BufferInfo = MediaCodec.BufferInfo()

            videoExtractor.seekTo(0, MediaExtractor.SEEK_TO_CLOSEST_SYNC)
            audioExtractor.seekTo(0, MediaExtractor.SEEK_TO_CLOSEST_SYNC)

            muxer.start()

            while (!sawEOS) {
                videoBufferInfo.offset = offset
                videoBufferInfo.size = videoExtractor.readSampleData(videoBuf, offset)
                if (videoBufferInfo.size < 0 || audioBufferInfo.size < 0) {
                    Log.d(TAG, "saw input EOS.")
                    sawEOS = true
                    videoBufferInfo.size = 0
                } else {
                    videoBufferInfo.presentationTimeUs = videoExtractor.sampleTime
                    videoBufferInfo.flags = videoExtractor.sampleFlags
                    muxer.writeSampleData(videoTrack, videoBuf, videoBufferInfo)
                    videoExtractor.advance()
                    frameCount++
                    Log.d(
                        TAG,
                        "Frame (" + frameCount + ") Video PresentationTimeUs:" + videoBufferInfo.presentationTimeUs + " Flags:" + videoBufferInfo.flags + " Size(KB) " + videoBufferInfo.size / 1024
                    )
                    Log.d(
                        TAG,
                        "Frame (" + frameCount + ") Audio PresentationTimeUs:" + audioBufferInfo.presentationTimeUs + " Flags:" + audioBufferInfo.flags + " Size(KB) " + audioBufferInfo.size / 1024
                    )
                }
            }
//            Toast.makeText(context, "frame:$frameCount", Toast.LENGTH_SHORT).show()


            audioFilePath?.let {

                var sawEOS2 = false
                var frameCount2 = 0
                while (!sawEOS2) {
                    frameCount2++
                    audioBufferInfo.offset = offset

                    audioBufferInfo.size = audioExtractor.readSampleData(audioBuf, offset)
                    if (audioBufferInfo.size < 0) {
                        Log.d(TAG, "saw input EOS.")
                        sawEOS2 = true
                        audioBufferInfo.size = 0
                    } else {
                        audioBufferInfo.presentationTimeUs = audioExtractor.sampleTime
                        audioBufferInfo.flags = audioExtractor.sampleFlags

                        muxer.writeSampleData(
                            audioTrack!!,
                            audioBuf,
                            audioBufferInfo
                        )
                        audioExtractor.advance()
                        Log.d(
                            TAG,
                            "Frame (" + frameCount + ") Video PresentationTimeUs:" + videoBufferInfo.presentationTimeUs + " Flags:" + videoBufferInfo.flags + " Size(KB) " + videoBufferInfo.size / 1024
                        )
                        Log.d(
                            TAG,
                            "Frame (" + frameCount + ") Audio PresentationTimeUs:" + audioBufferInfo.presentationTimeUs + " Flags:" + audioBufferInfo.flags + " Size(KB) " + audioBufferInfo.size / 1024
                        )
                    }
                }
            }
//            Toast.makeText(
//                context,
//                "Recording Saved successfully @ Internal Storage/DCIM/Turnip Final",
//                Toast.LENGTH_LONG
//            ).show()

            muxer.stop()
            muxer.release()
        } catch (e: IOException) {
            Log.d(TAG, "Mixer Error 1 " + e.message)
        } catch (e: java.lang.Exception) {
            Log.d(TAG, "Mixer Error 2 " + e.message)
        }
    }

    fun getFileFromUri(uri: Uri, context: Context): String? {
        var path: String? = null
        var cursor: Cursor? = context.contentResolver.query(uri, null, null, null, null)
        if (cursor != null) {
            cursor.moveToFirst()
            path = cursor.getString(cursor.getColumnIndex(MediaStore.Images.Media.DATA))
            cursor.close()
        }
        return path
    }


}