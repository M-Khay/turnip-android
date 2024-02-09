package com.example.turnip_media_creator.view.imagesearch

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Resources
import android.graphics.drawable.Drawable
import android.util.Log
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.network.data.SearchImageItem
import com.example.turnip_media_creator.view.ItemClickListener

class ImageSearchAdapter(private val context: Context,private val results : MutableList<SearchImageItem>, val itemListener : ItemClickListener<SearchImageItem>) : RecyclerView.Adapter<ImageSearchResultHolder>() {

    private var isFreshResultsShowing: Boolean = false

    val fixWidth =  (Resources.getSystem().displayMetrics.widthPixels - dpToPixel(36,context))/2

    var downloadIndex = -1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImageSearchResultHolder {
        return ImageSearchResultHolder(LayoutInflater.from(context).inflate(R.layout.item_search_result,parent,false),context,itemListener)
    }

    fun dpToPixel(dp : Int, context: Context) : Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp.toFloat(),
            context.resources.displayMetrics).toInt()
    }

    override fun getItemCount(): Int {
        return results.size
    }

    override fun onBindViewHolder(holder: ImageSearchResultHolder, position: Int) {
        holder.bind(results[position],fixWidth, downloadIndex == position, position)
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

    fun addNewResults(searchedImages: List<SearchImageItem>) {
        val size = results.size
        results.addAll(searchedImages)
        notifyItemRangeInserted(size,searchedImages.size)
    }

    fun notifyItemStartedDownload(index: Int) {
        downloadIndex = index
        notifyDataSetChanged()
    }

    fun removeItemOnFollow(data: SearchImageItem) {
        try {
            val index = results.indexOfFirst { it.imageId == data.imageId }
            if (index > -1) {
                results.removeAt(index)
                notifyItemRemoved(index)
            }
        } catch (e :Exception) {
            Log.e("ImageSearchAdapter", "removeItemOnFollow: ", )
        }

    }
}

class ImageSearchResultHolder(
    val view: View,
    val context: Context,
    val itemListener: ItemClickListener<SearchImageItem>
) : RecyclerView.ViewHolder(view) {

    fun bind(resultItem: SearchImageItem, fixWidth: Int, showProgress: Boolean, index: Int) {
        val imageView = view.findViewById<ImageView>(R.id.resultImage)
        val params = imageView.layoutParams
        val height = ( fixWidth* (resultItem.height.toFloat()/resultItem.width.toFloat())).toInt()
        Log.d("ImageSearchResultHolder", "bind: height $height ")
        params.height = height
        imageView.layoutParams = params

        Glide.with(context).load(resultItem.thumbnailUrl)
            .transform(RoundedCorners(16))
            .placeholder(R.drawable.background_rounded_corner_16dp_grey_darkest_with_border_grey_black)
            .listener(object : RequestListener<Drawable> {
                override fun onLoadFailed(
                    e: GlideException?,
                    model: Any?,
                    target: Target<Drawable>?,
                    isFirstResource: Boolean
                ): Boolean {
                    itemListener.removeItem(resultItem,index)
                    return false
                }

                override fun onResourceReady(
                    resource: Drawable?,
                    model: Any?,
                    target: Target<Drawable>?,
                    dataSource: DataSource?,
                    isFirstResource: Boolean
                ): Boolean {
                    return false
                }

            })
            .into(imageView,)

        view.findViewById<View>(R.id.progress).visibility = if (showProgress) View.VISIBLE else View.GONE

        view.setOnClickListener {
            itemListener.onItemClick(resultItem, index)
        }

    }


}

