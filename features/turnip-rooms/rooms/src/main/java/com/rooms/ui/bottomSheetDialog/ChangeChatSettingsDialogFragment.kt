package com.rooms.ui.bottomSheetDialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.android.synthetic.main.bottomsheet_change_chat_settings.*

const val SLOW_MODE_ENABLED = "slow_mode_enabled"
const val SENDING_LINK_ALLOWED = "sending_link_allowed"

class ChangeChatSettingsDialogFragment: BottomSheetDialogFragment() {
    var chatSettingListener: ChatSettingListener? = null

    interface ChatSettingListener {
        fun onDoneClicked(slowModeEnabled: Boolean, linkSendingAllowed: Boolean)
    }

    companion object {
        fun newInstance(
            slowModeEnabled: Boolean,
            sendingLinkAllowed: Boolean,
            mChatSettingsListener :ChatSettingListener
        ): ChangeChatSettingsDialogFragment =
            ChangeChatSettingsDialogFragment().apply {
                arguments = Bundle().apply {
                    putBoolean(SLOW_MODE_ENABLED, slowModeEnabled)
                    putBoolean(SENDING_LINK_ALLOWED, sendingLinkAllowed)
                    chatSettingListener = mChatSettingsListener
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
        return inflater.inflate(R.layout.bottomsheet_change_chat_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val slowModeEnabled = arguments?.getBoolean(SLOW_MODE_ENABLED, false) ?: false
        val sendingLinkAllowed = arguments?.getBoolean(SENDING_LINK_ALLOWED, false) ?: false
        enableSlowModeSwitch.isChecked = slowModeEnabled
        enableSendingLinkSwitch.isChecked = sendingLinkAllowed
        if(slowModeEnabled){
            infoContainer.visibility = View.VISIBLE
        }

        enableSlowModeSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                infoContainer.visibility = View.VISIBLE
            } else {
                infoContainer.visibility = View.GONE
            }
        }

        enableSendingLinkSwitch.setOnCheckedChangeListener { _, isChecked ->

        }
        done.setOnClickListener {
            chatSettingListener?.onDoneClicked(enableSlowModeSwitch.isChecked,enableSendingLinkSwitch.isChecked)
            dismiss()
        }


    }
}