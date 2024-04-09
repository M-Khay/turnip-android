package com.example.turnip_media_creator.view.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.turnip_media_creator.data.CategoryCoverDetails
import com.example.turnip_media_creator.data.CategoryListForCoverClassBody
import com.example.turnip_media_creator.data.CoverListForCategoryBody
import com.example.turnip_media_creator.view.OnItemClickListener
import com.example.turnip_media_creator.view.OnItemClickListenerWithMultipleData
import com.example.turnip_media_creator.view.viewholder.BaseViewHolder
import com.example.turnip_media_creator.view.viewholder.CategoryListViewHolderFactory
import com.example.turnip_media_creator.view.viewholder.CoverCategoryViewHolder

class CategoryListForCoverAdapter(
    private val categoryList: CategoryListForCoverClassBody,
    private val logViewCoverEvent: (List<Pair<CategoryCoverDetails,Int>>, Int, String?) -> Unit
) : RecyclerView.Adapter<BaseViewHolder>() {

    private var seeAllCoversForCategoryClickListener: OnItemClickListener<CoverListForCategoryBody>? =
        null
    private var onCoverSelectedClickListener: OnItemClickListenerWithMultipleData<CategoryCoverDetails,CoverListForCategoryBody?>? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val viewHolder: BaseViewHolder = CategoryListViewHolderFactory.createViewHolder(
            inflater, parent,viewType, logViewCoverEvent
        )
        return viewHolder
    }

    private fun setClickListenerForViewItem(
        value: View, viewHolderOriginal: BaseViewHolder, identifier: String, position: Int
    ) {
        value.setOnClickListener {
            if (identifier == CoverClickIdentifier.SeeALLCoversForCategory.name && seeAllCoversForCategoryClickListener != null) {
                seeAllCoversForCategoryClickListener?.onItemClick(
                    it,
                    position,
                    categoryList.categoryList.elementAt(position)
                )
            }
            if (identifier == CoverClickIdentifier.CategoryName.name && seeAllCoversForCategoryClickListener != null) {
                seeAllCoversForCategoryClickListener?.onItemClick(
                    it,
                    position,
                    categoryList.categoryList.elementAt(position)
                )
            }
        }
    }

    override fun getItemCount(): Int {
        return categoryList.categoryList.size
    }

    fun setCategoryListNextPage(categoryList: CategoryListForCoverClassBody) {
        this.categoryList.categoryList.addAll(categoryList.categoryList)
        notifyItemInserted(this.categoryList.categoryList.size - categoryList.categoryList.size)
    }

    override fun onBindViewHolder(viewHolder: BaseViewHolder, position: Int) {
            viewHolder.bind(categoryList.categoryList[position], position)
            val views = viewHolder.clickableViewMap
            for ((identifier, value) in views) {
                setClickListenerForViewItem(value, viewHolder, identifier, position)
            }
            (viewHolder as CoverCategoryViewHolder).setOnCoverSelectedClickListener(
                onCoverSelectedClickListener,position
            )
    }


    fun setOnSeeAllCoversForCategoryClickListener(seeAllCoversForCategoryClickListener: OnItemClickListener<CoverListForCategoryBody>) {
        this.seeAllCoversForCategoryClickListener = seeAllCoversForCategoryClickListener
    }

    fun setOnCoverSelectedClickListener(onCoverSelectedClickListener: OnItemClickListenerWithMultipleData<CategoryCoverDetails,CoverListForCategoryBody?>) {
        this.onCoverSelectedClickListener = onCoverSelectedClickListener
    }

    override fun getItemViewType(position: Int): Int {
        if(position==categoryList.categoryList.size-1){
            return CategoryListViewHolderFactory.CategoryListViewType.CATEGORY_LIST_LAST_ITEM.viewTypeValue
        }
        return CategoryListViewHolderFactory.CategoryListViewType.CATEGORY_LIST_ITEM.viewTypeValue
    }
}