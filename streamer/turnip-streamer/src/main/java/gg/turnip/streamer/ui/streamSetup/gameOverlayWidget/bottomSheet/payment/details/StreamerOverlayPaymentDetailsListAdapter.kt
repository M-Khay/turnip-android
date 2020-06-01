package gg.turnip.streamer.ui.streamSetup.gameOverlayWidget.bottomSheet.payment.details

import android.content.Context
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import gg.turnip.streamer.R
import kotlinx.android.synthetic.main.fragment_streamer_overlay_donation_item.view.*
import kotlinx.android.synthetic.main.fragment_streamer_overlay_payment_details_item.view.*

class StreamerOverlayPaymentDetailsListAdapter(
    val context: Context,
    private val widgetList: List<WidgetInfoType>
) :
    RecyclerView.Adapter<InfoViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InfoViewHolder {
        return InfoViewHolder(
            LayoutInflater.from(context).inflate(
                R.layout.fragment_streamer_overlay_payment_details_item,
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return widgetList.size
    }

    override fun onBindViewHolder(holder: InfoViewHolder, position: Int) {
        holder.bind(widgetList[position])
    }
}

class InfoViewHolder(itemView: View) :
    RecyclerView.ViewHolder(itemView) {
    private fun getInputType(widgetInfo: WidgetInfoType) =
        when (widgetInfo) {
            WidgetInfoType.PAYTM, WidgetInfoType.GOOGLE_PAY -> InputType.TYPE_CLASS_PHONE
            else -> InputType.TYPE_CLASS_TEXT
        }

    fun bind(widgetInfo: WidgetInfoType) {
        itemView.infoTitle.text = widgetInfo.title
        itemView.infoValue.apply {
            hint = widgetInfo.hint
            inputType = getInputType(widgetInfo)
        }
    }
}

enum class WidgetInfoType(val title: String, val hint: String) {
    PAYTM("PayTM Number", "8855885588"),
    GOOGLE_PAY("Google Pay Number", "8855885588"),
    UPI_HANDLE("UPI Handle", "123456789012345678901234"),
    TWITTER_HANDLE("Twitter Handle", "twitter_user"),
    FACEBOOK_HANDLE("Facebook Handle", "facebook_user"),
    INSTAGRAM_HANDLER("Instagram Handle", "instagram_user")
}