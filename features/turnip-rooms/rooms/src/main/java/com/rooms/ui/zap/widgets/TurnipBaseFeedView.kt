package com.rooms.ui.zap.widgets

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.widget.FrameLayout
import androidx.databinding.BindingAdapter
import androidx.databinding.ViewDataBinding
import com.rooms.network.data.zap.BaseFeedObject
import com.rooms.network.data.zap.ZapDetails

abstract class TurnipBaseFeedView(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int
) : FrameLayout(context, attrs, defStyle) {

    abstract fun getLayout(): View?

    abstract fun getBinding(): ViewDataBinding?


}