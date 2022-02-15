package com.rooms.ui.auditLogs

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.annotation.Keep
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.example.rooms_ui.R
import com.rooms.network.data.audit.ActivityLogItem
import com.rooms.ui.bottomSheetDialog.DateTimeUtil
import com.rooms.ui.main.BaseViewHolder
import com.turnipstyle.UiUtil
import java.lang.Exception
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.log

class AuditLogsAdapter(val context : Context, var logs : MutableList<LogTypeData>, val actions : AuditLogActions) : RecyclerView.Adapter<BaseViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        if (viewType == LogType.ACTIVITY_LOG.ordinal) {
            return AuditViewHolder(LayoutInflater.from(context).inflate(R.layout.item_activity_log,parent,false), context)
        } else {
            return FetchNextViewHolder(LayoutInflater.from(context).inflate(R.layout.item_fetch_next,parent,false),context,actions)
        }
    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        holder.bind(logs[position].data)
    }

    override fun getItemCount(): Int {
        return logs.size
    }

    fun updateLogs(list : List<LogTypeData>) {
        logs.clear()
        logs.addAll(list)
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int {
        return logs[position].type.ordinal
    }

}

class AuditViewHolder(val itemView : View, val context: Context) : BaseViewHolder(itemView) {

    override fun bind(data: Any?) {
        if (data is ActivityLogItem) {
            Glide.with(context).load(data.targetedByUserProfilePic)
                .transform(CircleCrop())
                .into(itemView.findViewById(R.id.profile_icon))
            itemView.findViewById<TextView>(R.id.detail_text).text = data.message
            itemView.findViewById<TextView>(R.id.timestamp).text  = UiUtil.changeUTCDateFormat(data.updatedAt,"yyyy-MM-dd'T'hh:mm:ss.SSS'Z'","EEE, d MMM yyyy h:mm a")
        }
    }

    companion object {
        const val TAG = "AuditLogsAdapter"
    }
}

class FetchNextViewHolder(val itemView : View, val context: Context, val actions: AuditLogActions) : BaseViewHolder(itemView) {

    override fun bind(data: Any?) {
        itemView.findViewById<View>(R.id.fetch_next_tv).setOnClickListener {
            actions.fetchNext()
        }
    }
}



@Keep
data class LogTypeData(val type : LogType, val data : ActivityLogItem?)

@Keep
enum class LogType(int: Int){
    ACTIVITY_LOG(0),
    FIND_NEXT(1)
}

interface AuditLogActions{
    fun fetchNext()
}