package com.rooms.ui.inAppNotifications

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.rooms.network.data.notificaton.InAppNotificationItem
import com.rooms.ui.main.BaseViewHolder
import com.turnipstyle.UiUtil

class InAppNotificationsAdapter(val context: Context, val list : List<NotificationListItem> ,
                                val itemClickListener : AdapterView.OnItemClickListener) :
    RecyclerView.Adapter<BaseViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        return if (viewType == NotificationItemType.BANNER_ITEM.type) {
            BannerNotificationViewHolder(LayoutInflater.from(context).inflate(R.layout.item_banner_view,parent,false), context)
        } else if (viewType == NotificationItemType.FOLLOW_ITEM.type) {
            FollowNotificationViewHolder(LayoutInflater.from(context).inflate(R.layout.item_follow_notification,parent,false), context)
        } else {
            ZapNotificationViewHolder(LayoutInflater.from(context).inflate(R.layout.item_inapp_notification,parent,false), context)
        }
    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        holder.bind(list[position].data)
    }

    override fun getItemCount() = list.size

    override fun getItemViewType(position: Int): Int {
        return list[position].itemType.type
    }
}

enum class NotificationItemType(val type : Int){
    BANNER_ITEM(0),
    FOLLOW_ITEM(1),
    ZAP_ITEM(2)
}


class ZapNotificationViewHolder(val itemView : View, val context: Context) : BaseViewHolder(itemView) {

    override fun bind(data: Any?) {
        if (data is InAppNotificationItem) {
            itemView.findViewById<TextView>(R.id.desc).text = data.title
            Glide.with(context).load(data.profileImageUrlList[0])
                .transform(CircleCrop())
                .into(itemView.findViewById(R.id.user_image))
            Glide.with(context).load(data.zapImageUrl)
                .transform(CenterCrop(), RoundedCorners(8))
                .into(itemView.findViewById(R.id.zap_image))

            itemView.setBackgroundColor(context.resources.getColor(if (data.unread) R.color.turnipGreyDarkest else R.color.turnipGreyNewDarkest))

            itemView.findViewById<TextView>(R.id.time_passed).text = UiUtil.getTimeElapsedInString(data.getTimeStampMillis())

        }
    }
}

class FollowNotificationViewHolder(val itemView : View, val context: Context) : BaseViewHolder(itemView) {

    override fun bind(data: Any?) {
        if (data is InAppNotificationItem) {
            itemView.findViewById<TextView>(R.id.desc).text = data.title

            Glide.with(context).load(data.profileImageUrlList[0])
                .transform(CircleCrop())
                .into(itemView.findViewById(R.id.user_image))

        }
    }
}

class BannerNotificationViewHolder(val itemView : View, val context: Context) : BaseViewHolder(itemView) {

    override fun bind(data: Any?) {
        if (data is String) {
            itemView.findViewById<TextView>(R.id.banner_title).text = data
        }
    }
}


data class NotificationListItem(val itemType : NotificationItemType, val data: Any?)