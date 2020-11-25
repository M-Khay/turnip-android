package com.rooms.ui.joinroom

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.network.data.roomInvite.InvitedRoomDetails
import com.rooms.network.data.roomInvite.RoomInviteResponse
import com.rooms.ui.signInDialog.SignInDialogFragment
import kotlinx.android.synthetic.main.bottomsheet_signup_to_join_invited_room.*
import kotlinx.android.synthetic.main.fragment_room_list_other_room_item.*

class SignupToJoinRoomDialog : SignInDialogFragment(){

    companion object {
        fun newInstance(data: InvitedRoomDetails): SignupToJoinRoomDialog =
            SignupToJoinRoomDialog().apply {
                arguments = Bundle().apply {
                    putParcelable(ROOM_DETAILS, data)
                }
            }
        private const val ROOM_DETAILS = "INVITED_ROOM_DETAILS"

    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.MyBottomSheetDialogTheme)
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = BottomSheetDialog(requireContext(), theme)
        dialog.setOnShowListener {

            val bottomSheetDialog = it as BottomSheetDialog
            val parentLayout =
                bottomSheetDialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            parentLayout?.let { it ->
                val behaviour = BottomSheetBehavior.from(it)
                setupFullHeight(it)
                behaviour.state = BottomSheetBehavior.STATE_EXPANDED
            }
        }
        return dialog
    }

    private fun setupFullHeight(bottomSheet: View) {
        val layoutParams = bottomSheet.layoutParams
        layoutParams.height = WindowManager.LayoutParams.MATCH_PARENT
        bottomSheet.layoutParams = layoutParams
    }
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_signup_to_join_invited_room, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val invitedRoomDetails = arguments?.getParcelable<InvitedRoomDetails>(ROOM_DETAILS)

        Glide.with(requireContext()).load(invitedRoomDetails?.thumbnailUrl).circleCrop()
            .into(room_image as ImageView)

        room_name.text = invitedRoomDetails?.name
        room_member_count.text = "${invitedRoomDetails?.memberCount} people Inside"

        close_icon.setOnClickListener {
            dismiss()
        }

    }
}