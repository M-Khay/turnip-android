package gg.turnip.streamer.ui.overlay.expanded.panel.subscribersOverlay

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import gg.turnip.streamer.R

class SubscribersOverlayAdapter(
    private val context: Context
) : RecyclerView.Adapter<SubscribersOverlayAdapter.DataObjectHolder>() {
    private val subscribers = mutableListOf<SubscribersOverlayModel>()

    fun updateSubscriberList(list: List<SubscribersOverlayModel>) {
        subscribers.clear()
        subscribers.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DataObjectHolder {
        return DataObjectHolder(
            LayoutInflater.from(context).inflate(R.layout.subscriber_overlay_item, parent, false)
        )
    }

    override fun getItemCount(): Int {
        return subscribers.size
    }

    override fun onBindViewHolder(holder: DataObjectHolder, position: Int) {
        Glide.with(context).load(subscribers[position].imgUrl).centerCrop()
            .into(holder.ivUser)
        holder.tvUserName.text = subscribers[position].userName
        holder.tvUserDetail.text = subscribers[position].userDetail
    }

    inner class DataObjectHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivUser = itemView.findViewById<ImageView>(R.id.ivUser)
        val tvUserName = itemView.findViewById<TextView>(R.id.tvUserName)
        val tvUserDetail = itemView.findViewById<TextView>(R.id.tvUserDetail)
    }


}