package com.rooms.ui.room.dialog

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.*
import androidx.fragment.app.DialogFragment
import com.example.rooms_ui.R
import com.rooms.util.RoomCommonUtils
import kotlinx.android.synthetic.main.dialog_room_detials_options.*

class RoomOptionDialogFragment(
    private val permissionList: List<String>, private val memberCount: Int,
    val  listener: RoomOptionDialogListener
) : DialogFragment() {

    interface RoomOptionDialogListener {
        fun deleteRoom()
        fun shareRoomInvite()
        fun editRoom()
        fun showRoomMembersList()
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

        room_members.text = getString(R.string.room_members, memberCount.toString())

        delete_room.setOnClickListener {
            listener.deleteRoom()
            dismiss()
        }

        share_room.setOnClickListener {
            listener.shareRoomInvite()
            dismiss()
        }

        room_members.setOnClickListener {
            listener.showRoomMembersList()
            dismiss()
        }

        edit_room.setOnClickListener {
            listener.editRoom()
            dismiss()
        }
    }

    private fun setupView() {
        if (RoomCommonUtils.hasDeleteRoomPermission(permissionList?.toList() ?: arrayListOf() )) {
            delete_room.visibility = View.VISIBLE
        }
        if (RoomCommonUtils.hasFetchMemberPermission(permissionList?.toList() ?: arrayListOf() )) {
            room_members.visibility = View.VISIBLE
        }
    }

}