package com.rooms.ui.views.recyclerView

import android.app.Activity
import android.content.Context
import android.graphics.Point
import android.graphics.Rect
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.Nullable
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.android.exoplayer2.ui.AspectRatioFrameLayout
import com.google.android.exoplayer2.ui.PlayerView
import com.rooms.network.data.zap.ZapDetails
import com.rooms.ui.zap.viewHolder.ParentZapViewHolder
import com.rooms.ui.zap.viewHolder.TurnipZapBackViewHolder
import com.rooms.ui.zap.viewHolder.ZapBaseViewHolder
import gg.turnip.streamer.utils.Log
import kotlinx.android.synthetic.main.fragment_zap.view.*

class TPRecyclerView : RecyclerView {
    var initilized = false

    private val zapList: MutableList<ZapDetails> = mutableListOf<ZapDetails>()

    fun setZapList(zapList: List<ZapDetails>) {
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
                val zapBaseViewHolder = holder as ZapBaseViewHolder?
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
