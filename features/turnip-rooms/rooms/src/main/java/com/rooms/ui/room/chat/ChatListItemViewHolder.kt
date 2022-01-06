package com.rooms.ui.room.chat

import android.content.Context
import android.graphics.Typeface
import android.text.Spannable
import android.text.Spanned
import android.text.style.ClickableSpan
import android.view.View
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.rooms.database.ChatMessages
import gg.turnip.streamer.utils.Log.Companion.d
import kotlinx.android.synthetic.main.fragment_chat_details_list_item_view.view.*

class ChatListItemViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    fun bind(data: ChatMessages?, context: Context, onLongClickListener: (copiedText: String) -> Unit) {

        data?.let {
            if (it.deleted == true) {
                itemView.message.text = context.getString(R.string.message_deleted)
                itemView.message.setTextColor(context.resources.getColor(R.color.turnipGreyMedium))
                itemView.message.setTypeface(null, Typeface.ITALIC)
            } else {
                itemView.message.text = it.message
                itemView.message.setTypeface(null, Typeface.NORMAL)
                itemView.message.setTextColor(context.resources.getColor(R.color.turnipWhite))
            }
            itemView.userName.text = it.userName
            Glide.with(itemView.context).load(it.profilePic)
                .transform(CenterCrop(), RoundedCorners(40))
                .error(
                    Glide.with(itemView.context).load(R.drawable.ic_placeholder_room_club)
                        .transform(CenterCrop(), RoundedCorners(40))
                )
                .into(itemView.userImage)

/*        itemView.setOnLongClickListener {
            onLongClickListener(itemView.message.text.toString())
            false
        }*/
            itemView.parent_view.setOnLongClickListener {
                onLongClickListener(itemView.message.text.toString())
                true
            }

            itemView.parent_view.setOnClickListener {
                getUrl(itemView.message.text, itemView.message)
            }

        }
    }

    fun getUrl(text: CharSequence, widget: TextView?): Boolean {
        if (text is Spanned) {
            val buffer = text as Spannable
            d("onTouchEvent", "On touch cliked 3")

            val link = buffer.getSpans(
                0, text.length,
                ClickableSpan::class.java
            )

            if (link.isNotEmpty()) {
                d("onTouchEvent", "Linked found and launched")
                widget?.let {
                    link[0].onClick(widget)
                }
            }
            return true
        }
    return false
    }
}