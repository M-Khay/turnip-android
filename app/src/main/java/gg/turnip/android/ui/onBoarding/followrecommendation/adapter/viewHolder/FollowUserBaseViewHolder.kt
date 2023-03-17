package gg.turnip.android.ui.onBoarding.followrecommendation.adapter.viewHolder

import androidx.databinding.ViewDataBinding
import androidx.recyclerview.widget.RecyclerView
import gg.turnip.android.network.data.onboarding.RecommendedProfileResponseBody
import java.util.concurrent.ConcurrentHashMap

abstract class FollowUserBaseViewHolder(viewDataBinding: ViewDataBinding) :RecyclerView.ViewHolder(viewDataBinding.root){
    val clickableViewMap : MutableMap<String,Any> = ConcurrentHashMap()

    abstract fun bind(data: RecommendedProfileResponseBody)
}