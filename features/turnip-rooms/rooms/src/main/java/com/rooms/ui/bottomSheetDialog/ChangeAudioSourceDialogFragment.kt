package com.rooms.ui.bottomSheetDialog

import android.os.Bundle
import android.view.View
import androidx.core.content.ContextCompat
import by.kirich1409.viewbindingdelegate.viewBinding
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.BottomsheetChangeAudioChannelBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.ui.room.details.RoomAudioLobbyFragment


const val AUDIO_SOURCE = "AUDIO_SOURCE"

enum class AudioSource {
    SPEAKER,
    PHONE,
    AUDIO_OFF,
}

class ChangeAudioSourceDialogFragment : BottomSheetDialogFragment(R.layout.bottomsheet_change_audio_channel) {

    val mBinding : BottomsheetChangeAudioChannelBinding by viewBinding(
        BottomsheetChangeAudioChannelBinding::bind)

    companion object {
        fun newInstance(audioSource: AudioSource): ChangeAudioSourceDialogFragment =
            ChangeAudioSourceDialogFragment().apply {
                arguments = Bundle().apply {
                    putSerializable(AUDIO_SOURCE, audioSource)
                }
            }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.TurnipTransparentBottomSheetDialogTheme)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        when (arguments?.getSerializable(AUDIO_SOURCE)) {
            AudioSource.SPEAKER -> {
                mBinding.speakerIV.setImageResource(R.drawable.ic_audio_speaker_enabled)
                mBinding.speakerTV.setTextColor(ContextCompat.getColor(view.context, R.color.turnipWhite))
            }
            AudioSource.AUDIO_OFF -> {
                mBinding.audioOffIV.setImageResource(R.drawable.ic_audio_off_enabled)
                mBinding.audioOffTV.setTextColor(ContextCompat.getColor(view.context, R.color.turnipWhite))
            }
            AudioSource.PHONE -> {
                mBinding.phoneIV.setImageResource(R.drawable.ic_audio_phone_enabled)
                mBinding.phoneTV.setTextColor(ContextCompat.getColor(view.context, R.color.turnipWhite))
            }
        }
        mBinding.sourceSpeaker.setOnClickListener {
            changeAudioSource(AudioSource.SPEAKER)
        }
        mBinding.sourcePhone.setOnClickListener {
            changeAudioSource(AudioSource.PHONE)
        }
        mBinding.sourceAudioOff.setOnClickListener {
            changeAudioSource(AudioSource.AUDIO_OFF)
        }

    }

    private fun changeAudioSource(audioSource: AudioSource) {
        (parentFragment as? RoomAudioLobbyFragment)?.changeAudioSource(audioSource)
        dismiss()
    }

}
