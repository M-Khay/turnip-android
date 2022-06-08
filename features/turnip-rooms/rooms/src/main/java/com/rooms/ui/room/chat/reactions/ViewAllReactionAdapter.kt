package com.rooms.ui.room.chat.reactions

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.example.rooms_ui.R
import gg.turnip.chat.ui.data.UserReactionValue

class ViewAllReactionAdapter(val context: Context,
                             val members : List<UserReactionValue>,
                             private val itemClickListener: ItemClickListener?) : RecyclerView.Adapter<ViewAllReactionAdapter.MemberViewHolder>(){

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MemberViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_view_all_reaction_list, parent, false)
        return MemberViewHolder(itemView,context, itemClickListener)
    }

    override fun onBindViewHolder(holder: MemberViewHolder, position: Int) {
        holder.onBind(members[position])
    }

    override fun getItemCount() = members.size


    class MemberViewHolder(
        val view: View,
        val context: Context,
        private val itemClickListener: ItemClickListener?
    ) : RecyclerView.ViewHolder(view) {

        fun onBind(userReactionValue: UserReactionValue) {
            Glide.with(context)
                .load(userReactionValue.userProfilePic)
                .transform(CircleCrop())
                .placeholder(R.drawable.ic_placeholder_room_club)
                .into(view.findViewById(R.id.display_pic))

            view.findViewById<TextView>(R.id.tvUserName).text =
                context.getString(R.string.user_name, userReactionValue.userName)

            view.setOnClickListener {
                itemClickListener?.removeReactionClicked()
            }
        }
    }

    interface ItemClickListener {
        fun removeReactionClicked()
    }

}