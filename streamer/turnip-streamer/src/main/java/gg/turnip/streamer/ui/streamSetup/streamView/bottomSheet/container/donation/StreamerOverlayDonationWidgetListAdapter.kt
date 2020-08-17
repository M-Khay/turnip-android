package gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container.donation

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import gg.turnip.streamer.R
import kotlinx.android.synthetic.main.fragment_streamer_overlay_donation_item.view.*

class StreamerOverlayDonationWidgetListAdapter(val context: Context, val widgetList: List<DonationWidget>) :
    RecyclerView.Adapter<WidgetViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WidgetViewHolder {
        return WidgetViewHolder(
            LayoutInflater.from(context).inflate(
                R.layout.fragment_streamer_overlay_donation_item,
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return widgetList.size
    }

    override fun onBindViewHolder(holder: WidgetViewHolder, position: Int) {
        holder.bind(widgetList[position].image)
    }
}

class WidgetViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    fun bind(image: Int) {
        (itemView.widget_image as ImageView).setBackgroundResource(image)
    }
}

data class DonationWidget(val image: Int)