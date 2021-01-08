package com.rooms.ui.club

import android.app.Activity
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.rooms.network.data.clubdetail.ClubDetailsResponse
import com.rooms.network.data.roomdetails.RoomDetailsResponse
import com.rooms.network.remote.ApiClient
import com.rooms.service.event.RoomEvent
import gg.turnip.streamer.network.remote.ApiConstant
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.utils.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

class ClubDetailsViewModel(val context: Application) : AndroidViewModel(context) {

    private val repository = ApiClient(context)
    private val coroutineContext: CoroutineContext get() = Job() + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    private val _clubDetails: MutableLiveData<StatefulResult<ClubDetailsResponse>> =
        MutableLiveData()
    val clubDetails: LiveData<StatefulResult<ClubDetailsResponse>> get() = _clubDetails


    fun getClubDetails(clubId: String) {
        scope.launch(ApiConstant.context) {
            val data =
                StatefulResponseHandler(_clubDetails) {
                    repository.getClubDetails(clubId)
                }.handleResponse(
                    context
                )
            Log.d("RoomsDetailsResponse", data.toString())
        }
    }

}
