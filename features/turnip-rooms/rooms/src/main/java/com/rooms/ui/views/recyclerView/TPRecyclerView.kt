package com.rooms.ui.views.recyclerView

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import androidx.annotation.Nullable
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.rooms.network.data.zap.BaseFeedObject
import com.rooms.network.data.zap.ZapDetails
import com.rooms.ui.zap.viewHolder.BaseViewHolder
import com.rooms.ui.zap.viewHolder.ZapBaseViewHolder
import kotlinx.android.synthetic.main.fragment_zap.view.*

class TPRecyclerView : RecyclerView {
    var initilized = false

    private val zapList: MutableList<BaseFeedObject> = mutableListOf()

    fun setZapList(zapList: MutableList<BaseFeedObject>) {
        this.zapList.clear()
        this.zapList.addAll(zapList)
    }

    constructor(context: Context?) : super(context!!) {}
    constructor(context: Context?, @Nullable attrs: AttributeSet?) : super(
        context!!, attrs
    ) {
    }

    constructor(context: Context?, @Nullable attrs: AttributeSet?, defStyle: Int) : super(
        context!!, attrs, defStyle
    ) {
    }

    init {
        addCustomOnScrollListener()
    }

    override fun onTouchEvent(event: MotionEvent?): Boolean {
        when (event?.action) {
            MotionEvent.ACTION_DOWN -> {
                rvZaps.stopScroll()
                closeOpenFloatingViewsInEachRVItem()
                return true
            }
        }
        return super.onTouchEvent(event)
    }


    private fun closeOpenFloatingViewsInEachRVItem() {
        val firstVisiblePosition: Int =
            (layoutManager as LinearLayoutManager?)?.findFirstVisibleItemPosition() ?: 0
        val lastVisiblePosition: Int =
            (layoutManager as LinearLayoutManager?)?.findLastVisibleItemPosition() ?: 0

        for (i in firstVisiblePosition..lastVisiblePosition) {
            val holder = findViewHolderForAdapterPosition(i)
                val zapBaseViewHolder = holder as BaseViewHolder?
                holder?.closeAllOpenFloatingViews()
        }

    }

    private fun addCustomOnScrollListener() {
        addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
                when (scrollState) {
                    SCROLL_STATE_IDLE -> {
                        closeOpenFloatingViewsInEachRVItem()
                    }
                }
            }

            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
            }
        })
    }

    fun TPRecyclerView.fixSwipeToRefresh(refreshLayout: SwipeRefreshLayout): TPRecyclerViewSwipeToRefresh {
        return TPRecyclerViewSwipeToRefresh(refreshLayout).also {
            this.addOnScrollListener(it)
        }
    }
}
