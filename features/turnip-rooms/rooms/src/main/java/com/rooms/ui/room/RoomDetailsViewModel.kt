package com.rooms.ui.room

import android.app.Activity
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.rooms.network.data.roomdetails.RoomDetailsResponse
import com.rooms.network.remote.ApiClient
import com.rooms.service.event.RoomEvent
import com.rooms.service.event.RoomRxBus
import com.rooms.ui.bottomSheetDialog.AUDIO_SOURCE
import com.rooms.ui.bottomSheetDialog.AudioSource
import gg.turnip.streamer.network.remote.ApiConstant
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.Prefs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

class RoomDetailsViewModel(context: Application) : AndroidViewModel(context) {

    private val repository = ApiClient(context)
    private val coroutineContext: CoroutineContext get() = Job() + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    private val _roomDetails: MutableLiveData<StatefulResult<RoomDetailsResponse>> =
        MutableLiveData()
    val roomDetails: LiveData<StatefulResult<RoomDetailsResponse>> get() = _roomDetails
    val roomStatusEvent: MutableLiveData<RoomEvent> = MutableLiveData()

    var audioSource: AudioSource = AudioSource.SPEAKER

    init {
        Log.d(TAG, " viewModel created")
    }

    fun onCreate() {
        listenForRoomEvents()
    }

    fun onDestroy() {

    }

    private fun listenForRoomEvents() {
        RoomRxBus.listen(RoomEvent::class.java).subscribe {
            onNewRoomEvent(it)
        }
    }

    private fun onNewRoomEvent(it: RoomEvent) {
        roomStatusEvent.postValue(it)
    }

    fun getRoomDetails(roomId: String, activity: Activity) {
        scope.launch(ApiConstant.context) {
            val data =
                StatefulResponseHandler(_roomDetails) {
                    repository.getRoomDetails(roomId)
                }.handleResponse(
                    activity
                )
            Log.d("RoomsDetailsResponse", data.toString())
        }
    }

    fun audioSourceChanged(source : AudioSource) {
        audioSource = source
        saveLastSelectedAudioSource(audioSource)
    }

    private fun saveLastSelectedAudioSource(audioSource: AudioSource) {
        Prefs.putString(AUDIO_SOURCE, audioSource.name)
    }

    fun deleteRoom() {

    }

    companion object {
        const val TAG = "RoomDetailsViewModel"
    }
}