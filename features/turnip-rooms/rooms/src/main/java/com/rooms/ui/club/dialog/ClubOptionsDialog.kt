package com.rooms.ui.club.dialog

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.*
import android.widget.ImageView
import androidx.fragment.app.DialogFragment
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.rooms.network.data.clubdetail.ClubDetails
import com.rooms.ui.club.ClubDetailsFragment
import com.rooms.util.AudioRoomCommonUtils
import kotlinx.android.synthetic.main.dialog_club_details_options.*
import kotlinx.android.synthetic.main.dialog_club_details_options.clubName
import kotlinx.android.synthetic.main.dialog_club_details_options.delete_club
import kotlinx.android.synthetic.main.dialog_club_details_options.share_club
import kotlinx.android.synthetic.main.fragment_club_details.*

class ClubOptionsDialog( private val clubDetails: ClubDetails, private val memberCount: Int,
                         private val showClubSelect : Boolean) : DialogFragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_club_details_options, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

//        dialog?.window?.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
//        dialog?.window?.setBackgroundDrawable(ColorDrawable(resources.getColor(R.color.overlayBubbleBackground)))
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))


        dialog?.window?.let {
            it.setGravity(Gravity.TOP or Gravity.END)
            val params: WindowManager.LayoutParams = it.attributes
            it.attributes = params
        }

        club_members.text = getString(R.string.club_members, memberCount.toString())


        if (!AudioRoomCommonUtils.showClubMemberList(clubDetails.permissions)) {
            members_icon.visibility = View.GONE
            club_members.visibility = View.GONE
            audit_club.visibility = View.GONE
            audit_icon.visibility = View.GONE
        }

        if (!AudioRoomCommonUtils.hasEditClubPermissions(clubDetails.permissions)) {
            delete_club.visibility = View.GONE
            delete_icon.visibility = View.GONE
            edit_club.visibility = View.GONE
            edit_icon.visibility = View.GONE
        } else {
            leave_icon.visibility = View.GONE
            leave_club.visibility = View.GONE
        }

        Glide.with(requireContext()).load(clubDetails.thumbnailUrl)
            .transform(CenterCrop(), RoundedCorners(76))
            .into(club_icon)
        clubName.text = clubDetails.name

        if (showClubSelect) {
            expand_icon_club.visibility = View.VISIBLE
        }

        club_info.visibility = if (clubDetails.owner) View.VISIBLE else View.GONE
        club_info.setOnClickListener {
            (parentFragment as? ClubDetailsFragment?)?.openClubSelect()
            dismiss()
        }

        setUpListeners()

    }

    private fun setUpListeners() {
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
    }

    companion object {
        fun newInstance(
            details: ClubDetails,
            memberCount: Int,
            showClubSelect: Boolean
        ): ClubOptionsDialog {
            return ClubOptionsDialog(details,memberCount,showClubSelect)
        }
    }
}