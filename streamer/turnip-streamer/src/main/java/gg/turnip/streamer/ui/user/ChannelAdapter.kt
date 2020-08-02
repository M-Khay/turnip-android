package gg.turnip.streamer.ui.user

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.streamSetup.gameSelect.StreamingAccount
import kotlinx.android.synthetic.main.streaming_channel_item.view.*

class ChannelAdapter(
    private val context: Context,
    private val accountList: List<StreamingAccount>
) :
    RecyclerView.Adapter<ChannelAdapter.DataObjectHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): DataObjectHolder {
        return DataObjectHolder(
            LayoutInflater.from(context).inflate(R.layout.streaming_channel_item, parent, false)
        )
    }

    override fun getItemCount(): Int {
        return accountList.size
    }

    override fun onBindViewHolder(holder: DataObjectHolder, position: Int) {
        val streamingAccount = accountList[position]
        holder.tvChannelName.text = streamingAccount.title
        if (streamingAccount.statistics != null) holder.tvSubscribers.text =
            streamingAccount.statistics.subscriberCount.toString() + " subscribers" + " · " + streamingAccount.statistics.viewCount.toString() + " views"
        //   holder.tvViewers.text = streamingAccount.statistics.viewCount.toString()

        //   it.statistics.subscriberCount.toString() + " subscribers" + " · " + it.statistics.viewCount.toString() + " views"
    }


    inner class DataObjectHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvChannelName = itemView.tvChannelName
        val ivChannel = itemView.ivChannel
        val tvSubscribers = itemView.tvSubscribers
        val tvViewers = itemView.tvViewers
    }
}