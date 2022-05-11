package com.rooms.ui.main

import android.view.View
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.rooms.network.data.roomhome.Club
import kotlinx.android.synthetic.main.fragment_room_list_club_item_view.view.*


class ClubListItemViewHolder(
    itemView: View,
    val itemSelectedListener: (clubSelected: ClubSelected?) -> Unit
) : BaseViewHolder(itemView) {
    override fun bind(data: Any?) {
        if (data is Club) {
            itemView.club_active_indicator.visibility =
                if (data.score != null && data.score > 0) View.VISIBLE else View.GONE

            if (data.thumbnailUrl.isNullOrEmpty()) {
                itemView.clubImage.setImageResource(R.drawable.ic_personal_club)
                } else {
                Glide.with(itemView.context).load(data.thumbnailUrl)
                    .transform(CenterCrop(), RoundedCorners(48))
                    .error(Glide.with(itemView.context).load(R.drawable.ic_placeholder_room_club)
                        .transform(CenterCrop(), RoundedCorners(48)))
                    .into(itemView.clubImage)
            }
            itemView.clubName.text = data.name
//            itemView.clubRoomCount.text =
//                if (data.roomCount == 1) "${data.roomCount} room" else "${data.roomCount} rooms"
            // create object of type ClubSelected using club data, and pass it to the listener
            itemView.setOnClickListener {

                itemSelectedListener(ClubSelected(data._id))
            }
        }
    }
}