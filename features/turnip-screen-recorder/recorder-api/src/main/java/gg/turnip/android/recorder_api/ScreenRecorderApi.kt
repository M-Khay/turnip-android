package gg.turnip.android.recorder_api

import android.content.Context
import android.media.projection.MediaProjection
import gg.turnip.android.recorder_api.data.RecorderData
import gg.turnip.android.recorder_api.data.TrackData

interface ScreenRecorderApi{
    fun initializeRecorder(context: Context,callbackListener :CallbackListener ,mediaProjection: MediaProjection)
    fun startVideoRecorder()
    fun startAudioRecorder()
    fun stopRecorder()
    fun onNewVideoDataAvailable(  data: RecorderData)
    fun addVideoTrack(trackData: TrackData)

}

interface CallbackListener{
    fun onRecordingSaved()
}