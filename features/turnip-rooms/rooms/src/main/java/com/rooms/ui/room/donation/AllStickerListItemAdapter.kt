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
import kotlinx.android.synthetic.main.all_donation_list_item.view.*

class AllStickerListItemAdapter (val context: Context,
                                 private val donationItems: List<DonationItems>
) : RecyclerView.Adapter<AllDonationItemViewHolder>() {

    interface DonationItemClickListener {
        fun onDonationItemClicked(donationItem: DonationItems)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AllDonationItemViewHolder {
        return AllDonationItemViewHolder(
            LayoutInflater.from(parent.context).inflate(
                R.layout.all_donation_list_item, parent, false
            )
        )
    }

    override fun onBindViewHolder(holder: AllDonationItemViewHolder, position: Int) {
        holder.bind(donationItems[position])
    }

    override fun getItemCount(): Int {
        return donationItems.size
    }


}

class AllDonationItemViewHolder(
    itemView: View
) : RecyclerView.ViewHolder(itemView) {

    fun bind(donationItem: DonationItems) {


        Glide.with(itemView.context).load(donationItem.imageUrl)
            .transform(CenterCrop(), RoundedCorners(80))
            .into(itemView.donation_iv)

        val donationItemLeft = donationItem.totalInventory - donationItem.inventoryBought
        if(donationItemLeft==1){
            itemView.donation_left_tv.text = "Only 1 Left"

        }else{
            itemView.donation_left_tv.text = " $donationItemLeft Left"

        }

    }
}
