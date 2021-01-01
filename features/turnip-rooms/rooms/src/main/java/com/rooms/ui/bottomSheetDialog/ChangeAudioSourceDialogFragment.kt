package com.rooms.ui.bottomSheetDialog

import android.media.MediaRecorder
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.service.RoomService
import com.rooms.ui.main.RoomsListFragment
import com.rooms.ui.roomdetails.RoomDetailsFragment
import kotlinx.android.synthetic.main.bottomsheet_change_audio_channel.*
import kotlinx.android.synthetic.main.bottomsheet_signup_to_join_invited_room.*
import kotlinx.android.synthetic.main.fragment_room_list_other_room_item.*
import kotlinx.android.synthetic.main.view_room_details_controls.view.*


const val AUDIO_SOURCE = "AUDIO_SOURCE"

enum class AudioSource {
    SPEAKER,
    PHONE,
    AUDIO_OFF,
}

class ChangeAudioSourceDialogFragment : BottomSheetDialogFragment() {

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
        setStyle(STYLE_NORMAL, R.style.MyBottomSheetDialogTheme)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_change_audio_channel, container, false)
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        when (arguments?.getSerializable(AUDIO_SOURCE)) {
            AudioSource.SPEAKER -> {
                speakerIV.setImageResource(R.drawable.ic_audio_speaker_enabled)
                speakerTV.setTextColor(ContextCompat.getColor(view.context, R.color.turnipWhite))
            }
            AudioSource.AUDIO_OFF -> {
                audioOffIV.setImageResource(R.drawable.ic_audio_off_enabled)
                audioOffTV.setTextColor(ContextCompat.getColor(view.context, R.color.turnipWhite))
            }
            AudioSource.PHONE -> {
                phoneIV.setImageResource(R.drawable.ic_audio_phone_enabled)
                phoneTV.setTextColor(ContextCompat.getColor(view.context, R.color.turnipWhite))
            }
        }
        source_speaker.setOnClickListener {
            changeAudioSource(AudioSource.SPEAKER)
        }
        source_phone.setOnClickListener {
            changeAudioSource(AudioSource.PHONE)
        }
        source_audio_off.setOnClickListener {
            changeAudioSource(AudioSource.AUDIO_OFF)
        }

    }

    private fun changeAudioSource(audioSource: AudioSource) {
        (parentFragment as? RoomDetailsFragment)?.changeAudioSource(audioSource)
        dismiss()
    }

}
