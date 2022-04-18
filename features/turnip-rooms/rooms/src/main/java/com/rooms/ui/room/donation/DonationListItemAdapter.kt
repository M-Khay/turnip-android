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
import kotlinx.android.synthetic.main.donation_item_view.view.*
import kotlinx.android.synthetic.main.donation_item_view.view.donation_iv
import kotlinx.android.synthetic.main.donation_item_view.view.donation_left_tv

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
            LayoutInflater.from(parent.context).inflate(
                R.layout.donation_item_view, parent, false
            ), listener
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
    itemView: View,
    val onItemClick: DonationListItemAdapter.DonationItemClickListener?
) : RecyclerView.ViewHolder(itemView) {

    fun bind(donationItem: DonationItems) {
        itemView.setOnClickListener {
            onItemClick?.onDonationItemClicked(donationItem)
        }

        Glide.with(itemView.context).load(donationItem.imageUrl)
            .transform(CenterCrop(), RoundedCorners(80))
            .into(itemView.donation_iv)

        if (donationItem.price.toInt() == 0) {
            itemView.donation_price_tv.text = "FREE"
        } else {
            itemView.donation_price_tv.text = itemView.context.resources.getString(
                (R.string.entry_amount_text),
                donationItem.price.toInt()
            )

        }

        if (!donationItem.limitedInventory) {
            itemView.donation_left_tv.visibility = View.GONE
        } else {
            val donationItemLeft = donationItem.totalInventory - donationItem.inventoryBought
            if (donationItemLeft == 1) {
                itemView.donation_left_tv.text = "Only 1 Left"

            } else {
                itemView.donation_left_tv.text = " $donationItemLeft Left"

            }

        }
    }
}
