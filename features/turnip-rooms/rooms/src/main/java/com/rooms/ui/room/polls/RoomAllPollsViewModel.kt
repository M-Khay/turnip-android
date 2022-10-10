package com.rooms.ui.room.polls

import android.app.Application
import android.content.Context
import androidx.annotation.NonNull
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.rooms.firebaseDatabase.data.PollInfoData
import com.rooms.firebaseDatabase.data.UserOption
import com.rooms.network.remote.ApiClient
import com.rooms.ui.room.container.RoomDetailsContainerViewModel
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.streamer.utils.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlin.coroutines.CoroutineContext

class RoomAllPollsViewModel(val context: Application) : AndroidViewModel(context) {


    private val repository = ApiClient(context)
    private val coroutineContext: CoroutineContext get() = Job() + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    //fetch All Polls
    private val pollsList : MutableList<PollInfoData> = mutableListOf()
    val roomPollsInfo : MutableLiveData<MutableList<PollInfoData>> = MutableLiveData()

    private val pollsListener: ChildEventListener = object : ChildEventListener {

        override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
            try {
                val data: PollInfoData? = snapshot.getValue(PollInfoData::class.java)
                data?.let {
                    pollsList.add(data)
                    roomPollsInfo.postValue(pollsList)
                    populateSelectedResponseForPollId(data._id,data.club,data.room, AuthPrefsUtil.getPrimaryClubId())
                }
                Log.d(TAG, "onPollAdded:  $data")
            } catch (e: Exception) {
                Log.e(TAG, "onPollAdded: ${e.localizedMessage}", e)
            }
        }

        override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {
            try {
                val data: PollInfoData? = snapshot.getValue(PollInfoData::class.java)
                data?.let {info ->
                    val pollIndex = pollsList.indexOfFirst { it._id == info._id }
                    if (pollIndex > -1) {
                        pollsList[pollIndex] = info
                    }
                    roomPollsInfo.postValue(pollsList)
                    populateSelectedResponseForPollId(data._id,data.club,data.room, AuthPrefsUtil.getPrimaryClubId())
                }
                Log.d(TAG, "onPollDataChange:  $data")
            } catch (e: Exception) {
                Log.e(TAG, "onPollDataChange: ${e.localizedMessage}", e)
            }
        }

        override fun onChildRemoved(snapshot: DataSnapshot) {
            try {
                val data: PollInfoData? = snapshot.getValue(PollInfoData::class.java)
                data?.let {info ->
                    val pollIndex = pollsList.indexOfFirst { it._id == info._id }
                    if (pollIndex > -1) {
                        pollsList.removeAt(pollIndex)
                    }
                    roomPollsInfo.postValue(pollsList)
                }
                Log.d(TAG, "onPollRemoved:  $data")
            } catch (e: Exception) {
                Log.e(TAG, "onPollRemoved: ${e.localizedMessage}", e)
            }
        }

        override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {
            Log.e(TAG, "onChildMoved: not handled for Polls", )
        }

        override fun onCancelled(error: DatabaseError) {
            Log.e(TAG, "Can't listen to query $error", error.toException())
        }
    }

    private fun populateSelectedResponseForPollId(
        _id: String,
        club: String,
        room: String,
        uid: String
    ) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)?.getPollResponseForUser(_id,club,room,
            uid
        ) { data ->
            try {
                data.result?.getValue(UserOption::class.java)?.let { info ->
                    pollsList.find { it._id == _id }?.userResponse = info
                    roomPollsInfo.postValue(pollsList)
                }
            } catch (e: java.lang.Exception) {
                Log.e(RoomDetailsContainerViewModel.TAG, "populateSelectedResponseForPollId: ", e)
            }
        }
    }

    fun subscribeToPolls(requireContext: Context, clubId:  String, roomId: String) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)?.subscribeToAllPolls(roomId,clubId,pollsListener)
    }

    fun unSubscribeToPolls(requireContext: Context, clubId: String, roomId: String) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)?.unSubscribeToAllPolls(roomId,clubId,pollsListener)
    }

    companion object {
        const val TAG = "RoomAllPollsViewModel"
    }
}