package gg.turnip.streamer.utils.ui

import android.content.Context
import android.graphics.Point
import android.os.Build
import android.os.Handler
import android.util.AttributeSet
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.View.MeasureSpec.UNSPECIFIED
import android.view.View.MeasureSpec.makeMeasureSpec
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.view.ViewTreeObserver.OnGlobalLayoutListener
import android.widget.PopupWindow
import android.widget.SeekBar
import gg.turnip.streamer.R


class SeekBarHint : SeekBar, SeekBar.OnSeekBarChangeListener {
    private var mPopupView: View? = null
    private var mPopupTextView: RectangleTextView? = null
    private var mPopup: PopupWindow? = null
    private val mPopupOffset = 0
    private var listener: OnSeekBarHintProgressChangeListener? = null
    private var mHandler = Handler()

    interface OnSeekBarHintProgressChangeListener {
        fun onStart()
        fun onProgressChanged(seekBarHint: SeekBarHint?, progress: Int): String?
        fun onStop()
    }

    constructor(context: Context?) : super(context) {
        init()
    }

    constructor(context: Context?, attrs: AttributeSet?) : super(
        context,
        attrs
    ) {
        init()
    }

    constructor(
        context: Context?,
        attrs: AttributeSet?,
        defStyleAttr: Int
    ) : super(context, attrs, defStyleAttr) {
        init()
    }

    private fun init() {
        initHintPopup()
        attachSeekBar()
    }

    private fun initHintPopup() {
        setOnSeekBarChangeListener(this)
        var popupText: String? = null
        if (listener != null) {
            popupText = listener!!.onProgressChanged(this, progress)
        }
        // init views
        val inflater =
            context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
        mPopupView = inflater.inflate(R.layout.seekbar_hint, null)
        mPopupView!!.measure(
            makeMeasureSpec(0, UNSPECIFIED),
            makeMeasureSpec(0, UNSPECIFIED)
        )
        mPopupTextView =
            mPopupView!!.findViewById<View>(R.id.txt) as RectangleTextView
        mPopupTextView!!.text = popupText ?: this.progress.toString()
        // init popup
        mPopup = PopupWindow(mPopupView, WRAP_CONTENT, WRAP_CONTENT, false)
    }

    private fun attachSeekBar() {
        val layoutListener =
            OnGlobalLayoutListener { if (visibility != View.VISIBLE) hidePopup() else showPopup() }
        addOnAttachStateChangeListener(object : OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: View) {
                viewTreeObserver.addOnGlobalLayoutListener(layoutListener)
            }

            override fun onViewDetachedFromWindow(v: View) {
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.JELLY_BEAN) {
                    viewTreeObserver.removeGlobalOnLayoutListener(layoutListener)
                } else {
                    viewTreeObserver.removeOnGlobalLayoutListener(layoutListener)
                }
                hidePopup()
            }
        })
    }

    fun showPopup() {
        mHandler.post { showPopupInternally() }
    }

    fun hidePopup() {
        mHandler.removeCallbacksAndMessages(null)
        if (mPopup!!.isShowing) mPopup!!.dismiss()
    }

    private fun showPopupInternally() {
        val offsetPoint = followHintOffset
        mPopup!!.showAtLocation(this, Gravity.NO_GRAVITY, 0, 0)
        mPopup!!.update(this, offsetPoint.x, offsetPoint.y, -1, -1)
    }

    private val followHintOffset: Point
        private get() {
            val xOffset = getHorizontalOffset(this.progress)
            val yOffset = verticalOffset
            return Point(xOffset, yOffset)
        }

    protected fun getFollowPosition(progress: Int): Int {
        return (progress * (this.width
                - this.paddingLeft
                - this.paddingRight) / this.max.toFloat()).toInt()
    }

    private fun getHorizontalOffset(progress: Int): Int {
        return getFollowPosition(progress) - mPopupView!!.measuredWidth / 2 + realHeight / 2
    }

    private val verticalOffset: Int
        private get() = -(realHeight + mPopupView!!.measuredHeight + mPopupOffset)

    private val realHeight: Int
        private get() = this.height - this.paddingBottom - this.paddingTop

    override fun onProgressChanged(
        seekBar: SeekBar,
        progress: Int,
        fromUser: Boolean
    ) {
        var popupText: String? = null
        if (listener != null) {
            popupText = listener!!.onProgressChanged(this, getProgress())
        }
        mPopupTextView!!.text = popupText ?: progress.toString()
        val offsetPoint = followHintOffset
        mPopup!!.update(this, offsetPoint.x, offsetPoint.y, -1, -1)
    }

    override fun onStartTrackingTouch(seekBar: SeekBar) {
        showPopupInternally()
        if (listener != null) {
            listener!!.onStart()
        }
    }

    override fun onStopTrackingTouch(seekBar: SeekBar) {
        if (listener != null) {
            listener!!.onStop()
        }
    }

    fun setListener(listener: OnSeekBarHintProgressChangeListener?) {
        this.listener = listener
    }
}