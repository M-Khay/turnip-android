package gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container.infobar.details

import android.content.Context
import android.text.InputType
import android.text.TextUtils
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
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
        holder.bind(widgetList[position])
    }
}

class InfoViewHolder(itemView: View) :
    RecyclerView.ViewHolder(itemView) {
    private fun getInputType(widgetInfo: WidgetInfoType) =
        when (widgetInfo) {
            WidgetInfoType.PAYTM -> InputType.TYPE_CLASS_PHONE
            else -> InputType.TYPE_CLASS_TEXT
        }

    fun bind(widgetInfo: WidgetInfoType) {
        itemView.infoTitle.text = widgetInfo.title
        Log.e("----", widgetInfo.toString() + "--" + widgetInfo.name)
        Prefs.getString(widgetInfo.name).let {
            return@let when {
                TextUtils.isEmpty(it) -> {
                    itemView.infoValue.apply {
                        hint = widgetInfo.hint
                        inputType = getInputType(widgetInfo)
                    }
                }
                else -> {
                    itemView.infoValue.apply {
                        setText(it)
                        inputType = getInputType(widgetInfo)
                    }
                }
            }


        }
    }
}

enum class WidgetInfoType(val title: String, val hint: String) {
    PAYTM("PayTM/GPay/PhonePe Number", "8855885588"),
    UPI_HANDLE("UPI Handle", "123456789012345678901234"),
    TWITTER_HANDLE("Twitter Handle", "twitter_user"),
    FACEBOOK_HANDLE("Facebook Handle", "facebook_user"),
    INSTAGRAM_HANDLER("Instagram Handle", "instagram_user")
}