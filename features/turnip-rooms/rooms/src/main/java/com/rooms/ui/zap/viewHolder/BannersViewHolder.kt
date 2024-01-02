package com.rooms.ui.zap.viewHolder

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.LayoutManager
import com.bumptech.glide.Glide
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.FeedBannersListItemBinding
import com.example.rooms_ui.databinding.ItemSimpleImageBinding
import com.rooms.network.data.zap.BannerCard
import com.rooms.network.data.zap.ZapFeedChainItem
import com.rooms.ui.zap.adapter.OnZapCTAActionClickListener
import com.turnipstyle.UiUtil.dpToPx
import com.turnipstyle.UiUtil.getScreenWidth

class BannersViewHolder(val viewDataBinding: FeedBannersListItemBinding, val feedType: String) : BaseViewHolder(viewDataBinding) {

    private var actionClickListener: OnZapCTAActionClickListener? = null

    val gutterSize = getScreenWidth() - 2* dpToPx(16f, viewDataBinding.root.context)

    lateinit var layoutManager : LinearLayoutManager

    override fun bind(data: ZapFeedChainItem, position: Int) {
        val context = viewDataBinding.root.context
        layoutManager = LinearLayoutManager(context, RecyclerView.HORIZONTAL,false)
        val itemWidth : Int = if (data.width > 0) (gutterSize * data.width).toInt() else gutterSize
        viewDataBinding.carouselRv.layoutManager = layoutManager
        viewDataBinding.carouselRv.adapter = BannersAdapter(context,data.cards, itemWidth, actionClickListener, feedType, position, data.name ?: "")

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
        return layoutManager.findLastVisibleItemPosition()
    }
}

class BannersAdapter(
    val context: Context,
    val cards: List<BannerCard>,
    val itemWidth: Int,
    val actionClickListener: OnZapCTAActionClickListener?,
    val feedType: String,
    val position: Int,
    val widgetName: String
) : RecyclerView.Adapter<CustomWidthViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CustomWidthViewHolder {
        return CustomWidthViewHolder(DataBindingUtil.inflate(LayoutInflater.from(context), R.layout.item_simple_image,parent,false),
            context, itemWidth, feedType, position, cards.size)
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
            view.carouselImage.layoutParams = layoutParams
    }

    fun bind(data: BannerCard, actionClickListener: OnZapCTAActionClickListener?, widgetPosition: Int, widgetName : String) {
        Glide.with(context).load(data.imageUrl).into(view.carouselImage)
        view.root.setOnClickListener {
            actionClickListener?.openOpenStaticLinks(data,feedType, feedPosition, widgetPosition, size , widgetName)
        }

    }

}