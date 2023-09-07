package com.rooms.ui.room.bottomsheet

import android.graphics.Paint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.ui.navcontainer.ZapContainerFragment
import com.rooms.ui.zap.ZapEventTrackerHelper
import kotlinx.android.synthetic.main.bottomsheet_unfollow_confirmation.*

class UnFollowConfirmationBottomSheet(
    val clubId: String,
    val thumbnail: String,
    val listener: OnUnfollowConfirmationListener
) : BottomSheetDialogFragment() {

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

        Glide.with(requireContext()).load(thumbnail).transform(CircleCrop()).into(room_icon)

        unfollow_btn.setOnClickListener {
            //analytics not needed
            listener.onUnFollowConfirmed(clubId, thumbnail)
            dismiss()
        }

    }

    companion object {
        fun newInstance(clubId : String, thumbnail : String, listener : OnUnfollowConfirmationListener): UnFollowConfirmationBottomSheet {
            return UnFollowConfirmationBottomSheet(clubId, thumbnail, listener)
        }
    }
}

interface OnUnfollowConfirmationListener {
    fun onUnFollowConfirmed(profileId : String, thumbnail: String)
}