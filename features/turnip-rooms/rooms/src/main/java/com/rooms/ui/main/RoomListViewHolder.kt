package com.rooms.ui.main

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.rooms.network.data.roomList.OtherRooms
import com.rooms.network.data.roomList.Room
import com.rooms.network.data.roomdetails.ItemType
import com.rooms.network.data.roomdetails.ItemType.ROOM_ENTRY
import com.rooms.network.data.roomdetails.RegistrationDetails
import com.rooms.network.data.roomdetails.RegistrationState
import com.rooms.ui.bottomSheetDialog.DateTimeUtil
import kotlinx.android.synthetic.main.fragment_room_list_all_room_item.view.*
import kotlinx.android.synthetic.main.fragment_room_list_all_room_item.view.event_price_container
import kotlinx.android.synthetic.main.fragment_room_list_all_room_item.view.event_prize_tv
import kotlinx.android.synthetic.main.fragment_room_list_all_room_item.view.event_time_container
import kotlinx.android.synthetic.main.fragment_room_list_all_room_item.view.event_time_tv
import kotlinx.android.synthetic.main.fragment_room_list_all_room_without_club_item.view.*
import kotlinx.android.synthetic.main.fragment_room_list_all_room_without_club_item.view.add_members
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
    val token: String,
    val name: String,
    val thumbnail_url: String
)

class MyRoomsViewHolder(
    itemView: View,
    val itemSelectedListener: (roomSelected: RoomSelected?) -> Unit
) : BaseViewHolder(itemView) {
    override fun bind(data: Any?) {
        data?.let { data ->
            val data = data as Room
            Glide.with(itemView.context).load(data.thumbnailUrl)
                .transform(CenterCrop(), RoundedCorners(48))
                .into(itemView.room_image)
            val roomName =
                data.name.substring(0, 1).toUpperCase(Locale.ROOT) + data.name.substring(1)
                    .toLowerCase(
                        Locale.ROOT
                    )
            itemView.room_name.text = roomName

            if (data.memberCount > 0) {
                itemView.room_member_count.text =
                    when (data.memberCount) {
                        1 -> if (data.joined) "You are inside " else "1 person inside"
                        2 -> if (data.joined) "You and ${data.memberCount - 1} other inside" else "${data.memberCount} people inside"
                        else -> if (data.joined) "You and ${data.memberCount - 1} others inside" else "${data.memberCount} people inside"
                    }
                itemView.run {
                    room_members_placeholder.visibility = View.GONE
                    room_members_thumbnail.visibility = View.VISIBLE
                }
                data.members?.let {
                    repeat(if (data.members.size < 4) data.members.size else 4) {
                        when (it) {
                            0 -> {
                                itemView.room_members_thumbnail.findViewById<ImageView>(R.id.group_member_thumbnail_1).visibility =
                                    View.VISIBLE
                                Glide.with(itemView.context).load(data.members[it].profilePicUrl)
                                    .transform(CenterCrop(), RoundedCorners(48))
                                    .into(itemView.room_members_thumbnail.findViewById(R.id.group_member_thumbnail_1))
                            }
                            1 -> {
                                itemView.room_members_thumbnail.findViewById<ImageView>(R.id.group_member_thumbnail_2).visibility =
                                    View.VISIBLE
                                Glide.with(itemView.context).load(data.members[it].profilePicUrl)
                                    .transform(CenterCrop(), RoundedCorners(48))
                                    .into(itemView.room_members_thumbnail.findViewById(R.id.group_member_thumbnail_2))
                            }
                            2 -> {
                                itemView.room_members_thumbnail.findViewById<ImageView>(R.id.group_member_thumbnail_3).visibility =
                                    View.VISIBLE
                                Glide.with(itemView.context).load(data.members[it].profilePicUrl)
                                    .transform(CenterCrop(), RoundedCorners(48))
                                    .into(itemView.room_members_thumbnail.findViewById(R.id.group_member_thumbnail_3))
                            }
                            3 -> {
                                itemView.room_members_thumbnail.findViewById<ImageView>(R.id.group_member_thumbnail_4).visibility =
                                    View.VISIBLE
                                Glide.with(itemView.context).load(data.members[it].profilePicUrl)
                                    .transform(CenterCrop(), RoundedCorners(48))
                                    .into(itemView.room_members_thumbnail.findViewById(R.id.group_member_thumbnail_4))
                            }
                        }
                    }
                }
            } else {
                itemView.room_members_placeholder.setImageResource(R.drawable.ic_empty_room)
                itemView.room_member_count.text = "No one's inside"
            }
            itemView.enter_button_text.text =
                itemView.context.resources.getString(R.string.enter_button_text)

            itemView.room_joined_indicator.visibility =
                if (data.joined) View.VISIBLE else View.GONE


        }

        itemView.setOnClickListener {
            if (data == null) {
                itemSelectedListener(null)
            } else {
                val roomData = data as Room
                itemSelectedListener(
                    RoomSelected(
                        roomData._id,
                        roomData.agoraChannel,
                        roomData.token ?: "",
                        roomData.name,
                        roomData.thumbnailUrl
                    )
                )
            }

        }
    }
}

class OtherRoomsViewHolder(
    itemView: View,
    val itemSelectedListener: (roomSelected: RoomSelected) -> Unit
) : BaseViewHolder(itemView) {
    override fun bind(data: Any?) {
        val data = data as OtherRooms

        Glide.with(itemView.context).load(data.thumbnailUrl)
            .transform(CenterCrop(), RoundedCorners(48))
            .into(itemView.room_image)
        itemView.room_name.text = data.name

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

        if (data.joined) itemView.room_joined_indicator.visibility =
            View.VISIBLE else itemView.room_joined_indicator.visibility = View.GONE

        itemView.setOnClickListener {
            data?.let {
                val roomData = data as OtherRooms
                itemSelectedListener(
                    RoomSelected(
                        roomData._id,
                        roomData.agoraChannel,
                        roomData.token ?: "",
                        roomData.name,
                        roomData.thumbnailUrl
                    )
                )
            }
        }
    }
}


class AudioRoomsWithClubViewHolder(
    itemView: View,
    val itemSelectedListener: (roomSelected: RoomSelected) -> Unit,
    val shareRoomIconSelectedListener: (roomName: String, inviteDynamicLink: String) -> Unit
) : BaseViewHolder(itemView) {
    override fun bind(data: Any?) {
        val data = data as Room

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
                itemSelectedListener(
                    RoomSelected(
                        roomData._id,
                        roomData.agoraChannel,
                        roomData.token,
                        roomData.name,
                        roomData.thumbnailUrl
                    )
                )
            }
        }
        itemView.add_members.setOnClickListener {
            shareRoomIconSelectedListener(data.name, data.inviteDynamicLink)
        }
        itemView.live.visibility = if (data.watchParty == null) View.GONE else View.VISIBLE
    }
}


class AudioRoomsWithoutClubViewHolder(
    itemView: View,
    val itemSelectedListener: (roomSelected: RoomSelected) -> Unit,
    val shareRoomIconSelectedListener: (roomName: String, inviteDynamicLink: String) -> Unit
) : BaseViewHolder(itemView) {
    override fun bind(data: Any?) {
        val data = data as Room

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
            data?.let {
                itemSelectedListener(
                    RoomSelected(
                        it._id,
                        it.agoraChannel,
                        it.token ?: "",
                        it.name,
                        it.thumbnailUrl
                    )
                )
            }
        }
        itemView.add_members.setOnClickListener {
            shareRoomIconSelectedListener(data.name, data.inviteDynamicLink)
        }
    }
}



class ChatRoomsWithClubViewHolder(
    itemView: View,
    val itemSelectedListener: (roomSelected: RoomSelected) -> Unit,
    val shareRoomIconSelectedListener: (roomName: String, inviteDynamicLink: String) -> Unit
) : BaseViewHolder(itemView) {
    override fun bind(data: Any?) {
        val data = data as Room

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

        if (data.unReadChatCount ?: 0 > 0) {
            itemView.room_member_count.text =
                "${data.unReadChatCount} unread messages"
        } else if (data.memberCount > 0) {
            itemView.room_member_count.text =
                "${data.memberCount} members joined"
        } else {
            itemView.room_member_count.text = "No one has joined"
        }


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


//        var roomEntryDetails: RegistrationDetails? =
//            data.registrationDetails?.firstOrNull { it.type == ROOM_ENTRY.value }
//        if (roomEntryDetails == null) {
//            itemView.event_registration_container.visibility = View.GONE
//        } else {
//            roomEntryDetails.let {
//                if (it.limitedInventory) {
//                    itemView.room_member_count.text =
//                        "${it.totalInventory - it.inventoryBought}/${it.totalInventory} slots left"
//                }
//                if (it.price > 0) {
//                    itemView.event_registration_container.visibility = View.VISIBLE
//                    itemView.registration_fee_tv.text =
//                        itemView.context.resources.getString(
//                            (R.string.entry_amount_text),
//                            it.price.toInt()
//                        )
//                }
//            }
//        }
        itemView.setOnClickListener {
            data?.let {
                val roomData = data as Room
                itemSelectedListener(
                    RoomSelected(
                        roomData._id,
                        roomData.agoraChannel,
                        roomData.token,
                        roomData.name,
                        roomData.thumbnailUrl
                    )
                )
            }
        }
        itemView.add_members.setOnClickListener {
            shareRoomIconSelectedListener(data.name, data.inviteDynamicLink)
        }
//        itemView.live.visibility = if (data.watchParty == null) View.GONE else View.VISIBLE
    }
}



class ChatRoomsWithoutClubViewHolder(
    itemView: View,
    val itemSelectedListener: (roomSelected: RoomSelected) -> Unit,
    val shareRoomIconSelectedListener: (roomName: String, inviteDynamicLink: String) -> Unit
) : BaseViewHolder(itemView) {
    override fun bind(data: Any?) {
        val data = data as Room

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

        if (data.unReadChatCount ?: 0 > 0) {
            itemView.room_member_count.text =
                "${data.unReadChatCount} unread messages"
        } else if (data.memberCount > 0) {
            itemView.room_member_count.text =
                "${data.memberCount} members joined"
        } else {
            itemView.room_member_count.text = "No one has joined"
        }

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
            data?.let {
                itemSelectedListener(
                    RoomSelected(
                        it._id,
                        it.agoraChannel,
                        it.token ?: "",
                        it.name,
                        it.thumbnailUrl
                    )
                )
            }
        }
        itemView.add_members.setOnClickListener {
            shareRoomIconSelectedListener(data.name, data.inviteDynamicLink)
        }
    }
}


class RoomsHeadViewHolder(
    itemView: View
) : BaseViewHolder(itemView) {
    override fun bind(data: Any?) {
        val data = data as String
        itemView.userRegisteredStatetitle.text = data
    }
}



class GetStartHeaderViewHolder(
    itemView: View
) : BaseViewHolder(itemView) {
    override fun bind(data: Any?) {

    }
}


class RoomsFooterViewHolder(
    itemView: View
) : BaseViewHolder(itemView) {
    override fun bind(data: Any?) {
    }
}