package com.rooms.ui.room.chat.reactions

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.example.rooms_ui.R
import gg.turnip.chat.ui.data.UserReactionValue
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Prefs

class ViewAllReactionAdapter(
    val context: Context,
    val pushKey: String?,
    private val itemClickListener: ItemClickListener?
) : RecyclerView.Adapter<ViewAllReactionAdapter.MemberViewHolder>() {

    lateinit var items: List<UserReactionValue>


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MemberViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_view_all_reaction_list, parent, false)
        return MemberViewHolder(itemView, context, itemClickListener)
    }

    override fun onBindViewHolder(holder: MemberViewHolder, position: Int) {
        holder.onBind(items[position], pushKey)
    }

    override fun getItemCount() = items.size


    class MemberViewHolder(
        val view: View,
        val context: Context,
        private val itemClickListener: ItemClickListener?
    ) : RecyclerView.ViewHolder(view) {

        fun onBind(userReactionValue: UserReactionValue, pushKey: String?) {
            Glide.with(context)
                .load(userReactionValue.userProfilePic)
                .transform(CircleCrop())
                .placeholder(R.drawable.ic_placeholder_room_club)
                .into(view.findViewById(R.id.display_pic))

            view.findViewById<TextView>(R.id.tvUserName).text =
                if (userReactionValue.userId == Prefs.getString(Constants.USER_ID)) "You" else context.getString(
                    R.string.user_name,
                    userReactionValue.userName
                )

                view.findViewById<TextView>(R.id.tvSubHeading).visibility = if (userReactionValue.userId == Prefs.getString(Constants.USER_ID)) View.VISIBLE else View.GONE

            view.setOnClickListener {
                if (userReactionValue.userId == Prefs.getString(Constants.USER_ID)) {
                    itemClickListener?.removeReactionClicked(pushKey, userReactionValue)
                }
            }
        }
    }

    fun setReactionListItems(allReactionItems: List<UserReactionValue>) {
        items = allReactionItems
    }

    interface ItemClickListener {
        fun removeReactionClicked(pushKey: String?, userReactionValue: UserReactionValue)
    }

}