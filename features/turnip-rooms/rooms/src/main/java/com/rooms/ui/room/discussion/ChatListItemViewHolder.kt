package com.rooms.ui.room.discussion

import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.rooms.database.ChatMessages
import kotlinx.android.synthetic.main.fragment_chat_details_list_item_view.view.*

class ChatListItemViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    fun bind(data: ChatMessages?) {
        itemView.message.text = data?.message

    }
}