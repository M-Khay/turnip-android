package gg.turnip.streamer.ui.streamSetup.gameStart

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import gg.turnip.streamer.R
import gg.turnip.streamer.network.data.stream.CarouselData

class StreamHomeCarouselAdapter(val context: Context, var images: List<CarouselData>, val itemListener : OnItemClickListener) :
    RecyclerView.Adapter<StreamHomeCarouselAdapter.ImageViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImageViewHolder {
        return ImageViewHolder(
            LayoutInflater.from(parent.context)
                .inflate(R.layout.item_carousel_home, parent, false)
        )
    }

    @SuppressLint("NotifyDataSetChanged")
    fun updateContent(list: List<CarouselData>) {
        if (list.size != images.size) {
            images = list
            notifyDataSetChanged()
        }
    }

    override fun onBindViewHolder(holder: ImageViewHolder, position: Int) {
        holder.bind(context, images[position])
    }

    override fun getItemCount() = images.size

    inner class ImageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        fun bind(context: Context, data: CarouselData) {

            itemView.findViewById<ImageView>(R.id.item_image)?.let {
                Glide.with(context).load(data.carouselImg).into(it)
            }

            itemView.setOnClickListener {
                itemListener.onItemClick(data)
            }
        }
    }
}

interface OnItemClickListener {
    fun onItemClick(item: CarouselData)
}