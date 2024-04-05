package com.example.turnip_media_creator.view.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.CategoryCoverDetails
import com.example.turnip_media_creator.view.OnItemClickListener
import com.example.turnip_media_creator.view.viewholder.BaseCoverViewHolder
import com.example.turnip_media_creator.view.viewholder.CoverForGridUIViewHolder
import com.example.turnip_media_creator.view.viewholder.CoversForCarouselUIViewHolder

class CoverListAdapter(

) : RecyclerView.Adapter<BaseCoverViewHolder>() {
    private var onCoverSelectedClickListener: OnItemClickListener<CategoryCoverDetails>? = null
    private var coverList: MutableList<CategoryCoverDetails>? = null
    private var coverWidth: Double? = null
    private var viewType: CoverListViewType = CoverListViewType.GRID_UI
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseCoverViewHolder {
        val viewHolder = when (viewType) {
            CoverListViewType.CAROUSEL_UI.viewType -> {

                CoversForCarouselUIViewHolder(
                    DataBindingUtil.inflate(
                        LayoutInflater.from(parent.context),
                        R.layout.cover_for_carousel_list_item_view, parent, false
                    )
                )
            }
            CoverListViewType.CAROUSEL_UI_FIRST_ITEM.viewType -> {

                CoversForCarouselUIViewHolder(
                    DataBindingUtil.inflate(
                        LayoutInflater.from(parent.context),
                        R.layout.cover_for_carousel_list_first_item_view, parent, false
                    )
                )
            }
            CoverListViewType.CAROUSEL_UI_LAST_ITEM.viewType -> {

                CoversForCarouselUIViewHolder(
                    DataBindingUtil.inflate(
                        LayoutInflater.from(parent.context),
                        R.layout.cover_for_carousel_list_last_item_view, parent, false
                    )
                )
            }
            CoverListViewType.GRID_UI.viewType -> {
                CoverForGridUIViewHolder(
                    DataBindingUtil.inflate(
                        LayoutInflater.from(parent.context),
                        R.layout.cover_for_grid_list_item_view, parent, false
                    )
                )
            }
            else -> {
                CoversForCarouselUIViewHolder(
                    DataBindingUtil.inflate(
                        LayoutInflater.from(parent.context),
                        R.layout.cover_for_carousel_list_item_view, parent, false
                    )
                )
            }
        }
        return viewHolder
    }

    fun getCoversListShown() = coverList

    private fun setClickListenerForViewItem(
        value: View, viewHolderOriginal: BaseCoverViewHolder, identifier: String, position: Int
    ) {
        value.setOnClickListener {
            if (identifier == CoverClickIdentifier.CoverSelected.name && onCoverSelectedClickListener != null) {
                onCoverSelectedClickListener?.onItemClick(
                    it,
                    position,
                    coverList!!.elementAt(position)
                )
            }
        }
    }

    override fun getItemCount(): Int {
        return coverList?.size ?: 0
    }

    override fun getItemViewType(position: Int): Int {
        when (viewType.viewType){
            CoverListViewType.GRID_UI.viewType->{
                return  CoverListViewType.GRID_UI.viewType
            }
            CoverListViewType.CAROUSEL_UI.viewType->{
                if(position==0) {
                    return CoverListViewType.CAROUSEL_UI_FIRST_ITEM.viewType
                }else if(position == (coverList?.size?.minus(1) ?: 0)){
                    return CoverListViewType.CAROUSEL_UI_LAST_ITEM.viewType
                }
                return CoverListViewType.CAROUSEL_UI.viewType
            }
            else-> return viewType.viewType
        }
    }

    override fun onBindViewHolder(holder: BaseCoverViewHolder, position: Int) {
        holder.bind(coverList!!.get(position), position, coverWidth!!)
        val views = holder.clickableViewMap
        for ((identifier, value) in views) {
            setClickListenerForViewItem(value, holder, identifier, position)
        }
    }

    fun setOnCoverSelectedClickListener(onCoverSelectedClickListener: OnItemClickListener<CategoryCoverDetails>?) {
        this.onCoverSelectedClickListener = onCoverSelectedClickListener
    }

    fun setCoverList(coverList: List<CategoryCoverDetails>?) {
        this.coverList = coverList?.toMutableList()
    }

    fun setCoverListNextPage(coverList: List<CategoryCoverDetails>) {
        this.coverList?.addAll(coverList)
        this.coverList?.size?.let {
            notifyItemInserted(it.minus(coverList.size))
        }
    }


    fun setCoverWidth(coverWidth: Double?) {
        this.coverWidth = coverWidth
    }

    fun setCoverViewType(viewType: CoverListViewType) {
        this.viewType = viewType
    }

    fun getCoverInFocus(itemPosition: Int): CategoryCoverDetails? {
        return coverList?.get(itemPosition)
    }
}

enum class CoverListViewType(val viewType: Int) {
    CAROUSEL_UI(0),
    CAROUSEL_UI_FIRST_ITEM(1),
    CAROUSEL_UI_LAST_ITEM(2),
    GRID_UI(3)
}