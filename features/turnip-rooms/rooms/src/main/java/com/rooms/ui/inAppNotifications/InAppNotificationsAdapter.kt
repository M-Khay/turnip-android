package com.rooms.ui.inAppNotifications

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.annotation.Keep
import androidx.core.content.res.ResourcesCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.ItemFollowNotificationBinding
import com.example.rooms_ui.databinding.ItemFollowRequestGroupBinding
import com.rooms.network.data.clubdetail.FollowState
import com.rooms.network.data.notificaton.FollowRequestItem
import com.rooms.network.data.notificaton.FollowRequests
import com.rooms.network.data.notificaton.FollowRequestsResponse
import com.rooms.network.data.notificaton.InAppNotificationItem
import com.rooms.network.data.notificaton.NotificationType
import com.rooms.network.data.notificaton.ProfileInfo
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.turnipstyle.UiUtil
import com.turnipstyle.UiUtil.dpToPx
import com.turnipstyle.UiUtil.setHTMLToTextView
import com.turnipstyle.adapter.BaseViewHolder

class InAppNotificationsAdapter(val context: Context, var list : MutableList<NotificationListItem>,
                                private val itemClickListener : OnNotificationClickListener
) :
    RecyclerView.Adapter<BaseViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        return if (viewType == NotificationItemType.FOLLOW_REQUEST_GROUP.type) {
            FollowRequestGroupViewHolder(DataBindingUtil.inflate(LayoutInflater.from(context),R.layout.item_follow_request_group,parent,false),context,itemClickListener)
        } else if (viewType == NotificationItemType.BANNER_ITEM.type) {
            BannerNotificationViewHolder(LayoutInflater.from(context).inflate(R.layout.item_banner_view,parent,false), context)
        } else if (viewType == NotificationItemType.FOLLOW_ITEM.type) {
            FollowNotificationViewHolder(DataBindingUtil.inflate(LayoutInflater.from(context),R.layout.item_follow_notification,parent,false), context,itemClickListener)
        } else if (viewType == NotificationItemType.FOLLOW_REQUEST.type) {
            FollowNotificationViewHolder(DataBindingUtil.inflate(LayoutInflater.from(context),R.layout.item_follow_notification,parent,false), context,itemClickListener)
        } else if (viewType == NotificationItemType.ZAP_GUESS_RESULT.type) {
            ZapNotificationViewHolder(LayoutInflater.from(context).inflate(R.layout.item_inapp_guess_result,parent,false), context,itemClickListener)
        } else {
            ZapNotificationViewHolder(LayoutInflater.from(context).inflate(R.layout.item_inapp_notification,parent,false), context, itemClickListener)
        }
    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        Log.d(TAG, "onBindViewHolder: $position")
        holder.bind(list[position].data)
    }

    override fun getItemViewType(position: Int): Int {
        return list[position].itemType.type
    }

    fun onListFetched(data: MutableList<NotificationListItem>) {
        val requestItem = if (list.isNotEmpty() && list[0].itemType == NotificationItemType.FOLLOW_REQUEST_GROUP) list[0] else null
        list.clear()
        requestItem?.let { list.add(it) }
        list.addAll(data)
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int {
        return list.size
    }

    fun onFollowRequestFetched(data: FollowRequestsResponse) {
         if (list.isNotEmpty() && list[0].itemType == NotificationItemType.FOLLOW_REQUEST_GROUP) {
             list[0] = NotificationListItem(NotificationItemType.FOLLOW_REQUEST_GROUP, data.data)
             notifyItemChanged(0)
        } else {
             list.add(0, NotificationListItem(NotificationItemType.FOLLOW_REQUEST_GROUP, data.data))
             notifyDataSetChanged()
        }
    }

    fun addAllFollowRequests(data: FollowRequests) {
        list.clear()
        data.requests.forEach {
            list.add(NotificationListItem(NotificationItemType.FOLLOW_REQUEST,it))
        }
        notifyDataSetChanged()
    }

    fun onUnfollowConfirmed(profileId: String) {
        val index = list.indexOfFirst { (it.itemType == NotificationItemType.FOLLOW_REQUEST || it.itemType == NotificationItemType.FOLLOW_ITEM) && (it.data as? InAppNotificationItem)?.profileList?.get(0)?.profileId == profileId}
        if (index > -1 ) {
            val item = list[index].data as InAppNotificationItem
            item.profileList[0].myFollowState = FollowState.NOT_FOLLOWING.state
            list[index].data = item
            notifyItemChanged(index)
        }
    }

    fun getFollowProfilesForID(followedProfileIds: List<String>): MutableList<ProfileInfo> {
        val profileList = mutableListOf<ProfileInfo>()
        followedProfileIds.forEach { id ->
            val data = list.firstOrNull{it.data is InAppNotificationItem && ((it.data as InAppNotificationItem).profileList[0].profileId == id)}
            data?.let { item ->
                profileList.add((item.data as InAppNotificationItem).profileList[0])
            }
        }
        return profileList;
    }
}

@Keep
enum class NotificationItemType(val type : Int){
    BANNER_ITEM(0,),
    FOLLOW_ITEM(1),
    ZAP_ITEM(2),
    FOLLOW_REQUEST_GROUP(3),
    FOLLOW_REQUEST(4),
    ZAP_GUESS_RESULT(5)
}

abstract class BaseNotificationViewHolder(itemView: View, var context: Context) : BaseViewHolder(itemView) {

    fun createProfileUrlList(profileList: List<ProfileInfo>): MutableList<String> {
        val list : MutableList<String> = mutableListOf()
        profileList.forEach {
            list.add(it.profilePic)
        }
        return list
    }

    fun createProfileUrls(profileList: List<FollowRequestItem>): MutableList<String> {
        val list : MutableList<String> = mutableListOf()
        profileList.forEach {
            list.add(it.followerProfilePic)
        }
        return list
    }

    fun setProfileForPeople(
        profileList: List<String>,
        singleImageView: ImageView,
        container: RelativeLayout
    ) {
        if (profileList.size == 1) {
            singleImageView.visibility = View.VISIBLE
            container.visibility = View.GONE
            setProfileImage(profileList[0], singleImageView)
        } else if (profileList.size == 2) {
            container.removeAllViews()
            container.addView(getSplitScreenProfileIV(profileList[1], false))
            container.addView(getSplitScreenProfileIV(profileList[0], true))
            singleImageView.visibility = View.GONE
            container.visibility = View.VISIBLE
        } else if (profileList.size >= 3) {
            container.removeAllViews()
            container.addView(getSplitScreenProfileIV(profileList[0], true))
            container.addView(getEndAlignProfileIV(profileList[1], true))
            container.addView(getEndAlignProfileIV(profileList[2], false))
            singleImageView.visibility = View.GONE
            container.visibility = View.VISIBLE
        }
    }

    fun setProfileImage(url : String, view : ImageView) {
        Glide.with(context).load(url)
            .transform(CircleCrop())
            .into(view)
    }


    fun getSplitScreenProfileIV(url : String,alignLeft : Boolean) : ImageView{
        val imageView = ImageView(context)
        val params = RelativeLayout.LayoutParams(
            dpToPx(24f,context),
            dpToPx(24f,context)
        ).apply {
            setMargins(if (alignLeft) 0 else dpToPx(16f, context),
                dpToPx(8f, context), 0,0
            )
        }
        imageView.layoutParams = params
        setProfileImage(url,imageView)
        return imageView
    }

    fun getEndAlignProfileIV(url : String,alignTop : Boolean) : ImageView{
        val imageView = ImageView(context)
        val params = RelativeLayout.LayoutParams(
            dpToPx(16f,context),
            dpToPx(16f,context)
        ).apply {
            setMargins(dpToPx(24f, context),
                if (alignTop) dpToPx(3f, context) else dpToPx(20f, context), 0,0
            )
        }
        imageView.layoutParams = params
        setProfileImage(url,imageView)
        return imageView
    }

}


class ZapNotificationViewHolder(
    val itemView: View,
    context: Context,
    val itemClickListener: OnNotificationClickListener
) : BaseNotificationViewHolder(itemView,context) {

    override fun bind(data: Any?) {
        if (data is InAppNotificationItem) {
            setHTMLToTextView(data.title,itemView.findViewById(R.id.desc))

            val singleImageView = itemView.findViewById<ImageView>(R.id.user_image)
            val container = itemView.findViewById<RelativeLayout>(R.id.profiles_collage)

            setProfileForPeople(createProfileUrlList(data.profileList), singleImageView, container)

            val zapIV = itemView.findViewById<ImageView>(R.id.zap_image)

            Glide.with(context).load(data.zapImageUrl)
                .transform(CenterCrop(), RoundedCorners(8))
                .into(zapIV)

            itemView.setBackgroundColor(context.resources.getColor(if (data.unread) R.color.turnipGreyDarkest else R.color.turnipGreyNewDarkest))

            itemView.findViewById<TextView>(R.id.time_passed).text = UiUtil.getTimeElapsedInString(data.timestamp)

            zapIV.setOnClickListener {
                data.zapId?.let { id -> itemClickListener.openZap(id) }
            }
            itemView.findViewById<View>(R.id.desc_container).setOnClickListener {
                data.zapId?.let { id -> itemClickListener.openZap(id) }
            }

            itemView.findViewById<View>(R.id.profile_image_container).setOnClickListener {
                    itemClickListener.openProfile(data.profileList[0].profileId, data.anonymous)
            }

            if (data.guessedCorrectly == false && data.parentZapId != null)
            itemView.findViewById<TextView>(R.id.retry_button)?.let {
                it.visibility = View.VISIBLE
                it.setOnClickListener {
                    data.zapId?.let {zapId->
                        itemClickListener.openZap(zapId)
                    }

                }
            }
        }
    }
}

class FollowNotificationViewHolder(
    val viewBinding: ItemFollowNotificationBinding,
    context: Context,
    private val itemClickListener: OnNotificationClickListener
) : BaseNotificationViewHolder(viewBinding.root,context) {

    override fun bind(data: Any?) {
        if (data is InAppNotificationItem) {

            itemView.setBackgroundColor(context.resources.getColor(if (data.unread) R.color.turnipGreyDarkest else R.color.turnipGreyNewDarkest))

            setHTMLToTextView(data.title,itemView.findViewById(R.id.desc))

            val profile = data.profileList[0]

            Glide.with(context).load(profile.profilePic)
                .transform(CircleCrop())
                .into(itemView.findViewById(R.id.user_image))

            itemView.findViewById<View>(R.id.profile_image_container).setOnClickListener {
                itemClickListener.openProfile(profile.profileId, data.anonymous)
            }

            itemView.findViewById<View>(R.id.desc_container).setOnClickListener {
                itemClickListener.openProfile(profile.profileId,data.anonymous)
            }

            val followBtn = itemView.findViewById<TextView>(R.id.follow_btn)

            val isFollowRequest = data.type == NotificationType.FOLLOW_REQUEST.type

            updateFollowButton( followBtn, profile, isFollowRequest)

            followBtn.setOnClickListener {
                if (isFollowRequest.not() || profile.accepted) {
                    ZapEventTrackerHelper(context).trackClickFollow(
                        page_type = "notifications_page",
                        referrer_page_type =  "", referrer_zap_id = "", viewing_profile_id = profile.profileId,
                        viewing_profile_name = profile.profileName, viewing_profile_follow_state = if (isFollowRequest) "requested" else "following",
                        my_profile_follow_state = profile.myFollowState, isFollow = profile.myFollowState == FollowState.NOT_FOLLOWING.state
                    )
                }
                if (profile.accepted.not() && isFollowRequest) {
                    profile.accepted = true
                    itemClickListener.confirmFollowRequest(
                        profile.profileId,
                        profile.profileName,
                        profile.myFollowState,
                        "requested")
                } else if (profile.myFollowState == FollowState.FOLLOWING.state || profile.myFollowState == FollowState.REQUESTED.state) {
                    itemClickListener.unFollowUser(profile.profileId,profile.profilePic,profile.myFollowState == FollowState.FOLLOWING.state)
                } else if (profile.myFollowState == FollowState.NOT_FOLLOWING.state) {
                    if(profile.private) {
                        profile.myFollowState = FollowState.REQUESTED.state
                    } else {
                        profile.myFollowState = FollowState.FOLLOWING.state
                    }
                    itemClickListener.followUser(profile.profileId)
                }
                updateFollowButton( followBtn, profile, isFollowRequest)
            }

            viewBinding.deleteRequest.setOnClickListener {
                itemClickListener.deleteFollowRequest(profile.profileId,profile.profileName,profile.myFollowState,"requested")
            }

            itemView.findViewById<TextView>(R.id.time_passed).text = UiUtil.getTimeElapsedInString(data.timestamp)
        }
    }

    private fun updateFollowButton(
        followBtn: TextView,
        profile: ProfileInfo,
        isFollowRequest: Boolean
    ) {
        viewBinding.deleteRequest.visibility = View.GONE
        if (profile.accepted.not() && isFollowRequest) {
            viewBinding.deleteRequest.visibility = View.VISIBLE
            followBtn.setTextColor(context.resources.getColor(R.color.turnipGreyDarkest))
            followBtn.text = context.getText(R.string.confirm)
            followBtn.background = ResourcesCompat.getDrawable(
                context.resources,
                R.drawable.background_rounded_corner_white_14dp,
                null
            )
        } else if (profile.myFollowState == FollowState.FOLLOWING.state) {
            followBtn.setTextColor(context.resources.getColor(R.color.turnipWhite))
            followBtn.text = context.getText(R.string.following)
            followBtn.background = ResourcesCompat.getDrawable(
                context.resources,
                R.drawable.background_rounded_corner_gray_black_14dp,
                null
            )
        } else if (profile.myFollowState == FollowState.REQUESTED.state ) {
            followBtn.setTextColor(context.resources.getColor(R.color.turnipWhite))
            followBtn.text = context.getText(R.string.requested)
            followBtn.background = ResourcesCompat.getDrawable(
                context.resources,
                R.drawable.background_rounded_corner_gray_black_14dp,
                null
            )
        } else {
            followBtn.setTextColor(context.resources.getColor(R.color.turnipGreyDarkest))
            followBtn.text = context.getText(R.string.follow_back)
            followBtn.background = ResourcesCompat.getDrawable(
                context.resources,
                R.drawable.background_rounded_corner_white_14dp,
                null
            )
        }
    }
}

class BannerNotificationViewHolder(val itemView : View, val context: Context) : BaseViewHolder(itemView) {

    override fun bind(data: Any?) {
        if (data is String) {
            itemView.findViewById<TextView>(R.id.banner_title).text = data
        }
    }
}

class FollowRequestGroupViewHolder(
    val viewBinding: ItemFollowRequestGroupBinding,
    context: Context,
    val itemClickListener: OnNotificationClickListener?
) : BaseNotificationViewHolder(viewBinding.root,context) {

    override fun bind(data: Any?) {
        if (data is FollowRequests) {
            itemView.setOnClickListener {
                itemClickListener?.launchFollowRequestPage()
            }
            if (data.requests.isEmpty()) {
                viewBinding.noRequestsView.visibility = View.VISIBLE
                viewBinding.requestGroupView.visibility = View.GONE
            } else {
                viewBinding.noRequestsView.visibility = View.GONE
                viewBinding.requestGroupView.visibility = View.VISIBLE
                viewBinding.followMessage.text = data.metaData.message

                setProfileForPeople(createProfileUrls(data.requests),viewBinding.userImage,viewBinding.profilesCollage)
            }
        }
    }
}

interface OnNotificationClickListener {
    fun openProfile(id : String, anonymous : Boolean?)
    fun openZap(zapId : String)
    fun followUser(id : String)
    fun confirmFollowRequest(
        profileId: String,
        profileName: String,
        myFollowState: String,
        profileFollowState: String
    )
    fun deleteFollowRequest(profileId: String, profileName : String, myFollowState : String, profileFollowState: String)
    fun launchFollowRequestPage()
    fun unFollowUser(profileId: String, profilePic: String, needConfirmation : Boolean)

}

const val TAG = "InAppAdapter"

@Keep
data class NotificationListItem(val itemType : NotificationItemType, var data: Any?)

