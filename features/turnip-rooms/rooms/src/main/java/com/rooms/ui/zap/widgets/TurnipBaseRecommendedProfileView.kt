package com.rooms.ui.zap.widgets

import android.content.Context
import android.util.AttributeSet
import androidx.databinding.BindingAdapter
import com.rooms.network.data.zap.RecommendedProfileList
import com.rooms.network.data.zap.ZapDetails

abstract class TurnipBaseRecommendedProfileView(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int
) : TurnipBaseFeedView(context, attrs, defStyle) {

    abstract fun drawRecommendedProfileView(recommendedProfileList: RecommendedProfileList)
    abstract fun updateRecommendedProfileFollowState(recommendedProfileList: RecommendedProfileList)


    companion object {
        @JvmStatic
        @BindingAdapter("recommendedProfileList")
        fun draw(turnipBaseZapView: TurnipBaseRecommendedProfileView, recommendedProfileList: RecommendedProfileList) {
            turnipBaseZapView.drawRecommendedProfileView(recommendedProfileList)
        }

        const val ZAP_ORIGINAL_ROUNDED_CORNER_RADIUS_FLOAT = 40f
        const val ZAP_ORIGINAL_ROUNDED_CORNER_RADIUS = 36
        const val ZAP_BACK_ROUNDED_CORNER_RADIUS = 32
    }

    abstract fun removeRecommendedItem(recommendedProfileList: RecommendedProfileList)
}