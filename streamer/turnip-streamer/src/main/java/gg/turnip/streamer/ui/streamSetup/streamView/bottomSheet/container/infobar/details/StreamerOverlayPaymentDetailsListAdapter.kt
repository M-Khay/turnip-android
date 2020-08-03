package gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container.infobar.details

import android.content.Context
import android.text.InputType
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.recyclerview.widget.RecyclerView
import gg.turnip.streamer.R
import gg.turnip.streamer.utils.Prefs
import kotlinx.android.synthetic.main.fragment_streamer_overlay_payment_details_item.view.*

class StreamerOverlayPaymentDetailsListAdapter(
    val context: Context,
    val widgetList: List<WidgetInfoType>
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
        holder.bind(widgetList[position], position, widgetList.size)

        if (position == widgetList.size - 1) widgetList[position]
    }
}

class InfoViewHolder(itemView: View) :
    RecyclerView.ViewHolder(itemView) {
    private fun getInputType(widgetInfo: WidgetInfoType) =
        when (widgetInfo) {
            WidgetInfoType.PAYTM -> InputType.TYPE_CLASS_PHONE
            else -> InputType.TYPE_CLASS_TEXT
        }

    fun bind(widgetInfo: WidgetInfoType, position: Int, size: Int) {
        itemView.infoTitle.text = widgetInfo.title
        itemView.infoValue.apply {
            isFocusable = true
            inputType = getInputType(widgetInfo)
            Prefs.getString(widgetInfo.name).let {
                return@let when {
                    TextUtils.isEmpty(it) -> hint = widgetInfo.hint
                    else -> setText(it)
                }
            }
           if(position==size-1)  imeOptions = EditorInfo.IME_ACTION_DONE
        }
    }
}

enum class WidgetInfoType(val title: String, val hint: String) {
    PAYTM("PayTM/GPay/PhonePe Number", "8855885588"),
    UPI_HANDLE("UPI Handle", "upi id"),
    TWITTER_HANDLE("Twitter Handle", "twitter handle"),
    FACEBOOK_HANDLE("Facebook Handle", "facebook handle"),
    INSTAGRAM_HANDLER("Instagram Handle", "instagram handle")
}