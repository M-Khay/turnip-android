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
import kotlinx.android.synthetic.main.donation_recevied_item_view.view.*

class DonationReceivedListItemAdapter(
    val context: Context,
    private val donationItems: List<DonationReceivedItem>
) : RecyclerView.Adapter<DonationReceivedItemViewHolder>() {


    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): DonationReceivedItemViewHolder {
        return DonationReceivedItemViewHolder(
            LayoutInflater.from(parent.context).inflate(
                R.layout.donation_recevied_item_view, parent, false
            ), context
        )
    }

    override fun onBindViewHolder(holder: DonationReceivedItemViewHolder, position: Int) {
        holder.bind(donationItems[position])
    }

    override fun getItemCount(): Int {
        return donationItems.size
    }


}

class DonationReceivedItemViewHolder(
    itemView: View, val context: Context
) : RecyclerView.ViewHolder(itemView) {

    fun bind(donationItem: DonationReceivedItem) {

        Glide.with(itemView.context).load(donationItem.imageUrl)
            .transform(CenterCrop(), RoundedCorners(80))
            .into(itemView.donation_iv)

        itemView.donater_name.text = donationItem.name

        if (donationItem.price == 0) {
            itemView.donation_price_capsule.text = "FREE"

        } else {

            itemView.donation_price_capsule.text =
                context.resources.getString(R.string.entry_amount_text, donationItem.price)
        }

    }

}
