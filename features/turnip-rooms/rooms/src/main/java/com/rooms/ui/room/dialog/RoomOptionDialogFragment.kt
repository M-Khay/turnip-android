package com.rooms.ui.room.dialog

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.*
import androidx.fragment.app.DialogFragment
import com.example.rooms_ui.R
import com.rooms.network.data.roomdetails.RoomType
import com.rooms.util.AudioRoomCommonUtils
import kotlinx.android.synthetic.main.dialog_room_detials_options.*

class RoomOptionDialogFragment(
    private val permissionList: List<String>?, private val roomType: RoomType?,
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
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_room_detials_options, container, false)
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

        delete_room.setOnClickListener {
            listener?.deleteRoom()
            dismiss()
        }

        share_room.setOnClickListener {
            listener?.shareRoomInvite()
            dismiss()
        }

        room_members.setOnClickListener {
            listener?.showRoomMembersList()
            dismiss()
        }

        edit_room.setOnClickListener {
            listener?.editRoom()
            dismiss()
        }

        audio_lobby_settings.setOnClickListener {
            listener?.audioLobbySettingsClicked()
            dismiss()
        }
        report_room.setOnClickListener {
            listener?.reportRoom()
        }
        chat_settings.setOnClickListener {
            listener?.chatSettingsClicked()
            dismiss()
        }
        room_audit.setOnClickListener {
            listener?.auditLogClicked()
            dismiss()
        }
        tv_view_files.setOnClickListener {
            listener?.viewAllFilesClicked()
            dismiss()
        }

        tv_view_images.setOnClickListener {
            listener?.viewAllImagesClicked()
            dismiss()
        }

        viewAllPoll.setOnClickListener {
            listener?.onClickedViewAllPoll()
            dismiss()
        }

        room_info.setOnClickListener {
            listener?.onRoomInfoClicked()
            dismiss()
        }
    }

    private fun setupView() {
        if (AudioRoomCommonUtils.hasDeleteRoomPermission(permissionList?.toList())) {
            delete_room.visibility = View.VISIBLE
        } else {
            delete_room.visibility = View.GONE
            delete_icon.visibility = View.GONE

        }
        if (AudioRoomCommonUtils.hasFetchMemberPermission(permissionList?.toList())) {
            room_members.visibility = View.VISIBLE
        } else {
            room_members.visibility = View.GONE
            members_icon.visibility = View.GONE
        }

        if (AudioRoomCommonUtils.hasEditRoomPermissions(permissionList).not()) {
            audio_lobby_settings.visibility = View.GONE
            audio_lobby_settings_icon.visibility = View.GONE
            edit_room.visibility = View.GONE
            edit_icon.visibility = View.GONE
            chat_settings.visibility = View.GONE
            chat_settings_icon.visibility = View.GONE
            room_audit.visibility = View.GONE
            room_audit_icon.visibility = View.GONE
        }

        if (roomType == RoomType.CHAT) {
            audio_lobby_settings.visibility = View.GONE
            audio_lobby_settings_icon.visibility = View.GONE
        }


    }

}