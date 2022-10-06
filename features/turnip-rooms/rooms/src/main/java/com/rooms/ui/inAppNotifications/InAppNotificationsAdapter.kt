package com.rooms.ui.inAppNotifications

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import androidx.core.content.res.TypedArrayUtils.getText
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.rooms.network.data.notificaton.InAppNotificationItem
import com.rooms.ui.main.BaseViewHolder
import com.turnipstyle.UiUtil
import gg.turnip.chat.ui.interfaces.OnItemClickListener
import kotlinx.android.synthetic.main.fragment_club_details.*

class InAppNotificationsAdapter(val context: Context, val list : List<NotificationListItem> ,
                                val itemClickListener : OnItemClickListener<InAppNotificationItem>
) :
    RecyclerView.Adapter<BaseViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        return if (viewType == NotificationItemType.BANNER_ITEM.type) {
            BannerNotificationViewHolder(LayoutInflater.from(context).inflate(R.layout.item_banner_view,parent,false), context)
        } else if (viewType == NotificationItemType.FOLLOW_ITEM.type) {
            FollowNotificationViewHolder(LayoutInflater.from(context).inflate(R.layout.item_follow_notification,parent,false), context,itemClickListener)
        } else {
            ZapNotificationViewHolder(LayoutInflater.from(context).inflate(R.layout.item_inapp_notification,parent,false), context, itemClickListener)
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


class ZapNotificationViewHolder(
    val itemView: View,
    val context: Context,
    val itemClickListener: OnItemClickListener<InAppNotificationItem>
) : BaseViewHolder(itemView) {

    override fun bind(data: Any?) {
        if (data is InAppNotificationItem) {
            itemView.findViewById<TextView>(R.id.desc).text = data.title
            Glide.with(context).load(data.profileList[0].profilePic)
                .transform(CircleCrop())
                .into(itemView.findViewById(R.id.user_image))
            Glide.with(context).load(data.zapImageUrl)
                .transform(CenterCrop(), RoundedCorners(8))
                .into(itemView.findViewById(R.id.zap_image))

            itemView.setBackgroundColor(context.resources.getColor(if (data.unread) R.color.turnipGreyDarkest else R.color.turnipGreyNewDarkest))

            itemView.findViewById<TextView>(R.id.time_passed).text = UiUtil.getTimeElapsedInString(data.getTimeStampMillis())

            itemView.setOnClickListener {
                itemClickListener.onItemClick(itemView, 0, data)
            }

        }
    }
}

class FollowNotificationViewHolder(
    val itemView: View,
    val context: Context,
    val itemClickListener: OnItemClickListener<InAppNotificationItem>
) : BaseViewHolder(itemView) {

    override fun bind(data: Any?) {
        if (data is InAppNotificationItem) {

            itemView.setBackgroundColor(context.resources.getColor(if (data.unread) R.color.turnipGreyDarkest else R.color.turnipGreyNewDarkest))

            itemView.findViewById<TextView>(R.id.desc).text = data.title

            val profile = data.profileList[0]

            Glide.with(context).load(profile.profilePic)
                .transform(CircleCrop())
                .into(itemView.findViewById(R.id.user_image))



            val followBtn = itemView.findViewById<TextView>(R.id.follow_btn)
            if (profile.followed.not()) {
                followBtn.setOnClickListener {
                    itemClickListener.onItemClick(itemView,0,data)
                }
            }

            if (profile.followed) {
                followBtn.setTextColor(context.resources.getColor(R.color.turnipWhite))
                followBtn.text = context.getText(R.string.following)
                followBtn.background = context.resources.getDrawable(R.drawable.background_rounded_corner_gray_black_14dp)
            } else {
                followBtn.setTextColor(context.resources.getColor(R.color.turnipGreyDarkest))
                followBtn.text = context.getText(R.string.follow_back )
                followBtn.background = context.resources.getDrawable(R.drawable.background_rounded_corner_white_14dp)
            }

            itemView.findViewById<TextView>(R.id.time_passed).text = UiUtil.getTimeElapsedInString(data.getTimeStampMillis())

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

