package com.example.turnip_audio

import androidx.lifecycle.MutableLiveData
import com.example.turnip_audio.data.RoomData
import com.example.turnip_audio.data.SpeakerData
import java.util.*

interface TurnipAudioApi {

    fun addAudioSourceBuffer(buffer: Queue<ByteArray>)
    fun registerAudioSourceListener(listener : AudioSourceListener)
    fun removeAudioSource()
    fun removeAudioSourceListener(listener: AudioSourceListener)
    fun addSpeakerLiveData(liveData: MutableLiveData<SpeakerData>)
    fun removeSpeakerLiveData()
    fun registerAudioSpeakerListener(listener: AudioSpeakerListener)
    fun removeAudioSpeakerListener(listener: AudioSpeakerListener)
    fun updateRoomInfo(data : RoomData?)
    fun getCurrentRoomInfo() : RoomData?
}

interface AudioSourceListener {
    fun onAudioBufferAdded(buffer: Queue<ByteArray>)
    fun onAudioBufferRemoved()
}

interface AudioSpeakerListener {
    fun onAudioSpeakerSourceAdded(liveData: MutableLiveData<SpeakerData>)
    fun onAudioSpeakerRemoved(speakerData: MutableLiveData<SpeakerData>?)
}
