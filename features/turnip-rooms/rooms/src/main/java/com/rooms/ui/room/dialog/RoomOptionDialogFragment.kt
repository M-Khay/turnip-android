package com.rooms.ui.room.dialog

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.fragment.app.DialogFragment
import com.example.rooms_ui.databinding.DialogRoomDetialsOptionsBinding
import com.rooms.network.data.roomdetails.RoomInfo
import com.rooms.network.data.roomdetails.RoomType
import com.rooms.util.AudioRoomCommonUtils
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding

class RoomOptionDialogFragment(
    private val info: RoomInfo?, private val roomType: RoomType?,
    val listener: RoomOptionDialogListener?
) : DialogFragment() {

    constructor():this(null,null,null)
    interface RoomOptionDialogListener {
        fun deleteRoom()
        fun shareRoomInvite()
        fun editRoom()
        fun showRoomMembersList()
        fun audioLobbySettingsClicked()
        fun reportRoom()
        fun chatSettingsClicked()
        fun auditLogClicked()
        fun viewAllFilesClicked()
        fun viewAllImagesClicked()
        fun onClickedViewAllPoll()
        fun onRoomInfoClicked()
        fun onEndRoomClicked()
    }

    val mBinding : DialogRoomDetialsOptionsBinding by viewBinding(
        DialogRoomDetialsOptionsBinding::bind)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupView()
        dialog?.window?.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialog?.window?.let {
            it.setGravity(Gravity.TOP or Gravity.END)
            val params: WindowManager.LayoutParams = it.attributes
            it.attributes = params
        }

        mBinding.deleteRoom.setOnClickListener {
            listener?.deleteRoom()
            dismiss()
        }

        mBinding.shareRoom.setOnClickListener {
            listener?.shareRoomInvite()
            dismiss()
        }

        mBinding.roomMembers.setOnClickListener {
            listener?.showRoomMembersList()
            dismiss()
        }

        mBinding.audioLobbySettings.setOnClickListener {
            listener?.audioLobbySettingsClicked()
            dismiss()
        }
        mBinding.reportRoom.setOnClickListener {
            listener?.reportRoom()
        }
        mBinding.chatSettings.setOnClickListener {
            listener?.chatSettingsClicked()
            dismiss()
        }
        mBinding.roomAudit.setOnClickListener {
            listener?.auditLogClicked()
            dismiss()
        }
        mBinding.tvViewFiles.setOnClickListener {
            listener?.viewAllFilesClicked()
            dismiss()
        }

        mBinding.tvViewImages.setOnClickListener {
            listener?.viewAllImagesClicked()
            dismiss()
        }

        mBinding.viewAllPoll.setOnClickListener {
            listener?.onClickedViewAllPoll()
            dismiss()
        }

        mBinding.roomInfo.setOnClickListener {
            listener?.onRoomInfoClicked()
            dismiss()
        }

        mBinding.endRoom.setOnClickListener {
            listener?.onEndRoomClicked()
            dismiss()
        }

        if (info?.isRoomEnded() == true) {
            mBinding.editRoom.visibility = View.GONE
            mBinding.editIcon.visibility = View.GONE
        } else {
            mBinding.editRoom.setOnClickListener {
                listener?.editRoom()
                dismiss()
            }
        }
    }

    private fun setupView() {
        if (AudioRoomCommonUtils.hasDeleteRoomPermission(info?.permissions)) {
            mBinding.deleteRoom.visibility = View.VISIBLE
        } else {
            mBinding.deleteRoom.visibility = View.GONE
        }

        if (AudioRoomCommonUtils.hasFetchMemberPermission(info?.permissions)) {
            mBinding.roomMembers.visibility = View.VISIBLE
        } else {
            mBinding.roomMembers.visibility = View.GONE
            mBinding.membersIcon.visibility = View.GONE
        }

        if (AudioRoomCommonUtils.hasEditRoomPermissions(info?.permissions).not()) {
            mBinding.audioLobbySettings.visibility = View.GONE
            mBinding.audioLobbySettingsIcon.visibility = View.GONE
            mBinding.editRoom.visibility = View.GONE
            mBinding.editIcon.visibility = View.GONE
            mBinding.chatSettings.visibility = View.GONE
            mBinding.chatSettingsIcon.visibility = View.GONE
            mBinding.roomAudit.visibility = View.GONE
        }


        if (info?.isRoomEnded() == true || AudioRoomCommonUtils.isAuthorisedToEndRoom(info?.permissions).not()) {
            mBinding.endRoom.visibility = View.GONE
            mBinding.endIcon.visibility = View.GONE

            if (AudioRoomCommonUtils.hasDeleteRoomPermission(info?.permissions).not()) {
                mBinding.separator.visibility = View.GONE
            } else {
                mBinding.separator.visibility = View.VISIBLE
            }
        }

        if (roomType == RoomType.CHAT) {
            mBinding.audioLobbySettings.visibility = View.GONE
            mBinding.audioLobbySettingsIcon.visibility = View.GONE
        }


    }

}