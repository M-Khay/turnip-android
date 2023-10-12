package com.rooms.ui.zap.adapter

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.rooms_ui.R
import gg.turnip.auth.network.data.UserInterestObject
import kotlinx.android.synthetic.main.user_interest_list_item.view.*


class AllUserInterestGridListAdapter(
    val context: Context,
    val userInterestList: List<UserInterestObject>,
    val MAX_VISIBLE_ITEM: Int = userInterestList.size,
    val parentViewPositionInOuterList: Int?

) :
    RecyclerView.Adapter<AllUserInterestGridListAdapter.UserInterestItemViewHolder>() {

    private var onInterestItemClickListener: OnItemClickListener<UserInterestObject>? = null


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserInterestItemViewHolder {
        val inflater = LayoutInflater.from(context)
        val view = inflater.inflate(
            com.example.rooms_ui.R.layout.user_interest_list_item,
            parent,
            false
        )
        return UserInterestItemViewHolder(view)
    }

    override fun getItemCount(): Int {
        return MAX_VISIBLE_ITEM

    }

    override fun onBindViewHolder(holder: UserInterestItemViewHolder, position: Int) {
        val showSelectedInterestAsGreyedOut = getItemCount() == userInterestList.size
        holder.bind(
            userInterestList[position],
            onInterestItemClickListener,
            parentViewPositionInOuterList ?: position,
            showSelectedInterestAsGreyedOut
        )
    }

    fun setOnInterestItemClickListener(onInterestItemClickListener: OnItemClickListener<UserInterestObject>?) {
        this.onInterestItemClickListener = onInterestItemClickListener
    }

    fun updateItem(userInterestObject: UserInterestObject) {
        userInterestList.forEachIndexed { index, item ->
            if (item._id == userInterestObject._id) {
                item.isSelected = userInterestObject.isSelected
                notifyItemChanged(index)
            }
        }

    }


    class UserInterestItemViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        fun bind(
            data: UserInterestObject,
            onUserInterestItemClickListener: OnItemClickListener<UserInterestObject>?,
            position: Int,
            showSelectedInterestAsGreyedOut: Boolean
        ) {
            if (data.isSelected) {
                if (showSelectedInterestAsGreyedOut) {
                    itemView.interestRootView.setBackgroundColor(
                        itemView.context.resources.getColor(
                            R.color.toolTipBackgroundGrayBlack
                        )
                    )
                }else{
                    itemView.interestRootView.setBackgroundColor(Color.parseColor(data.bgColor))
                }
                itemView.addInterestCTA.setImageResource(R.drawable.ic_black_check_right_with_gray_background)
            } else {
                itemView.interestRootView.setBackgroundColor(Color.parseColor(data.bgColor))
                itemView.addInterestCTA.setImageResource(R.drawable.ic_add_white_solid)
            }
            itemView.interestTV.text = data.name
            Glide.with(itemView.context).load(data.imageUrl).into(itemView.interestIv)
            itemView.setOnClickListener {
//                data.isSelected = data.isSelected.not()
                this.bindingAdapter?.notifyItemChanged(position)
                onUserInterestItemClickListener?.onItemClick(it, position, data)
            }

        }
    }
}