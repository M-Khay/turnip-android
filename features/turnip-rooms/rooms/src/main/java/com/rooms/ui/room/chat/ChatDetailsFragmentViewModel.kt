package com.rooms.ui.room.chat

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.rooms.firebaseDatabase.data.RoomChatMetaData
import gg.turnip.chat.ui.data.RoomChatMessage
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.realtime.firebaseDatabase.data.ChatMessage
import gg.turnip.realtime.firebaseDatabase.data.ReadOffsetChat
import gg.turnip.streamer.utils.Log

class ChatDetailsFragmentViewModel (val context: Application) : AndroidViewModel(context) {

    val roomChatFirebaseData: MutableLiveData<MutableList<RoomChatMessage>> = MutableLiveData()

    private val messages : MutableList<RoomChatMessage> = mutableListOf()

    var totalMessagesCount = 0

    private val roomChatChildListener: ChildEventListener = object : ChildEventListener {

        override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
            val data = snapshot.getValue(RoomChatMessage::class.java)
            totalMessagesCount++
            if (data != null && messages.find { it.pushKey == data.pushKey } == null)
                messages.add(data)
                roomChatFirebaseData.postValue(messages)
                Log.d(TAG, "onChildAdded:  $data")
        }

        override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {
            val data = snapshot.getValue(RoomChatMessage::class.java)
            data?.let { message ->
                val index = messages.indexOfFirst { it.pushKey == message.pushKey }
                messages[index] = message
            }
            roomChatFirebaseData.postValue(messages)
        }

        override fun onChildRemoved(snapshot: DataSnapshot) {
            val data = snapshot.getValue(RoomChatMessage::class.java)
            Log.d(TAG, "onChildRemoved:  $data")
            messages.remove(data)
            roomChatFirebaseData.postValue(messages)
        }

        override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {
            val data = snapshot.getValue(Any::class.java)
            Log.d(TAG, "onChildMoved:  $data")        }

        override fun onCancelled(error: DatabaseError) {
            Log.e(TAG, "Can't listen to query $error", error.toException())
        }
    }

    fun subscribeToFirebaseDB(channelKey: String?, clubId :String?) {
        totalMessagesCount = 0
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)?.getCurrentChatCount(channelKey,clubId
        ) {
            if (it.isSuccessful) {
                it.result?.getValue(Int::class.java)?.let { count ->
                    Log.d(TAG, "onMessagesCount : $count")
                    if (count > 500) {
                        totalMessagesCount = count - 500
                    }
                }
            }
        }
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
                ?.subscribeToRoomChat(channelKey, clubId, roomChatChildListener)
    }

    fun unSubscribeToFirebaseDB(channelKey: String?, clubId :String?) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)?.unsubscribeToRoomChat(channelKey,clubId,roomChatChildListener)
    }

    fun sendMessage(roomID: String?, clubId :String?,roomChatMessage: RoomChatMessage) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)?.sendMessage(roomID,clubId,
            ChatMessage("",roomChatMessage.message,roomChatMessage.sender,roomChatMessage.serverTimestamp,
                roomChatMessage.clientTimestamp,roomChatMessage.profilePic,false,roomChatMessage.senderId)
        )
    }

    fun setRoomOffset(userId: String,roomID: String, clubId: String?) {
        if (messages.size > 0  && totalMessagesCount > 0) {
            TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)?.setReadOffsetForRoom(
                userId, roomID, clubId, ReadOffsetChat(messages.last().pushKey,totalMessagesCount))
        }
    }

    fun deleteMessage(roomID: String?, clubId: String?, pushKey: String) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)?.deleteChatMessageNode(roomID, clubId, pushKey)
    }

    companion object {
        const val TAG = "ChatDetailsFragmentViewModel"
    }
}