package com.example.turnip_audio

import java.util.*

class TurnipAudioImpl : TurnipAudioApi {

    private var mExternalAudioBuffer: Queue<ByteArray>? = null
    private var listeners: MutableList<AudioSourceListener> = mutableListOf()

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


}