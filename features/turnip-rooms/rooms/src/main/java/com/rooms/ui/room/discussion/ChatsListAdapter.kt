package com.rooms.ui.room.discussion

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.rooms_ui.R
import com.rooms.database.ChatMessages

class ChatsListAdapter(private val chatMessageList: MutableList<ChatMessages>) :
    RecyclerView.Adapter<ChatListItemViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatListItemViewHolder {
        return ChatListItemViewHolder(
            LayoutInflater.from(parent.context)
                .inflate(R.layout.fragment_chat_details_list_item_view, parent, false)
        )
    }

    override fun onBindViewHolder(holder: ChatListItemViewHolder, position: Int) {
        holder.bind(chatMessageList[position])
    }

    override fun getItemCount(): Int {
        return chatMessageList.size
    }


    fun updateChatList(chatMessages: List<ChatMessages>) {
        if(chatMessageList.isEmpty().not() && chatMessages.isEmpty().not()){
            chatMessageList.add(chatMessages[chatMessageList.size])
            notifyItemRangeChanged(chatMessageList.size, 1)
        }else{
            showAllChats(chatMessages)
        }

    }
    private fun showAllChats(chatList : List<ChatMessages>){
        chatMessageList.addAll(chatList)
        notifyDataSetChanged()
    }
}