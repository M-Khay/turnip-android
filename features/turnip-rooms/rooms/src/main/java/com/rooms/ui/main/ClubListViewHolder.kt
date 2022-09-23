package com.rooms.ui.main

import android.content.Context
import android.view.View
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.rooms.network.data.roomList.Room
import com.rooms.network.data.roomhome.Club
import com.rooms.util.Analytics
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.streamer.utils.AuthUtils
import kotlinx.android.synthetic.main.fragment_room_list_club_item_view.view.*


class ClubListItemViewHolder(
    itemView: View,
    val itemSelectedListener: (clubSelected: ClubSelected?) -> Unit
) : ClubListBaseViewHolder(itemView) {
    override fun bind(data: Any?,position:Int) {


        if (data is Club) {
            sendClubIconImpressionEvent(itemView.context,data,position)
            itemView.club_active_indicator.visibility =
                if (data.score != null && data.score > 0) View.VISIBLE else View.GONE

            if (data.thumbnailUrl.isNullOrEmpty()) {
                itemView.clubImage.setImageResource(R.drawable.ic_personal_club)
                } else {
                Glide.with(itemView.context).load(data.thumbnailUrl)
                    .transform(CircleCrop())
                    .error(Glide.with(itemView.context).load(R.drawable.ic_placeholder_room_club)
                        .transform(CircleCrop()))
                    .into(itemView.clubImage)
            }
            itemView.clubName.text = data.name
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