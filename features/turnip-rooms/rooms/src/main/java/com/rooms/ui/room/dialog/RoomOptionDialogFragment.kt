package com.rooms.ui.room.dialog

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.*
import androidx.fragment.app.DialogFragment
import com.example.rooms_ui.R
import com.rooms.network.data.roomdetails.RoomInfo
import com.rooms.network.data.roomdetails.RoomType
import com.rooms.util.AudioRoomCommonUtils
import kotlinx.android.synthetic.main.dialog_room_detials_options.*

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

        end_room.setOnClickListener {
            listener?.onEndRoomClicked()
            dismiss()
        }

        if (info?.isRoomEnded() == true) {
            edit_room.visibility = View.GONE
            edit_icon.visibility = View.GONE
        } else {
            edit_room.setOnClickListener {
                listener?.editRoom()
                dismiss()
            }
        }
    }

    private fun setupView() {
        if (AudioRoomCommonUtils.hasDeleteRoomPermission(info?.permissions)) {
            delete_room.visibility = View.VISIBLE
        } else {
            delete_room.visibility = View.GONE
        }

        if (AudioRoomCommonUtils.hasFetchMemberPermission(info?.permissions)) {
            room_members.visibility = View.VISIBLE
        } else {
            room_members.visibility = View.GONE
            members_icon.visibility = View.GONE
        }

        if (AudioRoomCommonUtils.hasEditRoomPermissions(info?.permissions).not()) {
            audio_lobby_settings.visibility = View.GONE
            audio_lobby_settings_icon.visibility = View.GONE
            edit_room.visibility = View.GONE
            edit_icon.visibility = View.GONE
            chat_settings.visibility = View.GONE
            chat_settings_icon.visibility = View.GONE
            room_audit.visibility = View.GONE
        }


        if (info?.isRoomEnded() == true || AudioRoomCommonUtils.isAuthorisedToEndRoom(info?.permissions).not()) {
            end_room.visibility = View.GONE
            end_icon.visibility = View.GONE

            if (AudioRoomCommonUtils.hasDeleteRoomPermission(info?.permissions).not()) {
                separator.visibility = View.GONE
            } else {
                separator.visibility = View.VISIBLE
            }
        }

        if (roomType == RoomType.CHAT) {
            audio_lobby_settings.visibility = View.GONE
            audio_lobby_settings_icon.visibility = View.GONE
        }


    }

}