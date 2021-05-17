package com.rooms.ui.bottomSheetDialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.android.synthetic.main.bottomsheet_change_audio_room_settings.*

const val HAS_AUDIENCE = "has_audience"

class ChangeAudioRoomSettingsDialogFragment : BottomSheetDialogFragment() {

    interface AudioRoomSettingListener {
        fun onDoneClicked(boolean: Boolean)
    }

    var audioRoomSettingListener: AudioRoomSettingListener? = null

    companion object {
        fun newInstance(
            hasAudience: Boolean,
            mAudioRoomSettingListener: AudioRoomSettingListener
        ): ChangeAudioRoomSettingsDialogFragment =
            ChangeAudioRoomSettingsDialogFragment().apply {
                arguments = Bundle().apply {
                    putBoolean(HAS_AUDIENCE, hasAudience)
                    audioRoomSettingListener = mAudioRoomSettingListener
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
        return inflater.inflate(R.layout.bottomsheet_change_audio_room_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        enableAudienceSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                infoContainer.visibility = View.VISIBLE
            } else {
                infoContainer.visibility = View.GONE
            }
        }
        enableAudienceSwitch.isChecked = arguments?.getBoolean(HAS_AUDIENCE, false) ?: false

        done.setOnClickListener {
            audioRoomSettingListener?.onDoneClicked(enableAudienceSwitch.isChecked)
            dismiss()
        }


    }

}