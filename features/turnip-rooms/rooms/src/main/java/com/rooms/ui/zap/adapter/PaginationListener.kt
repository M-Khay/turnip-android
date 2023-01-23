package com.rooms.ui.zap.adapter

import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

abstract class PaginationScrollListener(layoutManager: LinearLayoutManager) :
    RecyclerView.OnScrollListener() {
    private val layoutManager: LinearLayoutManager

    init {
        this.layoutManager = layoutManager
    }

    override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
        super.onScrolled(recyclerView, dx, dy)
        val visibleItemCount: Int = layoutManager.childCount
        val totalItemCount: Int = layoutManager.itemCount
        val firstVisibleItemPosition: Int = layoutManager.findFirstCompletelyVisibleItemPosition()
        if (firstVisibleItemPosition != -1) {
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