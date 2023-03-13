package com.rooms.ui.room.bottomsheet

import android.graphics.Paint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.network.data.clubdetail.ClubDetails
import com.rooms.ui.club.ClubDetailsFragment
import kotlinx.android.synthetic.main.bottomsheet_unfollow_confirmation.*

class UnFollowConfirmationBottomSheet(val club: ClubDetails) : BottomSheetDialogFragment() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, gg.turnip.streamer.R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_unfollow_confirmation,container,false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        cancel.paintFlags = cancel.paintFlags or Paint.UNDERLINE_TEXT_FLAG
        cancel.setOnClickListener {
            dismiss()
        }

        Glide.with(requireContext()).load(club.thumbnailUrl).transform(CircleCrop()).into(room_icon)

        unfollow_btn.setOnClickListener {
            (parentFragment as? ClubDetailsFragment)?.unfollowClub(club._id)
            dismiss()
        }

    }

    companion object {
        fun newInstance(room : ClubDetails): UnFollowConfirmationBottomSheet {
            return UnFollowConfirmationBottomSheet(room)
        }
    }
}