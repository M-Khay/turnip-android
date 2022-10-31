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
    private var _act: Activity? = null
    private var playOnlyFirstVideo = true
    private var downloadVideos = false
    private var checkForMp4 = true
    private var visiblePercent = 90.0f
    private var downloadPath = Environment.getExternalStorageDirectory().toString() + "/Video"
    var initilized = false
    private val mediaContainer: FrameLayout? = null
    private var originaZapPlayerView: PlayerView? = null
    private var zapbackZapPlayerView: PlayerView? = null
    private var zapbackOriginalZapPlayerView: PlayerView? = null
    private var originalZapVideoPlayer: SimpleExoPlayer? = null
    private var zapbackZapVideoPlayer: SimpleExoPlayer? = null
    private var zapbackOriginalZapVideoPlayer: SimpleExoPlayer? = null

    private var playPosition = -1

    // will use it later by taking reference from another Exoplayer example code.
    private var isVideoViewAdded = false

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
        originaZapPlayerView = PlayerView(context)
        zapbackZapPlayerView = PlayerView(context)
        zapbackOriginalZapPlayerView = PlayerView(context)
        originaZapPlayerView!!.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
        originaZapPlayerView!!.useController = false
        zapbackZapPlayerView!!.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
        zapbackZapPlayerView!!.useController = false
        zapbackOriginalZapPlayerView!!.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
        zapbackOriginalZapPlayerView!!.useController = false
        //Create the player using ExoPlayerFactory
        originalZapVideoPlayer = SimpleExoPlayer.Builder(context).build()
        zapbackZapVideoPlayer = SimpleExoPlayer.Builder(context).build()
        zapbackOriginalZapVideoPlayer = SimpleExoPlayer.Builder(context).build()
//        smoothScrollBy(0, 10)
    }

    private var anchorX = 0F
    private var anchorY = 0F
    private val minXDistance: Int = 50
    private val minYDistance: Int = 100
    private var horizontalScrollEnabled: Boolean = false

    override fun onTouchEvent(event: MotionEvent?): Boolean {
        when (event?.action) {
            MotionEvent.ACTION_DOWN -> {
                rvZaps.stopScroll()
                closeOpenFloatingViewsInEachRVItem()
                return true
            }
//            MotionEvent.ACTION_MOVE -> {
//                if (anchorX == 0F || anchorY == 0F) {
//                    anchorX = event.x
//                    anchorY = event.y
//                }
//                Log.d("Value", "Y : ${abs(event.y - anchorY)} , X : ${abs(event.x - anchorX)} ")
//                if (abs(event.y - anchorY) < minYDistance) {
//                    if (abs(event.x - anchorX) > minXDistance) {
//                        horizontalScrollEnabled = true
//                        stopScroll()
//                        return false
//                    }
//                    return true
//                }
//            }
//            else -> {
//                anchorX = 0F
//                anchorY = 0F
//                horizontalScrollEnabled = false
//                Log.d("Value Anchor Reset ", " Anchor Y :  $anchorY , X : $anchorX ")
//
//            }
//
        }
//        if (horizontalScrollEnabled.not())
//            return super.onTouchEvent(event)
//        return false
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
                        playAvailableVideos(newState)
                        closeOpenFloatingViewsInEachRVItem()
                    }
                }
            }

            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
            }
        })
    }

    fun playAvailableVideos(newState: Int) {
        val handlerThread = Handler(Looper.getMainLooper())
        val runnables: MutableList<Runnable> = ArrayList()
        if (newState == SCROLL_STATE_IDLE) {
            val firstVisiblePosition: Int =
                (layoutManager as LinearLayoutManager?)?.findFirstVisibleItemPosition() ?: 0
            val lastVisiblePosition: Int =
                (layoutManager as LinearLayoutManager?)?.findLastVisibleItemPosition() ?: 0
            if (firstVisiblePosition >= 0) {
                val rect_parent = Rect()
                getGlobalVisibleRect(rect_parent)
                if (playOnlyFirstVideo) {
                    var foundFirstVideo = false
                    for (i in firstVisiblePosition..lastVisiblePosition) {
                        val holder = findViewHolderForAdapterPosition(i)
                        try {
                            val zapBaseViewHolder = holder as ZapBaseViewHolder?
                            zapBaseViewHolder?.let {
                                if (i >= 0) {
                                    Log.d(
                                        "VideoState",
                                        "For position: $i firstPosition: $firstVisiblePosition lastPosition: $lastVisiblePosition"
                                    )
                                    val location = IntArray(2)
                                    zapBaseViewHolder.getZapView().getLocationOnScreen(location)
                                    val rect_child = Rect(
                                        location[0],
                                        location[1],
                                        location[0] + zapBaseViewHolder.getZapView().width,
                                        location[1] + zapBaseViewHolder.getZapView().height
                                    )
                                    val rect_parent_area =
                                        ((rect_child.right - rect_child.left) * (rect_child.bottom - rect_child.top)).toFloat()
                                    val x_overlap = Math.max(
                                        0,
                                        Math.min(rect_child.right, rect_parent.right) - Math.max(
                                            rect_child.left,
                                            rect_parent.left
                                        )
                                    ).toFloat()
                                    val y_overlap = Math.max(
                                        0,
                                        Math.min(rect_child.bottom, rect_parent.bottom) - Math.max(
                                            rect_child.top,
                                            rect_parent.top
                                        )
                                    ).toFloat()
                                    val overlapArea = x_overlap * y_overlap
                                    val percent = overlapArea / rect_parent_area * 100.0f
                                    val isAZapViewHolder =
                                        (zapBaseViewHolder is TurnipZapBackViewHolder) || (zapBaseViewHolder is ParentZapViewHolder)

                                    if (!foundFirstVideo && percent >= visiblePercent && isAZapViewHolder) {
                                        foundFirstVideo = true
                                        // TODO check this isPaused condition

                                        if (i != playPosition) {
                                            val myRunnable =
                                                Runnable {
                                                    /*if (!(holder as ZapBaseViewHolder?).isPaused())*/
//                                                (holder as ZapBaseViewHolder?)?.playVideo((adapter as ZapListAdapter).getItem(i))

                                                    // Video view is already added is playing.
//                                                if (i == playPosition) {
//                                                    return@Runnable
//                                                }
                                                    removeVideoView(
                                                        listOf(
                                                            originaZapPlayerView!!,
                                                            zapbackZapPlayerView!!,
                                                            zapbackOriginalZapPlayerView!!
                                                        ),
                                                        holder!!
                                                    )
                                                    addVideoView(
                                                        i,
                                                        holder!!
                                                    )
                                                }

                                            handlerThread.post(myRunnable)
                                            runnables.add(myRunnable)
                                            Log.d("VideoState", "PLayed @ $i")
                                        }
                                    } else {
                                        Log.d("VideoState", "Paused @ $i")
//                                        if (i == playPosition) {
//                                            return
//                                        }
//                                        removeVideoView(videoSurfaceView!!)
                                        when (holder) {
                                            is ParentZapViewHolder -> {
                                                (holder as ParentZapViewHolder?)?.removeOriginalVideoView(
                                                    originaZapPlayerView!!,
                                                )

                                            }
                                            is TurnipZapBackViewHolder -> {
                                                (holder as TurnipZapBackViewHolder?)?.removeZapBackVideoView(
                                                    zapbackOriginalZapPlayerView!!,
                                                    zapbackZapPlayerView!!,
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                        } catch (e: Exception) {
                        }
                    }
                    // if no zap was enough in the view to be played then
                    if (foundFirstVideo.not()) {
                        pauseAllVideoPlayer()
                        playPosition = -1
                    }
                }
            }
        } else if (runnables.size > 0) {
            for (t in runnables) {
                handlerThread.removeCallbacksAndMessages(t)
            }
            runnables.clear()
        }
    }


    override fun getGlobalVisibleRect(r: Rect?, globalOffset: Point?): Boolean {
        return super.getGlobalVisibleRect(r, globalOffset)
    }


    fun setDownloadVideos(downloadVideos: Boolean) {
        this.downloadVideos = downloadVideos
    }

    fun setDownloadPath(downloadPath: String) {
        this.downloadPath = downloadPath
    }


    fun setCheckForMp4(checkForMp4: Boolean) {
        this.checkForMp4 = checkForMp4
    }

    fun stopVideos() {
        for (i in 0 until childCount) {
            if (findViewHolderForAdapterPosition(i) is ZapBaseViewHolder) {
                (findViewHolderForAdapterPosition(i) as ZapBaseViewHolder?)?.pauseVideo()
            }
        }
    }

    private fun addVideoView(position: Int, holder: ZapBaseViewHolder) {
        when (holder) {
            is ParentZapViewHolder -> {
                (holder as ParentZapViewHolder?)?.addOriginalVideoView(
                    originaZapPlayerView!!,
                    originalZapVideoPlayer!!
                )

            }
            is TurnipZapBackViewHolder -> {
                (holder as TurnipZapBackViewHolder?)?.addZapBackVideoView(
                    zapbackOriginalZapPlayerView!!,
                    zapbackZapPlayerView!!,
                    zapbackOriginalZapVideoPlayer!!,
                    zapbackZapVideoPlayer!!
                )
            }
        }
//        (holder as ParentZapViewHolder?)?.addOriginalVideoView(originaZapPlayerView!!,originalZapVideoPlayer!!)
        playPosition = position
        isVideoViewAdded = true
    }

    private fun removeVideoView(videoView: List<PlayerView>, holder: ZapBaseViewHolder) {
        when (holder) {
            is ParentZapViewHolder -> {
                (holder as ParentZapViewHolder?)?.removeOriginalVideoView(
                    originaZapPlayerView!!,
                )
            }
            is TurnipZapBackViewHolder -> {
                (holder as TurnipZapBackViewHolder?)?.removeZapBackVideoView(
                    zapbackOriginalZapPlayerView!!,
                    zapbackZapPlayerView!!,
                )
            }
        }
        pauseAllVideoPlayer()
        videoView.forEach { videoView ->
            val parent = videoView.parent?.let {
                it as ViewGroup ?: return
            }
            val index = parent?.indexOfChild(videoView) ?: -1
            if (index >= 0) {
                parent?.removeViewAt(index)
                isVideoViewAdded = false
            }
        }

    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
    }

    fun resetVideoPlayer() {
//        if (videoPlayer != null) {
//            videoPlayer!!.release()
//            videoPlayer = null
//        }
        playPosition = -1
        isVideoViewAdded = false
    }

    fun pauseAllVideoPlayer() {
        originalZapVideoPlayer?.playWhenReady = false
        zapbackZapVideoPlayer?.playWhenReady = false
        zapbackOriginalZapVideoPlayer?.playWhenReady = false
    }


    fun releasePlayer() {
        originalZapVideoPlayer?.let {
            originalZapVideoPlayer?.release()
            originalZapVideoPlayer = null
        }
        zapbackZapVideoPlayer?.let {
            zapbackZapVideoPlayer?.release()
            zapbackZapVideoPlayer = null
        }
        zapbackOriginalZapVideoPlayer?.let {
            zapbackOriginalZapVideoPlayer?.release()
            zapbackOriginalZapVideoPlayer = null
        }
    }


    fun setVisiblePercent(visiblePercent: Float) {
        this.visiblePercent = visiblePercent
    }

    fun TPRecyclerView.fixSwipeToRefresh(refreshLayout: SwipeRefreshLayout): TPRecyclerViewSwipeToRefresh {
        return TPRecyclerViewSwipeToRefresh(refreshLayout).also {
            this.addOnScrollListener(it)
        }
    }
}
