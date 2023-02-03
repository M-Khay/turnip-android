package com.rooms.ui.views.carousel

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Point
import android.util.AttributeSet
import android.util.Log
import android.view.MotionEvent
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.fragment.app.Fragment
import androidx.viewpager.widget.ViewPager
import com.rooms.ui.zap.widgets.TurnipZapbackView
import com.rooms.util.CarousalUtils

class CarouselPagerContainer : FrameLayout, ViewPager.OnPageChangeListener {
    private lateinit var mPager: ViewPager
    var mNeedsRedraw = false
    var isOverlapEnabled: Boolean = false
    private var pageItemClickListener: PageItemClickListener? = null
    private var pressStartTime: Long = 0
    private var startX = 0f
    private var endX = 0f
    private var stayedWithinClickDistance = false
    private var range = 0f
    private var middle = 0f


    val viewPager: ViewPager
        get() = mPager

    private val mCenter = Point()

    constructor(context: Context?) : super(context!!) {
        init()
    }

    constructor(context: Context?, attrs: AttributeSet?) : super(
        context!!, attrs
    ) {
        init()
    }

    constructor(context: Context?, attrs: AttributeSet?, defStyle: Int) : super(
        context!!, attrs, defStyle
    ) {
        init()
    }

    private fun init() {
        //Disable clipping of children so non-selected pages are visible
        clipChildren = false

        //Child clipping doesn't work with hardware acceleration in Android 3.x/4.x
        //You need to set this value here if using hardware acceleration in an
        // application targeted at these releases.
        setLayerType(LAYER_TYPE_SOFTWARE, null)
    }

//    fun setOverlapEnabled(overlapEnabled: Boolean) {
//        isOverlapEnabled = overlapEnabled
//    }

    fun setPageItemClickListener(pageItemClickListener: PageItemClickListener?) {
        this.pageItemClickListener = pageItemClickListener
    }

    @SuppressLint("MissingSuperCall")
    override fun onFinishInflate() {
        try {
            mPager = getChildAt(0) as ViewPager
            mPager.addOnPageChangeListener(this)
        } catch (e: Exception) {
            throw IllegalStateException("The root child of PagerContainer must be a ViewPager")
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        mCenter.x = w / 2
        mCenter.y = h / 2
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        //We capture any touches not already handled by the ViewPager
        // to implement scrolling from a touch outside the pager bounds.
        range = (mPager.width / 2).toFloat()
        middle = (this.width / 2).toFloat()
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                run {
                    pressStartTime = System.currentTimeMillis()
                    stayedWithinClickDistance = true
                    startX = event.x
                }
                run {
                    if (stayedWithinClickDistance && Math.abs(event.x - startX) > CarousalUtils.convertDpToPixel(
                            10f,
                            context
                        )
                    ) {
                        stayedWithinClickDistance = false
                    }
                }
            }
            MotionEvent.ACTION_MOVE -> {
                if (stayedWithinClickDistance && Math.abs(event.x - startX) > CarousalUtils.convertDpToPixel(
                        10f,
                        context
                    )
                ) {
                    stayedWithinClickDistance = false
                }
            }
            MotionEvent.ACTION_UP -> {
                val pressDuration = System.currentTimeMillis() - pressStartTime
                if (pressDuration < 1000 && stayedWithinClickDistance) {
                    endX = event.x
                    if (Math.abs(endX - startX) < 10) {
                        val currentItem: Int = mPager.getCurrentItem()
                        if (endX > middle + range && currentItem < mPager.adapter!!.count) {
                            mPager.setCurrentItem(currentItem + 1)
                        } else if (endX < middle - range && currentItem > 0) {
                            mPager.setCurrentItem(currentItem - 1)
                        } else if (endX < middle + range && endX > middle - range) {
                            if (pageItemClickListener != null) {
                                pageItemClickListener?.onItemClick(
                                    mPager.getChildAt(currentItem),
                                    currentItem
                                )
                            }
                        }
                    }
                }
            }
        }
        return mPager.dispatchTouchEvent(event)
    }

    override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {
        //Force the container to redraw on scrolling.
        //Without this the outer pages render initially and then stay static
        if (mNeedsRedraw) invalidate()
    }

    override fun onPageSelected(position: Int) {
        if (isOverlapEnabled) {
            //Counter for loop
            var loopCounter = 0
            val PAGER_LOOP_THRESHOLD = 3
            val totalItemCount = mPager.adapter!!.count
            //SET THE START POINT back 2 views
            if (position >= PAGER_LOOP_THRESHOLD) {
                loopCounter = position - PAGER_LOOP_THRESHOLD
            }
            do {
                if (loopCounter < mPager.adapter?.count!!) {
//                    val `object`: Any = mPager.adapter!!.instantiateItem(mPager, loopCounter)
                    val `object`: Any =
                        (mPager.adapter!! as TurnipZapbackView.MyFragmentPagerAdapter).getItemAt(
                            mPager,
                            loopCounter
                        )

                    //Elevate the Center View if it's the selected position and de-elevate the left and right fragment
                    if (`object` is Fragment) {
                        val fragment: Fragment = `object` as Fragment
                        if (loopCounter == position) {
                            fragment.view?.let { ViewCompat.setElevation(it, 8.0f) }
                        } else {
                            fragment.getView()?.let { ViewCompat.setElevation(it, 0.0f) }
                        }
                    } else {
                        val view = `object` as ViewGroup
                        if (loopCounter == position) {
                            val view = mPager.getChildAt(loopCounter)
                            view.elevation = (loopCounter + 1) * 8.0f
                        } else if (loopCounter < position) {
                            val view = mPager.getChildAt(loopCounter)
                            view.elevation = (totalItemCount - loopCounter) * -8.0f
                        } else {
                            val view = mPager.getChildAt(loopCounter)
                            view.elevation = (loopCounter + 1) * -8.0f
                        }
                        val `object`: Any =
                            (mPager.adapter!! as TurnipZapbackView.MyFragmentPagerAdapter).getItemAt(
                                mPager,
                                loopCounter
                            )
                        val view2 = `object` as ViewGroup
                    }
                }
                loopCounter++
            } while (loopCounter < position + PAGER_LOOP_THRESHOLD)
        }
    }

    override fun onPageScrollStateChanged(state: Int) {
        mNeedsRedraw = state != ViewPager.SCROLL_STATE_IDLE
    }
}