package gg.turnip.android.ui.onBoarding.followrecommendation

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import gg.turnip.android.network.ApiClient
import gg.turnip.android.network.data.onboarding.AllSelectedProfilesFollowRequest
import gg.turnip.android.network.data.onboarding.RecommendedProfileResponse
import gg.turnip.android.ui.onBoarding.followrecommendation.adapter.data.*
import gg.turnip.android.util.ApiConstant
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import okhttp3.ResponseBody
import kotlin.coroutines.CoroutineContext

class FollowUserRecommendationViewModel(val app: Application) : AndroidViewModel(app) {

    companion object {
        var FOLLOW_PROFILE_SHOWN_COUNT = 6
        var PRESELECTED_PROFILE_COUNT = 6
        var MAX_ITEM_SHOWN_IN_RECOMMENDATION = FOLLOW_PROFILE_SHOWN_COUNT + 1

    }

    private val repository = ApiClient(app)
    private val coroutineContext: CoroutineContext get() = SupervisorJob() + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)
    private val _recommendedProfiles: MutableLiveData<StatefulResult<RecommendedProfileResponse>> =
        MutableLiveData()
    val recommendedProfiles: LiveData<StatefulResult<RecommendedProfileResponse>> get() = _recommendedProfiles

    private val _usersSelected: MutableLiveData<UpdatedUserData> =
        MutableLiveData()
    val usersSelected: LiveData<UpdatedUserData> get() = _usersSelected

    private val _followSelectedProfileResponse: MutableLiveData<StatefulResult<ResponseBody>> =
        MutableLiveData()
    val followSelectedProfileResponse: LiveData<StatefulResult<ResponseBody>> get() = _followSelectedProfileResponse

    fun getFollowUserRecommendation(context: Context) {
        scope.launch(ApiConstant.context) {
            StatefulResponseHandler(_recommendedProfiles) {
                repository.getRecommendedProfiles()
            }.handleResponse(context)
        }
    }


    fun followSelectedUsersFromRecommendation(context: Context) {
        scope.launch(ApiConstant.context) {
            val selectedUsersClubsIds = mutableListOf<String>()
            usersSelected.value?.allSelectedUsers?.forEach {
                selectedUsersClubsIds.add(it.profileId)
            }
            val allSelectedProfilesFollowRequest =
                AllSelectedProfilesFollowRequest(true, selectedUsersClubsIds, true)
            StatefulResponseHandler(_followSelectedProfileResponse) {
                repository.followSelectedUsersFromRecommendation(allSelectedProfilesFollowRequest)
            }.handleResponse(context)
        }
    }


    fun getContractedRecommendedProfilesList(recommendedProfiles: RecommendedProfileResponse): List<RecommendedUserBaseData> {
        val recommendedProfileList = mutableListOf<RecommendedUserBaseData>()
        val followingProfileList =
            UpdatedUserData(null, emptyList<FollowUserData>().toMutableList())
        var index = 0
        for (item in recommendedProfiles.profiles) {
            if (index < FOLLOW_PROFILE_SHOWN_COUNT) {
                val data = FollowUserData(
                    item.userId,
                    item.profileId,
                    item.username,
                    item.name,
                    item.thumbnailUrl,
                    item.subText,
                    item.stickerUrl,
                    true
                )
                recommendedProfileList.add(data)
                if (index < PRESELECTED_PROFILE_COUNT) {
                    followingProfileList.allSelectedUsers.add(data)
                }
            } else {
                val data = ShowMoreUserData(
                    item.username + " and ${
                        recommendedProfiles.count?.minus(
                            FOLLOW_PROFILE_SHOWN_COUNT
                        ) ?: FOLLOW_PROFILE_SHOWN_COUNT
                    } others",
                    "are also on zaps. Tap to see them all",
                    item.thumbnailUrl,
                    if ((recommendedProfiles.count
                            ?: 0) > FOLLOW_PROFILE_SHOWN_COUNT + 1
                    ) recommendedProfiles.profiles[index + 1].thumbnailUrl else "",
                    if ((recommendedProfiles.count
                            ?: 0) > FOLLOW_PROFILE_SHOWN_COUNT + 2
                    ) recommendedProfiles.profiles[index + 2].thumbnailUrl else "",
                    false
                )
                recommendedProfileList.add(data)
                break;
            }
            index++
        }
        _usersSelected.postValue(followingProfileList)
        return recommendedProfileList
    }

    fun getExpandedRecommendedProfilesList(): List<RecommendedUserBaseData> {
        val recommendedProfileList = mutableListOf<RecommendedUserBaseData>()

        if (recommendedProfiles.value is Success<RecommendedProfileResponse>) {

            val item =
                (recommendedProfiles.value as Success<RecommendedProfileResponse>).data.profiles


            item.forEachIndexed { index, item ->

                val data = FollowUserData(
                    item.userId,
                    item.profileId,
                    item.username,
                    item.name,
                    item.thumbnailUrl,
                    item.subText,
                    item.stickerUrl,
                    index < FOLLOW_PROFILE_SHOWN_COUNT
                )
                recommendedProfileList.add(data)
            }

            return recommendedProfileList

        }
        return emptyList()
    }

    fun removeSelectedUserFromFollowingList(data: FollowUserData) {
        val currentList = _usersSelected.value
        data.isSelected = false
        currentList?.selectedUser = data
        var i = -1
        currentList?.allSelectedUsers?.forEachIndexed { index, item ->
            if (data.profileId == item.profileId)
                i = index
        }
        if(i!=-1) {
            currentList?.allSelectedUsers?.removeAt(i)
        }
        currentList?.let {
            _usersSelected.value = it
        }
    }

    fun addSelectedUserToFollowingList(data: FollowUserData) {
        val currentList = _usersSelected.value
        currentList?.allSelectedUsers?.remove(data)
        data.isSelected = true
        currentList?.selectedUser = data
        currentList?.allSelectedUsers?.add(data)
        currentList?.let {
            _usersSelected.postValue(it)
        }
    }
}