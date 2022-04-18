package com.rooms.ui.club.dialog

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.*
import androidx.fragment.app.DialogFragment
import com.example.rooms_ui.R
import com.rooms.ui.club.ClubDetailsFragment
import com.rooms.util.AudioRoomCommonUtils
import kotlinx.android.synthetic.main.dialog_club_details_options.*
import kotlinx.android.synthetic.main.dialog_club_details_options.delete_club
import kotlinx.android.synthetic.main.dialog_club_details_options.share_club

class ClubOptionsDialog(private val permissions: List<String>, private val memberCount : Int) : DialogFragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_club_details_options, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dialog?.window?.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialog?.window?.let {
            it.setGravity(Gravity.TOP or Gravity.END)
            val params: WindowManager.LayoutParams = it.attributes
            it.attributes = params
        }

        club_members.text = getString(R.string.club_members, memberCount.toString())

        delete_club.setOnClickListener {
            (parentFragment as? ClubDetailsFragment)?.onDeleteClicked()
            dismiss()
        }

        share_club.setOnClickListener {
            (parentFragment as? ClubDetailsFragment)?.inviteUsingLink()
            dismiss()
        }

        edit_club.setOnClickListener {
            (parentFragment as? ClubDetailsFragment)?.navigateToSettings()
            dismiss()
        }

        club_members.setOnClickListener {
            (parentFragment as? ClubDetailsFragment)?.navigateToClubMembers()
            dismiss()
        }

        leave_club.setOnClickListener {
            (parentFragment as? ClubDetailsFragment)?.leaveClubCTA()
            dismiss()
        }

        audit_club.setOnClickListener {
            (parentFragment as? ClubDetailsFragment)?.showAuditLogs()
            dismiss()
        }

        report_club.setOnClickListener {
            (parentFragment as? ClubDetailsFragment)?.reportClub()
            dismiss()
        }

        if (!AudioRoomCommonUtils.showClubMemberList(permissions)) {
            members_icon.visibility = View.GONE
            club_members.visibility = View.GONE
            audit_club.visibility = View.GONE
            audit_icon.visibility = View.GONE
        }

        if (!AudioRoomCommonUtils.hasEditClubPermissions(permissions)) {
            delete_club.visibility = View.GONE
            delete_icon.visibility = View.GONE
            edit_club.visibility = View.GONE
            edit_icon.visibility = View.GONE
        } else {
            leave_icon.visibility = View.GONE
            leave_club.visibility = View.GONE
        }

    }

    companion object {
        fun newInstance(
            permissions: List<String>,
            memberCount: Int
        ): ClubOptionsDialog {
            return ClubOptionsDialog(permissions,memberCount)
        }
    }
}