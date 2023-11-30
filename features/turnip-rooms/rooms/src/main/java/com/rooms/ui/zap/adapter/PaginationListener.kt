package com.rooms.ui.zap.adapter

import android.util.Log
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

abstract class PaginationScrollListener(layoutManager: LinearLayoutManager) :
    RecyclerView.OnScrollListener() {
    private val layoutManager: LinearLayoutManager

    init {
        this.layoutManager = layoutManager
    }

    var lastScrolledItem : Int? = null

    override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
        super.onScrolled(recyclerView, dx, dy)
        val visibleItemCount: Int = layoutManager.childCount
        val totalItemCount: Int = layoutManager.itemCount
        var firstVisibleItemPosition: Int = layoutManager.findFirstCompletelyVisibleItemPosition()
        if (firstVisibleItemPosition == -1 ) {
            firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()
        }
        if (firstVisibleItemPosition != -1 && firstVisibleItemPosition != lastScrolledItem) {
            lastScrolledItem = firstVisibleItemPosition
            onListScrolled(firstVisibleItemPosition,visibleItemCount,totalItemCount)
        }
    }

    protected abstract fun loadMoreItems()
    protected abstract fun isLastPage(): Boolean
    protected abstract fun isLoading(): Boolean
    protected abstract fun onListScrolled(
        firstVisibleItemPosition: Int,
        visibleItemCount: Int,
        totalItemCount: Int
    )


}