package gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container.infobar

import android.content.Context
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.streamSetup.streamView.InfoBar
import gg.turnip.streamer.ui.streamSetup.streamView.OverlayBannerType

class StreamerOverlayWidgetListAdapter(
        val context: Context,
        private val widgetList: List<OverlayType>,
        private val streamerOverlayWidgetSelectionListener: StreamerOverlayWidgetSelectionListener
) :
        RecyclerView.Adapter<BaseViewHolder>() {


    interface StreamerOverlayWidgetSelectionListener {
        fun paymentWidgetSelected(widget: InfoBarBanner)
        fun addNewOverlaySelected()
        fun customBannerSelected(uri : Uri, view: View)
    }

    override fun getItemViewType(position: Int): Int {

        return  widgetList[position].overlayBannerType.value

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {

        var holder: BaseViewHolder? = null
        when (viewType) {
            OverlayBannerType.ADD_NEW_OVERLAY.value -> holder = AddNewOverlayViewHolder(LayoutInflater.from(context).inflate(R.layout.add_new_overlay, parent, false)) {
                streamerOverlayWidgetSelectionListener.addNewOverlaySelected()
            }
            OverlayBannerType.INFO_BAR_BANNER.value-> holder = InfoBarBannerViewHolder(
                    LayoutInflater.from(context).inflate(
                            R.layout.fragment_streamer_overlay_turnip_banner_item,
                            parent,
                            false
                    )
            ) {
                streamerOverlayWidgetSelectionListener.paymentWidgetSelected(it)
            }
            OverlayBannerType.CUSTOM_BANNER.value-> holder = CustomBannerViewHolder(
                    LayoutInflater.from(context).inflate(
                            R.layout.fragment_streamer_overlay_custom_banner_item,
                            parent,
                            false
                    )
            ) { uri: Uri, itemView: View ->
                streamerOverlayWidgetSelectionListener.customBannerSelected(uri = uri,view = itemView)
            }
        }
        return holder!!
    }

    override fun getItemCount(): Int {
        return widgetList.size
    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        holder.bind(widgetList[position].data)
    }
}

data class OverlayType(val overlayBannerType: OverlayBannerType, val data: Any?)
data class InfoBarBanner(val image: Int, val infoBar: InfoBar)
