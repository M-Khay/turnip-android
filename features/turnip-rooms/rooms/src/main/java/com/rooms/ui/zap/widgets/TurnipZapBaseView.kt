package com.rooms.ui.zap.widgets

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.widget.FrameLayout
import androidx.databinding.BindingAdapter
import androidx.databinding.ViewDataBinding
import com.rooms.network.data.zap.ZapDetails

abstract class TurnipZapBaseView(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int
) : FrameLayout(context, attrs, defStyle) {

    abstract fun getLayout(): View?

    abstract fun getBinding(): ViewDataBinding?

    abstract fun drawZap(zapDetails: ZapDetails)


    companion object {
        @JvmStatic
        @BindingAdapter("zapDetails")
        fun draw(turnipZapBaseView: TurnipZapBaseView, zapDetails: ZapDetails) {
            turnipZapBaseView.drawZap(zapDetails)
        }

    }


}