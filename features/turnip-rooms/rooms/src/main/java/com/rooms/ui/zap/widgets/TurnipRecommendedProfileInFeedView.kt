package com.rooms.ui.zap.widgets

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.TurnipRecommendedProfileInFeedViewBinding
import com.rooms.network.data.zap.Profile
import com.rooms.network.data.zap.RecommendedProfileList
import com.rooms.ui.zap.adapter.OnItemClickListener
import com.rooms.ui.zap.adapter.RecommendedProfileListInFeedAdapter
import gg.turnip.streamer.utils.Log

class TurnipRecommendedProfileInFeedView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = gg.turnip.chat.ui.R.attr.sb_message_user_style
) : TurnipBaseRecommendedProfileView(context, attrs, defStyle) {

    var binding: TurnipRecommendedProfileInFeedViewBinding?  = null


    private var adapter : RecommendedProfileListInFeedAdapter? = null
    val TAG = TurnipBaseRecommendedProfileView::class.java.toString()

    init {
        binding = DataBindingUtil.inflate(
            LayoutInflater.from(getContext()),
            R.layout.turnip_recommended_profile_in_feed_view,
            this,
            true
        )
        adapter = RecommendedProfileListInFeedAdapter()
        binding?.rvRecommendedProfile?.adapter = adapter

    }


    override fun drawRecommendedProfileView(recommendedProfileList: RecommendedProfileList) {
        Log.d(TAG, recommendedProfileList.toString())
        binding?.rvRecommendedProfile?.layoutManager =
            LinearLayoutManager(context,LinearLayoutManager.HORIZONTAL,false)
        adapter?.setRecommendedProfileList(recommendedProfileList.profileList)
    }

    public fun setClickListenerOnRecommendedProfiles(
        ctaClickListener: OnItemClickListener<Profile>?,
        removeRecommendationClickListener: OnItemClickListener<Profile>?
    ) {
        adapter?.setCTAClickListener(ctaClickListener)
        adapter?.setRemoveRecommendationClickListener(removeRecommendationClickListener)
    }

    override fun getLayout(): View? {
        return binding?.root
    }

    override fun getBinding(): ViewDataBinding? {
        return binding
    }
}