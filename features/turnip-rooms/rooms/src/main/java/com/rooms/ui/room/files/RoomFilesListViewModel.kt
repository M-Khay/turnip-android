package com.rooms.ui.room.files

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.rooms.ui.room.chat.ChatDetailsFragmentViewModel
import com.rooms.ui.room.images.RoomAllImageListViewModel
import gg.turnip.chat.ui.data.FileChatMessageData
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.realtime.firebaseDatabase.data.ImageChatMessageData
import gg.turnip.realtime.firebaseDatabase.data.VideoChatMessageData
import gg.turnip.streamer.utils.Log

class RoomFilesListViewModel(val context: Application) : AndroidViewModel(context) {
    val filesChatFirebaseData: MutableLiveData<MutableList<FileChatMessageData>> = MutableLiveData()
    val videoFilesChatFirebaseData: MutableLiveData<MutableList<FileChatMessageData>> =
        MutableLiveData()

    private val filesList: MutableList<FileChatMessageData> = mutableListOf()
    private val videoFilesList: MutableList<FileChatMessageData> = mutableListOf()


    private val roomFilesChildListener: ChildEventListener = object : ChildEventListener {

        override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
            val data = snapshot.getValue(FileChatMessageData::class.java)
            Log.d(TAG, "onChildAdded:  $data")
            data?.let {
                if (!data.deleted)
                    filesList.add(it)
            }
            filesChatFirebaseData.postValue(filesList)
        }

        override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {
            val data = snapshot.getValue(FileChatMessageData::class.java)
            data?.let {
                filesList.add(it)
            }
            filesChatFirebaseData.postValue(filesList)
        }

        override fun onChildRemoved(snapshot: DataSnapshot) {
            val data = snapshot.getValue(FileChatMessageData::class.java)
            Log.d(TAG, "onChildRemoved:  $data")

            data?.let {
                filesList.remove(it)
            }
            filesChatFirebaseData.postValue(filesList)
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

    private val roomImageGetCompleteListener: OnCompleteListener<DataSnapshot> =
        OnCompleteListener<DataSnapshot> { snapshot ->
            snapshot.result.children.forEach {
                val data = it.getValue(VideoChatMessageData::class.java)
                Log.d(RoomAllImageListViewModel.TAG, "onChildAdded:  $data")
                data?.let {
                    val convertedData = FileChatMessageData(
                        data.fileName,
                        data.fileSize,
                        data.mimeType,
                        data.fileUrl,
                        data.highResThumbnailUrl,
                        data.deleted,
                        data.profilePic,
                        data.sender,
                        data.senderId,
                        data.serverTimestamp,
                        data.pushKey
                    )
                    if (!convertedData.deleted)
                        videoFilesList.add(convertedData)
                }
            }
            videoFilesChatFirebaseData.postValue(videoFilesList)
        }


    private val roomVideoFilesChildListener: ChildEventListener = object : ChildEventListener {

        override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
            val data = snapshot.getValue(VideoChatMessageData::class.java)

            data?.let {
                val convertedData = FileChatMessageData(
                    data.fileName,
                    data.fileSize,
                    data.mimeType,
                    data.fileUrl,
                    data.highResThumbnailUrl,
                    data.deleted,
                    data.profilePic,
                    data.sender,
                    data.senderId,
                    data.serverTimestamp
                )
                    if (!convertedData.deleted)
                        videoFilesList.add(convertedData)
                }
                videoFilesChatFirebaseData.postValue(filesList)
            }

        override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {
            val data = snapshot.getValue(VideoChatMessageData::class.java)
            data?.let {
                val convertedData = FileChatMessageData(
                    data.fileName,
                    data.fileSize,
                    data.mimeType,
                    data.fileUrl,
                    data.highResThumbnailUrl,
                    data.deleted,
                    data.profilePic,
                    data.sender,
                    data.senderId,
                    data.serverTimestamp
                )
                if (!convertedData.deleted)
                    videoFilesList.add(convertedData)
            }
            videoFilesChatFirebaseData.postValue(filesList)
        }

        override fun onChildRemoved(snapshot: DataSnapshot) {
            val data = snapshot.getValue(FileChatMessageData::class.java)
            Log.d(TAG, "onChildRemoved:  $data")

            data?.let {
                videoFilesList.remove(it)
            }
            videoFilesChatFirebaseData.postValue(videoFilesList)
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
        const val TAG = "RoomFilesListViewModel"
    }

    fun subscribeToFirebaseDB(roomId: String?, clubId: String?) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.subscribeToRoomFiles(roomId, clubId, roomFilesChildListener)


        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.subscribeToRoomImage(roomId, clubId, roomImageGetCompleteListener)


    }


    fun unsubscribeToFirebaseDB(roomId: String?, clubId: String?) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.unsubscribeToRoomFiles(roomId, clubId, roomFilesChildListener)
    }
}