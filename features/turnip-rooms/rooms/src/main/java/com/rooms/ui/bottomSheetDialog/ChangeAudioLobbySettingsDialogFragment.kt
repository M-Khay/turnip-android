package com.rooms.ui.bottomSheetDialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.BottomsheetChangeAudioRoomSettingsBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding

const val HAS_AUDIENCE = "has_audience"
const val MEMBER_COUNT = "member_count"

class ChangeAudioLobbySettingsDialogFragment : BottomSheetDialogFragment() {


    interface AudioRoomSettingListener {
        fun onDoneClicked(audienceEnabled: Boolean)
    }

    var audioRoomSettingListener: AudioRoomSettingListener? = null
    var memberCount = 0

    val mBinding : BottomsheetChangeAudioRoomSettingsBinding by viewBinding(
        BottomsheetChangeAudioRoomSettingsBinding::bind)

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
        setStyle(STYLE_NORMAL, R.style.TurnipTransparentBottomSheetDialogTheme)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        memberCount = arguments?.getInt(MEMBER_COUNT, 1) ?: 1
        val hasAudience = arguments?.getBoolean(HAS_AUDIENCE, false) ?: false
        mBinding.enableAudienceSwitch.isChecked = hasAudience
        if(hasAudience){
            mBinding.infoContainer.visibility = View.VISIBLE
        }

        mBinding.enableAudienceSwitch.setOnCheckedChangeListener { _, isChecked ->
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
                mBinding.infoContainer.visibility = View.VISIBLE
            } else {
                mBinding.infoContainer.visibility = View.GONE
            }
        }

        mBinding.done.setOnClickListener {
//            if (memberCount <= 1) {
                audioRoomSettingListener?.onDoneClicked(mBinding.enableAudienceSwitch.isChecked)
//            }
            dismiss()
        }


    }

}