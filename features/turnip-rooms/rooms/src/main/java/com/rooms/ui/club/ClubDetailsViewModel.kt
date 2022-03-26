package com.rooms.ui.club

import android.app.Activity
import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.rooms.network.data.clubdetail.ClubDetailsResponse
import com.rooms.network.data.clubsettings.UpdateClubDetailsRequest
import com.rooms.network.data.clubsettings.UpdateClubInfoRequest
import com.rooms.network.data.clubsettings.UpdateClubRequestBody
import com.rooms.network.data.roomdetails.RoomMembersResponse
import com.rooms.network.data.roomsettings.UpdateRoomInfoRequest
import com.rooms.network.data.roomsettings.UpdateRoomRequestBody
import com.rooms.network.remote.ApiClient
import com.rooms.service.event.RoomEvent
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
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


    private val _clubMembers: MutableLiveData<StatefulResult<RoomMembersResponse>> =
        MutableLiveData()
    val clubMembers: LiveData<StatefulResult<RoomMembersResponse>> get() = _clubMembers

    private val _clubDeleteResponse: MutableLiveData<StatefulResult<Any>> =
        MutableLiveData()
    val clubDeleteResponse: LiveData<StatefulResult<Any>> get() = _clubDeleteResponse

    //member remove
    private val _memberRemoveResponse: MutableLiveData<StatefulResult<Any>> =
        MutableLiveData()
    val memberRemoveResponse: LiveData<StatefulResult<Any>> get() = _memberRemoveResponse

    //update room info
    private val _clubDetailsUpdateResponse: MutableLiveData<StatefulResult<Any>> =
        MutableLiveData()
    val clubDetailsUpdateResponse: LiveData<StatefulResult<Any>> get() = _clubDetailsUpdateResponse

    //leave club
    private val _leaveClubResponse: MutableLiveData<StatefulResult<Any>> =
        MutableLiveData()
    val leaveClubResponse: LiveData<StatefulResult<Any>> get() = _leaveClubResponse


    fun getClubDetails(clubId: String) {
        scope.launch(ApiConstant.context) {
            try{

            val data =
                StatefulResponseHandler(_clubDetails) {
                    repository.getClubDetails(clubId)
                }.handleResponse(
                    context
                )
            Log.d("getClubDetails", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : api/v1/clubs/{clubId}")

            }
        }
    }

    fun deleteClub(clubId: String, context: Activity) {
        scope.launch(ApiConstant.context) {
            try{
            val data =
                StatefulResponseHandler(_clubDeleteResponse) {
                    repository.deleteClub(clubId)
                }.handleResponse(
                    context
                )
            Log.d("deleteClub", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : api/v1/clubs/{clubId}")

            }
        }
    }

    fun removeMember(clubId: String,userId: String, context: Context) {
        scope.launch(ApiConstant.context) {
            try{
            val data =
                StatefulResponseHandler(_memberRemoveResponse) {
                    repository.removeUserFromClub(clubId,userId)
                }.handleResponse(
                    context
                )
            Log.d("removeMember", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API :/api/v1/clubs/{clubId}/members/{userId}")

            }
        }
    }

    fun leaveClub(clubId: String, context: Context) {
        scope.launch(ApiConstant.context) {
            try{
            val data =
                StatefulResponseHandler(_memberRemoveResponse) {
                    repository.leaveClub(clubId)
                }.handleResponse(
                    context
                )
            Log.d("leaveClub", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API /api/v1/clubs/{clubId}/leave")

            }
        }
    }

    fun fetchMemberList(roomId: String, context: Context) {
        scope.launch(ApiConstant.context) {
            try {
                val data =
                    StatefulResponseHandler(_clubMembers) {
                        repository.getClubMembers(roomId)
                    }.handleResponse(
                        context
                    )
                Log.d("fetchMemberList", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : /api/v1/clubs/{clubId}/members")

            }
        }
    }

    fun updateClubDetails(clubId: String,context: Context, roomName : String, thumbnail : String) {
        scope.launch(ApiConstant.context) {
            try {
                val data =
                    StatefulResponseHandler(_clubDetailsUpdateResponse) {
                        repository.updateClubDetails(
                            clubId,
                            UpdateClubInfoRequest(
                                UpdateClubRequestBody(
                                    "Club",
                                    roomName,
                                    thumbnail
                                )
                            )
                        )
                    }.handleResponse(
                        context
                    )
                Log.d("updateRoomDetails", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : /api/v1/clubs/{clubId}")

            }
        }
    }

    fun updateRole(clubId: String, userId: String, request: UpdateClubDetailsRequest) {
        scope.launch(ApiConstant.context) {
            try{
            val data =
                StatefulResponseHandler(_memberRemoveResponse) {
                    repository.makeUserAsAdmin(clubId,userId,request)
                }.handleResponse(
                    context
                )
            Log.d("updateRole", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : /api/v1/clubs/{clubId}/members/{memberId}/roles")

            }
        }
    }
}
