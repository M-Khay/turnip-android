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
import com.example.rooms_ui.databinding.DonationItemViewBinding

class DonationListItemAdapter(
    val context: Context,
    private val donationItems: List<DonationItems>,
    private val listener: DonationItemClickListener?
) : RecyclerView.Adapter<DonationItemViewHolder>() {

    interface DonationItemClickListener {
        fun onDonationItemClicked(donationItem: DonationItems)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DonationItemViewHolder {
        return DonationItemViewHolder(
            DataBindingUtil.inflate(LayoutInflater.from(parent.context),R.layout.donation_item_view, parent, false)
            , listener
        )
    }

    override fun onBindViewHolder(holder: DonationItemViewHolder, position: Int) {
        holder.bind(donationItems[position])
    }

    override fun getItemCount(): Int {
        return donationItems.size
    }


}

class DonationItemViewHolder(
    val binding: DonationItemViewBinding,
    val onItemClick: DonationListItemAdapter.DonationItemClickListener?
) : RecyclerView.ViewHolder(binding.root) {

    fun bind(donationItem: DonationItems) {
        itemView.setOnClickListener {
            onItemClick?.onDonationItemClicked(donationItem)
        }

        Glide.with(itemView.context).load(donationItem.imageUrl)
            .transform(CenterCrop(), RoundedCorners(80))
            .into(binding.donationIv)

        if (donationItem.price.toInt() == 0) {
            binding.donationPriceTv.text = "FREE"
        } else {
            binding.donationPriceTv.text = itemView.context.resources.getString(
                (R.string.entry_amount_text),
                donationItem.price.toInt()
            )

        }

        if (!donationItem.limitedInventory) {
            binding.donationLeftTv.visibility = View.GONE
        } else {
            val donationItemLeft = donationItem.totalInventory - donationItem.inventoryBought
            if (donationItemLeft == 1) {
                binding.donationLeftTv.text = "Only 1 Left"

            } else {
                binding.donationLeftTv.text = " $donationItemLeft Left"

            }

        }
    }
}
