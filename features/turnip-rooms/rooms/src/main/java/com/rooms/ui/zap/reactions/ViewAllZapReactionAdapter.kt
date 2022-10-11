package com.rooms.ui.zap.reactions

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
import com.rooms.network.data.zap.UsersZapReaction
import com.rooms.util.ZapReactionUtil.ZapReactionMap
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Prefs
import kotlinx.android.synthetic.main.item_view_all_zap_reaction_list.view.*

class ViewAllZapReactionAdapter(
    val context: Context,
    val zapId: String?,
    private val itemClickListener: ItemClickListener?
) : RecyclerView.Adapter<ViewAllZapReactionAdapter.MemberViewHolder>() {

    lateinit var items: List<UsersZapReaction>


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MemberViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_view_all_zap_reaction_list, parent, false)
        return MemberViewHolder(itemView, context, itemClickListener)
    }

    override fun onBindViewHolder(holder: MemberViewHolder, position: Int) {
        holder.onBind(items[position], zapId)
//        holder.onBind(items[position])
    }

    override fun getItemCount() = items.size


    class MemberViewHolder(
        val view: View,
        val context: Context,
        private val itemClickListener: ItemClickListener?
    ) : RecyclerView.ViewHolder(view) {

        fun onBind(userReactionValue: UsersZapReaction,zapId: String?) {

            val displayPic : ImageView = view.findViewById(R.id.display_pic)
            Glide.with(context)
                .load(userReactionValue.profilePic)
                .transform(CircleCrop())
                .placeholder(R.drawable.ic_placeholder_room_club)
                .into(displayPic)

            displayPic.setOnClickListener {
                itemClickListener?.onProfileClick(userReactionValue.profileId)
            }

            view.findViewById<TextView>(R.id.tvUserName).text =
                if (userReactionValue.userId == Prefs.getString(Constants.USER_ID)) "You" else context.getString(
                    R.string.user_name,
                    userReactionValue.username
                )

            view.findViewById<TextView>(R.id.tvSubHeading).visibility =
                if (userReactionValue.userId == Prefs.getString(
                        Constants.USER_ID
                    )
                ) View.VISIBLE else View.GONE

            val emojiDrawable = ZapReactionMap[userReactionValue.reactionId]?.reactionIconResource
            emojiDrawable?.let {
                view.findViewById<ImageView>(R.id.ivReaction).setBackgroundResource(emojiDrawable)
            }

            view.setOnClickListener {
                if (userReactionValue.userId == Prefs.getString(Constants.USER_ID)) {
                    itemClickListener?.removeReactionClicked( zapId,userReactionValue)
                }
            }
        }
    }

    fun setReactionListItems(allReactionItems: List<UsersZapReaction>) {
        items = allReactionItems
    }

    interface ItemClickListener {
        fun removeReactionClicked(zapId:String?, userReactionValue: UsersZapReaction)
        fun onProfileClick(profileId : String)
    }
}

