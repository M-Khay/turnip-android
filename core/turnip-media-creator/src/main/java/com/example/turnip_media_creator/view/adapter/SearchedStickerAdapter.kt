package com.example.turnip_media_creator.view.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.CustomZapAsset
import com.example.turnip_media_creator.data.SearchedStickerBody
import kotlinx.android.synthetic.main.item_custom_sticker.view.*


class SearchedStickerAdapter(
    val context: Context,
    val listener: OnSearchedStickerSelected
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    var stickerList = mutableListOf<SearchedStickerBody>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return CustomSearchedStickerVH(
            LayoutInflater.from(context).inflate(R.layout.item_custom_sticker, parent, false),
            context,
            listener
        )
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is CustomSearchedStickerVH) {
            holder.bind(stickerList[position])
        }
    }

    override fun getItemViewType(position: Int): Int {
        return VIEW_TYPE_ADD
    }

    override fun getItemCount(): Int {
        return stickerList.size
    }

    public fun setSearchedStickerList(searchedStickerList: List<SearchedStickerBody>) {
        stickerList.clear()
        stickerList.addAll(searchedStickerList)
        notifyDataSetChanged()
    }
}

interface OnSearchedStickerSelected {
    fun onStickerClicked(sticker: SearchedStickerBody)
}

class CustomSearchedStickerVH(val view: View, val context: Context, val listener: OnSearchedStickerSelected) :
    RecyclerView.ViewHolder(view) {

    fun bind(data: SearchedStickerBody) {
        Glide.with(context).load(data.url).into(view.custom_sticker)
        view.setOnClickListener {
            listener.onStickerClicked(data)
        }

    }
}
