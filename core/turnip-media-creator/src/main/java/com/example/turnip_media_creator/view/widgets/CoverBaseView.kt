package com.example.turnip_media_creator.view.widgets

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.widget.FrameLayout
import androidx.databinding.BindingAdapter
import androidx.databinding.ViewDataBinding
import com.example.turnip_media_creator.data.CategoryCoverDetails

abstract class CoverBaseView (context: Context, attrs: AttributeSet? = null,
                     defStyle: Int
) : FrameLayout(context, attrs, defStyle) {
    abstract fun getLayout(): View?

    abstract fun getBinding(): ViewDataBinding?

    abstract fun drawView(coverDetails: CategoryCoverDetails,width: Double)

    companion object {
        @JvmStatic
        @BindingAdapter(value = ["coverDetails","width"])
        fun drawView(coverBaseView: CoverBaseView, coverDetails: CategoryCoverDetails,width:Double) {
            coverBaseView.drawView(coverDetails,width)
        }
    }
}
