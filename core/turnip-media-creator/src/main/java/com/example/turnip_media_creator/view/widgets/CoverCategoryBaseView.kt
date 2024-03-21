package com.example.turnip_media_creator.view.widgets

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.widget.FrameLayout
import androidx.databinding.BindingAdapter
import androidx.databinding.ViewDataBinding
import com.example.turnip_media_creator.data.CoverListForCategoryBody

abstract class CoverCategoryBaseView (context: Context, attrs: AttributeSet? = null,
                                      defStyle: Int
) : FrameLayout(context, attrs, defStyle) {

    abstract fun getLayout(): View?

    abstract fun getBinding(): ViewDataBinding?

    abstract fun drawView(categoryDetails: CoverListForCategoryBody)

    companion object {
        @JvmStatic
        @BindingAdapter(value =["categoryDetails"])
        fun drawView(coverCategoryBaseView: CoverCategoryBaseView, categoryDetails: CoverListForCategoryBody) {
            coverCategoryBaseView.drawView(categoryDetails)
        }
    }

}