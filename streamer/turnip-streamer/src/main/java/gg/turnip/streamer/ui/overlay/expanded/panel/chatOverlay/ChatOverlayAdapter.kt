package gg.turnip.streamer.ui.overlay.expanded.panel.chatOverlay

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import gg.turnip.streamer.R
import kotlinx.android.synthetic.main.chat_overlay_item.view.*

class ChatOverlayAdapter(
    private val chats: List<ChatOverlayModel>,
    private val context: Context
) : RecyclerView.Adapter<ChatOverlayAdapter.DataObjectHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DataObjectHolder {
        return DataObjectHolder(
            LayoutInflater.from(context).inflate(R.layout.chat_overlay_item, parent, false)
        )
    }

    override fun getItemCount(): Int {
        return chats.size
    }

    override fun onBindViewHolder(holder: DataObjectHolder, position: Int) {
        Glide.with(context).load(chats[position].imgUrl).centerCrop()
            .into(holder.ivUser)

        holder.tvUserName.text = chats[position].userName
        holder.tvChatText.text = chats[position].chatText

    }

    inner class DataObjectHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivUser = itemView.ivUser!!
        val tvUserName = itemView.tvUserName!!
        val tvChatText = itemView.tvChatText!!
    }


}