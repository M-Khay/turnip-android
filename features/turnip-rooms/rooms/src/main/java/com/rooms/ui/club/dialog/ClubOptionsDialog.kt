package com.rooms.ui.club.dialog

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import androidx.fragment.app.DialogFragment
import by.kirich1409.viewbindingdelegate.viewBinding
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.DialogClubDetailsOptionsBinding
import com.rooms.network.data.clubdetail.ClubDetails
import com.rooms.ui.club.ClubDetailsFragment
import com.rooms.util.AudioRoomCommonUtils
import gg.turnip.auth.util.AuthPrefsUtil

class ClubOptionsDialog( private val clubDetails: ClubDetails, private val memberCount: Int,
                         private val showClubSelect : Boolean) : DialogFragment(R.layout.dialog_club_details_options) {

    val mBinding : DialogClubDetailsOptionsBinding by viewBinding(
        DialogClubDetailsOptionsBinding::bind)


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

        mBinding.clubMembers.text = getString(R.string.club_members, memberCount.toString())


        if (!AudioRoomCommonUtils.showClubMemberList(clubDetails.permissions)) {
            mBinding.membersIcon.visibility = View.GONE
            mBinding.clubMembers.visibility = View.GONE
            mBinding.auditClub.visibility = View.GONE
            mBinding.auditIcon.visibility = View.GONE
        }

        if (!AudioRoomCommonUtils.hasEditClubPermissions(clubDetails.permissions)) {
            mBinding.deleteClub.visibility = View.GONE
            mBinding.deleteIcon.visibility = View.GONE
            mBinding.editClub.visibility = View.GONE
            mBinding.editIcon.visibility = View.GONE
        }

        if (AuthPrefsUtil.isPrimaryClubAiSubscribed().not()) {
            mBinding.aiPro.visibility =View.GONE
            mBinding.aiProIcon.visibility =View.GONE
        }

        Glide.with(requireContext()).load(clubDetails.thumbnailUrl)
            .transform(CenterCrop(), RoundedCorners(76))
            .into(mBinding.clubIcon)
        mBinding.clubName.text = clubDetails.name

        if (showClubSelect) {
            mBinding.expandIconClub.visibility = View.VISIBLE

            mBinding.clubInfo.setOnClickListener {
                (parentFragment as? ClubDetailsFragment?)?.openClubSelect()
                dismiss()
            }
        }

        mBinding.clubInfo.visibility = if (clubDetails.owner) View.VISIBLE else View.GONE


        setUpListeners()

    }

    private fun setUpListeners() {
        mBinding.deleteClub.setOnClickListener {
            (parentFragment as? ClubDetailsFragment)?.onDeleteClicked()
            dismiss()
        }

        mBinding.shareClub.setOnClickListener {
            (parentFragment as? ClubDetailsFragment)?.inviteUsingLink()
            dismiss()
        }

        mBinding.setting.setOnClickListener {
            (parentFragment as? ClubDetailsFragment)?.gotoProfile()
            dismiss()
        }

        mBinding.editClub.setOnClickListener {
            (parentFragment as? ClubDetailsFragment)?.navigateToSettings()
            dismiss()
        }

        mBinding.clubMembers.setOnClickListener {
            (parentFragment as? ClubDetailsFragment)?.navigateToClubMembers(true)
            dismiss()
        }

        mBinding.auditClub.setOnClickListener {
            (parentFragment as? ClubDetailsFragment)?.showAuditLogs()
            dismiss()
        }

        mBinding.reportClub.setOnClickListener {
            (parentFragment as? ClubDetailsFragment)?.reportClub()
            dismiss()
        }

        mBinding.aiPro.setOnClickListener {
            (parentFragment as? ClubDetailsFragment)?.launchManageSubscription()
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