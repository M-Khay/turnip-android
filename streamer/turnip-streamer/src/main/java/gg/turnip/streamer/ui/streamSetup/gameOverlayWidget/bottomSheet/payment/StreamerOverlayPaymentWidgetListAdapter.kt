package gg.turnip.streamer.ui.streamSetup.gameOverlayWidget.bottomSheet.payment

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import gg.turnip.streamer.R
import kotlinx.android.synthetic.main.fragment_streamer_overlay_donation_item.view.*

class StreamerOverlayPaymentWidgetListAdapter(
    val context: Context,
    private val widgetList: List<PaymentWidget>,
    private val listener: PaymentWidgetSelectionListener
) :
    RecyclerView.Adapter<WidgetViewHolder>() {
    interface PaymentWidgetSelectionListener {
        fun paymentWidgetSelected(widget: PaymentWidget)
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

class WidgetViewHolder(itemView: View, val itemSelectedListener: (widget: PaymentWidget) -> Unit) :
    RecyclerView.ViewHolder(itemView) {
    fun bind(widget: PaymentWidget) {
        (itemView.widget_image as ImageView).setBackgroundResource(widget.image)
        itemView.setOnClickListener {
            itemSelectedListener(widget)
        }
    }
}

data class PaymentWidget(val image: Int)