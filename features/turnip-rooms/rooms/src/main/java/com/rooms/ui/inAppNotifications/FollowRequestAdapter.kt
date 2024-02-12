package com.rooms.ui.inAppNotifications

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.ItemFollowRequestNotificationBinding
import com.rooms.network.data.clubdetail.FollowState
import com.rooms.network.data.notificaton.FollowRequestItem
import com.rooms.network.data.notificaton.FollowRequests
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.turnipstyle.UiUtil
import com.turnipstyle.adapter.BaseViewHolder

class FollowRequestAdapter (val context: Context, var list : MutableList<FollowRequestItem>,
                            val itemClickListener : OnNotificationClickListener
) :
    RecyclerView.Adapter<BaseViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        return FollowRequestVH(DataBindingUtil.inflate(LayoutInflater.from(context),R.layout.item_follow_request_notification,parent,false), context,itemClickListener)
    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        Log.d(TAG, "onBindViewHolder: $position")
        holder.bind(list[position])
    }

    override fun getItemViewType(position: Int): Int {
        return NotificationItemType.FOLLOW_REQUEST.type
    }

    override fun getItemCount(): Int {
        return list.size
    }

    fun addAllFollowRequests(data: FollowRequests) {
        list.clear()
        list.addAll(data.requests)
        notifyDataSetChanged()
    }

    fun deleteRequest(profileId: String) {
        val index = list.indexOfFirst { it.followerProfileId == profileId }
        if (index > -1) {
            list.removeAt(index)
            notifyItemRemoved(index)
        }
    }

    fun unFollowConfirmed(profileId: String) {
        val index = list.indexOfFirst { it.followerProfileId == profileId}
        if (index > -1 ) {
            val item = list[index]
            item.myFollowState = FollowState.NOT_FOLLOWING.state
            list[index] = item
            notifyItemChanged(index)
        }
    }

    fun getProfilesForIds(followedProfileIds: List<String>) : List<FollowRequestItem>{
        val profileList = mutableListOf<FollowRequestItem>()
        followedProfileIds.forEach { id ->
            val data = list.firstOrNull{it.followerProfileId == id}
            data?.let { item ->
                profileList.add(item)
            }
        }
        return profileList;
    }
}

class FollowRequestVH(
    val viewBinding: ItemFollowRequestNotificationBinding,
    val context: Context,
    private val itemClickListener: OnNotificationClickListener
) : BaseViewHolder(viewBinding.root) {

    override fun bind(data: Any?) {
        if (data is FollowRequestItem) {

            viewBinding.userName.text = data.followerName
            viewBinding.desc.text = data.followerUsername
            viewBinding.timePassed.text = UiUtil.getTimeElapsedInString(data.timestamp)

            Glide.with(context).load(data.followerProfilePic)
                .transform(CircleCrop())
                .into(itemView.findViewById(R.id.user_image))

            itemView.findViewById<View>(R.id.profile_image_container).setOnClickListener {
                itemClickListener.openProfile(data.followerProfileId, false)
            }

            itemView.findViewById<View>(R.id.desc_container).setOnClickListener {
                itemClickListener.openProfile(data.followerProfileId,false)
            }

            val followBtn = itemView.findViewById<TextView>(R.id.follow_btn)

            viewBinding.deleteRequest.setOnClickListener {
                itemClickListener.deleteFollowRequest(data.followerProfileId, data.followerName,data.myFollowState,data.profileFollowState)
            }

            updateFollowButton(data, followBtn)

            followBtn.setOnClickListener {

                if (data.profileFollowState != FollowState.REQUESTED.state) {
                    ZapEventTrackerHelper(context).trackClickFollow(
                        page_type = "all_follow_requests_page",
                        referrer_page_type =  "", referrer_zap_id = "", viewing_profile_id = data._id,
                        viewing_profile_name = data.followerName, viewing_profile_follow_state = data.profileFollowState,
                        my_profile_follow_state = data.myFollowState,
                        isFollow = data.myFollowState == FollowState.NOT_FOLLOWING.state
                    )
                }

                if (data.profileFollowState == FollowState.REQUESTED.state) {
                    itemClickListener.confirmFollowRequest(data.followerProfileId, data.followerName,data.myFollowState,data.profileFollowState)
                    data.profileFollowState = FollowState.FOLLOWING.state
                } else if (data.myFollowState == FollowState.REQUESTED.state ) {
                    data.myFollowState = FollowState.NOT_FOLLOWING.state
                    itemClickListener.unFollowUser(data.followerProfileId, data.followerProfilePic, false)
                } else if (data.myFollowState == FollowState.FOLLOWING.state) {
                    itemClickListener.unFollowUser(data.followerProfileId, data.followerProfilePic, true)
                } else if (data.myFollowState != FollowState.FOLLOWING.state) {
                    data.myFollowState = FollowState.REQUESTED.state
                    itemClickListener.followUser(data.followerProfileId)
                }
                updateFollowButton(data, followBtn)
            }

        }

    }

    private fun updateFollowButton(data: FollowRequestItem, followBtn : TextView ) {
        viewBinding.deleteRequest.visibility = View.GONE
        if (data.profileFollowState == FollowState.REQUESTED.state) {
            viewBinding.deleteRequest.visibility = View.VISIBLE
            followBtn.setTextColor(context.resources.getColor(R.color.turnipGreyDarkest))
            followBtn.text = context.getText(R.string.confirm )
            followBtn.background = ResourcesCompat.getDrawable(context.resources,R.drawable.background_rounded_corner_white_14dp,null)
            itemView.findViewById<TextView>(R.id.time_passed).text = UiUtil.getTimeElapsedInString(UiUtil.getTimestampOfUTC(data.updatedAt))
        } else if (data.myFollowState == FollowState.REQUESTED.state) {
            followBtn.setTextColor(context.resources.getColor(R.color.turnipWhite))
            followBtn.text = context.getText(R.string.requested)
            followBtn.background = ResourcesCompat.getDrawable(context.resources,R.drawable.background_rounded_corner_gray_black_14dp,null)
        } else if (data.myFollowState == FollowState.NOT_FOLLOWING.state) {
            followBtn.setTextColor(context.resources.getColor(R.color.turnipGreyDarkest))
            followBtn.text = context.getText(R.string.follow_back )
            followBtn.background = ResourcesCompat.getDrawable(context.resources,R.drawable.background_rounded_corner_white_14dp,null)
        } else {
            followBtn.setTextColor(context.resources.getColor(R.color.turnipWhite))
            followBtn.text = context.getText(R.string.following)
            followBtn.background = ResourcesCompat.getDrawable(context.resources,R.drawable.background_rounded_corner_gray_black_14dp,null)
        }
    }

}