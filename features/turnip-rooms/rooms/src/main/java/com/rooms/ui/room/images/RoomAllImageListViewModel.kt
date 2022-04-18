package com.rooms.ui.room.images

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.rooms.ui.room.chat.ChatDetailsFragmentViewModel
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.realtime.firebaseDatabase.data.ImageChatMessageData
import gg.turnip.streamer.utils.Log

class RoomAllImageListViewModel(val context: Application) : AndroidViewModel(context) {
    val imageChatFirebaseData: MutableLiveData<MutableList<ImageChatMessageData>> =
        MutableLiveData()

    private val imageList: MutableList<ImageChatMessageData> = mutableListOf()
    private val roomImageGetCompleteListener: OnCompleteListener<DataSnapshot> =
        OnCompleteListener<DataSnapshot> { snapshot ->
            snapshot.result.children.forEach {
                val data = it.getValue(ImageChatMessageData::class.java)
                Log.d(TAG, "onChildAdded:  $data")
                data?.let {
                    if (!data.deleted)
                        imageList.add(it)
                }
            }
            imageChatFirebaseData.postValue(imageList)
        }

    private val roomImageChildListener: ChildEventListener = object : ChildEventListener {

        override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
            val data = snapshot.getValue(ImageChatMessageData::class.java)
            Log.d(TAG, "onChildAdded:  $data")
            data?.let {
                if (!data.deleted)
                    imageList.add(it)
            }
            imageChatFirebaseData.postValue(imageList)
        }

        override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {
            val data = snapshot.getValue(ImageChatMessageData::class.java)
            data?.let {
                imageList.add(it)
            }
            imageChatFirebaseData.postValue(imageList)
        }

        override fun onChildRemoved(snapshot: DataSnapshot) {
            val data = snapshot.getValue(ImageChatMessageData::class.java)
            Log.d(TAG, "onChildRemoved:  $data")

            data?.let {
                imageList.remove(it)
            }
            imageChatFirebaseData.postValue(imageList)
        }

        override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {
            val data = snapshot.getValue(Any::class.java)
            Log.d(TAG, "onChildMoved:  $data")
        }

        override fun onCancelled(error: DatabaseError) {
            Log.e(
                ChatDetailsFragmentViewModel.TAG,
                "Can't listen to query $error",
                error.toException()
            )
        }
    }

    companion object {
        const val TAG = "RoomImageListViewModel"
    }

    fun subscribeToFirebaseDB(roomId: String?, clubId: String?) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.subscribeToRoomImage(roomId, clubId, roomImageGetCompleteListener)
    }


    fun unsubscribeToFirebaseDB(roomId: String?, clubId: String?) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.unsubscribeToRoomImage(roomId, clubId, roomImageChildListener)
    }
}