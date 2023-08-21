package com.rooms.ui.zap.widgets

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.view.View
import android.widget.FrameLayout
import androidx.annotation.ColorInt
import androidx.databinding.BindingAdapter
import androidx.databinding.ViewDataBinding
import com.rooms.network.data.zap.ZapDetails
import kotlinx.android.synthetic.main.turnip_parent_zap_view.view.*


abstract class TurnipZapBaseView(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int
) : FrameLayout(context, attrs, defStyle) {

    abstract fun getLayout(): View?

    abstract fun getBinding(): ViewDataBinding?

    abstract fun drawZap(zapDetails: List<ZapDetails>)


    companion object {
        @JvmStatic
        @BindingAdapter("zapDetails")
        fun draw(turnipZapBaseView: TurnipZapBaseView, zapDetails: List<ZapDetails>) {
            turnipZapBaseView.drawZap(zapDetails)
        }
        public const val ZAP_ORIGINAL_ROUNDED_CORNER_RADIUS_FLOAT = 40f
        public const val ZAP_ORIGINAL_ROUNDED_CORNER_RADIUS = 36
        public const val ZAP_BACK_ROUNDED_CORNER_RADIUS = 32
    }

    fun View.zapHeaderbackgroundGradientDrawable(@ColorInt startColor: Int, @ColorInt endColor: Int) {
        val h = this.height.toFloat()
        val shapeDrawable = GradientDrawable()
        shapeDrawable.shape = GradientDrawable.RECTANGLE
        shapeDrawable.cornerRadii = floatArrayOf(ZAP_ORIGINAL_ROUNDED_CORNER_RADIUS_FLOAT, ZAP_ORIGINAL_ROUNDED_CORNER_RADIUS_FLOAT, ZAP_ORIGINAL_ROUNDED_CORNER_RADIUS_FLOAT, ZAP_ORIGINAL_ROUNDED_CORNER_RADIUS_FLOAT, 0f, 0f, 0f, 0f)
//        shapeDrawable.gradientType = GradientDrawable.LINEAR_GRADIENT
        shapeDrawable.gradientType = GradientDrawable.LINEAR_GRADIENT;
        shapeDrawable.colors = intArrayOf(startColor,endColor)
        this.background = shapeDrawable
    }

    fun View.zapContainerbackgroundGradientDrawable(@ColorInt startColor: Int, @ColorInt endColor: Int) {
        val h = this.height.toFloat()
        val shapeDrawable = GradientDrawable()
        shapeDrawable.shape = GradientDrawable.RECTANGLE
        val roundCornersRadius = FloatArray(8) { ZAP_ORIGINAL_ROUNDED_CORNER_RADIUS_FLOAT }
        shapeDrawable.cornerRadii= roundCornersRadius
        shapeDrawable.gradientType = GradientDrawable.LINEAR_GRADIENT
        shapeDrawable.gradientType = GradientDrawable.LINEAR_GRADIENT;
        shapeDrawable.colors = intArrayOf(startColor, endColor)
        this.background = shapeDrawable
    }


}