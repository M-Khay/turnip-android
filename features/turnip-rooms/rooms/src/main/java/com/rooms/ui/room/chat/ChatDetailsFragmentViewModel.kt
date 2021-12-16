package com.rooms.ui.room.chat

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.rooms.firebaseDatabase.data.RoomChatMessage
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.realtime.firebaseDatabase.data.ChatMessage
import gg.turnip.realtime.firebaseDatabase.data.ReadOffsetChat
import gg.turnip.streamer.utils.Log

class ChatDetailsFragmentViewModel (val context: Application) : AndroidViewModel(context) {

    val roomChatFirebaseData: MutableLiveData<MutableList<RoomChatMessage>> = MutableLiveData()

    private val messages : MutableList<RoomChatMessage> = mutableListOf()

    private val roomChatChildListener: ChildEventListener = object : ChildEventListener {

        override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
            val data = snapshot.getValue(RoomChatMessage::class.java)
            data?.let {
                messages.add(it)
                roomChatFirebaseData.postValue(messages)
            }
            Log.d(TAG, "onChildAdded:  $data")

        }

        override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {
            val data = snapshot.getValue(Any::class.java)
            Log.d(TAG, "onChildChanged:  $data")        }

        override fun onChildRemoved(snapshot: DataSnapshot) {
            val data = snapshot.getValue(RoomChatMessage::class.java)
            Log.d(TAG, "onChildRemoved:  $data")        }

        override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {
            val data = snapshot.getValue(Any::class.java)
            Log.d(TAG, "onChildMoved:  $data")        }

        override fun onCancelled(error: DatabaseError) {
            Log.e(TAG, "Can't listen to query $error", error.toException())
        }
    }

    fun subscribeToFirebaseDB(channelKey: String?, clubId :String?) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)?.subscribeToRoomChat(channelKey,clubId,roomChatChildListener)
    }

    fun unSubscribeToFirebaseDB(channelKey: String?, clubId :String?) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)?.unsubscribeToRoomChat(channelKey,clubId,roomChatChildListener)
    }

    fun sendMessage(channelKey: String?, clubId :String?,roomChatMessage: RoomChatMessage) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)?.sendMessage(channelKey,clubId,
            ChatMessage("",roomChatMessage.message,roomChatMessage.sender,roomChatMessage.serverTimestamp,roomChatMessage.clientTimestamp,roomChatMessage.profilePic)
        )
    }

    fun setRoomOffset(userId: String,roomID: String, clubId: String? , readOffsetChat: ReadOffsetChat) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)?.setReadOffsetForRoom(userId, roomID, clubId, readOffsetChat)
    }

    companion object {
        const val TAG = "ChatDetailsFragmentViewModel"
    }
}