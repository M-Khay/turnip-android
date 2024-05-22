package com.rooms.ui.zap.viewHolder

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.OnScrollListener
import com.bumptech.glide.Glide
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.FeedBannersListItemBinding
import com.example.rooms_ui.databinding.ItemSimpleImageBinding
import com.facebook.shimmer.Shimmer
import com.facebook.shimmer.ShimmerDrawable
import com.rooms.network.data.zap.BannerCard
import com.rooms.network.data.zap.ZapFeedChainItem
import com.rooms.ui.zap.adapter.OnZapCTAActionClickListener
import com.turnipstyle.UiUtil.dpToPx
import com.turnipstyle.UiUtil.getScreenWidth

class BannersViewHolder(val viewDataBinding: FeedBannersListItemBinding, val feedType: String) : BaseViewHolder(viewDataBinding) {

    private var actionClickListener: OnZapCTAActionClickListener? = null

    val gutterSize = getScreenWidth() - 2* dpToPx(16f, viewDataBinding.root.context)

    lateinit var layoutManager : LinearLayoutManager

    var maxVisibleItems = 1

    override fun bind(data: ZapFeedChainItem, position: Int) {
        val context = viewDataBinding.root.context
        layoutManager = LinearLayoutManager(context, RecyclerView.HORIZONTAL,false)
        val itemWidth : Int = if (data.width > 0) (gutterSize * data.width).toInt() else gutterSize
        val itemHeight : Int = (itemWidth/data.aspectRatio).toInt()
        viewDataBinding.carouselRv.layoutManager = layoutManager
        viewDataBinding.carouselRv.adapter = BannersAdapter(context,data.cards, itemWidth,itemHeight, actionClickListener, feedType, position, data.name ?: "")

        viewDataBinding.carouselRv.addOnScrollListener( object  : OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                maxVisibleItems = Math.max(layoutManager.findLastVisibleItemPosition(), maxVisibleItems)
            }
        })
        if (data.headerText.isNullOrEmpty()) {
            viewDataBinding.title.visibility = View.GONE
        } else {
            viewDataBinding.title.text = data.headerText
        }
        if (data.cards.isEmpty()) {
            return
        }

        data.cards[0].cardHeader.let {
            if (it.iconUrl.isNotEmpty()) {
                Glide.with(context).load(it.iconUrl).into(viewDataBinding.icon)
                viewDataBinding.icon.visibility = View.VISIBLE
            } else {
                viewDataBinding.icon.visibility = View.GONE
            }
        }

    }

    override fun closeAllOpenFloatingViews() {
    }

    fun setCtaClickListener(ctaActionClickListener: OnZapCTAActionClickListener?) {
        actionClickListener = ctaActionClickListener
    }

    fun getLastVisibleIndex(): Int {
        return maxVisibleItems
    }
}

class BannersAdapter(
    val context: Context,
    val cards: List<BannerCard>,
    val itemWidth: Int,
    val itemHeight: Int,
    val actionClickListener: OnZapCTAActionClickListener?,
    val feedType: String,
    val position: Int,
    val widgetName: String
) : RecyclerView.Adapter<CustomWidthViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CustomWidthViewHolder {
        return CustomWidthViewHolder(DataBindingUtil.inflate(LayoutInflater.from(context), R.layout.item_simple_image,parent,false),
            context, itemWidth,itemHeight, feedType, position, cards.size)
    }

    override fun getItemCount(): Int {
        return cards.size
    }

    override fun onBindViewHolder(holder: CustomWidthViewHolder, position: Int) {
        holder.bind(cards[position], actionClickListener, position, widgetName)
    }

}

class CustomWidthViewHolder(
    val view: ItemSimpleImageBinding,
    val context: Context,
    val itemWidth: Int,
    val itemHeight: Int,
    val feedType: String,
    val feedPosition: Int,
    val size: Int
) : RecyclerView.ViewHolder(view.root) {

    init {
        adjustHeight()
    }

    private fun adjustHeight() {
            val layoutParams = view.carouselImage.layoutParams
            layoutParams.width = itemWidth
            layoutParams.height = itemHeight
            view.carouselImage.layoutParams = layoutParams
    }

    fun bind(data: BannerCard, actionClickListener: OnZapCTAActionClickListener?, widgetPosition: Int, widgetName : String) {
         val shimmer = Shimmer.AlphaHighlightBuilder()// The attributes for a ShimmerDrawable is set by this builder
            .setDuration(800) // how long the shimmering animation takes to do one full sweep
            .setBaseAlpha(0.3f) //the alpha of the underlying children
            .setHighlightAlpha(0.5f) // the shimmer alpha amount
            .setDirection(Shimmer.Direction.LEFT_TO_RIGHT)
            .setAutoStart(true)
            .build()

// This is the placeholder for the imageView
        val shimmerDrawable = ShimmerDrawable().apply {
            setShimmer(shimmer)
        }
        Glide.with(context).load(data.imageUrl)
            .placeholder(shimmerDrawable)
            .into(view.carouselImage)
        view.root.setOnClickListener {
            actionClickListener?.openOpenStaticLinks(data,feedType, feedPosition, widgetPosition, size , widgetName)
        }

    }
    
    

}