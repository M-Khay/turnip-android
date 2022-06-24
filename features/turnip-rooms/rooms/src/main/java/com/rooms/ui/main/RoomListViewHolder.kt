package com.rooms.ui.main

import android.content.Context
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.FitCenter
import com.bumptech.glide.load.resource.bitmap.GranularRoundedCorners
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.rooms.firebaseDatabase.data.PollInfoData
import com.rooms.firebaseDatabase.data.UserOption
import com.rooms.network.data.roomdetails.ItemType.ROOM_ENTRY
import com.rooms.network.data.roomdetails.RegistrationDetails
import com.rooms.network.data.roomhome.RoomsActivity
import com.rooms.ui.bottomSheetDialog.DateTimeUtil
import com.rooms.util.Analytics
import gg.turnip.streamer.utils.AuthUtils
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
import com.rooms.util.RoomPrefsUtil
import com.turnipstyle.UiUtil
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.chat.ui.widgets.PollSummaryMessageView
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.Prefs
import kotlinx.android.synthetic.main.fragment_chat_room_with_club_item.view.*
import kotlinx.android.synthetic.main.fragment_chat_room_without_club_item.view.*
import kotlinx.android.synthetic.main.fragment_room_list_all_room_item.view.*
import kotlinx.android.synthetic.main.fragment_room_list_all_room_item.view.event_price_container
import kotlinx.android.synthetic.main.fragment_room_list_all_room_item.view.event_prize_tv
import kotlinx.android.synthetic.main.fragment_room_list_all_room_item.view.event_time_container
import kotlinx.android.synthetic.main.fragment_room_list_all_room_item.view.event_time_tv
import kotlinx.android.synthetic.main.fragment_room_list_all_room_item.view.live
import kotlinx.android.synthetic.main.fragment_room_list_all_room_item.view.poll_tag
import kotlinx.android.synthetic.main.fragment_room_list_all_room_without_club_item.view.*
import kotlinx.android.synthetic.main.fragment_room_list_all_room_without_club_item.view.add_members
import kotlinx.android.synthetic.main.fragment_room_list_header_item.view.*
import kotlinx.android.synthetic.main.fragment_room_list_my_room_item.view.*
import kotlinx.android.synthetic.main.fragment_room_list_my_room_item.view.room_image
import kotlinx.android.synthetic.main.fragment_room_list_my_room_item.view.room_joined_indicator
import kotlinx.android.synthetic.main.fragment_room_list_my_room_item.view.room_member_count
import kotlinx.android.synthetic.main.fragment_room_list_my_room_item.view.room_name
import kotlinx.android.synthetic.main.item_home_poll_item.view.*
import kotlinx.android.synthetic.main.item_poll_view.view.*
import java.util.*

const val TAG = "RoomListViewHolder"

data class RoomSelected(
    val _id: String,
    val agoraChannel: String,
    val name: String,
    val thumbnail_url: String,
    val clubId: String?
)


class AudioRoomsWithClubViewHolder(
    itemView: View,
    val itemSelectedListener: (roomSelected: RoomSelected) -> Unit,
    val shareRoomIconSelectedListener: (roomName: String, inviteDynamicLink: String) -> Unit
) : RoomListBaseViewHolder(itemView) {
    override fun bind(data: Any?,position: Int,currentDestinationId: Int?) {

        val data = data as RoomsActivity
        sendAudioRoomCardImpressionEvent(itemView.context,data,position,currentDestinationId)

        Glide.with(itemView.context).load(data.thumbnailUrl)
            .transform(CenterCrop(), RoundedCorners(48))
            .error(
                Glide.with(itemView.context).load(R.drawable.ic_placeholder_room_club)
                    .transform(CenterCrop(), RoundedCorners(48))
            )
            .into(itemView.room_image)

        val roomName =
            data.name?.substring(0, 1)?.toUpperCase(Locale.ROOT) + data.name?.substring(1)

        itemView.room_name.text = roomName

        if (data.club != null) {
            itemView.findViewById<TextView>(R.id.club_name).text = data.club.name
//            Glide.with(itemView.context).load(data.club.thumbnailUrl)
//                .transform(CenterCrop(), RoundedCorners(20))
//                .into(itemView.findViewById<ImageView>(R.id.club_image))
        }
        if (data.memberCount ?: 0 > 0) {
            itemView.room_member_count.text =
                when (data.memberCount) {
                    1 -> if (data.room?.joined == true) "You are inside " else "1 person inside"
                    2 -> if (data.room?.joined == true) "You and ${data.memberCount - 1} other inside" else "${data.memberCount} people inside"
                    else -> if (data.room?.joined == true) "You and ${data.memberCount ?: 1 - 1} others inside" else "${data.memberCount} people inside"
                }
        } else {
            itemView.room_member_count.text = "No one's inside"
        }

        itemView.room_joined_indicator.visibility =
            if (data.room?.joined == true) View.VISIBLE else View.GONE
        if (data.details?.prizeMoney != null) {
            itemView.event_prize_tv.text = data.details.prizeMoney.toString()
            itemView.event_price_container.visibility = View.VISIBLE
        } else {
            itemView.event_price_container.visibility = View.GONE
        }
        if (data.details?.eventTime != null) {
            itemView.event_time_tv.text = DateTimeUtil.getFormattedDateTime(data.details.eventTime)
            itemView.event_time_container.visibility = View.VISIBLE
        } else {
            itemView.event_time_container.visibility = View.GONE
        }


        var roomEntryDetails: RegistrationDetails? =
            data.registrationDetails?.firstOrNull { it.type == ROOM_ENTRY.value }
        if (roomEntryDetails == null) {
            itemView.event_registration_container.visibility = View.GONE
        } else {
            roomEntryDetails.let {
                if (it.limitedInventory) {
                    itemView.room_member_count.text =
                        "${it.totalInventory - it.inventoryBought}/${it.totalInventory} slots left"
                }
                if (it.price > 0) {
                    itemView.event_registration_container.visibility = View.VISIBLE
                    itemView.registration_fee_tv.text =
                        itemView.context.resources.getString(
                            (R.string.entry_amount_text),
                            it.price.toInt()
                        )
                }
            }
        }
        itemView.setOnClickListener {
                sendAudioRoomCardClickEvent(itemView.context,data,position,currentDestinationId)
                itemSelectedListener(
                    RoomSelected(
                        data._id,
                        data.agoraChannel!!,
                        data.name!!,
                        data.thumbnailUrl ?: "",
                        data.club?._id ?: ""
                    )
                )
        }
        itemView.add_members.setOnClickListener {
            sendShareAudioRoomEvent(itemView.context,data,position,currentDestinationId)
            shareRoomIconSelectedListener(data.name!!, data.inviteDynamicLink!!)
        }
        itemView.live.visibility = if (data.watchParty == null) View.GONE else View.VISIBLE
        itemView.poll_tag.visibility =
            if (data.activePollList?.isEmpty() == true) View.GONE else View.VISIBLE
        if (data.details?.coverImageUrl != null) {
            itemView.cover_image.visibility = View.VISIBLE
            Glide.with(itemView.context).load(data.details.coverImageUrl)
                .transform(FitCenter(), GranularRoundedCorners(48f, 48f, 2f, 2f))
                .into(itemView.cover_image)
        } else {
            itemView.cover_image.visibility = View.GONE
        }
    }
}


class AudioRoomsWithoutClubViewHolder(
    itemView: View,
    val itemSelectedListener: (roomSelected: RoomSelected) -> Unit,
    val shareRoomIconSelectedListener: (roomName: String, inviteDynamicLink: String) -> Unit
) : RoomListBaseViewHolder(itemView) {
    override fun bind(data: Any?,position: Int,currentDestinationId: Int?) {
        val data = data as RoomsActivity
        sendAudioRoomCardImpressionEvent(itemView.context,data,position,currentDestinationId)

        Glide.with(itemView.context).load(data.thumbnailUrl)
            .transform(CenterCrop(), RoundedCorners(48))
            .error(
                Glide.with(itemView.context).load(R.drawable.ic_placeholder_room_club)
                    .transform(CenterCrop(), RoundedCorners(48))
            )
            .into(itemView.room_image)

        val roomName =
            data.name?.substring(0, 1)?.toUpperCase(Locale.ROOT) + data.name?.substring(1)

        itemView.room_name.text = roomName

        if (data.memberCount ?: 0 > 0) {
            itemView.room_member_count.text =
                when (data.memberCount) {
                    1 -> if (data.room?.joined == true) "You are inside " else "1 person inside"
                    2 -> if (data.room?.joined == true) "You and ${data.memberCount - 1} other inside" else "${data.memberCount} people inside"
                    else -> if (data.room?.joined == true) "You and ${data.memberCount?: 1 - 1} others inside" else "${data.memberCount} people inside"
                }
        } else {
            itemView.room_member_count.text = "No one's inside"
        }

        itemView.room_joined_indicator.visibility = if (data.room?.joined == true) View.VISIBLE else View.GONE
        if (data.details?.prizeMoney != null) {
            itemView.event_prize_tv.text = data.details.prizeMoney.toString()
            itemView.event_price_container.visibility = View.VISIBLE
        } else {
            itemView.event_price_container.visibility = View.GONE
        }
        if (data.details?.eventTime != null) {
            itemView.event_time_tv.text = DateTimeUtil.getFormattedDateTime(data.details.eventTime)
            itemView.event_time_container.visibility = View.VISIBLE
        } else {
            itemView.event_time_container.visibility = View.GONE
        }

        var roomEntryDetails: RegistrationDetails? =
            data.registrationDetails?.firstOrNull { it.type == ROOM_ENTRY.value }
        if (roomEntryDetails == null) {
            itemView.event_registration_container_without_club.visibility = View.GONE
        } else {
            roomEntryDetails.let {
                if (it.limitedInventory) {
                    itemView.room_member_count.text =
                        "${it.totalInventory - it.inventoryBought}/${it.totalInventory} slots left"
                }
                if (it.price > 0) {
                    itemView.event_registration_container_without_club.visibility = View.VISIBLE
                    itemView.registration_fee_tv_without_club.text =
                        itemView.context.resources.getString(
                            (R.string.entry_amount_text),
                            it.price.toInt()
                        )
                }
            }
        }

        itemView.setOnClickListener {
            sendAudioRoomCardClickEvent(itemView.context,data,position,currentDestinationId)
                itemSelectedListener(
                    RoomSelected(
                        data._id,
                        data.agoraChannel!!,
                        data.name!!,
                        data.thumbnailUrl ?: "",
                        data.club?._id ?: ""
                    )
                )
        }
        itemView.add_members.setOnClickListener {
            sendShareAudioRoomEvent(itemView.context,data,position,currentDestinationId)

            shareRoomIconSelectedListener(data.name!!, data.inviteDynamicLink!!)
        }

        if (data.details?.coverImageUrl != null) {
            itemView.iv_cover_image.visibility = View.VISIBLE
            Glide.with(itemView.context).load(data.details?.coverImageUrl)
                .transform(FitCenter(), GranularRoundedCorners(48f, 48f, 2f, 2f))
                .into(itemView.iv_cover_image)
        } else {

            itemView.iv_cover_image.visibility = View.GONE
        }

    }

}


class ChatRoomsWithClubViewHolder(
    itemView: View,
    val itemSelectedListener: (roomSelected: RoomSelected) -> Unit,
    val shareRoomIconSelectedListener: (roomName: String, inviteDynamicLink: String) -> Unit
) : RoomListBaseViewHolder(itemView) {
    override fun bind(data: Any?,position: Int,currentDestinationId: Int?) {
        val data = data as RoomsActivity

        sendChatRoomCardImpressionEvent(itemView.context,data,position,currentDestinationId)

        Glide.with(itemView.context).load(data.thumbnailUrl)
            .transform(CenterCrop(), RoundedCorners(48))
            .error(
                Glide.with(itemView.context).load(R.drawable.ic_placeholder_room_club)
                    .transform(CenterCrop(), RoundedCorners(48))
            )
            .into(itemView.room_image)

        val roomName =
            data.name?.substring(0, 1)?.toUpperCase(Locale.ROOT) + data.name?.substring(1)

        itemView.room_name.text = roomName

        if (data.club != null) {
            itemView.findViewById<TextView>(R.id.club_name).text = data.club.name
//            Glide.with(itemView.context).load(data.club.thumbnailUrl)
//                .transform(CenterCrop(), RoundedCorners(20))
//                .into(itemView.findViewById<ImageView>(R.id.club_image))
        }

        itemView.room_member_count.text =
            if (data.unReadChatCount ?: 0 > 0) "${data.unReadChatCount} unread messages" else null

        itemView.setOnClickListener {
            sendChatRoomCardClickEvent(itemView.context,data,position,currentDestinationId)

                itemSelectedListener(
                    RoomSelected(
                        data._id,
                        data.agoraChannel!!,
                        data.name!!,
                        data.thumbnailUrl ?: "",
                        data.club?._id ?: ""
                    )
                )
        }
        itemView.add_members.setOnClickListener {
            sendShareChatRoomEvent(itemView.context,data,position,currentDestinationId)
            shareRoomIconSelectedListener(data.name!!, data.inviteDynamicLink!!)
        }
        itemView.poll_tag.visibility =
            if (data.activePollList?.isEmpty() == true) View.GONE else View.VISIBLE

        if (data.details?.coverImageUrl != null) {
            itemView.cover_image_chat_room.visibility = View.VISIBLE
            Glide.with(itemView.context).load(data.details.coverImageUrl)
                .transform(FitCenter(), GranularRoundedCorners(48f, 48f, 2f, 2f))
                .into(itemView.cover_image_chat_room)
        } else {
            itemView.cover_image_chat_room.visibility = View.GONE

        }
    }
}


class RoomPollItemViewHolder(
    val context: Context, val itemView: View,
    val pollListener: PollSelectionListener?,
    val itemSelectedListener: (roomSelected: RoomSelected) -> Unit,
    val shareRoomIconSelectedListener: (roomName: String, inviteDynamicLink: String) -> Unit
) : RoomListBaseViewHolder(itemView) {

    private var response: UserOption? = null
    private var pollInfoData: PollInfoData? = null


override fun bind(data: Any?, cardPosition: Int, currentDestinationId: Int?) {
        response = null

        if (data is RoomsActivity) {

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, dpToPixel(16, context), 0, 0)
            }

            itemView.share_room.setOnClickListener {
                shareRoomIconSelectedListener(data.room!!.name!!, data.room.inviteDynamicLink!!)

                pollInfoData?.let {
                    AnalyticsApiImpl.trackOnFirebase(context, TRACK_POLL_CARD_SHARE, listOf(
                        Property(PROPERTY_CLUB_ID, it.club),
                        Property(PROPERTY_ROOM_ID, it.room),
                        Property(PROPERTY_STATE,if (RoomPrefsUtil.getUserId().isEmpty()) PROPERTY_VALUE_SIGNED_OUT else PROPERTY_VALUE_SIGNED_IN),
                        Property(PROPERTY_POLL_ID,it._id),
                        Property(PROPERTY_VOTED_STATUS, if (response?.option == "") PROPERTY_VALUE_NOT_VOTED else PROPERTY_VALUE_VOTED),
                        Property(PROPERTY_POSITION,cardPosition.toString())
                        )
                    )
                }

            }

            itemView.live.visibility = if (data.watchParty == null) View.GONE else View.VISIBLE

            Glide.with(itemView.context).load(data.room?.thumbnailUrl)
                .transform(CenterCrop(), RoundedCorners(48))
                .error(
                    Glide.with(itemView.context).load(R.drawable.ic_placeholder_room_club)
                        .transform(CenterCrop(), RoundedCorners(48))
                )
                .into(itemView.room_image)

            val roomName =
                data.room?.name?.substring(0, 1)
                    ?.toUpperCase(Locale.ROOT) + data.room?.name?.substring(1)

            itemView.room_name.text = roomName

            if (data.club != null) {
                itemView.findViewById<TextView>(R.id.club_name).text = data.club.name
            }

            itemView.setOnClickListener {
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
                pollInfoData?.let {
                    AnalyticsApiImpl.trackOnFirebase(context, TRACK_POLL_CARD_CLICK, listOf(
                        Property(PROPERTY_CLUB_ID, it.club),
                        Property(PROPERTY_ROOM_ID, it.room),
                        Property(PROPERTY_STATE,if (RoomPrefsUtil.getUserId().isEmpty()) PROPERTY_VALUE_SIGNED_OUT else PROPERTY_VALUE_SIGNED_IN),
                        Property(PROPERTY_POLL_ID,it._id),
                        Property(PROPERTY_VOTED_STATUS, if (response?.option == "") PROPERTY_VALUE_NOT_VOTED else PROPERTY_VALUE_VOTED),
                        Property(PROPERTY_POSITION,cardPosition.toString())
                    )
                    )
                }
            }

            itemView.layoutParams = params

            TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
                ?.getPollResponseForUser(
                    data._id ?: "", data.club?._id ?: "",
                    data.room?._id ?: "",
                    Prefs.getString(Constants.USER_ID)
                ) { result ->
                    try {
                        result.result?.getValue(UserOption::class.java)?.let { info ->
                            response = info
                            pollInfoData?.let {
                                drawUI(it, cardPosition)
                            }
                        }
                    } catch (e: java.lang.Exception) {
                        Log.e(PollSummaryMessageView.TAG, "populateSelectedResponseForPollId: ", e)
                    }
                }

            TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)?.getPollDetails(
                data._id ?: "", data.club?._id ?: "",
                data.room?._id ?: ""
            ) { pollData ->
                try {
                    pollData.result?.getValue(PollInfoData::class.java)?.let { info ->
                        pollInfoData = info
                        drawUI(info,cardPosition)
                    }
                } catch (e: java.lang.Exception) {
                    Log.e(TAG, "populateSelectedResponseForPollId: ", e)
                }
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

//        if (isAdmin) {
//            itemView.poll_actions.visibility = View.VISIBLE
//            val actionsView = itemView.actions_container
//            itemView.poll_actions.setOnClickListener {
//                actionsView.visibility = View.VISIBLE
//            }
//
//            actionsView.setOnClickListener {
//                actionsView.visibility = View.GONE
//            }
//            itemView.see_responses.setOnClickListener {
//                pollListener.seeResponses(data._id)
//                actionsView.visibility = View.GONE
//            }
//            if (data.state != PollState.ENDED.state) {
//                itemView.end_poll.visibility = View.VISIBLE
//                itemView.end_poll.setOnClickListener {
//                    pollListener.endPoll(data._id)
//                    actionsView.visibility = View.GONE
//                }
//            } else {
//                itemView.end_poll.visibility = View.GONE
//            }
//
//
//            itemView.delete_poll.setOnClickListener {
//                pollListener.deletePoll(data._id)
//                actionsView.visibility = View.GONE
//            }
//        }

        if (response?.option.isNullOrEmpty()) {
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
                    if (RoomPrefsUtil.getUserId()
                            .isEmpty()
                    ) PROPERTY_VALUE_SIGNED_OUT else PROPERTY_VALUE_SIGNED_IN
                ),
                Property(
                    PROPERTY_VOTED_STATUS,
                    if (response?.option == "") PROPERTY_VALUE_NOT_VOTED else PROPERTY_VALUE_VOTED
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
            setMargins(0, 8, 0, 8)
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
            setMargins(0, 8, 0, 8)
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

            if (response?.option == it.value._id) {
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
            Property(PROPERTY_STATE,if (RoomPrefsUtil.getUserId().isEmpty()) PROPERTY_VALUE_SIGNED_OUT else PROPERTY_VALUE_SIGNED_IN),
            Property(PROPERTY_POLL_ID,data._id),
            Property(PROPERTY_INDEX,index.toString()),
            Property(PROPERTY_POSITION,cardPosition.toString())
        ) )
    }

}

class ChatRoomsWithoutClubViewHolder(
    itemView: View,
    val itemSelectedListener: (roomSelected: RoomSelected) -> Unit,
    val shareRoomIconSelectedListener: (roomName: String, inviteDynamicLink: String) -> Unit
) : RoomListBaseViewHolder(itemView) {
    override fun bind(data: Any?,position: Int,currentDestinationId: Int?) {
        val data = data as RoomsActivity
        sendChatRoomCardImpressionEvent(itemView.context,data,position,currentDestinationId)


        Glide.with(itemView.context).load(data.thumbnailUrl)
            .transform(CenterCrop(), RoundedCorners(48))
            .error(
                Glide.with(itemView.context).load(R.drawable.ic_placeholder_room_club)
                    .transform(CenterCrop(), RoundedCorners(48))
            )
            .into(itemView.room_image)

        val roomName =
            data.name?.substring(0, 1)?.toUpperCase(Locale.ROOT) + data.name?.substring(1)

        itemView.room_name.text = roomName

        itemView.room_member_count.text =
            if (data.unReadChatCount ?: 0 > 0) "${data.unReadChatCount} unread messages" else null

//        if (data.details?.prizeMoney != null) {
//            itemView.event_prize_tv.text = data.details.prizeMoney.toString()
//            itemView.event_price_container.visibility = View.VISIBLE
//        } else {
//            itemView.event_price_container.visibility = View.GONE
//        }
//        if (data.details?.eventTime != null) {
//            itemView.event_time_tv.text = DateTimeUtil.getFormattedDateTime(data.details.eventTime)
//            itemView.event_time_container.visibility = View.VISIBLE
//        } else {
//            itemView.event_time_container.visibility = View.GONE
//        }

//        var roomEntryDetails : RegistrationDetails? = data.registrationDetails?.firstOrNull { it.type == ROOM_ENTRY.value }
//        if (roomEntryDetails == null) {
//            itemView.event_registration_container.visibility = View.GONE
//        } else {
//            roomEntryDetails.let {
//                if (it.limitedInventory) {
//                    itemView.room_member_count.text = "${it.totalInventory - it.inventoryBought}/${it.totalInventory} slots left"
//                }
//                if (it.price > 0) {
//                    itemView.event_registration_container.visibility = View.VISIBLE
//                    itemView.registration_fee_tv.text =
//                        itemView.context.resources.getString((R.string.entry_amount_text), it.price.toInt())
//                }
//            }
//        }

        itemView.setOnClickListener {

            sendChatRoomCardClickEvent(itemView.context,data,position,currentDestinationId)

                itemSelectedListener(
                    RoomSelected(
                        data._id,
                        data.agoraChannel!!,
                        data.name!!,
                        data.thumbnailUrl ?: "",
                        data.club?._id ?: ""
                    )
                )

        }
        itemView.add_members.setOnClickListener {
            sendShareChatRoomEvent(itemView.context,data,position,currentDestinationId)

            shareRoomIconSelectedListener(data.name!!, data.inviteDynamicLink!!)
        }

        if (data.details?.coverImageUrl != null) {
            itemView.iv_cover_image_chat_room.visibility = View.VISIBLE
            Glide.with(itemView.context).load(data.details.coverImageUrl)
                .transform(FitCenter(), GranularRoundedCorners(48f, 48f, 2f, 2f))
                .into(itemView.iv_cover_image_chat_room)
        } else {
            itemView.iv_cover_image_chat_room.visibility = View.GONE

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



fun sendAudioRoomCardClickEvent(context: Context, data: RoomsActivity?, position: Int, currentDestinationId: Int?){
    when(currentDestinationId){
        R.id.roomsListFragment->{
            val properties = listOf(
                Property("club_id", data?.club?._id ?: ""),
                Property("room_id", data?._id?:""),
                Property("position", position.toString()?:"0"),
                Property("state", if( AuthUtils.isUserTokenPresent()) "signed_in" else "signed_out")
                )
            AnalyticsApiImpl.trackOnFirebase(context, Analytics.TA_CLICK_AUDIO_ROOM_CARD_HOME, properties)
        }

    R.id.clubDetailsFragment->{
        val properties = listOf(
            Property("club_id", data?.club?._id ?: ""),
            Property("room_id", data?._id?:""),
            Property("position", position.toString()?:"0"),
            Property("state", if( AuthUtils.isUserTokenPresent()) "signed_in" else "signed_out")
        )
        AnalyticsApiImpl.trackOnFirebase(context, Analytics.TA_CLICK_AUDIO_ROOM_CARD_CLUB, properties)
    }
    }
}


fun sendAudioRoomCardImpressionEvent(context: Context, data: RoomsActivity?,position: Int, currentDestinationId: Int?){
    when(currentDestinationId){
        R.id.roomsListFragment->{
            val properties = listOf(
                Property("club_id", data?.club?._id ?: ""),
                Property("room_id", data?._id?:""),
                Property("position", position.toString()),
                Property("state", if( AuthUtils.isUserTokenPresent()) "signed_in" else "signed_out")
            )
            AnalyticsApiImpl.trackOnFirebase(context, Analytics.TA_VIEW_AUDIO_ROOM_CARD_HOME, properties)
        }

        R.id.clubDetailsFragment->{
            val properties = listOf(
                Property("club_id", data?.club?._id ?: ""),
                Property("room_id", data?._id?:""),
                Property("position", position.toString()),
                Property("state", if( AuthUtils.isUserTokenPresent()) "signed_in" else "signed_out")
            )
            AnalyticsApiImpl.trackOnFirebase(context, Analytics.TA_VIEW_AUDIO_ROOM_CARD_CLUB, properties)
        }

    }
}

fun sendShareAudioRoomEvent(context: Context, data: RoomsActivity?,position: Int, currentDestinationId: Int?){
    when(currentDestinationId){
        R.id.roomsListFragment->{
            val properties = listOf<Property>(
                Property("club_id", data?.club?._id ?: ""),
                Property("room_id", data?._id?:""),
                Property("position", position.toString()?:"0"),
                Property("state", if( AuthUtils.isUserTokenPresent()) "signed_in" else "signed_out")
            )
            AnalyticsApiImpl.trackOnFirebase(context, Analytics.TA_SHARE_AUDIO_ROOM_CARD_HOME, properties)
        }

        R.id.clubDetailsFragment->{
            val properties = listOf<Property>(
                Property("club_id", data?.club?._id ?: ""),
                Property("room_id", data?._id?:""),
                Property("position", position.toString()?:"0"),
                Property("state", if( AuthUtils.isUserTokenPresent()) "signed_in" else "signed_out")
            )
            AnalyticsApiImpl.trackOnFirebase(context, Analytics.TA_SHARE_AUDIO_ROOM_CARD_CLUB, properties)
        }

    }
}

fun sendChatRoomCardClickEvent(context: Context, data: RoomsActivity?,position: Int, currentDestinationId: Int?){
    when(currentDestinationId){
        R.id.roomsListFragment->{
            val properties = listOf<Property>(
                Property("club_id", data?.club?._id ?: ""),
                Property("room_id", data?._id?:""),
                Property("position", position.toString()?:"0"),
                Property("state", if( AuthUtils.isUserTokenPresent()) "signed_in" else "signed_out")
            )
            AnalyticsApiImpl.trackOnFirebase(context, Analytics.TA_CLICK_CHAT_ROOM_CARD_HOME, properties)
        }

        R.id.clubDetailsFragment->{
            val properties = listOf<Property>(
                Property("club_id", data?.club?._id ?: ""),
                Property("room_id", data?._id?:""),
                Property("position", position.toString()?:"0"),
                Property("state", if( AuthUtils.isUserTokenPresent()) "signed_in" else "signed_out")
            )
            AnalyticsApiImpl.trackOnFirebase(context, Analytics.TA_CLICK_CHAT_ROOM_CARD_CLUB, properties)
        }

    }
}

fun sendChatRoomCardImpressionEvent(context: Context, data: RoomsActivity?,position: Int, currentDestinationId: Int?){
    when(currentDestinationId){
        R.id.roomsListFragment->{
            val properties = listOf<Property>(
                Property("club_id", data?.club?._id ?: ""),
                Property("room_id", data?._id?:""),
                Property("position", position.toString()?:"0"),
                Property("state", if( AuthUtils.isUserTokenPresent()) "signed_in" else "signed_out")
            )
            AnalyticsApiImpl.trackOnFirebase(context, Analytics.TA_VIEW_CHAT_ROOM_CARD_HOME, properties)
        }

        R.id.clubDetailsFragment->{
            val properties = listOf<Property>(
                Property("club_id", data?.club?._id ?: ""),
                Property("room_id", data?._id?:""),
                Property("position", position.toString()?:"0"),
                Property("state", if( AuthUtils.isUserTokenPresent()) "signed_in" else "signed_out")
            )
            AnalyticsApiImpl.trackOnFirebase(context, Analytics.TA_VIEW_CHAT_ROOM_CARD_CLUB, properties)
        }

    }

}

fun sendShareChatRoomEvent(context: Context, data: RoomsActivity?,position: Int, currentDestinationId: Int?){
    when(currentDestinationId){
        R.id.roomsListFragment->{
            val properties = listOf<Property>(
                Property("club_id", data?.club?._id ?: ""),
                Property("room_id", data?._id?:""),
                Property("position", position.toString()?:"0"),
                Property("state", if( AuthUtils.isUserTokenPresent()) "signed_in" else "signed_out")
            )
            AnalyticsApiImpl.trackOnFirebase(context, Analytics.TA_SHARE_CHAT_ROOM_CARD_HOME, properties)
        }

        R.id.clubDetailsFragment->{
            val properties = listOf<Property>(
                Property("club_id", data?.club?._id ?: ""),
                Property("room_id", data?._id?:""),
                Property("position", position.toString()?:"0"),
                Property("state", if( AuthUtils.isUserTokenPresent()) "signed_in" else "signed_out")
            )
            AnalyticsApiImpl.trackOnFirebase(context, Analytics.TA_SHARE_CHAT_ROOM_CARD_CLUB, properties)
        }

    }

}


