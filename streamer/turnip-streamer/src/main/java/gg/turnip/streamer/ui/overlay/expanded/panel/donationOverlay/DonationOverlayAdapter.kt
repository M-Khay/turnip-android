package gg.turnip.streamer.ui.overlay.expanded.panel.donationOverlay

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import gg.turnip.streamer.R
import kotlinx.android.synthetic.main.chat_overlay_item.view.ivUser
import kotlinx.android.synthetic.main.donation_overlay_item.view.*

class DonationOverlayAdapter(
    private val context: Context
) : RecyclerView.Adapter<DonationOverlayAdapter.DataObjectHolder>() {
    private val donations = mutableListOf<DonationOverlayModel>()

    fun updateDonationList(list: List<DonationOverlayModel>) {
        donations.clear()
        donations.addAll(list)
        notifyDataSetChanged()
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DataObjectHolder {
        return DataObjectHolder(
            LayoutInflater.from(context).inflate(R.layout.donation_overlay_item, parent, false)
        )
    }

    override fun getItemCount(): Int {
        return donations.size
    }

    override fun onBindViewHolder(holder: DataObjectHolder, position: Int) {
        Glide.with(context).load(donations[position].userImageUrl).centerCrop()
            .into(holder.ivUser)

        holder.tvUserName.text = donations[position].userName
        holder.tvUserDetail.text = donations[position].userDetail
        holder.tvAmount.text = donations[position].amount

        when (donations[position].platform) {
            "facebook" -> {
                holder.ivPlatformBadge.visibility = View.VISIBLE
                Glide.with(context).load(R.drawable.ic_fb_badge)
                    .centerCrop()
                    .into(holder.ivPlatformBadge)
            }

            "youtube" ->{
                holder.ivPlatformBadge.visibility = View.VISIBLE
                Glide.with(context).load(R.drawable.iv_yt_badge)
                    .centerCrop()
                    .into(holder.ivPlatformBadge)
            }
            "turnip" ->{
                Glide.with(context).load(donations[position].donationImageUrl).centerCrop()
                    .into(holder.ivUser)
                holder.tvUserDetail.text = "Donated a sticker on Turnip"
                holder.ivPlatformBadge.visibility = View.VISIBLE
                Glide.with(context).load(R.drawable.ic_turnip_profile)
                    .transform(CenterCrop(), RoundedCorners(24))
                    .into(holder.ivPlatformBadge)
            }
        }


    }

    inner class DataObjectHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivUser = itemView.ivUser!!
        val tvUserName = itemView.tvUserName!!
        val tvUserDetail = itemView.tvUserDetail!!
        val tvAmount = itemView.tvAmount!!
        val ivPlatformBadge = itemView.ivPlatformBadge!!
    }


}