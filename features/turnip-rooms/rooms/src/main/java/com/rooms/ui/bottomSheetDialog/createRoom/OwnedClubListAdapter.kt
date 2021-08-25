package com.rooms.ui.bottomSheetDialog.createRoom

import android.content.res.ColorStateList
import android.graphics.PorterDuff
import android.os.Build
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.ColorInt
import androidx.annotation.RequiresApi
import androidx.core.widget.ImageViewCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.rooms.network.data.roomhome.Club
import com.rooms.ui.main.BaseViewHolder
import kotlinx.android.synthetic.main.create_room_for_club_list_item.view.*


data class OwnedClubListItem(val club: Club, var isSelected: Boolean)
class OwnedClubListAdapter(
    private var clubList: List<OwnedClubListItem>,
    private val clubListItemSelectedListener: ClubListItemSelectedListener
) : RecyclerView.Adapter<BaseViewHolder>() {


    interface ClubListItemSelectedListener {
        fun onClubSelected(clubSelected: ClubSelected?)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        return OwnedClubListItemViewHolder(
            LayoutInflater.from(parent.context)
                .inflate(R.layout.create_room_for_club_list_item, parent, false)
        ) {
            clubListItemSelectedListener.onClubSelected(it)
        }
    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        holder.bind(clubList[position])
        holder.itemView.setOnClickListener {
            clubList.forEachIndexed { index, club ->
                clubList[index].isSelected = index == position
            }
            notifyDataSetChanged()
            clubListItemSelectedListener.onClubSelected(ClubSelected(clubList[position].club._id))
        }
    }

    override fun getItemCount(): Int {
        return clubList.size
    }

//    fun onUpdatedClubList(clubsList: MutableList<Club>) {
//        with(clubList) {
//            clear()
//            addAll(clubsList)
//        }
//        notifyDataSetChanged()
//    }


    class OwnedClubListItemViewHolder(
        itemView: View,
        val itemSelectedListener: (clubSelected: ClubSelected?) -> Unit
    ) : BaseViewHolder(itemView) {
        @RequiresApi(Build.VERSION_CODES.M)
        override fun bind(data: Any?) {
            if (data is OwnedClubListItem) {

                if (data.isSelected) {
                    itemView.club_active_indicator.visibility = View.VISIBLE
                    itemView.findViewById<ImageView>(R.id.clubImage).setTint(null)
                    itemView.findViewById<TextView>(R.id.clubName).setTextColor(itemView.context.getColor(R.color.white))

                } else {
                    itemView.club_active_indicator.visibility = View.GONE
                    itemView.findViewById<TextView>(R.id.clubName).setTextColor(itemView.context.getColor(R.color.turnipGreyMedium))
                    itemView.findViewById<ImageView>(R.id.clubImage)
                        .setTint(itemView.context.getColor(R.color.turnipBlackOpacity70))

                }

                Glide.with(itemView.context).load(data.club.thumbnailUrl)
                    .transform(CenterCrop(), RoundedCorners(56))
                    .into(itemView.findViewById(R.id.clubImage))

                itemView.findViewById<TextView>(R.id.clubName).text = data.club.name

                itemView.setOnTouchListener { v, event ->

                    return@setOnTouchListener false
                }
//                itemView.setOnClickListener {
//
//
//                    itemSelectedListener(ClubSelected(data.club._id))
//                }
            }
        }

        private fun ImageView.setTint(@ColorInt color: Int?) {
            if (color == null) {
                ImageViewCompat.setImageTintList(this, null)
                return
            }
            ImageViewCompat.setImageTintMode(this, PorterDuff.Mode.SRC_ATOP)
            ImageViewCompat.setImageTintList(this, ColorStateList.valueOf(color))
        }
    }


}

data class ClubSelected(
    val _id: String
)