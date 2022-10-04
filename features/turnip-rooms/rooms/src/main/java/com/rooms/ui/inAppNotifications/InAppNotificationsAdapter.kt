package com.rooms.ui.inAppNotifications

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import androidx.recyclerview.widget.RecyclerView
import com.example.rooms_ui.R
import com.rooms.network.data.notificaton.InAppNotificationItem
import com.rooms.ui.auditLogs.AuditViewHolder
import com.rooms.ui.main.BaseViewHolder

class InAppNotificationsAdapter(val context: Context, val list : List<InAppNotificationItem> ,
                                val itemClickListener : AdapterView.OnItemClickListener) :
    RecyclerView.Adapter<BaseViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        if (viewType == ItemType.BANNER_ITEM.type) {

        } else {
            return NotificationViewHolder(LayoutInflater.from(context).inflate(R.layout.item_activity_log,parent,false), context)
        }
    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
    }

    override fun getItemCount() = list.size

    override fun getItemViewType(position: Int): Int {
        return list[position].itemType!!.type
    }
}

enum class ItemType(val type : Int){
    BANNER_ITEM(0),
    NOTIFICATION_ITEM(1)
}


class NotificationViewHolder(val itemView : View, val context: Context) : BaseViewHolder(itemView) {

    override fun bind(data: Any?) {
        if (data is InAppNotificationItem) {

        }
    }
}