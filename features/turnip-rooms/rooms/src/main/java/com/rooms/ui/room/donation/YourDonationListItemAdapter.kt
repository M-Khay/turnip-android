package com.rooms.ui.room.donation

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import kotlinx.android.synthetic.main.your_donation_item_view.view.*

class YourDonationListItemAdapter(
    val context: Context,
    private val donationItems: List<DonationItems>
) : RecyclerView.Adapter<YourDonationItemViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): YourDonationItemViewHolder {
        return YourDonationItemViewHolder(
            LayoutInflater.from(parent.context).inflate(
                R.layout.your_donation_item_view, parent, false
            )
        )
    }

    override fun onBindViewHolder(holder: YourDonationItemViewHolder, position: Int) {
        holder.bind(donationItems[position])
    }

    override fun getItemCount(): Int {
        return donationItems.size
    }


}

class YourDonationItemViewHolder(
    itemView: View
) : RecyclerView.ViewHolder(itemView) {

    fun bind(donationItem: DonationItems) {

        Glide.with(itemView.context).load(donationItem.imageUrl)
            .transform(CenterCrop(), RoundedCorners(80))
            .into(itemView.donation_iv)


    }
}
