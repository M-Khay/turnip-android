package com.rooms.ui.main

import android.content.Context
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import com.bumptech.glide.Glide
import com.example.rooms_ui.R
import com.rooms.firebaseDatabase.data.PollInfoData
import com.rooms.network.data.roomList.Room
import com.rooms.network.data.roomdetails.RoomState
import com.rooms.network.data.roomhome.RoomShortInfo
import com.rooms.network.data.roomhome.RoomsActivity
import com.rooms.ui.room.polls.PollSelectionListener
import com.rooms.util.AnalyticsProperties.PROPERTY_POLL_ID
import com.rooms.util.AnalyticsProperties.PROPERTY_CLUB_ID
import com.rooms.util.AnalyticsProperties.PROPERTY_INDEX
import com.rooms.util.AnalyticsProperties.PROPERTY_POSITION
import com.rooms.util.AnalyticsProperties.PROPERTY_ROOM_ID
import com.rooms.util.AnalyticsProperties.PROPERTY_STATE
import com.rooms.util.AnalyticsProperties.PROPERTY_VALUE_NOT_VOTED
import com.rooms.util.AnalyticsProperties.PROPERTY_VALUE_SIGNED_IN
import com.rooms.util.AnalyticsProperties.PROPERTY_VALUE_SIGNED_OUT
import com.rooms.util.AnalyticsProperties.PROPERTY_VALUE_VOTED
import com.rooms.util.AnalyticsProperties.PROPERTY_VOTED_STATUS
import com.rooms.util.Analytics.TRACK_POLL_CARD_CLICK
import com.rooms.util.Analytics.TRACK_POLL_CARD_HOME
import com.rooms.util.Analytics.TRACK_POLL_CARD_SHARE
import com.rooms.util.Analytics.TRACK_POLL_CARD_VOTE
import com.rooms.util.AudioRoomCommonUtils.dpToPixel
import gg.turnip.auth.util.AuthPrefsUtil

import com.turnipstyle.UiUtil
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.RandomUtils.dpToPx
import kotlinx.android.synthetic.main.fragment_chat_room_with_club_item.view.*
import kotlinx.android.synthetic.main.fragment_room_list_all_room_item.view.live
import kotlinx.android.synthetic.main.fragment_room_list_header_item.view.*
import kotlinx.android.synthetic.main.item_home_poll_item.view.*
import kotlinx.android.synthetic.main.item_home_poll_item.view.title_container
import kotlinx.android.synthetic.main.item_home_poll_view.view.*
import kotlinx.android.synthetic.main.item_poll_view.view.creator_avi
import kotlinx.android.synthetic.main.item_poll_view.view.creator_name
import kotlinx.android.synthetic.main.item_poll_view.view.optionsContainer
import kotlinx.android.synthetic.main.item_poll_view.view.question
import kotlinx.android.synthetic.main.item_poll_view.view.time
import kotlinx.android.synthetic.main.item_poll_view.view.vote_count
import kotlinx.android.synthetic.main.item_poll_view.view.vote_ended_et
import kotlinx.android.synthetic.main.item_poll_view.view.vote_separator

const val TAG = "RoomListViewHolder"

data class RoomSelected(
    val _id: String,
    val agoraChannel: String,
    val name: String,
    val thumbnail_url: String,
    val clubId: String?
)


class AudioRoomsWithClubViewHolder(
    val context: Context,
    itemView: View,
    private val itemSelectedListener: (roomSelected: RoomSelected) -> Unit,
    private val shareRoomIconSelectedListener: (roomName: String, inviteDynamicLink: String) -> Unit
) : RoomListBaseViewHolder(itemView) {
    override fun bind(data: Any?,position: Int,currentDestinationId: Int?) {

        if (data is RoomsActivity) {
            val shortInfo = data.room
            sendAudioRoomCardImpressionEvent(itemView.context, shortInfo, position, currentDestinationId,data.club?._id)
            loadThumbnail(data.thumbnailUrl)
            updateRoomName(data.name)
            updateClubName(data.club?.name)
            updateMemberJoinedText(data.memberCount,data.room?.joined,false)
            updateEventDetailsView(data.details)
            updateRoomCoverImageAudioRoom(data.details?.coverImageUrl)
            updateRegistrationDetails(data.registrationDetails)
            setUpOnClickListener(itemSelectedListener,shortInfo!!, data.club?._id, currentDestinationId, shareRoomIconSelectedListener)
            updateCardTags(data.watchParty,data.activePollList)
            //updateViewForStatus(data.status)
            updateVisitsCounterForEnded(context,data.visits,data.status)
        } else if (data is Room){
            val shortInfo = RoomShortInfo(data._id,data.name,data.inviteDynamicLink,data.thumbnailUrl,data.agoraChannel,data.joined)
            sendAudioRoomCardImpressionEvent(itemView.context, shortInfo, position, currentDestinationId,data.club?._id)
            loadThumbnail(data.thumbnailUrl)
            updateRoomName(data.name)
            updateClubName(data.club?.name)
            updateMemberJoinedText(data.publisherCount + data.audienceCount,data.joined,false)
            updateRoomCoverImageAudioRoom(data.details?.coverImageUrl)
            updateEventDetailsView(data.details)
            updateRegistrationDetails(data.registrationDetails)
            setUpOnClickListener(itemSelectedListener,shortInfo, data.club?._id, currentDestinationId, shareRoomIconSelectedListener)
            updateCardTags(data.watchParty,data.activePollList)
            updateViewForStatus(data.status, data.endedAt,context)
        }
    }
}


class AudioRoomsWithoutClubViewHolder(
    itemView: View,
    val context: Context,
    val itemSelectedListener: (roomSelected: RoomSelected) -> Unit,
    val shareRoomIconSelectedListener: (roomName: String, inviteDynamicLink: String) -> Unit
) : RoomListBaseViewHolder(itemView) {
    override fun bind(data: Any?,position: Int,currentDestinationId: Int?) {

        if (data is RoomsActivity) {
            val shortInfo = data.room
            sendAudioRoomCardImpressionEvent(itemView.context, shortInfo, position, currentDestinationId,data.club?._id)
            loadThumbnail(data.thumbnailUrl)
            updateRoomName(data.name)
            updateMemberJoinedText(data.memberCount,data.room?.joined,false)
            updateEventDetailsView(data.details)
            updateRegistrationDetailsWithoutClub(data.registrationDetails)
            setUpOnClickListener(itemSelectedListener,shortInfo!!, data.club?._id, currentDestinationId, shareRoomIconSelectedListener)
            updateRoomCoverImageAudioRoom(data.details?.coverImageUrl)
            //updateCardTags(data.watchParty,data.activePollList)
            //updateViewForStatus(data.status)
        } else if (data is Room){
            val shortInfo = RoomShortInfo(data._id,data.name,data.inviteDynamicLink,data.thumbnailUrl,data.agoraChannel,data.joined)
            sendAudioRoomCardImpressionEvent(itemView.context, shortInfo, position, currentDestinationId, data.club?._id)
            loadThumbnail(data.thumbnailUrl)
            updateRoomName(data.name)
            updateMemberJoinedText(data.publisherCount + data.audienceCount,data.joined,data.status == RoomState.ENDED.value)
            updateEventDetailsView(data.details)
            updateRegistrationDetailsWithoutClub(data.registrationDetails)
            setUpOnClickListener(itemSelectedListener,shortInfo, data.club?._id, currentDestinationId, shareRoomIconSelectedListener)
            updateRoomCoverImageAudioRoom(data.details?.coverImageUrl)
            //updateCardTags(data.watchParty,data.activePollList)
            updateViewForStatus(data.status, data.endedAt, context)
            updateVisitsCounterForEnded(context,data.visits,data.status)
        }
    }

}


class ChatRoomsWithClubViewHolder(
    itemView: View,
    val itemSelectedListener: (roomSelected: RoomSelected) -> Unit,
    val shareRoomIconSelectedListener: (roomName: String, inviteDynamicLink: String) -> Unit
) : RoomListBaseViewHolder(itemView) {
    override fun bind(data: Any?,position: Int,currentDestinationId: Int?) {

        if (data is RoomsActivity) {
            val shortInfo = data.room
            sendChatRoomCardImpressionEvent(itemView.context, shortInfo, position, currentDestinationId,data.club?._id)
            loadThumbnail(data.thumbnailUrl)
            updateRoomName(data.name)
            updateClubName(data.club?.name)
            updateMemberCountText(data.unReadChatCount)
            updateOnlineMemberCount(data.memberCount)
            updateRoomCoverImageChatRoom(data.details?.coverImageUrl)
            //updateEventDetailsView(data.details,data.registrationDetails)
            setUpOnClickListenerChat(itemSelectedListener,shortInfo!!, data.club?._id, currentDestinationId, shareRoomIconSelectedListener)
            //updateCardTags(data.watchParty,data.activePollList)
        } else if (data is Room){
            val shortInfo = RoomShortInfo(data._id,data.name,data.inviteDynamicLink,data.thumbnailUrl,data.agoraChannel,data.joined)
            sendAudioRoomCardImpressionEvent(itemView.context, shortInfo, position, currentDestinationId,data.club?._id)
            loadThumbnail(data.thumbnailUrl)
            updateRoomName(data.name)
            updateClubName(data.club?.name)
            updateMemberCountText(data.unReadChatCount)
            updateOnlineMemberCount(data.memberCount)
            updateRoomCoverImageChatRoom(data.details?.coverImageUrl)
            //updateEventDetailsView(data.details,data.registrationDetails)
            setUpOnClickListenerChat(itemSelectedListener,shortInfo, data.club?._id, currentDestinationId, shareRoomIconSelectedListener)
            //updateCardTags(data.watchParty,data.activePollList)
        }
    }

    private fun updateOnlineMemberCount(count: Int?) {
        count?.takeIf { it > 0 } ?.let {
            itemView.dot.visibility = itemView.room_member_count.visibility
            itemView.dot.visibility = if(itemView.room_member_count.text.isNullOrEmpty()) View.GONE else View.VISIBLE
            itemView.member_online.visibility = View.VISIBLE
            itemView.member_online.text = "$count here"
        } ?: run {
            itemView.dot.visibility = View.GONE
            itemView.member_online.visibility = View.GONE
        }
    }
}


class RoomPollItemViewHolder(
    val context: Context, val itemView: View,
    val pollListener: PollSelectionListener?,
    val itemSelectedListener: (roomSelected: RoomSelected) -> Unit,
    val shareRoomIconSelectedListener: (roomName: String, inviteDynamicLink: String) -> Unit
) : RoomListBaseViewHolder(itemView) {

override fun bind(data: Any?, cardPosition: Int, currentDestinationId: Int?) {
        Log.d(TAG, "bind: position : $data ")

        if (data is RoomsActivity) {
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, dpToPixel(16, context), 0, 0)
            }

            itemView.share_room.setOnClickListener {
                shareRoomIconSelectedListener(data.room!!.name!!, data.room!!.inviteDynamicLink!!)

                data.pollDetails?.let {
                    AnalyticsApiImpl.trackOnFirebase(context, TRACK_POLL_CARD_SHARE, listOf(
                        Property(PROPERTY_CLUB_ID, it.club),
                        Property(PROPERTY_ROOM_ID, it.room),
                        Property(PROPERTY_STATE,if (AuthPrefsUtil.getUserId().isEmpty()) PROPERTY_VALUE_SIGNED_OUT else PROPERTY_VALUE_SIGNED_IN),
                        Property(PROPERTY_POLL_ID,it._id),
                        Property(PROPERTY_VOTED_STATUS, if (it.userResponse.option == "") PROPERTY_VALUE_NOT_VOTED else PROPERTY_VALUE_VOTED),
                        Property(PROPERTY_POSITION,cardPosition.toString())
                        )
                    )
                }

            }

            itemView.live.visibility = if (data.watchParty == null) View.GONE else View.VISIBLE

            loadThumbnail(data.room?.thumbnailUrl)
            updateRoomName(data.room?.name)
            updateClubName(data.club?.name)

            itemView.title_container.setOnClickListener {
                data.room?.let {
                    itemSelectedListener(
                        RoomSelected(
                            it._id,
                            it.agoraChannel!!,
                            it.name ?: "",
                            it.thumbnailUrl!!,
                            data.club?._id
                        )
                    )
                }
                data.pollDetails?.let {
                    AnalyticsApiImpl.trackOnFirebase(context, TRACK_POLL_CARD_CLICK, listOf(
                        Property(PROPERTY_CLUB_ID, it.club),
                        Property(PROPERTY_ROOM_ID, it.room),
                        Property(PROPERTY_STATE,if (AuthPrefsUtil.getUserId().isEmpty()) PROPERTY_VALUE_SIGNED_OUT else PROPERTY_VALUE_SIGNED_IN),
                        Property(PROPERTY_POLL_ID,it._id),
                        Property(PROPERTY_VOTED_STATUS, if (it.userResponse.option == "") PROPERTY_VALUE_NOT_VOTED else PROPERTY_VALUE_VOTED),
                        Property(PROPERTY_POSITION,cardPosition.toString())
                    )
                    )
                }
            }

            itemView.layoutParams = params

            if (data.pollDetails != null) {
                drawUI(data.pollDetails!!,cardPosition)
                itemView.card_content.visibility = View.VISIBLE
                itemView.shimmer_view_container.hideShimmer()
            } else {
                itemView.card_content.visibility = View.INVISIBLE
                itemView.shimmer_view_container.showShimmer(true)
            }
        }
    }

    var analytics_events_timestamp : Long = 0

    private fun drawUI(data: PollInfoData, cardPosition: Int) {

        itemView.creator_name.text = data.createdBy?.name
        Glide.with(context).load(data.createdBy?.thumbnailUrl).circleCrop()
            .into(itemView.creator_avi)
        itemView.question.text = data.title

        itemView.vote_count.text =
            context.getString(R.string.x_votes, data.responseCount.toString())
        itemView.time.text =
            UiUtil.changeUTCDateFormat(
                data.createdAt, "yyyy-MM-dd'T'HH:mm:ss",
                UiUtil.getShortDateFormatToShow(data.createdAt)
            )
        if (data.userResponse.option.isEmpty()) {
            showViewForToBeVoted(data,cardPosition)
        } else {
            showViewForAlreadyVoted(data,cardPosition)
        }

        trackImpression(data,cardPosition)
    }

    private fun trackImpression(data: PollInfoData, cardPosition: Int) {
        if (System.currentTimeMillis() - analytics_events_timestamp < 100) return
        analytics_events_timestamp = System.currentTimeMillis()
        AnalyticsApiImpl.trackOnFirebase(
            context, TRACK_POLL_CARD_HOME, listOf(
                Property(
                    PROPERTY_CLUB_ID, data.club
                ), Property(PROPERTY_ROOM_ID, data.room),
                Property(
                    PROPERTY_STATE,
                    if (AuthPrefsUtil.getUserId()
                            .isEmpty()
                    ) PROPERTY_VALUE_SIGNED_OUT else PROPERTY_VALUE_SIGNED_IN
                ),
                Property(
                    PROPERTY_VOTED_STATUS,
                    if (data.userResponse.option == "") PROPERTY_VALUE_NOT_VOTED else PROPERTY_VALUE_VOTED
                ),
                Property(PROPERTY_POLL_ID, data._id),
                Property(PROPERTY_POSITION,cardPosition.toString())

            )
        )
    }

    private fun showViewForToBeVoted(data: PollInfoData, cardPosition: Int) {
        itemView.optionsContainer.removeAllViews()

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            setMargins(0, dpToPx(4f,context), 0, dpToPx(4f,context))
        }

        val optionsListSorted = data.options?.toSortedMap(compareBy { it })

        optionsListSorted?.onEachIndexed { index, it ->
            val option = LinearLayout.inflate(
                context,
                R.layout.item_option_poll,
                null
            ) as LinearLayout
            option.layoutParams = params
            option.findViewById<TextView>(R.id.option_text).text = it.value.text
            option.setOnClickListener { _ ->
                onPollOptionSelected(data, it.value._id,index + 1,cardPosition)
            }
            itemView.optionsContainer.addView(option)
            itemView.vote_ended_et.visibility = View.GONE
            itemView.vote_separator.visibility = View.GONE
        }
    }

    private fun showViewForAlreadyVoted(data: PollInfoData, cardPosition: Int) {

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            setMargins(0, dpToPx(4f,context), 0, dpToPx(4f,context))
        }
        val screenWidth =
            if (itemView.layoutParams.width > 0) itemView.layoutParams.width else (UiUtil.getScreenWidth() - 2 * dpToPixel(
                32,
                context
            ))

        val maxFillViewWidth: Int = screenWidth - 2 * dpToPixel(16, context)

        itemView.optionsContainer.removeAllViews()

        val optionsListSorted = data.options?.toSortedMap(compareBy { it })


        optionsListSorted?.forEach {
            val option = LinearLayout.inflate(
                context,
                R.layout.item_voted_poll_option,
                null
            ) as ConstraintLayout
            option.layoutParams = params


            val votePercent: Int =
                if (data.responseCount > 0) (it.value.count * 100) / data.responseCount else 0
            option.findViewById<TextView>(R.id.vote_percent).text = "${votePercent}%"
            option.findViewById<TextView>(R.id.option_text).text = it.value.text

            val bgView = option.findViewById<View>(R.id.fill_background)
            bgView.layoutParams.width = (maxFillViewWidth * Math.max(votePercent, 2)) / 100

            if (data.userResponse.option == it.value._id) {
                bgView.background = ResourcesCompat.getDrawable(
                    context.resources,
                    R.drawable.background_round_corner_accent_4dp,
                    null
                )
            }
            itemView.optionsContainer.addView(option)

            itemView.vote_ended_et.visibility = View.GONE
            itemView.vote_separator.visibility = View.GONE
        }
    }

    private fun onPollOptionSelected(
        data: PollInfoData,
        optionId: String,
        index: Int,
        cardPosition: Int
    ) {
        pollListener?.onOptionSelection(data._id, optionId)

        AnalyticsApiImpl.trackOnFirebase(context, TRACK_POLL_CARD_VOTE, listOf(Property(
            PROPERTY_CLUB_ID, data.club
        ), Property(PROPERTY_ROOM_ID, data.room),
            Property(PROPERTY_STATE,if (AuthPrefsUtil.getUserId().isEmpty()) PROPERTY_VALUE_SIGNED_OUT else PROPERTY_VALUE_SIGNED_IN),
            Property(PROPERTY_POLL_ID,data._id),
            Property(PROPERTY_INDEX,index.toString()),
            Property(PROPERTY_POSITION,cardPosition.toString())
        ) )
    }

}

class ChatRoomsWithoutClubViewHolder(
    val context: Context,
    itemView: View,
    val itemSelectedListener: (roomSelected: RoomSelected) -> Unit,
    val shareRoomIconSelectedListener: (roomName: String, inviteDynamicLink: String) -> Unit
) : RoomListBaseViewHolder(itemView) {
    override fun bind(data: Any?,position: Int,currentDestinationId: Int?) {

        if (data is RoomsActivity) {
            val shortInfo = data.room
            sendChatRoomCardImpressionEvent(itemView.context, shortInfo, position, currentDestinationId,data.club?._id)
            loadThumbnail(data.thumbnailUrl)
            updateRoomName(data.name)
            updateMemberCountText(data.unReadChatCount)
            updateOnlineMemberCount(data.memberCount)
            updateRoomCoverImageChatRoom(data.details?.coverImageUrl)
            //updateRegistrationDetailsWithoutClub(data.registrationDetails)
            setUpOnClickListenerChat(itemSelectedListener,shortInfo!!, data.club?._id, currentDestinationId, shareRoomIconSelectedListener)
            //updateCardTags(data.watchParty,data.activePollList)
        } else if (data is Room){
            val shortInfo = RoomShortInfo(data._id,data.name,data.inviteDynamicLink,data.thumbnailUrl,data.agoraChannel,data.joined)
            sendAudioRoomCardImpressionEvent(itemView.context, shortInfo, position, currentDestinationId,data.club?._id)
            loadThumbnail(data.thumbnailUrl)
            updateRoomName(data.name)
            updateMemberCountText(data.unReadChatCount)
            updateOnlineMemberCount(data.memberCount)
            updateRoomCoverImageChatRoom(data.details?.coverImageUrl)
            //updateRegistrationDetailsWithoutClub(data.registrationDetails)
            setUpOnClickListenerChat(itemSelectedListener,shortInfo, data.club?._id, currentDestinationId, shareRoomIconSelectedListener)
            //updateCardTags(data.watchParty,data.activePollList)
            updateViewForStatus(data.status, data.endedAt, context)
        }
    }

    private fun updateOnlineMemberCount(count: Int?) {
        count?.takeIf { it > 0 } ?.let {
            itemView.dot.visibility = itemView.room_member_count.visibility
            itemView.dot.visibility = if(itemView.room_member_count.text.isNullOrEmpty()) View.GONE else View.VISIBLE
            itemView.member_online.visibility = View.VISIBLE
            itemView.member_online.text = "$count here"
        } ?: run {
            itemView.dot.visibility = View.GONE
            itemView.member_online.visibility = View.GONE
        }
    }
}


class RoomsHeadViewHolder(
    itemView: View
) : RoomListBaseViewHolder(itemView) {
    override fun bind(data: Any?,position: Int,currentDestinationId: Int?) {
        val data = data as String
        itemView.userRegisteredStatetitle.text = data
    }
}


