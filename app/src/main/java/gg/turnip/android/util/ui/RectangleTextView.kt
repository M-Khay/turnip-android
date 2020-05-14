package gg.turnip.android.util.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Point
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatTextView


class RectangleTextView(
    context: Context?,
    attrs: AttributeSet?,
    defStyleAttr: Int
) :
    AppCompatTextView(context, attrs, defStyleAttr) {
    private var bgPaint: Paint? = null
    private val bgColor = DEFAULT_BG_COLOR

    constructor(context: Context?) : this(context, null)
    constructor(context: Context?, attrs: AttributeSet?) : this(context, attrs, 0)

    private fun initAttrs(attrs: AttributeSet) {}
    private fun init() {
        bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        bgPaint!!.strokeWidth = 4F
        bgPaint!!.style = Paint.Style.FILL
        bgPaint!!.color = bgColor
        bgPaint!!.isAntiAlias = true
    }

    override fun onDraw(canvas: Canvas) {
        drawBackgroud(canvas)
        super.onDraw(canvas)
    }

    /**
     * ==a===========b===
     * =         =
     * =         =
     * ==g==f     d==c==
     * =  =
     * =
     * e
     * @param canvas
     */
    private fun drawBackgroud(canvas: Canvas) {
        val height = height
        val width = width
        val triWidth = getWidth() / 5
        val triHeight = getHeight() / 4
        setPadding(0, 0, 0, triHeight)
        val a = Point(0, 0)
        val b = Point(width, 0)
        val c = Point(width, height - triHeight)
        val d = Point(width / 2 + triWidth / 2, height - triHeight)
        val e = Point(width / 2, height)
        val f = Point(width / 2 - triWidth / 2, height - triHeight)
        val g = Point(0, height - triHeight)
        val path = android.graphics.Path()
        path.moveTo(a.x.toFloat(), a.y.toFloat())
        path.lineTo(b.x.toFloat(), b.y.toFloat())
        path.lineTo(c.x.toFloat(), c.y.toFloat())
        path.lineTo(d.x.toFloat(), d.y.toFloat())
        path.lineTo(e.x.toFloat(), e.y.toFloat())
        path.lineTo(f.x.toFloat(), f.y.toFloat())
        path.lineTo(g.x.toFloat(), g.y.toFloat())
        bgPaint?.let { canvas.drawPath(path, it) }
    }

    companion object {
        private const val DEFAULT_BG_COLOR = -0xbe3833
    }

    init {
        init()
    }
}