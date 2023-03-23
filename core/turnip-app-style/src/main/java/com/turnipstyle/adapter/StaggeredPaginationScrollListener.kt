package com.turnipstyle.adapter

import android.util.Log
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager

abstract class StaggeredPaginationScrollListener(layoutManager: StaggeredGridLayoutManager) :
    RecyclerView.OnScrollListener() {
    private val layoutManager: StaggeredGridLayoutManager

    init {
        this.layoutManager = layoutManager
    }

    var lastScrolledItem : Int = -1

    override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
        super.onScrolled(recyclerView, dx, dy)
        val visibleItemCount: Int = layoutManager.childCount
        val totalItemCount: Int = layoutManager.itemCount
        val firstVisibleItemPosition: IntArray? = layoutManager.findFirstVisibleItemPositions(null)
        Log.d("Mukesh", "onScrolled: ${firstVisibleItemPosition?.get(0)} ,  ${firstVisibleItemPosition?.get(1)}")
        firstVisibleItemPosition?.let {
            if (it.isNotEmpty() && it[0] != -1 && it[0] != lastScrolledItem) {
                lastScrolledItem = it[0]
                    if (lastScrolledItem > totalItemCount -9) {
                        loadMoreItems()
                    }
            }
        }

    }

    protected abstract fun loadMoreItems()


}