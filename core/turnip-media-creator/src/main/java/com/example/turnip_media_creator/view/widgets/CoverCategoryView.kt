package com.example.turnip_media_creator.view.widgets

import android.content.Context
import android.util.AttributeSet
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
    var logViewCoverEventFunction : ((List<CategoryCoverDetails>) -> Unit)? = null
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

    fun getCoversInFocus(): List<CategoryCoverDetails> {
        val coversList = mutableListOf<CategoryCoverDetails>()
        if (mCategoryDetails != null) {
            layoutManager?.let {
                val firstItem = it.findFirstVisibleItemPosition()
                val lastItem = it.findLastVisibleItemPosition()
                for (i in firstItem..lastItem) {
                    if (i < mCategoryDetails!!.coverList.size) {
                        coversList.add(mCategoryDetails!!.coverList[i])
                    }
                }
            }
        }
        return coversList
    }

    fun setViewCoverFunction(logViewCoverEvent: (List<CategoryCoverDetails>) -> Unit) {
        logViewCoverEventFunction = logViewCoverEvent
    }

    private val onCoverSelectedClickListenerLocal = object :OnItemClickListener<CategoryCoverDetails>{
        override fun onItemClick(view: View?, position: Int, data: CategoryCoverDetails) {
            onCoverSelectedListener?.onItemClick(view,position,data,mCategoryDetails,coverCategoryViewPosition)
        }

    }

    private val scrollListener = object : RecyclerView.OnScrollListener() {
        override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
            mCategoryDetails?.coverList?.let { list ->

                layoutManager?.findLastCompletelyVisibleItemPosition()?.let {
                    if (list.size > it) {
                        logViewCoverEventFunction?.invoke(listOf(list[it]))
                    }
                }
            }
        }
    }

}