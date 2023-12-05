package com.rooms.ui.zap.viewHolder

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.FeedBannersListItemBinding
import com.example.rooms_ui.databinding.ItemSimpleImageBinding
import com.rooms.network.data.zap.BannerCard
import com.rooms.network.data.zap.ZapFeedChainItem

class BannersViewHolder (val viewDataBinding: FeedBannersListItemBinding) : BaseViewHolder(viewDataBinding) {

    override fun bind(data: ZapFeedChainItem, position: Int) {
        val context = viewDataBinding.root.context
        val layoutManger = LinearLayoutManager(context, RecyclerView.HORIZONTAL,false)
        viewDataBinding.carouselRv.layoutManager = layoutManger
        viewDataBinding.carouselRv.adapter = BannersAdapter(context,data.cards)
    }

    override fun closeAllOpenFloatingViews() {

    }
}

class BannersAdapter(val context : Context, val cards : List<BannerCard>) : RecyclerView.Adapter<CustomWidthViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CustomWidthViewHolder {
        return CustomWidthViewHolder(DataBindingUtil.inflate(LayoutInflater.from(context), R.layout.item_simple_image,parent,false), context)
    }

    override fun getItemCount(): Int {
        return cards.size
    }

    override fun onBindViewHolder(holder: CustomWidthViewHolder, position: Int) {
        holder.bind(cards[position])
    }

}

class CustomWidthViewHolder(val view: ItemSimpleImageBinding,val context: Context) : RecyclerView.ViewHolder(view.root) {
    fun bind(data: BannerCard) {
        //Glide.with(context).load(data.imageUrl).into(view.carouselImage)
    }

}