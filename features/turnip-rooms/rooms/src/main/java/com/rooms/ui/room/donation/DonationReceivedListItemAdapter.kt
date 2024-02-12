package com.rooms.ui.room.donation

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.DonationReceviedItemViewBinding

class DonationReceivedListItemAdapter(
    val context: Context,
    private val donationItems: List<DonationReceivedItem>
) : RecyclerView.Adapter<DonationReceivedItemViewHolder>() {


    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): DonationReceivedItemViewHolder {
        return DonationReceivedItemViewHolder(
            DataBindingUtil.inflate(LayoutInflater.from(parent.context),R.layout.donation_recevied_item_view, parent, false), context)
    }

    override fun onBindViewHolder(holder: DonationReceivedItemViewHolder, position: Int) {
        holder.bind(donationItems[position])
    }

    override fun getItemCount(): Int {
        return donationItems.size
    }


}

class DonationReceivedItemViewHolder(
    val binding: DonationReceviedItemViewBinding,
    val context: Context
) : RecyclerView.ViewHolder(binding.root) {

    fun bind(donationItem: DonationReceivedItem) {

        Glide.with(itemView.context).load(donationItem.imageUrl)
            .transform(CenterCrop(), RoundedCorners(80))
            .into(binding.donationIv)

        binding.donaterName.text = donationItem.name

        if (donationItem.price == 0) {
            binding.donationPriceCapsule.text = "FREE"

        } else {

            binding.donationPriceCapsule.text =
                context.resources.getString(R.string.entry_amount_text, donationItem.price)
        }

    }

}
