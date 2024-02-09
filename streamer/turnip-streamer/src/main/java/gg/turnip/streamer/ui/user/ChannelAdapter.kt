package gg.turnip.streamer.ui.user

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.streamSetup.gameSelect.StreamingAccount
import gg.turnip.streamer.utils.Constants

class ChannelAdapter(
    private val context: Context,
    private val accountList: List<StreamingAccount>,
    private val streamingAccount: (streamingAccount: StreamingAccount) -> Unit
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
            "${streamingAccount.statistics.subscriberCount.toString()} subscribers · ${streamingAccount.statistics.viewCount.toString()} views"
        if (streamingAccount.thumbnailUrl != null) Glide.with(context)
            .load(streamingAccount.thumbnailUrl)
            .into(holder.ivChannel)

        holder.tvRemove.setOnClickListener {
            AnalyticsApiImpl.track(
                context,
                Constants.REMOVE_ACCOUNT,
                listOf(
                    Property(Constants.PROP_PLATFORM, streamingAccount.platform?:""),
                    Property(Constants.ID, streamingAccount._id),
                    Property(Constants.EMAIL, streamingAccount.userId?:""),
                    Property(Constants.TYPE, streamingAccount.type?:"")
                )
            )
            streamingAccount(streamingAccount)
        }
    }


    inner class DataObjectHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvChannelName = itemView.findViewById<TextView>(R.id.tvChannelName)
        val ivChannel = itemView.findViewById<ImageView>(R.id.ivChannel)
        val tvSubscribers = itemView.findViewById<TextView>(R.id.tvSubscribers)
        val tvRemove = itemView.findViewById<TextView>(R.id.tvRemove)
        // val tvViewers = itemView.tvViewers
    }
}