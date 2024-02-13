package com.rooms.ui.zap.adapter

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.UserInterestListItemBinding
import gg.turnip.auth.network.data.UserInterestObject


class AllUserInterestGridListAdapter(
    val context: Context,
    val userInterestList: List<UserInterestObject>,
    val MAX_VISIBLE_ITEM: Int = userInterestList.size,
    val parentViewPositionInOuterList: Int?

) :
    RecyclerView.Adapter<AllUserInterestGridListAdapter.UserInterestItemViewHolder>() {

    private var onInterestItemClickListener: OnItemClickListener<UserInterestObject>? = null


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserInterestItemViewHolder {
        return UserInterestItemViewHolder(DataBindingUtil.inflate(LayoutInflater.from(context),R.layout.user_interest_list_item, parent, false))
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


    class UserInterestItemViewHolder(val binding: UserInterestListItemBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(
            data: UserInterestObject,
            onUserInterestItemClickListener: OnItemClickListener<UserInterestObject>?,
            position: Int,
            showSelectedInterestAsGreyedOut: Boolean
        ) {
            if (data.isSelected) {
                if (showSelectedInterestAsGreyedOut) {
                    binding.interestRootView.setBackgroundColor(
                        itemView.context.resources.getColor(
                            R.color.toolTipBackgroundGrayBlack
                        )
                    )
                }else{
                    binding.interestRootView.setBackgroundColor(Color.parseColor(data.bgColor))
                }
                binding.addInterestCTA.setImageResource(R.drawable.ic_black_check_right_with_gray_background)
            } else {
                binding.interestRootView.setBackgroundColor(Color.parseColor(data.bgColor))
                binding.addInterestCTA.setImageResource(R.drawable.ic_add_white_solid)
            }
            binding.interestTV.text = data.name
            Glide.with(itemView.context).load(data.imageUrl).into(binding.interestIv)
            binding.root.setOnClickListener {
//                data.isSelected = data.isSelected.not()
                this.bindingAdapter?.notifyItemChanged(position)
                onUserInterestItemClickListener?.onItemClick(it, position, data)
            }

        }
    }
}