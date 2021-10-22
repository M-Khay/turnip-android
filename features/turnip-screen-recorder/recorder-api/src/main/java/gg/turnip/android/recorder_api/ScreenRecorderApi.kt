package gg.turnip.android.recorder_api

import android.content.Context
import android.media.projection.MediaProjection
import gg.turnip.android.recorder_api.data.RecorderData
import gg.turnip.android.recorder_api.data.TrackData

interface ScreenRecorderApi{
    fun initializeRecorder(context: Context,callbackListener :CallbackListener ,mediaProjection: MediaProjection?)
    fun startVideoRecorder()
    fun startAudioRecorder(recordAudio: Boolean, recordInternalAudio:Boolean, recordMicAudio:Boolean, internalAudioFactor:Float)
    fun stopRecorder()
    fun onNewVideoDataAvailable(  data: RecorderData)
    fun addVideoTrack(trackData: TrackData)
    fun isRecording(): Boolean
    fun isRecordingStopped():Boolean

}

interface CallbackListener{
    fun onRecordingSaved()
    fun onRecordingSavingProgress(progress:Int)
}