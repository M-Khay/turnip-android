package com.rooms.ui.zap.widgets

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.databinding.BindingAdapter
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.recyclerview.widget.GridLayoutManager
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.UserInterestWidgetViewBinding
import com.rooms.network.data.zap.UserInterestFeedObject
import com.rooms.ui.zap.adapter.AllUserInterestGridListAdapter
import com.rooms.ui.zap.adapter.OnItemClickListener
import com.rooms.ui.zap.adapter.ZapType
import gg.turnip.auth.network.data.UserInterestObject
import gg.turnip.streamer.utils.Log
import kotlinx.android.synthetic.main.user_interest_widget_view.view.*

class UserInterestWidgetView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = gg.turnip.chat.ui.R.attr.sb_message_user_style
) : TurnipBaseFeedView(context, attrs, defStyle) {

    private val MAX_VISIBLE_INTEREST_ITEM_COUNT: Int = 8
    private var onInterestItemClickListener: OnItemClickListener<UserInterestObject>? = null
    private val binding: UserInterestWidgetViewBinding
    private var gridLayoutManager: GridLayoutManager? = null
    private var allUserInterestGridListAdapter: AllUserInterestGridListAdapter? = null
    private val MAX_SPAN_SIZE = 4
    private var viewPositionInList: Int? = null


    init {
        binding = DataBindingUtil.inflate(
            LayoutInflater.from(getContext()),
            R.layout.user_interest_widget_view, this, true
        )
    }

    override fun getLayout(): View? {
        return binding.root
    }

    override fun getBinding(): ViewDataBinding? {
        return binding
    }

    private fun drawView(
        userInterestsFeedObject: UserInterestFeedObject?,
        viewPositionInList: Int?
    ) {
//        Log.d(TAG, "userInterestsFeedObject : ${userInterestsFeedObject.data.topics}")
        setHeaderText(userInterestsFeedObject?.type?:"")
        this.viewPositionInList = viewPositionInList
        gridLayoutManager = GridLayoutManager(context, MAX_SPAN_SIZE)
        userInterestRV.layoutManager = gridLayoutManager
        val sortedInterestList =
            getSortedInterestList(
                userInterestsFeedObject?.data?.topics?.toMutableList()?: emptyList<UserInterestObject>().toMutableList(),
                userInterestsFeedObject?.type?:""
            )
        val maxVisibleItemCount = Math.min(sortedInterestList.size, MAX_VISIBLE_INTEREST_ITEM_COUNT)
        allUserInterestGridListAdapter =
            AllUserInterestGridListAdapter(
                context,
                sortedInterestList,
                maxVisibleItemCount,
                viewPositionInList
            )
        allUserInterestGridListAdapter?.setOnInterestItemClickListener(onInterestItemClickListener)
        userInterestRV.adapter = allUserInterestGridListAdapter
        userInterestSeeAll.visibility = View.VISIBLE

        if (userInterestsFeedObject?.hasCompletedSelectingInterest == true) {
            tapToExplore.visibility = View.VISIBLE
            userInterestSeeAll.visibility = View.GONE
        }
    }

    private fun setHeaderText(feedObjectType: String) {

        when (feedObjectType) {
            ZapType.EXPLORE_FEED_HEADER.type -> {
                userInterestTitle.text = context.resources.getString(R.string.user_interest_title)
                userInterestSubTitle.text =
                    context.resources.getString(R.string.user_interest_sub_title)
            }
            ZapType.USER_INTEREST_WIDGET.type -> {
                userInterestTitle.text = context.resources.getString(R.string.user_interest_2nd_widget_title_)
                userInterestSubTitle.text =
                    context.resources.getString(R.string.user_interest_2nd_widget_sub_title_)
            }
            else -> {
                userInterestTitle.text = context.resources.getString(R.string.user_interest_title)
                userInterestSubTitle.text =
                    context.resources.getString(R.string.user_interest_sub_title)
            }
        }
    }

    private fun getSortedInterestList(
        topics: MutableList<UserInterestObject>,
        feedObjectType: String
    ): List<UserInterestObject> {
        topics.filterIndexed { index, userInterestObject ->
            userInterestObject.isSelected
        }
        val filteredList = emptyList<UserInterestObject>().toMutableList()
        topics.removeAll { it.isSelected }
        when (feedObjectType) {
            ZapType.EXPLORE_FEED_HEADER.type -> {
                filteredList.addAll(topics)
            }
            ZapType.USER_INTEREST_WIDGET.type -> {
                topics.forEachIndexed { index, userInterestObject ->
                    if (index >= 8) {
                        filteredList.add(userInterestObject)
                    }
                }
                topics.forEachIndexed { index, userInterestObject ->
                    if (index < 8) {
                        filteredList.add(userInterestObject)
                    }
                }
            }
            else -> {
                filteredList.addAll(topics)
            }
        }
        return filteredList
    }

    fun setOnUserInterestItemClickListener(onInterestItemClickListener: OnItemClickListener<UserInterestObject>?) {
        this.onInterestItemClickListener = onInterestItemClickListener
    }

    companion object {
        @JvmStatic
        @BindingAdapter("interestWidgetDetails", "viewPositionInList")
        fun setData(
            userInterestWidgetView: UserInterestWidgetView,
            userInterestsFeedObject: UserInterestFeedObject,
            viewPositionInList: Int?
        ) {
            userInterestWidgetView.drawView(userInterestsFeedObject, viewPositionInList)
        }


        val TAG = UserInterestWidgetView::class.java.name
    }


}