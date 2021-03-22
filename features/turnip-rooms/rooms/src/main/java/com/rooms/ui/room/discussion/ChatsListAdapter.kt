package com.rooms.ui.room.discussion

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.rooms_ui.R
import com.rooms.database.ChatMessages

class ChatsListAdapter(private val chatMessageList: MutableList<ChatMessages>,val  context: Context) :
    RecyclerView.Adapter<ChatListItemViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatListItemViewHolder {
        return ChatListItemViewHolder(
            LayoutInflater.from(parent.context)
                .inflate(R.layout.fragment_chat_details_list_item_view, parent, false)
        )
    }

    override fun onBindViewHolder(holder: ChatListItemViewHolder, position: Int) {
        holder.bind(chatMessageList[position]){copiedText ->
            val clipBoard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clipData = ClipData.newPlainText("label",copiedText)
            clipBoard.setPrimaryClip(clipData)
            Toast.makeText(context, "Message Copied to Clipboard",Toast.LENGTH_SHORT).show()
        }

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