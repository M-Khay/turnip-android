package com.rooms.ui.main

import android.content.Context
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.FitCenter
import com.bumptech.glide.load.resource.bitmap.GranularRoundedCorners
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.rooms.network.data.roomList.OtherRooms
import com.rooms.network.data.roomList.Room
import com.rooms.network.data.roomdetails.ItemType
import com.rooms.network.data.roomdetails.ItemType.ROOM_ENTRY
import com.rooms.network.data.roomdetails.RegistrationDetails
import com.rooms.network.data.roomdetails.RegistrationState
import com.rooms.ui.bottomSheetDialog.DateTimeUtil
import com.rooms.util.Analytics
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.streamer.utils.AuthUtils
import gg.turnip.streamer.utils.Constants
import kotlinx.android.synthetic.main.fragment_chat_room_with_club_item.view.*
import kotlinx.android.synthetic.main.fragment_chat_room_without_club_item.view.*
import kotlinx.android.synthetic.main.fragment_room_list_all_room_item.view.*
import kotlinx.android.synthetic.main.fragment_room_list_all_room_item.view.event_price_container
import kotlinx.android.synthetic.main.fragment_room_list_all_room_item.view.event_prize_tv
import kotlinx.android.synthetic.main.fragment_room_list_all_room_item.view.event_time_container
import kotlinx.android.synthetic.main.fragment_room_list_all_room_item.view.event_time_tv
import kotlinx.android.synthetic.main.fragment_room_list_all_room_item.view.poll_tag
import kotlinx.android.synthetic.main.fragment_room_list_all_room_without_club_item.view.*
import kotlinx.android.synthetic.main.fragment_room_list_all_room_without_club_item.view.add_members
import kotlinx.android.synthetic.main.fragment_room_list_all_room_without_club_item.view.iv_cover_image
import kotlinx.android.synthetic.main.fragment_room_list_header_item.view.*
import kotlinx.android.synthetic.main.fragment_room_list_my_room_item.view.*
import kotlinx.android.synthetic.main.fragment_room_list_my_room_item.view.room_image
import kotlinx.android.synthetic.main.fragment_room_list_my_room_item.view.room_joined_indicator
import kotlinx.android.synthetic.main.fragment_room_list_my_room_item.view.room_member_count
import kotlinx.android.synthetic.main.fragment_room_list_my_room_item.view.room_name
import java.util.*
import kotlinx.android.synthetic.main.fragment_room_list_all_room_item.view.registration_fee_tv as registration_fee_tv1
import kotlinx.android.synthetic.main.fragment_room_list_all_room_without_club_item.view.event_registration_container as event_registration_container1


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

        val data = data as Room
        sendAudioRoomCardImpressionEvent(itemView.context,data,position,currentDestinationId)

        Glide.with(itemView.context).load(data.thumbnailUrl)
            .transform(CenterCrop(), RoundedCorners(48))
            .error(
                Glide.with(itemView.context).load(R.drawable.ic_placeholder_room_club)
                    .transform(CenterCrop(), RoundedCorners(48))
            )
            .into(itemView.room_image)

        val roomName =
            data.name.substring(0, 1).toUpperCase(Locale.ROOT) + data.name.substring(1)

        itemView.room_name.text = roomName

        if (data.club != null) {
            itemView.findViewById<TextView>(R.id.club_name).text = data.club.name
//            Glide.with(itemView.context).load(data.club.thumbnailUrl)
//                .transform(CenterCrop(), RoundedCorners(20))
//                .into(itemView.findViewById<ImageView>(R.id.club_image))
        }
        if (data.memberCount > 0) {
            itemView.room_member_count.text =
                when (data.memberCount) {
                    1 -> if (data.joined) "You are inside " else "1 person inside"
                    2 -> if (data.joined) "You and ${data.memberCount - 1} other inside" else "${data.memberCount} people inside"
                    else -> if (data.joined) "You and ${data.memberCount - 1} others inside" else "${data.memberCount} people inside"
                }
        } else {
            itemView.room_member_count.text = "No one's inside"
        }

        itemView.room_joined_indicator.visibility = if (data.joined) View.VISIBLE else View.GONE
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
            data?.let {
                val roomData = data as Room
                sendAudioRoomCardClickEvent(itemView.context,roomData,position,currentDestinationId)

                itemSelectedListener(
                    RoomSelected(
                        roomData._id,
                        roomData.agoraChannel,
                        roomData.name,
                        roomData.thumbnailUrl,
                        roomData.club?._id
                    )
                )
            }
        }
        itemView.add_members.setOnClickListener {
            sendShareAudioRoomEvent(itemView.context,data,position,currentDestinationId)

            shareRoomIconSelectedListener(data.name, data.inviteDynamicLink)
        }
        itemView.live.visibility = if (data.watchParty == null) View.GONE else View.VISIBLE
        itemView.poll_tag.visibility = if (data.activePollList?.isEmpty() == true) View.GONE else View.VISIBLE
       if( data.details?.coverImageUrl!=null){
           itemView.cover_image.visibility = View.VISIBLE
           Glide.with(itemView.context).load(data.details.coverImageUrl)
               .transform(FitCenter(), GranularRoundedCorners(48f,48f,2f,2f))
                .into(itemView.cover_image)
        }else{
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
        val data = data as Room
        sendAudioRoomCardImpressionEvent(itemView.context,data,position,currentDestinationId)

        Glide.with(itemView.context).load(data.thumbnailUrl)
            .transform(CenterCrop(), RoundedCorners(48))
            .error(
                Glide.with(itemView.context).load(R.drawable.ic_placeholder_room_club)
                    .transform(CenterCrop(), RoundedCorners(48))
            )
            .into(itemView.room_image)

        val roomName =
            data.name.substring(0, 1).toUpperCase(Locale.ROOT) + data.name.substring(1)

        itemView.room_name.text = roomName

        if (data.memberCount > 0) {
            itemView.room_member_count.text =
                when (data.memberCount) {
                    1 -> if (data.joined) "You are inside " else "1 person inside"
                    2 -> if (data.joined) "You and ${data.memberCount - 1} other inside" else "${data.memberCount} people inside"
                    else -> if (data.joined) "You and ${data.memberCount - 1} others inside" else "${data.memberCount} people inside"
                }
        } else {
            itemView.room_member_count.text = "No one's inside"
        }

        itemView.room_joined_indicator.visibility = if (data.joined) View.VISIBLE else View.GONE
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

        var roomEntryDetails : RegistrationDetails? = data.registrationDetails?.firstOrNull { it.type == ROOM_ENTRY.value }
        if (roomEntryDetails == null) {
            itemView.event_registration_container.visibility = View.GONE
        } else {
            roomEntryDetails.let {
                if (it.limitedInventory) {
                    itemView.room_member_count.text = "${it.totalInventory - it.inventoryBought}/${it.totalInventory} slots left"
                }
                if (it.price > 0) {
                    itemView.event_registration_container.visibility = View.VISIBLE
                    itemView.registration_fee_tv.text =
                        itemView.context.resources.getString((R.string.entry_amount_text), it.price.toInt())
                }
            }
        }

        itemView.setOnClickListener {
            sendAudioRoomCardClickEvent(itemView.context,data,position,currentDestinationId)

            data?.let {
                itemSelectedListener(
                    RoomSelected(
                        it._id,
                        it.agoraChannel,
                        it.name,
                        it.thumbnailUrl,
                        it.club?._id
                    )
                )
            }
        }
        itemView.add_members.setOnClickListener {
            sendShareAudioRoomEvent(itemView.context,data,position,currentDestinationId)

            shareRoomIconSelectedListener(data.name, data.inviteDynamicLink)
        }

       if( data.details?.coverImageUrl!=null) {
           itemView.iv_cover_image.visibility = View.VISIBLE
            Glide.with(itemView.context).load(data.details?.coverImageUrl)
                .transform(FitCenter(), GranularRoundedCorners(48f,48f,2f,2f))
                .into(itemView.iv_cover_image)
        }else{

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
        val data = data as Room

        sendChatRoomCardImpressionEvent(itemView.context,data,position,currentDestinationId)

        Glide.with(itemView.context).load(data.thumbnailUrl)
            .transform(CenterCrop(), RoundedCorners(48))
            .error(
                Glide.with(itemView.context).load(R.drawable.ic_placeholder_room_club)
                    .transform(CenterCrop(), RoundedCorners(48))
            )
            .into(itemView.room_image)

        val roomName =
            data.name.substring(0, 1).toUpperCase(Locale.ROOT) + data.name.substring(1)

        itemView.room_name.text = roomName

        if (data.club != null) {
            itemView.findViewById<TextView>(R.id.club_name).text = data.club.name
//            Glide.with(itemView.context).load(data.club.thumbnailUrl)
//                .transform(CenterCrop(), RoundedCorners(20))
//                .into(itemView.findViewById<ImageView>(R.id.club_image))
        }

        itemView.room_member_count.text = if (data.unReadChatCount ?: 0 > 0) "${data.unReadChatCount} unread messages" else null

        itemView.setOnClickListener {
            sendChatRoomCardClickEvent(itemView.context,data,position,currentDestinationId)

            data?.let {
                val roomData = data as Room
                itemSelectedListener(
                    RoomSelected(
                        roomData._id,
                        roomData.agoraChannel,
                        roomData.name,
                        roomData.thumbnailUrl,
                        roomData.club?._id
                    )
                )
            }
        }
        itemView.add_members.setOnClickListener {
            sendShareChatRoomEvent(itemView.context,data,position,currentDestinationId)
            shareRoomIconSelectedListener(data.name, data.inviteDynamicLink)
        }
        itemView.poll_tag.visibility = if (data.activePollList?.isEmpty() == true) View.GONE else View.VISIBLE

        if(data.details?.coverImageUrl!=null) {
            itemView.cover_image_chat_room.visibility = View.VISIBLE
            Glide.with(itemView.context).load(data.details.coverImageUrl)
                .transform(FitCenter(), GranularRoundedCorners(48f,48f,2f,2f))
                .into(itemView.cover_image_chat_room)
        }else{
            itemView.cover_image_chat_room.visibility = View.GONE

        }
//        itemView.live.visibility = if (data.watchParty == null) View.GONE else View.VISIBLE
    }
}



class ChatRoomsWithoutClubViewHolder(
    itemView: View,
    val itemSelectedListener: (roomSelected: RoomSelected) -> Unit,
    val shareRoomIconSelectedListener: (roomName: String, inviteDynamicLink: String) -> Unit
) : RoomListBaseViewHolder(itemView) {
    override fun bind(data: Any?,position: Int,currentDestinationId: Int?) {
        val data = data as Room
        sendChatRoomCardImpressionEvent(itemView.context,data,position,currentDestinationId)


        Glide.with(itemView.context).load(data.thumbnailUrl)
            .transform(CenterCrop(), RoundedCorners(48))
            .error(
                Glide.with(itemView.context).load(R.drawable.ic_placeholder_room_club)
                    .transform(CenterCrop(), RoundedCorners(48))
            )
            .into(itemView.room_image)

        val roomName =
            data.name.substring(0, 1).toUpperCase(Locale.ROOT) + data.name.substring(1)

        itemView.room_name.text = roomName

        itemView.room_member_count.text = if (data.unReadChatCount ?: 0 > 0)  "${data.unReadChatCount} unread messages" else null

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

            data?.let {
                itemSelectedListener(
                    RoomSelected(
                        it._id,
                        it.agoraChannel,
                        it.name,
                        it.thumbnailUrl,
                        it.club?._id
                    )
                )
            }
        }
        itemView.add_members.setOnClickListener {
            sendShareChatRoomEvent(itemView.context,data,position,currentDestinationId)

            shareRoomIconSelectedListener(data.name, data.inviteDynamicLink)
        }

        if(data.details?.coverImageUrl!=null) {
            itemView.iv_cover_image_chat_room.visibility = View.VISIBLE
            Glide.with(itemView.context).load(data.details.coverImageUrl)
                .transform(FitCenter(), GranularRoundedCorners(48f,48f,2f,2f))
                .into(itemView.iv_cover_image_chat_room)
        }else{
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



fun sendAudioRoomCardClickEvent(context: Context, data: Room?, position: Int, currentDestinationId: Int?){
    when(currentDestinationId){
        R.id.roomsListFragment->{
            val properties = listOf<Property>(
                Property("club_id", data?.club?._id ?: ""),
                Property("room_id", data?._id?:""),
                Property("position", position.toString()?:"0"),
                Property("state", if( AuthUtils.isUserTokenPresent()) "signed_in" else "signed_out")
                )
            AnalyticsApiImpl.trackOnFirebase(context, Analytics.TA_CLICK_AUDIO_ROOM_CARD_HOME, properties)
        }

    R.id.clubDetailsFragment->{
        val properties = listOf<Property>(
            Property("club_id", data?.club?._id ?: ""),
            Property("room_id", data?._id?:""),
            Property("position", position.toString()?:"0"),
            Property("state", if( AuthUtils.isUserTokenPresent()) "signed_in" else "signed_out")
        )
        AnalyticsApiImpl.trackOnFirebase(context, Analytics.TA_CLICK_AUDIO_ROOM_CARD_CLUB, properties)
    }

    }
}


fun sendAudioRoomCardImpressionEvent(context: Context, data: Room?,position: Int, currentDestinationId: Int?){
    when(currentDestinationId){
        R.id.roomsListFragment->{
            val properties = listOf<Property>(
                Property("club_id", data?.club?._id ?: ""),
                Property("room_id", data?._id?:""),
                Property("position", position.toString()?:"0"),
                Property("state", if( AuthUtils.isUserTokenPresent()) "signed_in" else "signed_out")
            )
            AnalyticsApiImpl.trackOnFirebase(context, Analytics.TA_VIEW_AUDIO_ROOM_CARD_HOME, properties)
        }

        R.id.clubDetailsFragment->{
            val properties = listOf<Property>(
                Property("club_id", data?.club?._id ?: ""),
                Property("room_id", data?._id?:""),
                Property("position", position.toString()?:"0"),
                Property("state", if( AuthUtils.isUserTokenPresent()) "signed_in" else "signed_out")
            )
            AnalyticsApiImpl.trackOnFirebase(context, Analytics.TA_VIEW_AUDIO_ROOM_CARD_CLUB, properties)
        }

    }
}

fun sendShareAudioRoomEvent(context: Context, data: Room?,position: Int, currentDestinationId: Int?){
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

fun sendChatRoomCardClickEvent(context: Context, data: Room?,position: Int, currentDestinationId: Int?){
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

fun sendChatRoomCardImpressionEvent(context: Context, data: Room?,position: Int, currentDestinationId: Int?){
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

fun sendShareChatRoomEvent(context: Context, data: Room?,position: Int, currentDestinationId: Int?){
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


