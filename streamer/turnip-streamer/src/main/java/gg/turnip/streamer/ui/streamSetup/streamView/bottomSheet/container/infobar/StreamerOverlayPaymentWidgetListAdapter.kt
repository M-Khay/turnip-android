package gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container.infobar

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.streamSetup.streamView.InfoBar
import gg.turnip.streamer.utils.Constants
import kotlinx.android.synthetic.main.fragment_streamer_overlay_donation_item.view.*

class StreamerOverlayPaymentWidgetListAdapter(
    val context: Context,
    private val widgetList: List<InfoBarBanner>,
    private val listener: PaymentWidgetSelectionListener
) :
    RecyclerView.Adapter<WidgetViewHolder>() {


    interface PaymentWidgetSelectionListener {
        fun paymentWidgetSelected(widget: InfoBarBanner)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WidgetViewHolder {
        return WidgetViewHolder(
            LayoutInflater.from(context).inflate(
                R.layout.fragment_streamer_overlay_payment_item,
                parent,
                false
            )
        ) {
            listener.paymentWidgetSelected(it)
        }
    }

    override fun getItemCount(): Int {
        return widgetList.size
    }

    override fun onBindViewHolder(holder: WidgetViewHolder, position: Int) {
        holder.bind(widgetList[position])
    }
}

class WidgetViewHolder(itemView: View, val itemSelectedListener: (widget: InfoBarBanner) -> Unit) :
    RecyclerView.ViewHolder(itemView) {
    fun bind(widget: InfoBarBanner) {
        (itemView.widget_image as ImageView).setImageDrawable(itemView.resources.getDrawable(widget.image))
        itemView.setOnClickListener {
            itemSelectedListener(widget)
            AnalyticsApiImpl.track(itemView.context, Constants.TRACK_SELECT_INFOBAR)
        }
    }
}

data class InfoBarBanner(val image: Int, val infoBar: InfoBar)