package gg.turnip.android.ui.onBoarding.followrecommendation.adapter.viewHolder

import androidx.databinding.ViewDataBinding
import androidx.recyclerview.widget.RecyclerView
import gg.turnip.android.ui.onBoarding.followrecommendation.adapter.data.RecommendedUserBaseData
import java.util.concurrent.ConcurrentHashMap

abstract class FollowUserBaseViewHolder(viewDataBinding: ViewDataBinding) :RecyclerView.ViewHolder(viewDataBinding.root){
    enum class ClickableViewHolderMap(val value :String){
        FOLLOW("follow"),
        SHOW_MORE("show_more")
    }
    val clickableViewMap : MutableMap<String,Any> = ConcurrentHashMap()

    abstract fun bind(data: RecommendedUserBaseData)
}