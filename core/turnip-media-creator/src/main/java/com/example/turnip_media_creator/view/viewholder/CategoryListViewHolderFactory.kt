package com.example.turnip_media_creator.view.viewholder

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.CategoryCoverDetails

object CategoryListViewHolderFactory {


    // Todo
    // change this function to return viewholder based on viewType like we do in zapListAdapter.
    // as B.E to send type for each cover category in list of categories for cover class response.
    fun createViewHolder(
        inflater: LayoutInflater,
        parent: ViewGroup,
        categoryListItemViewType: Int,
        logViewCoverEvent: (List<Pair<CategoryCoverDetails,Int>>, Int, String?) -> Unit
    ): BaseViewHolder {
        val viewholder : BaseViewHolder =
            when(categoryListItemViewType){
                CategoryListViewType.CATEGORY_LIST_ITEM.viewTypeValue->CoverCategoryViewHolder(
                    DataBindingUtil.inflate(inflater,
                        R.layout.cover_category_list_view_item,parent,false), logViewCoverEvent
                )
                CategoryListViewType.CATEGORY_LIST_LAST_ITEM.viewTypeValue->CoverCategoryViewHolder(
                    DataBindingUtil.inflate(inflater,
                        R.layout.cover_category_list_view_last_item,parent,false), logViewCoverEvent
                )
                else->CoverCategoryViewHolder(DataBindingUtil.inflate(inflater,
                    R.layout.cover_category_list_view_item,parent,false), logViewCoverEvent)
            }
        return viewholder

    }

    enum class CategoryListViewType(val viewTypeValue:Int){
        CATEGORY_LIST_ITEM(0),
        CATEGORY_LIST_LAST_ITEM(1)
    }

}