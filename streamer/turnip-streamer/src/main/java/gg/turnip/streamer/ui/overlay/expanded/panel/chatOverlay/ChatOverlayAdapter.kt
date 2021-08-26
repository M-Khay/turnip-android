package gg.turnip.streamer.ui.overlay.expanded.panel.chatOverlay

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.R
import kotlinx.android.synthetic.main.chat_overlay_item.view.*
import java.lang.Exception
import java.lang.NullPointerException

class ChatOverlayAdapter(
    private val context: Context
) : RecyclerView.Adapter<ChatOverlayAdapter.DataObjectHolder>() {
    enum class ChatPlatform(val value: String){
        YOUTUBE("youtube"),
        FACEBOOK("facebook"),
        TWITCH("twitch") ,
        TURNIP("turnip")
    }

    private val chats = mutableListOf<ChatOverlayModel>()



    fun updateList(list: List<ChatOverlayModel>) {
        chats.clear()
        chats.addAll(list)
        notifyDataSetChanged()

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DataObjectHolder {
        return DataObjectHolder(
            LayoutInflater.from(context).inflate(R.layout.chat_overlay_item, parent, false)
        )
    }

    override fun getItemCount(): Int {
        return chats.size
    }

    override fun onBindViewHolder(holder: DataObjectHolder, position: Int) {
        try {
            Glide.with(context).load(chats[position].imgUrl).centerCrop()
                .error(R.drawable.ic_turnip_profile)
                .into(holder.ivUser)

            holder.tvUserName.text = chats[position].userName
            holder.tvChatText.text = chats[position].chatText.trim()
            when (chats[position].platform) {
                ChatPlatform.FACEBOOK.value -> {
                    holder.ivPlatformBadge.visibility = View.VISIBLE
                    Glide.with(context).load(R.drawable.ic_fb_badge)
                        .centerCrop()
                        .into(holder.ivPlatformBadge)
                }

                ChatPlatform.YOUTUBE.value -> {
                    holder.ivPlatformBadge.visibility = View.VISIBLE
                    Glide.with(context).load(R.drawable.iv_yt_badge)
                        .centerCrop()
                        .into(holder.ivPlatformBadge)
                }

                ChatPlatform.TWITCH.value-> {
                    holder.ivPlatformBadge.visibility = View.VISIBLE
                    Glide.with(context).load(R.drawable.ic_twitch)
                        .centerCrop()
                        .into(holder.ivPlatformBadge)
                }
                ChatPlatform.TURNIP.value-> {
                    holder.ivPlatformBadge.visibility = View.VISIBLE
                    Glide.with(context).load(R.drawable.ic_turnip_icon_rounded)
                        .centerCrop()
                        .into(holder.ivPlatformBadge)
                }
                else->{
                    holder.ivPlatformBadge.visibility = View.VISIBLE
                    Glide.with(context).load(R.drawable.ic_turnip_icon_rounded)
                        .centerCrop()
                        .into(holder.ivPlatformBadge)
                }

            }
        }catch (e: Exception){
            TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)?.logExceptionWithMessage(e,"ChatOverlayAdapter :  ${e.message} ,  ${e.stackTrace}")
        }
    }

    inner class DataObjectHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivUser = itemView.ivUser!!
        val tvUserName = itemView.tvUserName!!
        val tvChatText = itemView.tvChatText!!
        val ivPlatformBadge = itemView.ivPlatformBadge!!
    }


}