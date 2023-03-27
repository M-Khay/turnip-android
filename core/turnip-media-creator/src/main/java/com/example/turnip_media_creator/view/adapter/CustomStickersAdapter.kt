package com.example.turnip_media_creator.view.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.turnip_media_creator.ExampleMetadataFragment
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.CustomZapAsset
import com.example.turnip_media_creator.view.SmartLinkTextSticker0
import kotlinx.android.synthetic.main.item_custom_sticker.view.*
import ly.img.android.pesdk.backend.decoder.ImageSource
import ly.img.android.pesdk.kotlin_extension.getInstantiableClass
import ly.img.android.pesdk.ui.panels.item.MetadataImageStickerItem

const val VIEW_TYPE_STICKER = 0
const val VIEW_TYPE_ADD = 1

class CustomStickersAdapter(
    val context: Context,
    val stickerList: List<CustomZapAsset>,
    val listener: OnStickerSelected
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == VIEW_TYPE_STICKER) {
            /* MetadataImageStickerItem(
                "imgly_smart_sticker_custom_text",
                ExampleMetadataFragment::class.java,
                "Tag",
                ImageSource.create(SmartLinkTextSticker0::class.java)
            ).viewHolderClass.newInstance()
            */

            CustomStickerVH(
                LayoutInflater.from(context).inflate(R.layout.item_custom_sticker, parent, false),
                context,
                listener
            )
        } else {
            AddStickerVH(ImageView(context), context, listener)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is CustomStickerVH) {
            holder.bind(stickerList[position])
        } else if (holder is AddStickerVH) {
            holder.bind()
        }
    }

    override fun getItemViewType(position: Int): Int {
        return if (position == stickerList.size) {
            VIEW_TYPE_ADD
        } else {
            VIEW_TYPE_STICKER
        }
    }

    override fun getItemCount(): Int {
        return stickerList.size + 1
    }
}

class CustomStickerVH(val view: View, val context: Context, val listener: OnStickerSelected) :
    RecyclerView.ViewHolder(view) {

    fun bind(data: CustomZapAsset) {
        Glide.with(context).load(data.url).into(view.custom_sticker)
        view.setOnClickListener {
            listener.onStickerClicked(data)
        }

    }
}

class AddStickerVH(val view: View, val context: Context, val listener: OnStickerSelected) :
    RecyclerView.ViewHolder(view) {

    fun bind() {
        if (view is ImageView) {
            view.setImageDrawable(context.getDrawable(R.drawable.imgly_icon_add))
        }
        view.setOnClickListener {
            listener.addCustomSticker()
        }
    }
}

interface OnStickerSelected {
    fun onStickerClicked(sticker: CustomZapAsset)
    fun addCustomSticker()
}