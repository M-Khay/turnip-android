package com.rooms.ui.club.bottomsheet

import android.annotation.SuppressLint
import android.os.Bundle
import android.text.Html
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import by.kirich1409.viewbindingdelegate.viewBinding
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.BottomsheetClubProfileBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.ui.club.ClubDetailsFragment
import com.rooms.ui.club.ClubProfileAdapter
import gg.turnip.auth.network.data.MyClubInfo
import gg.turnip.auth.util.AuthPrefsUtil

class ClubSelectBottomsheet(val selectedClubID : String?) : BottomSheetDialogFragment(R.layout.bottomsheet_club_profile) {

    var adapter : ClubProfileAdapter? = null

    val mBinding : BottomsheetClubProfileBinding by viewBinding(
        BottomsheetClubProfileBinding::bind)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.TurnipTransparentBottomSheetDialogTheme)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mBinding.closeButton.setOnClickListener {
            dismiss()
        }

        val sourceString = "<b>${getString(R.string.want_to_create_new_club)}</b> ${getString(R.string.drop_us_a_mail)}"
        mBinding.disclaimer.text = Html.fromHtml(sourceString)

        populateClubList()
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun onClubChecked(club : MyClubInfo?) {
        if (club != null) {
            if (selectedClubID != club._id) {
                (parentFragment as? ClubDetailsFragment?)?.onClubSelected(club)
            }
            dismiss()
        } else {
            adapter?.notifyDataSetChanged()
        }
    }

    private fun populateClubList() {
        val clubList = AuthPrefsUtil.getClubsList()
        adapter = ClubProfileAdapter(requireContext(),clubList, selectedClubID, ::onClubChecked)
        mBinding.clubsList.layoutManager = LinearLayoutManager(requireContext())
        mBinding.clubsList.adapter = adapter
    }

}