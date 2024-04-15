package com.example.turnip_media_creator.view.widgets

import android.content.Context
import android.util.AttributeSet
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.CategoryCoverDetails
import com.example.turnip_media_creator.data.CoverListForCategoryBody
import com.example.turnip_media_creator.databinding.CoverCategoryViewBinding
import com.example.turnip_media_creator.view.OnItemClickListener
import com.example.turnip_media_creator.view.OnItemClickListenerWithMultipleData
import com.example.turnip_media_creator.view.adapter.CoverListAdapter
import com.example.turnip_media_creator.view.adapter.CoverListViewType

class CoverCategoryView  @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = R.attr.sb_message_user_style) : CoverCategoryBaseView(context ,attrs, defStyle) {

    private val binding : CoverCategoryViewBinding
    var adapter = CoverListAdapter()
    var onCoverSelectedListener: OnItemClickListenerWithMultipleData<CategoryCoverDetails,CoverListForCategoryBody?>? = null
    var mCategoryDetails: CoverListForCategoryBody? = null
    var coverCategoryViewPosition = 0
    var layoutManager : LinearLayoutManager? = null
    var logViewCoverEventFunction : ((List<Pair<CategoryCoverDetails,Int>>, Int, String?) -> Unit)? = null
    init {
        binding = DataBindingUtil.inflate(LayoutInflater.from(getContext()), R.layout.cover_category_view,this,true)
    }

    override fun getLayout(): View? {
      return binding.root
    }

    override fun getBinding(): ViewDataBinding? {
        return binding
    }

    override fun drawView(categoryDetails: CoverListForCategoryBody) {
        this.mCategoryDetails = categoryDetails
        // draw things on your view here.
        binding.categoryTitle.text = categoryDetails.displayName
        layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        binding.coversList.layoutManager = layoutManager
        adapter.setCoverList(categoryDetails.coverList)
        adapter.setCoverWidth(categoryDetails.width)
        adapter.setCoverViewType(CoverListViewType.CAROUSEL_UI)
        binding.coversList.adapter = adapter
        binding.coversList.addOnScrollListener(scrollListener)
    }

    fun setOnCoverSelectedClickListener(onCoverSelectedClickListener: OnItemClickListenerWithMultipleData<CategoryCoverDetails,CoverListForCategoryBody?>?,position:Int) {
        this.onCoverSelectedListener = onCoverSelectedClickListener
        this.coverCategoryViewPosition = position
        adapter.setOnCoverSelectedClickListener(onCoverSelectedClickListenerLocal)
    }

    fun getCoversInFocus(): List<Pair<CategoryCoverDetails,Int>> {
        val coversList = mutableListOf<Pair<CategoryCoverDetails,Int>>()
        if (mCategoryDetails != null) {
            layoutManager?.let {
                val firstItem = it.findFirstCompletelyVisibleItemPosition()
                val lastItem = it.findLastCompletelyVisibleItemPosition()
                for (i in firstItem..lastItem) {
                    if (i != -1 && i < mCategoryDetails!!.coverList.size /*&& (layoutManager.getChildAt(i) as CoverViewForCarouselUI).isImageLoaded()*/) {
                        coversList.add(Pair(mCategoryDetails!!.coverList[i],i))
                    }
                }
            }
        }
        return coversList
    }

    fun setViewCoverFunction(logViewCoverEvent: (List<Pair<CategoryCoverDetails,Int>>, Int, String?) -> Unit) {
        logViewCoverEventFunction = logViewCoverEvent
    }

    var categoryPosition = 0

    fun setCategoryIndex(position: Int) {
        categoryPosition = position
    }

    fun getCoverCategotyName(): String? {
        return mCategoryDetails?.displayName
    }

    private val onCoverSelectedClickListenerLocal = object :OnItemClickListener<CategoryCoverDetails>{
        override fun onItemClick(view: View?, position: Int, data: CategoryCoverDetails) {
            onCoverSelectedListener?.onItemClick(view,position,data,mCategoryDetails,coverCategoryViewPosition)
        }

    }

    private val scrollListener = object : RecyclerView.OnScrollListener() {
        override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
            try {
                if (dx > 0) {
                    mCategoryDetails?.coverList?.let { list ->
                        val lastItem: Int =
                            layoutManager?.findLastCompletelyVisibleItemPosition() ?: -1
                        val firstItem: Int =
                            layoutManager?.findFirstCompletelyVisibleItemPosition() ?: -1
                        for (i in firstItem..lastItem) {
                            if (i > -1 && list.size > i) {
                                logViewCoverEventFunction?.invoke(
                                    listOf(Pair(list[i], i)),
                                    categoryPosition,
                                    mCategoryDetails?.displayName
                                )
                            }
                        }
                    }
                } else if (categoryPosition == 0) {
                    mCategoryDetails?.coverList?.let { list ->
                        logViewCoverEventFunction?.invoke(
                            listOf(Pair(list[0], 0)),
                            categoryPosition,
                            mCategoryDetails?.displayName
                        )
                    }
                }
            } catch (e : Exception) {
                Log.e("scrollListener", "onScrolled: ", e)
            }
        }
    }

}