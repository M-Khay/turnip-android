package com.rooms.util

import android.content.Context
import android.content.Intent
import android.util.Log
import android.util.TypedValue
import android.widget.TextView
import com.example.rooms_ui.R
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.rooms.network.data.roomList.Room
import com.rooms.network.data.roomdetails.RoomInfo
import com.rooms.network.remote.data.StreamingAccount
import com.rooms.service.event.RoomEvent
import com.rooms.service.event.RoomRxBus
import com.rooms.util.Constants.ROOM_INFO_FIRST_VISIT
import com.turnip.rooms_api.RoomManager
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Prefs
import gg.turnip.streamer.utils.RandomUtils.getStreamingAccounts
import java.lang.reflect.Type

object AudioRoomCommonUtils {

    const val TAG = "AudioRoomCommonUtils"

    fun getCurrentlyJoinedChannel(): String {
        val roomEvent = RoomRxBus.getLatestValue()
        if (roomEvent != null && roomEvent is RoomEvent && roomEvent.isJoined) {
            return roomEvent.channelKey ?: ""
        }
        return ""
    }

    fun getCurrentJoinedRoomInfo(): RoomEvent? {
        val roomEvent = RoomRxBus.getLatestValue()
        if (roomEvent != null && roomEvent is RoomEvent && roomEvent.isJoined) {
            return roomEvent
        }
        return null
    }

    // check if user has already joined any other channel currently
    fun isInAnotherRoom(channel: String): Boolean {
        val roomEvent = RoomRxBus.getLatestValue()
        if (roomEvent != null && roomEvent is RoomEvent) {
            return roomEvent.channelKey != channel && roomEvent.isJoined
        }
        return false
    }

    fun sortRoomListWithScore(roomList : List<Room>?): List<Room>? {
        roomList?.let { list ->
            val mutableList : List<Room> = mutableListOf()
            mutableList.plus(list)
            return  mutableList.sortedBy { it.score }
        }
        return  roomList
    }

    fun showClubMemberList(permissions : List<String>) : Boolean {
        return permissions.firstOrNull { it == "fetchMember_club" } != null
    }

    fun hasEditClubPermissions(permissions : List<String>) : Boolean {
        return permissions.firstOrNull { it == "edit_club" } != null
    }

    fun isAdminOrOwner(role: String?): Boolean {
        return isAdmin(role) || isOwner(role)
    }

    fun hasChangeClubRolePermission(permissions : List<String>) : Boolean {
        return permissions.firstOrNull { it == "changeRole_club" } != null
    }

    fun hasPrivilegeChatPermission(permissions : List<String>?) : Boolean {
        return permissions?.firstOrNull { it == "privilegedChat_room" } != null
    }

    fun isAdmin(role: String?): Boolean {
        return role == "admin"
    }

    fun isOwner(role: String?): Boolean {
        return role == "owner"
    }

    fun dpToPixel(dp : Int, context: Context) : Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp.toFloat(),
            context.resources.displayMetrics).toInt()
    }

    //to set display name for a user in room/club
    fun setRoomDisplayName(
        context: Context,
        role: String,
        firstName: String,
        textView: TextView,
        roleIconMap: Map<String, String>?
    )  {
         textView.text = if (roleIconMap?.get(role) != null) {
            getMemberNameForIconMap(role,firstName,roleIconMap)
        } else {
            getMemberNameNoIconMap(context,role,firstName)
        }
        //textView.setCompoundDrawablesWithIntrinsicBounds(0,0, if(role == "admin") R.drawable.ic_room_admin else 0,0)
    }

    fun getRoomDisplayName(
        context: Context,
        role: String,
        firstName: String,
        roleIconMap: Map<String, String>?
    ) : String {
        return if (roleIconMap?.get(role) != null) {
            getMemberNameForIconMap(role,firstName,roleIconMap)
        } else {
            getMemberNameNoIconMap(context,role,firstName)
        }
    }

    private fun getMemberNameForIconMap(
        role: String,
        firstName: String,
        roleIconMap: Map<String, String>
    ) : String {
        val nameSuffix = roleIconMap.get(role)
        return firstName + nameSuffix
    }

    fun getMemberNameNoIconMap(
        context: Context,
        role: String,
        firstName: String
    ) : String {
        val text =  when (role) {
            "owner" -> context.resources.getString(
                R.string.room_details_host_name,
                firstName
            )
            "admin" -> context.resources.getString(
                R.string.room_details_admin_name,
                firstName
            )
            else -> firstName
        }
        return text
    }

    fun hasMuteUserPermission(permissions: List<String>?): Boolean {
        if (permissions.isNullOrEmpty()) return false
        return permissions.firstOrNull { it == "muteMember_room" } != null
    }

    fun hasRemoveUserPermission(permissions: List<String>?): Boolean{
        if (permissions.isNullOrEmpty()) return false
        return permissions.firstOrNull { it == "removeMember_room" } != null
    }

    fun hasCreateRoomPermissions(permissions: List<String>?): Boolean {
        if (permissions.isNullOrEmpty()) return false
        return permissions.firstOrNull { it == "create_room" } != null    }

    fun hasEditRoomPermissions(permissions: List<String>?): Boolean {
        if (permissions.isNullOrEmpty()) return false
        return permissions.firstOrNull { it == "edit_room" } != null    }

    fun hasDeleteRoomPermission(permissions: List<String>?): Boolean {
        if (permissions.isNullOrEmpty()) return false
        return permissions.firstOrNull { it == "delete_room" } != null    }

    fun hasDeleteRoomChatPermission(permissions: List<String>?): Boolean {
        if (permissions.isNullOrEmpty()) return false
        return permissions.firstOrNull { it == "deleteChat_room" } != null
    }
    fun hasBypassSlowModePermission(permissions: List<String>?): Boolean {
        if (permissions.isNullOrEmpty()) return false
        return permissions.firstOrNull { it == "bypassSlowMode_room" } != null
    }
    fun hasBypassChatModerationPermission(permissions: List<String>?): Boolean {
        if (permissions.isNullOrEmpty()) return false
        return permissions.firstOrNull { it == "bypassChatModeration_room" } != null
    }

    fun hasBypassMaxCharPermission(permissions: List<String>?): Boolean {
        if (permissions.isNullOrEmpty()) return false
        return permissions.firstOrNull { it == "bypassMaxCharLimit_room" } != null
    }
    fun hasBypassSameChatTimeoutPermission(permissions: List<String>?): Boolean {
        if (permissions.isNullOrEmpty()) return false
        return permissions.firstOrNull { it == "bypassSameChatTimeout_room" } != null
    }

    fun hasFetchMemberPermission(permissions: List<String>?): Boolean {
        if (permissions.isNullOrEmpty()) return false
        return permissions.firstOrNull { it == "fetchMember_room" } != null    }


    fun hasBanMemeberPermission(permissions : List<String>?) : Boolean {
        return permissions?.firstOrNull { it == "banMember_room" } != null
    }

    fun hasUpdatePublisherRoomPermission(permissions: List<String>?):Boolean{
        return permissions?.firstOrNull{ it == "updatePublisher_room"}!=null
    }
    fun hasChangeRoleClubPermission(permissions: List<String>?): Boolean {
        if (permissions.isNullOrEmpty()) return false
        return permissions.firstOrNull { it == "changeRole_club" } != null    }

    fun isRoomDeeplink(intent: Intent?): Boolean {
        return (intent?.dataString?.contains("https://clubs.turnip.gg/") ?: false) || (intent?.dataString?.contains("https://rooms.turnip.gg/") ?: false)
    }

    fun canAddWatchParty(permissions: List<String>): Boolean {
        return permissions.firstOrNull { it == "createWatchParty_room" } != null
    }

    fun hasWatchPartyModifyAccess(permissions: List<String>): Boolean {
        return permissions.firstOrNull { it == "createWatchParty_room" } != null
    }

    fun getElapsedSecondsFromEpoc(time : Long) : Long {
        val currentTIme = System.currentTimeMillis()
        val secs =  (currentTIme - time)
        val diff = secs/1000
        Log.d(TAG, "getElapsedSecondsFromEpoc: time $time current : $currentTIme difference : $secs secs : $diff")
        return diff
    }

    fun clientRole(roomInfo : RoomInfo?): Int {
        roomInfo?.let {
            if (isAdminOrOwner(it.role) || it.hasAudience.not() || roomInfo.publisher) {
                return RoomManager.AGORA_CLIENT_ROLE_BROADCASTER
            }
            if (it.hasAudience)
                return RoomManager.AGORA_CLIENT_ROLE_AUDIENCE
        }
        return RoomManager.AGORA_CLIENT_ROLE_BROADCASTER
    }

    fun isYoutubeLinked() : Boolean {
        val accounts = getStreamingAccounts()
        accounts.forEach { account ->
            if (account.platform == "youtube") {
                return true
            }
        }
        return false

    }

    fun shouldShowRoomInfoSheet() : Boolean{
        return if (Prefs.getBoolean(ROOM_INFO_FIRST_VISIT)) {
            false
        } else {
            Prefs.putBoolean(ROOM_INFO_FIRST_VISIT,true)
            true
        }
    }

    fun isAuthorisedToEndRoom(permissions: List<String>?): Boolean {
        return permissions?.firstOrNull { it == "end_room" } != null
    }

    fun launchShareRoom(roomName: String, inviteDynamicLink: String, context: Context) {
        val shareRoomInviteLink = Intent(Intent.ACTION_SEND)
        val text = "Join $roomName @ $inviteDynamicLink"
        shareRoomInviteLink.type = "text/plain"
        shareRoomInviteLink.putExtra(Intent.EXTRA_TEXT, text)
        shareRoomInviteLink.putExtra(Intent.EXTRA_HTML_TEXT, text)
        val intent =
            Intent.createChooser(shareRoomInviteLink, "Invite Friends to your room")
        context.startActivity(intent)
    }

}