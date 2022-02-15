package com.example.turnip_audio

import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.example.turnip_audio.data.RoomData
import com.example.turnip_audio.data.SpeakerData
import java.util.*

class TurnipAudioImpl : TurnipAudioApi {

    private var mExternalAudioBuffer: Queue<ByteArray>? = null
    private var listeners: MutableList<AudioSourceListener> = mutableListOf()
    private var speakerData : MutableLiveData<SpeakerData>? = null
    private var speakerListeners: MutableList<AudioSpeakerListener> = mutableListOf()
    private var roomData : RoomData? = null


    override fun addAudioSourceBuffer(buffer: Queue<ByteArray>) {
        mExternalAudioBuffer = buffer
        notifyListeners()
    }

    private fun notifyListeners() {
        listeners.forEach { listener ->
            if (mExternalAudioBuffer == null) {
                listener.onAudioBufferRemoved()
            } else {
                listener.onAudioBufferAdded(mExternalAudioBuffer!!)
            }
        }
    }

    override fun registerAudioSourceListener(listener: AudioSourceListener) {
        listeners.add(listener)
        notifyListeners()
    }

    override fun removeAudioSource() {
        mExternalAudioBuffer = null
        notifyListeners()
    }

    override fun removeAudioSourceListener(listener: AudioSourceListener) {
        listeners.forEachIndexed { index, sourceListener ->
            if (sourceListener == listener) {
                listeners.removeAt(index)
            }
        }
    }

    override fun addSpeakerLiveData(liveData: MutableLiveData<SpeakerData>) {
        speakerData = liveData
        notifySpeakerListeners(false)
    }

    override fun removeSpeakerLiveData() {
        notifySpeakerListeners(true)
        Log.d(TAG, "removeSpeakerLiveData: ")
    }

    override fun registerAudioSpeakerListener(listener: AudioSpeakerListener) {
        speakerListeners.add(listener)
        if (speakerData != null) {
            notifySpeakerListeners(false)
        }
        Log.d(TAG, "registerAudioSpeakerListener: ")
    }

    private fun notifySpeakerListeners(isRemoved : Boolean) {
        speakerListeners.forEach { listener ->
            if (isRemoved) {
                listener.onAudioSpeakerRemoved(speakerData)
            } else if (speakerData != null){
                listener.onAudioSpeakerSourceAdded(speakerData!!)
            }
        }
        if (isRemoved) {
            speakerData = null
        }
        Log.d(TAG, "notifySpeakerListeners: ")
    }

    override fun removeAudioSpeakerListener(listener: AudioSpeakerListener) {
        val iterator = speakerListeners.iterator()
        while (iterator.hasNext()) {
            val sourceListener = iterator.next()
            if (sourceListener == listener) {
                iterator.remove()
            }
        }
    }

    override fun updateRoomInfo(data: RoomData?) {
        roomData = data
    }

    override fun getCurrentRoomInfo() = roomData

    companion object {
        const val TAG = "TurnipAudioApiImpl"
    }


}