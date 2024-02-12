package com.rooms.ui.room.donation

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.AllDonationListItemBinding

class AllStickerListItemAdapter (val context: Context,
                                 private val donationItems: List<DonationItems>
) : RecyclerView.Adapter<AllDonationItemViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AllDonationItemViewHolder {
        return AllDonationItemViewHolder(
            DataBindingUtil.inflate(LayoutInflater.from(parent.context),R.layout.all_donation_list_item, parent, false)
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
    val binding: AllDonationListItemBinding
) : RecyclerView.ViewHolder(binding.root) {

    fun bind(donationItem: DonationItems) {


        Glide.with(itemView.context).load(donationItem.imageUrl)
            .transform(CenterCrop(), RoundedCorners(80))
            .into(binding.donationIv)

        val donationItemLeft = donationItem.totalInventory - donationItem.inventoryBought
        if(!donationItem.limitedInventory){
            binding.donationLeftTv.visibility = View.GONE
        }else {
            if (donationItemLeft == 1) {
                binding.donationLeftTv.text = "Only 1 Left"

            } else {
                binding.donationLeftTv.text = " $donationItemLeft Left"
            }
        }

        if (donationItem.price.toInt() == 0) {
            binding.donationPriceCapsule.text = "FREE"

        } else {
            binding.donationPriceCapsule.text =
                itemView.context.resources.getString(R.string.entry_amount_text, donationItem.price.toInt())
        }

    }
}
