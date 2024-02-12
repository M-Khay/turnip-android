package com.rooms.ui.main

import android.content.Context
import android.view.View
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.FragmentRoomListClubItemViewBinding
import com.rooms.network.data.roomhome.Club
import com.rooms.util.Analytics
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property


class ClubListItemViewHolder(
    val viewBinding: FragmentRoomListClubItemViewBinding,
    val itemSelectedListener: (clubSelected: ClubSelected?) -> Unit
) : ClubListBaseViewHolder(viewBinding.root) {

    override fun bind(data: Any?,position:Int) {

        if (data is Club) {
            sendClubIconImpressionEvent(itemView.context,data,position)
            viewBinding.clubActiveIndicator.visibility =
                if (data.score != null && data.score > 0) View.VISIBLE else View.GONE

            if (data.thumbnailUrl.isNullOrEmpty()) {
                viewBinding.clubImage.setImageResource(R.drawable.ic_personal_club)
                } else {
                Glide.with(itemView.context).load(data.thumbnailUrl)
                    .transform(CircleCrop())
                    .error(Glide.with(itemView.context).load(R.drawable.ic_placeholder_room_club)
                        .transform(CircleCrop()))
                    .into(viewBinding.clubImage)
            }
            viewBinding.clubName.text = data.name
            itemView.setOnClickListener {

                sendClubIconClickEvent(itemView.context,data,position)
                itemSelectedListener(ClubSelected(data._id))
            }
        }
    }


    fun sendClubIconClickEvent(context: Context, data: Club?, position: Int) {
            val properties = listOf<Property>(
                Property("club_id", data?._id ?: ""),
                Property("position", position.toString() ?: "0"),
            )
            AnalyticsApiImpl.trackOnFirebase(
                context,
                Analytics.TA_CLICK_CLUB_ICON_HOME,
                properties
            )
    }


    fun sendClubIconImpressionEvent(context: Context, data: Club?, position: Int){
                val properties = listOf<Property>(
                    Property("club_id", data?._id ?: ""),
                    Property("position", position.toString()?:"0"),
                )
                AnalyticsApiImpl.trackOnFirebase(context, Analytics.TA_VIEW_CLUB_ICON_HOME, properties)
    }

}