package com.example.turnip_media_creator.view.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.CustomZapAsset
import kotlinx.android.synthetic.main.item_custom_sticker.view.*

class CustomStickersAdapter(val context: Context,val stickerList : List<CustomZapAsset>, val listener : OnStickerSelected) : RecyclerView.Adapter<CustomStickerVH>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CustomStickerVH {
        return CustomStickerVH(LayoutInflater.from(context).inflate(R.layout.item_custom_sticker,parent,false),context,listener)
    }

    override fun onBindViewHolder(holder: CustomStickerVH, position: Int) {
        holder.bind(stickerList[position])
    }

    override fun getItemCount(): Int {
        return stickerList.size
    }
}

class CustomStickerVH(val view: View, val context: Context, val listener: OnStickerSelected) : RecyclerView.ViewHolder(view) {

    fun bind(data : CustomZapAsset) {
        Glide.with(context).load(data.url).into(view.custom_sticker)

        view.setOnClickListener {
            listener.onStickerClicked(data)
        }
    }
}

interface OnStickerSelected {
    fun onStickerClicked(sticker : CustomZapAsset)
}