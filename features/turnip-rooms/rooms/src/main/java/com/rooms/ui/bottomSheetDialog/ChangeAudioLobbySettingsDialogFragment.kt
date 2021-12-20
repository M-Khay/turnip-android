package com.rooms.ui.bottomSheetDialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.android.synthetic.main.bottomsheet_change_audio_room_settings.*

const val HAS_AUDIENCE = "has_audience"
const val MEMBER_COUNT = "member_count"

class ChangeAudioLobbySettingsDialogFragment : BottomSheetDialogFragment() {

    interface AudioRoomSettingListener {
        fun onDoneClicked(audienceEnabled: Boolean)
    }

    var audioRoomSettingListener: AudioRoomSettingListener? = null
    var memberCount = 0

    companion object {
        fun newInstance(
            hasAudience: Boolean,
            memberCount: Int,
            mAudioRoomSettingListener: AudioRoomSettingListener
        ): ChangeAudioLobbySettingsDialogFragment =
            ChangeAudioLobbySettingsDialogFragment().apply {
                arguments = Bundle().apply {
                    putBoolean(HAS_AUDIENCE, hasAudience)
                    putInt(MEMBER_COUNT, memberCount)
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
        memberCount = arguments?.getInt(MEMBER_COUNT, 1) ?: 1
        val hasAudience = arguments?.getBoolean(HAS_AUDIENCE, false) ?: false
        enableAudienceSwitch.isChecked = hasAudience
        if(hasAudience){
            infoContainer.visibility = View.VISIBLE
        }

        enableAudienceSwitch.setOnCheckedChangeListener { _, isChecked ->
//            if (memberCount > 1) {
//                Toast.makeText(
//                    requireContext(),
//                    "You can only ${if (hasAudience) "disable" else "enable"} audience section when there is no one else in the room.",
//                    Toast.LENGTH_SHORT
//                ).show()
//                enableAudienceSwitch.isChecked = !isChecked
//                return@setOnCheckedChangeListener
//            }

            if (isChecked) {
                infoContainer.visibility = View.VISIBLE
            } else {
                infoContainer.visibility = View.GONE
            }
        }

        done.setOnClickListener {
//            if (memberCount <= 1) {
                audioRoomSettingListener?.onDoneClicked(enableAudienceSwitch.isChecked)
//            }
            dismiss()
        }


    }

}