package com.example.turnip_media_creator.view.imagesearch

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.network.data.SearchImageItem
import com.example.turnip_media_creator.view.ItemClickListener
import kotlinx.android.synthetic.main.item_search_result.view.*

class ImageSearchAdapter(private val context: Context,private val results : MutableList<SearchImageItem>, val itemListener : ItemClickListener<SearchImageItem>) : RecyclerView.Adapter<ImageSearchResultHolder>() {

    private var isFreshResultsShowing: Boolean = false

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImageSearchResultHolder {
        return ImageSearchResultHolder(LayoutInflater.from(context).inflate(R.layout.item_search_result,parent,false),context,itemListener)
    }

    override fun getItemCount(): Int {
        return results.size
    }

    override fun onBindViewHolder(holder: ImageSearchResultHolder, position: Int) {
        holder.bind(results[position])
    }

    @SuppressLint("NotifyDataSetChanged")
    fun clearSearchResults() {
        isFreshResultsShowing = false
        results.clear()
        // The entire list needs to be changed when new data comes in.
        notifyDataSetChanged()
    }

    fun getIsFreshResultShowing() = isFreshResultsShowing

    @SuppressLint("NotifyDataSetChanged")
    fun setSearchedImagesList(searchedImagesList: List<SearchImageItem>?) {
        isFreshResultsShowing = true
        searchedImagesList?.let {
            this.results.clear()
            this.results.addAll(it)
            // The entire list needs to be changed when new data comes in.
            notifyDataSetChanged()
        }
    }


}

class ImageSearchResultHolder(
    val view: View,
    val context: Context,
    val itemListener: ItemClickListener<SearchImageItem>
) : RecyclerView.ViewHolder(view) {

    fun bind(resultItem: SearchImageItem) {
        Glide.with(context).load(resultItem.thumbnailUrl)
            .transform(CenterCrop(), RoundedCorners(12))
            .into(view.resultImage)

        view.setOnClickListener {
            itemListener.onItemClick(resultItem)
        }
    }

}

