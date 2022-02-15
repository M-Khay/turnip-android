package gg.turnip.android.recorder_api

import android.media.MediaFormat

interface ScreenRecorderApi{
    companion object {
        const val RECORD_FOLDER = "Turnip"
    }
    fun initializeRecorder()
    fun startRecorder(callbackListener :RecorderCallbackListener)
    fun setVideoFormat(videoFormat: MediaFormat?)
    fun setAudioFormat(audioFormat: MediaFormat?)
    fun writeAudio(audioBuffer: java.nio.ByteBuffer,
                   audioInfo: android.media.MediaCodec.BufferInfo)
    fun writeVideo(videoBuffer: java.nio.ByteBuffer,
                   videoInfo: android.media.MediaCodec.BufferInfo)
    fun stopRecorder()
    fun isRecording(): Boolean
    fun isRecordingStopped():Boolean
    fun pauseRecorder()
    fun resumeRecorder()
}

enum class Status {
    STARTED, STOPPED, RECORDING, PAUSED, RESUMED
}

interface RecorderCallbackListener{
    fun onStatusChange(status: Status?)
}