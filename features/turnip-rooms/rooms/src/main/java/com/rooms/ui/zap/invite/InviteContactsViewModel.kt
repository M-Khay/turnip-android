package com.rooms.ui.zap.invite

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.rooms.network.data.clubdetail.FollowProfileResponse
import com.rooms.network.data.clubdetail.FollowState
import com.rooms.network.data.zap.invite.InviteContactList
import com.rooms.network.data.zap.invite.InviteContactListResponse
import com.rooms.network.data.zap.invite.MarkInvitedRequest
import com.rooms.network.remote.ApiClient
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.remote.ApiConstant
import gg.turnip.streamer.network.remote.StatefulResponseHandlerWithLiveEvent
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.utils.LiveEvent
import gg.turnip.streamer.utils.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import okhttp3.ResponseBody
import kotlin.coroutines.CoroutineContext

class InviteContactsViewModel(context: Application) : AndroidViewModel(context) {
    private val repository = ApiClient(context)
    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)
    var inviteSentCounter = 0

    private var _inviteContactList: MutableLiveData<StatefulResult<LiveEvent<InviteContactListResponse>>> =
        MutableLiveData()
    val inviteContactList: LiveData<StatefulResult<LiveEvent<InviteContactListResponse>>> get() = _inviteContactList

    private var _inviteAllContacts: MutableLiveData<StatefulResult<LiveEvent<ResponseBody>>> =
        MutableLiveData()
    val inviteAllContacts: LiveData<StatefulResult<LiveEvent<ResponseBody>>> get() = _inviteAllContacts

     val _followRecommendedProfileResponse: MutableLiveData<InviteContactList> =
        MutableLiveData()
    val _followRecommendedProfileResponseClone: MutableLiveData<StatefulResult<LiveEvent<FollowProfileResponse>>> =
        MutableLiveData()
    var receivedInviteContactList: List<InviteContactList>? = null

    private var inviteText: String? = null

    fun getInviteContactList(context: Context) {
        scope.launch {
            StatefulResponseHandlerWithLiveEvent(_inviteContactList) {
                repository.getInviteContactList()
            }.handleResponse(context)
        }
    }


    fun markInvited(context: Context, markInvitedRequest: MarkInvitedRequest) {
        scope.launch {
            repository.markInvitedForContact(markInvitedRequest)
        }
    }

    fun inviteAllContacts(context: Context) {
        scope.launch {
            StatefulResponseHandlerWithLiveEvent(_inviteAllContacts) {
                repository.inviteAllContacts()
            }.handleResponse(context)
        }
    }


    fun setInviteText(inviteTextValue: String, inviteLinkValue:String) {
        inviteText = "$inviteTextValue $inviteLinkValue"
    }

    fun followRecommendedProfile(currentFollowState: String?, isProfilePrivate : Boolean? ,profileId: String, context: Context) {
        val follow = getNewFollowState(profileId,currentFollowState,isProfilePrivate)
        scope.launch(ApiConstant.context) {
            try {
                val data =
                    StatefulResponseHandlerWithLiveEvent(_followRecommendedProfileResponseClone) {
                        repository.followClub(profileId, follow)
                    }.handleResponse(context)
                Log.d("follow club response", _followRecommendedProfileResponseClone.value.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : follow club")
            }
        }
    }

    private fun getNewFollowState(profileId :String, currentFollowState: String?, profilePrivate: Boolean?): Boolean {
        val selectedProfile = receivedInviteContactList?.find { it.profileId == profileId  }
        var follow = false
        if (profilePrivate == true) {
            if (currentFollowState == FollowState.FOLLOWING.state || currentFollowState == FollowState.REQUESTED.state) {
                selectedProfile?.myFollowState = FollowState.NOT_FOLLOWING.state
            } else {
                follow = true
                selectedProfile?.myFollowState = FollowState.REQUESTED.state
            }
        } else if (currentFollowState == FollowState.FOLLOWING.state) {
            selectedProfile?.myFollowState =FollowState.NOT_FOLLOWING.state

            follow = false
        } else if (currentFollowState == FollowState.NOT_FOLLOWING.state) {
            selectedProfile?.myFollowState  = FollowState.FOLLOWING.state
            follow = true
        }
        selectedProfile?.let {
            _followRecommendedProfileResponse.value = it
        }
        return follow
    }

    fun getInviteText(shareSourceType: InviteContactsFragment.ShareSourceType): String? {
        return inviteText+"?c=${shareSourceType.turnipId}"
    }

    fun myGetInviteSentCounter():Int{
        inviteSentCounter += 1
        return inviteSentCounter
    }

}