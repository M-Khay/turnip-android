package com.rooms.ui.main

import android.content.Context
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.bumptech.glide.load.resource.bitmap.GranularRoundedCorners
import com.example.rooms_ui.R
import com.rooms.network.data.roomdetails.ItemType
import com.rooms.network.data.roomdetails.RegistrationDetails
import com.rooms.network.data.roomdetails.RoomDetails
import com.rooms.network.data.roomdetails.RoomState
import com.rooms.network.data.roomdetails.WatchParty
import com.rooms.network.data.roomhome.RoomShortInfo
import com.rooms.util.Analytics
import com.rooms.util.DateTimeUtil
import com.turnipstyle.UiUtil
import com.turnipstyle.UiUtil.DateFormats.MILLISECONDS_FORMAT
import com.turnipstyle.UiUtil.DateFormats.MONTH_DATE
import com.turnipstyle.UiUtil.getPresentationStringForCount
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.auth.util.AuthUtils
import java.util.Locale

abstract class RoomListBaseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    abstract fun bind(data: Any?, position: Int, currentDestinationId: Int?)

    fun loadThumbnail(url: String?) {
        Glide.with(itemView.context).load(url)
            .transform(CircleCrop())
            .error(
                Glide.with(itemView.context).load(R.drawable.ic_placeholder_room_club)
                    .transform(CircleCrop())
            )
            .into(itemView.findViewById(R.id.room_image))
    }

    fun updateRoomName(name: String?) {
        val roomName = name?.substring(0, 1)?.toUpperCase(Locale.ROOT) + name?.substring(1)
        itemView.findViewById<TextView>(R.id.room_name).text = roomName
    }

    fun updateClubName(clubName: String?) {
        itemView.findViewById<TextView>(R.id.club_name).text = clubName
    }

    fun updateMemberJoinedText(memberCount: Int?, joined: Boolean?, isEnded: Boolean) {
        when {
            memberCount ?: 0 > 0 -> {
                itemView.findViewById<TextView>(R.id.room_member_count).text =
                    when (memberCount) {
                        1 -> if (joined == true) "You are inside " else "1 person inside"
                        2 -> if (joined == true) "You and ${memberCount - 1} other inside" else "${memberCount} inside"
                        else -> if (joined == true) "You and ${memberCount ?: 1 - 1} others inside" else "${memberCount} inside"
                    }
            }
            isEnded.not() -> {
                itemView.findViewById<TextView>(R.id.room_member_count).text = "No one's inside"
            }
            else -> {
                itemView.findViewById<TextView>(R.id.room_member_count).visibility = View.GONE
            }
        }
        itemView.findViewById<TextView>(R.id.room_joined_indicator).visibility = if (joined == true) View.VISIBLE else View.GONE
    }

    fun updateMemberCountText(unReadChatCount: Int?) {
        itemView.findViewById<TextView>(R.id.room_member_count).text =
            if (unReadChatCount ?: 0 > 0) "$unReadChatCount unread messages" else null
    }

    fun updateEventDetailsView(
        details: RoomDetails?
    ) {
        if (details?.prizeMoney != null) {
            itemView.findViewById<TextView>(R.id.event_prize_tv).text = details.prizeMoney.toString()
            itemView.findViewById<TextView>(R.id.event_price_container).visibility = View.VISIBLE
        } else {
            itemView.findViewById<TextView>(R.id.event_price_container).visibility = View.GONE
        }
        if (details?.eventTime != null) {
            itemView.findViewById<TextView>(R.id.event_time_tv).text =
                DateTimeUtil.getFormattedDateTimeAsDateAndTime(details.eventTime)
            itemView.findViewById<TextView>(R.id.event_time_container).visibility = View.VISIBLE
        } else {
            itemView.findViewById<TextView>(R.id.event_time_container).visibility = View.GONE
        }

    }

    fun updateViewForStatus(status: String?, endedAt: String?, context: Context) {
        if (status == RoomState.ENDED.value) {
            itemView.findViewById<View>(R.id.live_tag).visibility = View.GONE
            val endedTV = itemView.findViewById<TextView>(R.id.ended_date_tv)
            endedTV.visibility = View.VISIBLE
            endedAt?.let {
                val date = UiUtil.changeUTCDateFormat(it, MILLISECONDS_FORMAT, MONTH_DATE)
                endedTV.text = context.getString(R.string.ended_at,date)
            }
        } else {
            itemView.findViewById<View>(R.id.live_tag).visibility = View.VISIBLE
            itemView.findViewById<View>(R.id.ended_date_tv).visibility = View.GONE
        }
    }

    fun updateVisitsCounterForEnded(context: Context,peakCount : Int? = null,status : String?) {
        val visitsTV = itemView.findViewById<TextView>(R.id.visits_count)
        if (peakCount != null) {
            visitsTV.text = context.getString(R.string.x_visits,getPresentationStringForCount(peakCount))
            visitsTV.visibility = View.VISIBLE
        } else {
            visitsTV.visibility = View.GONE
        }
        if (status == RoomState.ENDED.value) {
            val dotsTV = itemView.findViewById<TextView>(R.id.dot)
            dotsTV.visibility = View.GONE
            visitsTV.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_eyes,0,0,0)
        }
    }

    fun updateRoomCoverImageAudioRoom(coverImageUrl: String?) {
        val imageView = itemView.findViewById<ImageView>(R.id.cover_image)
        if (coverImageUrl != null) {
            imageView.visibility = View.VISIBLE
            Glide.with(itemView.context).load(coverImageUrl)
                .transform(CenterCrop(), GranularRoundedCorners(48f, 48f, 2f, 2f))
                .into(imageView)
        } else {
            imageView.visibility = View.GONE
        }

    }

    fun updateRoomCoverImageChatRoom(coverImageUrl: String?) {
        val imageView = itemView.findViewById<ImageView>(R.id.cover_image_chat_room)
        if (coverImageUrl != null ) {
            imageView.visibility = View.VISIBLE
            Glide.with(itemView.context).load(coverImageUrl)
                .transform(CenterCrop(), GranularRoundedCorners(48f, 48f, 2f, 2f))
                .into(imageView)
        } else {
            imageView.visibility = View.GONE
        }

    }

    fun updateRegistrationDetails(registrationDetails: MutableList<RegistrationDetails>?) {
        val roomEntryDetails: RegistrationDetails? =
            registrationDetails?.firstOrNull { it.type == ItemType.ROOM_ENTRY.value }
        if (roomEntryDetails == null) {
            itemView.findViewById<View>(R.id.event_registration_container).visibility = View.GONE
        } else {
            roomEntryDetails.let {
                if (it.limitedInventory) {
                    itemView.findViewById<TextView>(R.id.room_member_count).text =
                        "${it.totalInventory - it.inventoryBought}/${it.totalInventory} slots left"
                }
                if (it.price > 0) {
                    itemView.findViewById<View>(R.id.event_registration_container).visibility = View.VISIBLE
                    itemView.findViewById<TextView>(R.id.registration_fee_tv).text =
                        itemView.context.resources.getString(
                            (R.string.entry_amount_text),
                            it.price.toInt()
                        )
                }
            }
        }
    }

    fun updateRegistrationDetailsWithoutClub(registrationDetails: MutableList<RegistrationDetails>?) {
        var roomEntryDetails: RegistrationDetails? =
            registrationDetails?.firstOrNull { it.type == ItemType.ROOM_ENTRY.value }
        if (roomEntryDetails == null) {
            itemView.findViewById<View>(R.id.event_registration_container_without_club).visibility = View.GONE
        } else {
            roomEntryDetails.let {
                if (it.limitedInventory) {
                    itemView.findViewById<TextView>(R.id.room_member_count).text =
                        "${it.totalInventory - it.inventoryBought}/${it.totalInventory} slots left"
                }
                if (it.price > 0) {
                    itemView.findViewById<View>(R.id.event_registration_container_without_club).visibility = View.VISIBLE
                    itemView.findViewById<TextView>(R.id.registration_fee_tv_without_club).text =
                        itemView.context.resources.getString(
                            (R.string.entry_amount_text),
                            it.price.toInt()
                        )
                }
            }
        }
    }

    fun setUpOnClickListener(
        itemSelectedListener: (roomSelected: RoomSelected) -> Unit,
        roomShortInfo: RoomShortInfo,
        clubId: String?,
        currentDestinationId: Int?,
        shareRoomIconSelectedListener: (roomName: String, inviteDynamicLink: String) -> Unit
    ) {
        itemView.setOnClickListener {
            sendAudioRoomCardClickEvent(
                itemView.context,
                roomShortInfo,
                position,
                currentDestinationId,
                clubId
            )
            itemSelectedListener(
                RoomSelected(
                    roomShortInfo._id,
                    roomShortInfo.agoraChannel!!,
                    roomShortInfo.name!!,
                    roomShortInfo.thumbnailUrl ?: "",
                    clubId ?: ""
                )
            )
        }
        itemView.findViewById<View>(R.id.add_members).setOnClickListener {
            sendShareAudioRoomEvent(
                itemView.context,
                roomShortInfo,
                position,
                currentDestinationId,
                clubId
            )
            shareRoomIconSelectedListener(roomShortInfo.name!!, roomShortInfo.inviteDynamicLink!!)
        }
    }

    fun setUpOnClickListenerChat(
        itemSelectedListener: (roomSelected: RoomSelected) -> Unit,
        roomShortInfo: RoomShortInfo,
        clubId: String?,
        currentDestinationId: Int?,
        shareRoomIconSelectedListener: (roomName: String, inviteDynamicLink: String) -> Unit
    ) {

        itemView.setOnClickListener {
            sendChatRoomCardClickEvent(
                itemView.context,
                roomShortInfo,
                position,
                currentDestinationId,
                clubId
            )
            itemSelectedListener(
                RoomSelected(
                    roomShortInfo._id,
                    roomShortInfo.agoraChannel!!,
                    roomShortInfo.name!!,
                    roomShortInfo.thumbnailUrl ?: "",
                    clubId ?: ""
                )
            )
        }
        itemView.findViewById<View>(R.id.add_members).setOnClickListener {
            sendShareChatRoomEvent(
                itemView.context,
                roomShortInfo,
                position,
                currentDestinationId,
                clubId
            )
            shareRoomIconSelectedListener(roomShortInfo.name!!, roomShortInfo.inviteDynamicLink!!)
        }
    }

    fun updateCardTags(watchParty: WatchParty?, activePollList: List<String>?) {
        itemView.findViewById<View>(R.id.live).visibility = if (watchParty == null) View.GONE else View.VISIBLE
        itemView.findViewById<View>(R.id.poll_tag).visibility =
            if (activePollList?.isEmpty() == true) View.GONE else View.VISIBLE
    }

    fun sendAudioRoomCardClickEvent(
        context: Context,
        data: RoomShortInfo,
        position: Int,
        currentDestinationId: Int?,
        clubId: String?
    ) {
        when (currentDestinationId) {
            R.id.roomsListFragment -> {
                val properties = listOf(
                    Property("club_id", clubId ?: ""),
                    Property("room_id", data._id),
                    Property("position", position.toString()),
                    Property(
                        "state",
                        if (AuthUtils.isUserTokenPresent()) "signed_in" else "signed_out"
                    )
                )
                AnalyticsApiImpl.trackOnFirebase(
                    context,
                    Analytics.TA_CLICK_AUDIO_ROOM_CARD_HOME,
                    properties
                )
            }

            R.id.clubDetailsFragment -> {
                val properties = listOf(
                    Property("club_id", clubId ?: ""),
                    Property("room_id", data._id),
                    Property("position", position.toString()),
                    Property(
                        "state",
                        if (AuthUtils.isUserTokenPresent()) "signed_in" else "signed_out"
                    )
                )
                AnalyticsApiImpl.trackOnFirebase(
                    context,
                    Analytics.TA_CLICK_AUDIO_ROOM_CARD_CLUB,
                    properties
                )
            }
        }
    }

    fun sendChatRoomCardClickEvent(
        context: Context,
        data: RoomShortInfo,
        position: Int,
        currentDestinationId: Int?,
        clubId: String?
    ) {
        when (currentDestinationId) {
            R.id.roomsListFragment -> {
                val properties = listOf<Property>(
                    Property("club_id", clubId ?: ""),
                    Property("room_id", data._id),
                    Property("position", position.toString()),
                    Property(
                        "state",
                        if (AuthUtils.isUserTokenPresent()) "signed_in" else "signed_out"
                    )
                )
                AnalyticsApiImpl.trackOnFirebase(
                    context,
                    Analytics.TA_CLICK_CHAT_ROOM_CARD_HOME,
                    properties
                )
            }

            R.id.clubDetailsFragment -> {
                val properties = listOf<Property>(
                    Property("club_id", clubId ?: ""),
                    Property("room_id", data._id),
                    Property("position", position.toString()),
                    Property(
                        "state",
                        if (AuthUtils.isUserTokenPresent()) "signed_in" else "signed_out"
                    )
                )
                AnalyticsApiImpl.trackOnFirebase(
                    context,
                    Analytics.TA_CLICK_CHAT_ROOM_CARD_CLUB,
                    properties
                )
            }

        }
    }

    fun sendChatRoomCardImpressionEvent(
        context: Context,
        data: RoomShortInfo?,
        position: Int,
        currentDestinationId: Int?,
        clubId: String?
    ) {
        when (currentDestinationId) {
            R.id.roomsListFragment -> {
                val properties = listOf(
                    Property("club_id", clubId ?: ""),
                    Property("room_id", data?._id ?: ""),
                    Property("position", position.toString()),
                    Property(
                        "state",
                        if (AuthUtils.isUserTokenPresent()) "signed_in" else "signed_out"
                    )
                )
                AnalyticsApiImpl.trackOnFirebase(
                    context,
                    Analytics.TA_VIEW_CHAT_ROOM_CARD_HOME,
                    properties
                )
            }

            R.id.clubDetailsFragment -> {
                val properties = listOf(
                    Property("club_id", clubId ?: ""),
                    Property("room_id", data?._id ?: ""),
                    Property("position", position.toString()),
                    Property(
                        "state",
                        if (AuthUtils.isUserTokenPresent()) "signed_in" else "signed_out"
                    )
                )
                AnalyticsApiImpl.trackOnFirebase(
                    context,
                    Analytics.TA_VIEW_CHAT_ROOM_CARD_CLUB,
                    properties
                )
            }

        }

    }

    fun sendShareChatRoomEvent(
        context: Context,
        data: RoomShortInfo,
        position: Int,
        currentDestinationId: Int?,
        clubId: String?
    ) {
        when (currentDestinationId) {
            R.id.roomsListFragment -> {
                val properties = listOf(
                    Property("club_id", clubId ?: ""),
                    Property("room_id", data._id),
                    Property("position", position.toString()),
                    Property(
                        "state", if (AuthUtils.isUserTokenPresent()) "signed_in" else "signed_out"
                    )
                )
                AnalyticsApiImpl.trackOnFirebase(
                    context,
                    Analytics.TA_SHARE_CHAT_ROOM_CARD_HOME,
                    properties
                )
            }

            R.id.clubDetailsFragment -> {
                val properties = listOf(
                    Property("club_id", clubId ?: ""),
                    Property("room_id", data._id),
                    Property("position", position.toString()),
                    Property(
                        "state",
                        if (AuthUtils.isUserTokenPresent()) "signed_in" else "signed_out"
                    )
                )
                AnalyticsApiImpl.trackOnFirebase(
                    context,
                    Analytics.TA_SHARE_CHAT_ROOM_CARD_CLUB,
                    properties
                )
            }

        }
    }


    fun sendAudioRoomCardImpressionEvent(
        context: Context,
        data: RoomShortInfo?,
        position: Int,
        currentDestinationId: Int?,
        clubId: String?
    ) {
        when (currentDestinationId) {
            R.id.roomsListFragment -> {
                val properties = listOf(
                    Property("club_id", clubId ?: ""),
                    Property("room_id", data?._id ?: ""),
                    Property("position", position.toString()),
                    Property(
                        "state",
                        if (AuthUtils.isUserTokenPresent()) "signed_in" else "signed_out"
                    )
                )
                AnalyticsApiImpl.trackOnFirebase(
                    context,
                    Analytics.TA_VIEW_AUDIO_ROOM_CARD_HOME,
                    properties
                )
            }

            R.id.clubDetailsFragment -> {
                val properties = listOf(
                    Property("club_id", clubId ?: ""),
                    Property("room_id", data?._id ?: ""),
                    Property("position", position.toString()),
                    Property(
                        "state",
                        if (AuthUtils.isUserTokenPresent()) "signed_in" else "signed_out"
                    )
                )
                AnalyticsApiImpl.trackOnFirebase(
                    context,
                    Analytics.TA_VIEW_AUDIO_ROOM_CARD_CLUB,
                    properties
                )
            }

        }
    }

    fun sendShareAudioRoomEvent(
        context: Context,
        data: RoomShortInfo,
        position: Int,
        currentDestinationId: Int?,
        clubId: String?
    ) {
        when (currentDestinationId) {
            R.id.roomsListFragment -> {
                val properties = listOf(
                    Property("club_id", clubId ?: ""),
                    Property("room_id", data._id),
                    Property("position", position.toString()),
                    Property(
                        "state",
                        if (AuthUtils.isUserTokenPresent()) "signed_in" else "signed_out"
                    )
                )
                AnalyticsApiImpl.trackOnFirebase(
                    context,
                    Analytics.TA_SHARE_AUDIO_ROOM_CARD_HOME,
                    properties
                )
            }

            R.id.clubDetailsFragment -> {
                val properties = listOf(
                    Property("club_id", clubId ?: ""),
                    Property("room_id", data._id),
                    Property("position", position.toString()),
                    Property(
                        "state",
                        if (AuthUtils.isUserTokenPresent()) "signed_in" else "signed_out"
                    )
                )
                AnalyticsApiImpl.trackOnFirebase(
                    context,
                    Analytics.TA_SHARE_AUDIO_ROOM_CARD_CLUB,
                    properties
                )
            }

        }

    }

}
