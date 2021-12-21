package com.rooms.ui.room.chat

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.rooms_ui.R
import com.rooms.database.ChatMessages

class ChatsListAdapter(private val chatMessageList: MutableList<ChatMessages>,val  context: Context, val chatAdapterListener: ChatAdapterListener) :
    RecyclerView.Adapter<ChatListItemViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatListItemViewHolder {
        return ChatListItemViewHolder(
            LayoutInflater.from(parent.context)
                .inflate(R.layout.fragment_chat_details_list_item_view, parent, false)
        )
    }

    override fun onBindViewHolder(holder: ChatListItemViewHolder, position: Int) {
        val pushKey = chatMessageList[position].pushKey
        holder.bind(chatMessageList[position],context){copiedText ->
            val clipBoard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clipData = ClipData.newPlainText("label",copiedText)
            clipBoard.setPrimaryClip(clipData)
            Toast.makeText(context, "Message Copied to Clipboard",Toast.LENGTH_SHORT).show()
        }
        holder.itemView.setOnLongClickListener {
            pushKey?.let {
                chatAdapterListener.onLongPress(it)
            }
            true;
        }
    }

    override fun getItemCount(): Int {
        return chatMessageList.size
    }

    interface ChatAdapterListener {
        fun onLongPress(pushKey : String)
    }


}