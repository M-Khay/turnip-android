package gg.turnip.streamer.ui.overlay.expanded.panel.donationOverlay

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import gg.turnip.streamer.R
import kotlinx.android.synthetic.main.chat_overlay_item.view.ivUser
import kotlinx.android.synthetic.main.donation_overlay_item.view.*

class DonationOverlayAdapter(
    private val donations: List<DonationOverlayModel>,
    private val context: Context
) : RecyclerView.Adapter<DonationOverlayAdapter.DataObjectHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DataObjectHolder {
        return DataObjectHolder(
            LayoutInflater.from(context).inflate(R.layout.donation_overlay_item, parent, false)
        )
    }

    override fun getItemCount(): Int {
        return donations.size
    }

    override fun onBindViewHolder(holder: DataObjectHolder, position: Int) {
        Glide.with(context).load(donations[position].imgUrl).centerCrop()
            .into(holder.ivUser)

        holder.tvUserName.text = donations[position].userName
        holder.tvUserDetail.text = donations[position].userDetail
        holder.tvAmount.text = donations[position].amount

    }

    inner class DataObjectHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivUser = itemView.ivUser!!
        val tvUserName = itemView.tvUserDetail!!
        val tvUserDetail = itemView.tvUserDetail!!
        val tvAmount = itemView.tvAmount!!
    }


}