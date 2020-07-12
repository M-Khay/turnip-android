package gg.turnip.streamer.ui.streamSetup.bottomSheet

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.streamSetup.gameSelect.StreamingAccount
import kotlinx.android.synthetic.main.stream_channel_item.view.*

class StreamChannelAdapter(
    private val streamAccountsList: List<StreamingAccount>,
    private val context: Context,
    private val selectedChannel: String,
    private val selectionListener: (account: StreamingAccount) -> Unit
) : RecyclerView.Adapter<StreamChannelAdapter.ChannelViewHolder>() {
    private var selected: StreamingAccount? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChannelViewHolder {
        return ChannelViewHolder(
            LayoutInflater.from(context).inflate(R.layout.stream_channel_item, parent, false)
        )
    }

    override fun getItemCount(): Int {
        return streamAccountsList.size
    }

    override fun onBindViewHolder(holder: ChannelViewHolder, position: Int) {
        holder.channelName.text = streamAccountsList[position].title


        if (streamAccountsList[position].statistics != null) holder.channelDesc.text =
            "${streamAccountsList[position].statistics.subscriberCount} subscribers . ${streamAccountsList[position].statistics.viewCount} viewers"
     /*   holder.radioBtn.isChecked = selected?.let {
            it._id == streamAccountsList[position]._id
        } ?: false*/
        if(streamAccountsList[position].title == selectedChannel){
            holder.radioBtn.isChecked =true
            selected = streamAccountsList[position]
           // selectionListener(streamAccountsList[position])
        }
        holder.itemView.setOnClickListener {
            holder.radioBtn.isChecked = true
            selected = streamAccountsList[position]
            selectionListener(streamAccountsList[position])
            notifyDataSetChanged()
        }
        holder.radioBtn.setOnCheckedChangeListener { buttonView, isChecked ->
            selected = streamAccountsList[position]
            selectionListener(streamAccountsList[position])
            notifyDataSetChanged()
        }
    }

    inner class ChannelViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val radioBtn: RadioButton = itemView.channelRadioBtn
        val channelName: TextView = itemView.channelName
        val channelDesc: TextView = itemView.description
    }
}