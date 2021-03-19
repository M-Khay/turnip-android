package com.rooms.ui.room.discussion

import android.text.method.LinkMovementMethod
import android.text.util.Linkify
import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.rooms.database.ChatMessages
import kotlinx.android.synthetic.main.fragment_chat_details_list_item_view.view.*

class ChatListItemViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    fun bind(data: ChatMessages?, onLongClickListener: (copiedText:String) -> Unit) {
        itemView.setOnTouchListener { v, event ->
             true
        }
        itemView.message.text = data?.message
        itemView.userName.text = data?.userName
//        itemView.message.maxWidth = 10* itemView.message.text.length
//        val format: DateFormat = SimpleDateFormat("HH:mm")
//        val formatted: String = format.format(data?.timeStamp)
//        itemView.timeStamp.text = formatted
        itemView.message.autoLinkMask = Linkify.WEB_URLS;
        Linkify.addLinks(itemView.message , Linkify.WEB_URLS);
        itemView.message.movementMethod = LinkMovementMethod.getInstance();
        Glide.with(itemView.context).load(data?.profilePic)
            .transform(CenterCrop(), RoundedCorners(40))
            .error(
                Glide.with(itemView.context).load(R.drawable.ic_placeholder_room_club)
                    .transform(CenterCrop(), RoundedCorners(40))
            )
            .into(itemView.userImage)

        itemView.message.setOnClickListener {
            onLongClickListener(itemView.message.text.toString())
        }

            itemView.setOnLongClickListener {
            onLongClickListener(itemView.message.text.toString())
             false
        }


    }
}