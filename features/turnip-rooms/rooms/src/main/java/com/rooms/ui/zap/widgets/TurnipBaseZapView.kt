package com.rooms.ui.zap.widgets

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.view.View
import androidx.annotation.ColorInt
import androidx.databinding.BindingAdapter
import com.rooms.network.data.zap.ZapDetails
import com.rooms.network.data.zap.data.ChainHeader
import kotlinx.android.synthetic.main.turnip_parent_zap_view.view.*


abstract class TurnipBaseZapView(context: Context,
                                 attrs: AttributeSet? = null,
                                 defStyle: Int
) : TurnipBaseFeedView(context, attrs, defStyle) {

    abstract fun drawZap(zapDetails: List<ZapDetails>, zapHeader : ChainHeader?)


    companion object {
        @JvmStatic
        @BindingAdapter(value =["bind:zapDetails", "bind:zapHeader"])
        fun draw(turnipBaseZapView: TurnipBaseZapView, zapDetails: List<ZapDetails>, zapHeader: ChainHeader?) {
            turnipBaseZapView.drawZap(zapDetails, zapHeader)
        }

        const val ZAP_ORIGINAL_ROUNDED_CORNER_RADIUS_FLOAT = 40f
        const val ZAP_ORIGINAL_ROUNDED_CORNER_RADIUS = 36
        const val ZAP_BACK_ROUNDED_CORNER_RADIUS = 32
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