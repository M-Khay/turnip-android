/*
package gg.turnip.android.recorder

import android.content.Context
import android.media.projection.MediaProjection
import gg.turnip.android.recorder_api.CallbackListener
import gg.turnip.android.recorder_api.ScreenRecorderApi
import gg.turnip.android.recorder_api.data.RecorderData
import gg.turnip.android.recorder_api.data.TrackData

class ScreenRecorderApiImplOld : ScreenRecorderApi {
    private var recorderManager: RecorderManager? = null


    override fun initializeRecorder(
        context: Context,
        callbackListener: CallbackListener,
        mediaProjection: MediaProjection?
    ) {
        recorderManager = RecorderManager(context, callbackListener)
        recorderManager?.initializeRecorderManager(mediaProjection)
    }

    override fun startVideoRecorder() {
        recorderManager?.startVideoRecording()
    }

    override fun startAudioRecorder(recordAudio: Boolean, recordInternalAudio:Boolean, recordMicAudio:Boolean,internalAudioFactor:Float){
        recorderManager?.startAudioRecording(recordAudio,recordInternalAudio,recordMicAudio,internalAudioFactor)
    }


    override fun stopRecorder() {
        recorderManager?.stopRecording()

    }

    override fun onNewVideoDataAvailable(data: RecorderData) {
        recorderManager?.onNewVideoDataAvailable(data)
    }

    override fun addVideoTrack(trackData: TrackData) {
        recorderManager?.addVideoTrack(trackData)
    }

    override fun isRecording(): Boolean {
        return recorderManager?.isRecording() ?: false
    }

    override fun isRecordingStopped(): Boolean {
        return recorderManager?.isRecordingStopped() ?: false
    }


}*/
