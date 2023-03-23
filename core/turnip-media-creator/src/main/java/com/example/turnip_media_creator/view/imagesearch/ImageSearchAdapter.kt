package com.example.turnip_media_creator.view.imagesearch

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Resources
import android.util.Log
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.FitCenter
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.load.resource.bitmap.TransformationUtils.fitCenter
import com.bumptech.glide.request.RequestOptions
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.network.data.SearchImageItem
import com.example.turnip_media_creator.view.ItemClickListener
import kotlinx.android.synthetic.main.item_search_result.view.*

class ImageSearchAdapter(private val context: Context,private val results : MutableList<SearchImageItem>, val itemListener : ItemClickListener<SearchImageItem>) : RecyclerView.Adapter<ImageSearchResultHolder>() {

    private var isFreshResultsShowing: Boolean = false

    val fixWidth =  (Resources.getSystem().displayMetrics.widthPixels - dpToPixel(36,context))/2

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
        holder.bind(results[position],fixWidth)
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

    fun removeAllLoader() {
        notifyDataSetChanged()
    }

    fun addNewResults(searchedImages: List<SearchImageItem>) {
        val size = results.size
        results.addAll(searchedImages)
        notifyItemRangeInserted(size,searchedImages.size)
    }
}

class ImageSearchResultHolder(
    val view: View,
    val context: Context,
    val itemListener: ItemClickListener<SearchImageItem>
) : RecyclerView.ViewHolder(view) {

    fun bind(resultItem: SearchImageItem, fixWidth: Int) {
        val imageView = view.resultImage
        val params = imageView.layoutParams
        val height = ( fixWidth* (resultItem.height.toFloat()/resultItem.width.toFloat())).toInt()
        Log.d("ImageSearchResultHolder", "bind: height $height ")
        params.height = height
        imageView.layoutParams = params

        Glide.with(context).load(resultItem.thumbnailUrl)
            .transform(RoundedCorners(12))
            .into(imageView)

        view.setOnClickListener {
            view.progress.visibility = View.VISIBLE
            itemListener.onItemClick(resultItem)
        }

    }



}

