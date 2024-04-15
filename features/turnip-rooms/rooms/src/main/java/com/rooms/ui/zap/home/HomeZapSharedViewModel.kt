package com.rooms.ui.zap.home

import android.app.Application
import android.content.Context
import androidx.annotation.Keep
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.WorkRequest
import com.example.turnip_media_creator.data.CustomZapAssetsResponse
import com.example.turnip_media_creator.data.ZapImageInfo
import com.rooms.network.data.clubdetail.FollowProfileResponse
import com.rooms.network.data.clubdetail.FollowState
import com.rooms.network.data.zap.AllReactionsOnZapResponse
import com.rooms.network.data.zap.Profile
import com.rooms.network.data.zap.RecommendLessRequest
import com.rooms.network.data.zap.RecommendedProfileListResponse
import com.rooms.network.data.zap.SetUserInterestRequest
import com.rooms.network.data.zap.UserInterestFeedObject
import com.rooms.network.data.zap.ZapBackUploadUrlRequest
import com.rooms.network.data.zap.ZapFeedChainItem
import com.rooms.network.data.zap.reaction.CustomZapReactionsResponse
import com.rooms.network.data.zap.reaction.PostZapReactionRequest
import com.rooms.network.data.zap.reaction.ZapReactionRequest
import com.rooms.network.data.zap.reaction.ZapReactionResponse
import com.rooms.network.data.zap.upload.ZapUploadStateResponse
import com.rooms.network.remote.ApiClient
import com.rooms.ui.zap.BaseZapFragment
import com.rooms.ui.zap.worker.UploadAiCoverFacesWorker
import com.rooms.ui.zap.worker.UploadZapWorker
import com.rooms.ui.zap.worker.UploadZapWorker.Companion.CLUB_ID
import com.rooms.ui.zap.worker.UploadZapWorker.Companion.FILE_URI
import com.rooms.ui.zap.worker.UploadZapWorker.Companion.METADATA_FILE_PATH
import gg.turnip.auth.network.data.UserInterestObject
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.auth.util.UserUtil
import gg.turnip.auth.util.UserUtil.getUserSelectedInterestList
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.remote.ApiConstant
import gg.turnip.streamer.network.remote.ResponseHandler
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResponseHandlerWithLiveEvent
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.utils.LiveEvent
import gg.turnip.streamer.utils.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.ResponseBody
import org.json.JSONObject
import kotlin.coroutines.CoroutineContext


class HomeZapSharedViewModel(private val context: Application) : AndroidViewModel(context) {


    private val repository = ApiClient(context)
    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    private var lastPostedZapId: String? = null
    private val _zapReactionResponse: MutableLiveData<StatefulResult<ZapReactionResponse>> =
        MutableLiveData()
    val zapReactionResponse: LiveData<StatefulResult<ZapReactionResponse>> get() = _zapReactionResponse
    private val _removeRecommendZap: MutableLiveData<ZapFeedChainItem> =
        MutableLiveData()
    val removeRecommendZap: LiveData<ZapFeedChainItem> get() = _removeRecommendZap

    private val _updateRecommendZap: MutableLiveData<ZapFeedChainItem> =
        MutableLiveData()
    val updateRecommendZap: LiveData<ZapFeedChainItem> get() = _updateRecommendZap

    private val _unUsedResponse: MutableLiveData<StatefulResult<ResponseBody>> =
        MutableLiveData()
    val unUsedResponse: LiveData<StatefulResult<ResponseBody>> get() = _unUsedResponse

    val _allReactionsOnZapResponse: MutableLiveData<StatefulResult<AllReactionsOnZapResponse>> =
        MutableLiveData()
    val allReactionsOnZapResponse: LiveData<StatefulResult<AllReactionsOnZapResponse>> get() = _allReactionsOnZapResponse

    val _customStickers: MutableLiveData<StatefulResult<CustomZapAssetsResponse>> =
        MutableLiveData()
    val customStickers: LiveData<StatefulResult<CustomZapAssetsResponse>> get() = _customStickers

    val _customOverlays: MutableLiveData<StatefulResult<CustomZapAssetsResponse>> =
        MutableLiveData()
    val customOverlays: LiveData<StatefulResult<CustomZapAssetsResponse>> get() = _customOverlays

    val _uploadStateResponse: MutableLiveData<StatefulResult<ZapUploadStateResponse>> =
        MutableLiveData()
    val uploadStateResponse: LiveData<StatefulResult<ZapUploadStateResponse>> get() = _uploadStateResponse

    val _customReactions: MutableLiveData<StatefulResult<CustomZapReactionsResponse>> =
        MutableLiveData()
    val customReactions: LiveData<StatefulResult<CustomZapReactionsResponse>> get() = _customReactions

    val _recommendedProfileListForFollow: MutableLiveData<RecommendedProfileListResponse> =
        MutableLiveData()
    val recommendedProfileListForFollow: LiveData<RecommendedProfileListResponse> get() = _recommendedProfileListForFollow

    val storedRecommendedProfileListForFollow: MutableLiveData<RecommendedProfileListResponse> =
        MutableLiveData()

    private val _removeRecommendedProfileResponse: MutableLiveData<StatefulResult<ResponseBody>> =
        MutableLiveData()

    private val _followRecommendedProfileResponse: MutableLiveData<StatefulResult<LiveEvent<FollowProfileResponse>>> =
        MutableLiveData()

    val followRecommendedProfileResponse: MutableLiveData<StatefulResult<LiveEvent<FollowProfileResponse>>> get() = _followRecommendedProfileResponse

    val _setUserInterestResponse = MutableLiveData<StatefulResult<ResponseBody>>()
    val setUserInterestResponse: LiveData<StatefulResult<ResponseBody>>
        get() = _setUserInterestResponse

    val _setUserInterestResponseOnWidget = MutableLiveData<StatefulResult<ResponseBody>>()
    val setUserInterestResponseOnWidget: LiveData<StatefulResult<ResponseBody>>
        get() = _setUserInterestResponseOnWidget
    val shouldShowPostAddInterestCard = MutableLiveData<Boolean?>()

    var allInterestList: UserInterestFeedObject? = null

    var fetchedCustomAssets = false

    val uploadStatusData: MutableLiveData<UploadStatus?> = MutableLiveData(null)
    var uploadParentZapId: String? = null
    var zapImageInfo: ZapImageInfo? = null
    var aiZapInfo: String? = null
    var workRequest: WorkRequest? = null
    var workManager: WorkManager? = null

    fun getRecommendedProfilesForHomeFeed() {
        if (storedRecommendedProfileListForFollow.value?.profileList.isNullOrEmpty()) {
            scope.launch {
                try {
                    val data = ResponseHandler(
                        repository.getRecommendedProfileListForFollow()
                    ).handleResponse(
                        context
                    )
                    data?.let {
                        _recommendedProfileListForFollow.postValue(it)
                        storedRecommendedProfileListForFollow.postValue(it)
                    }
                }catch (exception:Exception){

                }
            }
        } else {
            // if the profile list has already been fetched, just post stored data again to recommended list
            // so that it can be again attached to the feed list through its( recommendedProfileListForFollow) observer
            _recommendedProfileListForFollow.postValue(storedRecommendedProfileListForFollow.value)
        }
    }

    suspend fun getAllInterestList(): UserInterestFeedObject? {
        //check in DB if not already downloaded fetch and download them
        try {
        val userAlreadySelectedInterest =
            getUserSelectedInterestList(AuthPrefsUtil.getPrimaryClubId())
        if (allInterestList == null) {
            val userInterest = scope.async {
                allInterestList = ResponseHandler(
                    repository.getAllInterestList()
                ).handleResponse(
                    context
                )
                allInterestList
            }
            userInterest.await()
            allInterestList?.data?.topics?.forEach {
                it.isSelected = userAlreadySelectedInterest?.contains(it._id) == true

            }
            return allInterestList
        } else {
            allInterestList?.data?.topics?.forEach {
                it.isSelected = userAlreadySelectedInterest?.contains(it._id) == true
            }
            return allInterestList
        }
        }catch (exception:Exception){
            return null

        }

    }

    fun getUserSelectedInterestList(): List<UserInterestObject>? {
        val userAlreadySelectedInterest =
            getUserSelectedInterestList(AuthPrefsUtil.getPrimaryClubId())
        val userSelectedInterestList = mutableListOf<UserInterestObject>()
        allInterestList?.data?.topics?.forEach {
            if (userAlreadySelectedInterest?.contains(it._id) == true) {
                userSelectedInterestList.add(it)
            }
        }
        return userSelectedInterestList
    }

    fun getSelectedInterestList(userInterestList : List<String>): List<UserInterestObject> {
        val userSelectedInterestList = mutableListOf<UserInterestObject>()
        allInterestList?.data?.topics?.forEach {
            if (userInterestList.contains(it._id)) {
                userSelectedInterestList.add(it)
            }
        }
        return userSelectedInterestList
    }

    fun setUserInterest(topics: List<UserInterestObject>) {
        UserUtil.saveUserInterestList(AuthPrefsUtil.getPrimaryClubId(), topics)
        scope.launch {
            val selectedInterestIdList = mutableListOf<String>()
            topics.forEach {
                selectedInterestIdList.add(it._id)
            }
            val userInterestRequest = SetUserInterestRequest(selectedInterestIdList)
            StatefulResponseHandler(_setUserInterestResponse) {
                repository.setUserInterest(userInterestRequest)
            }.handleResponse(
                context
            )
        }
    }

    fun setUserInterestFromWidget(topics: List<UserInterestObject>) {
        UserUtil.saveUserInterestList(AuthPrefsUtil.getPrimaryClubId(), topics)
        shouldShowPostAddInterestCard.value = true
        scope.launch {
            val selectedInterestIdList = mutableListOf<String>()
            topics.forEach {
                selectedInterestIdList.add(it._id)
            }
            val userInterestRequest = SetUserInterestRequest(selectedInterestIdList)
            StatefulResponseHandler(_setUserInterestResponseOnWidget) {
                repository.setUserInterest(userInterestRequest)
            }.handleResponse(
                context
            )
        }
    }

    fun followRecommendedProfile(data: Profile, profileId: String, context: Context) {
        val follow = updateProfileInStoredRecommendedProfileList(data)
        scope.launch(ApiConstant.context) {
            try {
                val data =
                    StatefulResponseHandlerWithLiveEvent(_followRecommendedProfileResponse) {
                        repository.followClub(profileId, follow)
                    }.handleResponse(context)
                Log.d("follow club response", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : follow club")
            }
        }
    }

    private fun updateProfileInStoredRecommendedProfileList(data: Profile): Boolean {
        var follow = false
        if (data.private) {
            if (data.myFollowState == FollowState.FOLLOWING.state || data.myFollowState == FollowState.REQUESTED.state) {
                data.myFollowState = FollowState.NOT_FOLLOWING.state
            } else {
                follow = true
                data.myFollowState = FollowState.REQUESTED.state
            }
        } else if (data.myFollowState == FollowState.FOLLOWING.state) {
            data.myFollowState = FollowState.NOT_FOLLOWING.state
        } else if (data.myFollowState == FollowState.NOT_FOLLOWING.state) {
            data.myFollowState = FollowState.FOLLOWING.state
            follow = true
        }
        val selectedProfileIndex =
            storedRecommendedProfileListForFollow.value?.profileList?.indexOf(data)

        selectedProfileIndex?.let {
            val storedProfile =
                storedRecommendedProfileListForFollow.value?.profileList?.get(selectedProfileIndex)
            storedProfile?.myFollowState = data.myFollowState
            storedRecommendedProfileListForFollow.postValue(storedRecommendedProfileListForFollow.value)
        }
        return follow
    }

    fun removeProfileFromStoredRecommendedProfileList(data: Profile) {
        val selectedProfileIndex =
            storedRecommendedProfileListForFollow.value?.profileList?.indexOf(data)
        selectedProfileIndex?.let {
            storedRecommendedProfileListForFollow.value?.profileList?.removeAt(selectedProfileIndex)
            storedRecommendedProfileListForFollow.postValue(storedRecommendedProfileListForFollow.value)
        }
    }

    fun removeRecommendedProfile(data: Profile, profileId: String, context: Context) {
        removeProfileFromStoredRecommendedProfileList(data)
        scope.launch {
            StatefulResponseHandler(_removeRecommendedProfileResponse) {
                repository.removeRecommendedZap(profileId)
            }.handleResponse(
                context
            )
        }

    }


    fun postZapReaction(zapId: String, reactionId: String, reactionUrl: String) {
        scope.launch {
            StatefulResponseHandler(_zapReactionResponse) {
                repository.postZapReaction(
                    zapId,
                    PostZapReactionRequest(ZapReactionRequest(reactionId, reactionUrl))
                )
            }.handleResponse(
                context
            )
        }

    }

    fun getAllReactionsOnZap(zapId: String) {
        scope.launch {
            StatefulResponseHandler(_allReactionsOnZapResponse) {
                repository.getAllReactionsOnZap(zapId)
            }.handleResponse(
                context
            )
        }

    }

    fun deleteZapReaction(zapId: String) {
        scope.launch {
            StatefulResponseHandler(_zapReactionResponse) {
                repository.deleteZapReaction(zapId)
            }.handleResponse(
                context
            )
        }

    }

    private val mutex = Mutex()
    var removeRecommendedZap: Job? = null
    fun removeRecommendedZap(data: ZapFeedChainItem) {
        data.showUndoRemovingRecommendedZapView = true
        _updateRecommendZap.postValue(data)
        scope.launch {
            mutex.withLock {
                removeRecommendedZap = scope.launch {
                    delay(5000)
                    _removeRecommendZap.postValue(data)
                    StatefulResponseHandler(_unUsedResponse) {
                        repository.removeRecommendedZapChainId(RecommendLessRequest(data.chainId))
                    }.handleResponse(
                        context
                    )
                }
            }
        }
    }

    fun undoRemovingRecommendedZap(data: ZapFeedChainItem) {
        removeRecommendedZap?.cancel()
        data.showUndoRemovingRecommendedZapView = false
        _updateRecommendZap.postValue(data)
    }


    fun getCustomStickers() {
        scope.launch {
            StatefulResponseHandler(_customStickers) {
                repository.getStickers()
            }.handleResponse(
                context
            )
        }
    }

    fun getCustomOverlays() {
        scope.launch {
            StatefulResponseHandler(_customOverlays) {
                repository.getOverlays()
            }.handleResponse(
                context
            )
        }
    }

    fun getCustomReactions() {
        scope.launch {
            StatefulResponseHandler(_customReactions) {
                repository.getReactions()
            }.handleResponse(
                context
            )
        }
    }

    fun getZapUploadRequest(zapBackUploadRequest: ZapBackUploadUrlRequest) {
        scope.launch {
            val response = ResponseHandler(
                repository.getUploadUrlForZapBack(zapBackUploadRequest)
            ).handleResponse(context)
        }
    }

    fun saveLastPostedZapId(id: String?) {
        lastPostedZapId = id
    }

    fun updateUploadState(status: UploadStatus?) {
        uploadStatusData.postValue(status)
    }

    fun getZapStatusForId(zapId: String, context: Context) {
        scope.launch {
            StatefulResponseHandler(_uploadStateResponse) {
                repository.getZapStatus(zapId)
            }.handleResponse(context)
        }
    }

    fun startAiCoverUpload(imageAIInfo: String, selectedZapId: String?) {
        workManager = WorkManager.getInstance(context)

        val workManagerData: Data.Builder = Data.Builder()
        workManagerData.putString(
            UploadZapWorker.ATTRIBUTES,imageAIInfo
        )
        workManagerData.putString(CLUB_ID, AuthPrefsUtil.getPrimaryClubId())
        workManagerData.putString(UploadZapWorker.PARENT_ZAP_ID, selectedZapId)


        this.aiZapInfo = imageAIInfo
        val constraints = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()

        workRequest = OneTimeWorkRequest.Builder(UploadAiCoverFacesWorker::class.java)
            .setInputData(workManagerData.build())
            .setConstraints(constraints)
            .addTag(BaseZapFragment.WORKER_TAG_AI_COVER)
            .build()
        workManager?.getWorkInfoByIdLiveData(workRequest!!.id)?.observeForever(aiZapWorkerObserver)
        workManager?.enqueue(workRequest!!)
    }

    fun startZapUploadJob(
        selectedZapId: String?,
        imageInfo: ZapImageInfo?
    ) {

        workManager = WorkManager.getInstance(context)

        val workManagerData: Data.Builder = Data.Builder()
        workManagerData.putString(UploadZapWorker.CONTENT_TYPE, "image")
        workManagerData.putString(FILE_URI, imageInfo?.uri.toString())
        workManagerData.putString(CLUB_ID, AuthPrefsUtil.getPrimaryClubId())
        workManagerData.putString(METADATA_FILE_PATH, imageInfo?.metaDataPath)
        workManagerData.putString(
            UploadZapWorker.ATTRIBUTES,
            if (imageInfo?.attributes.isNullOrEmpty()) "" else cleanJsonString(imageInfo?.attributes!!)
        )
        workManagerData.putString(UploadZapWorker.COVER_ID, imageInfo?.coverId)
        workManagerData.putString(UploadZapWorker.CATEGORY_ID, imageInfo?.categoryId)
        workManagerData.putString(UploadZapWorker.COVER_TYPE, imageInfo?.coverType)
        workManagerData.putString(UploadZapWorker.SOURCE_ZAP, imageInfo?.sourceZapId)
        workManagerData.putString(UploadZapWorker.CTA_SUBTYPE, imageInfo?.sourceCtaSubType)
        imageInfo?.texts?.let { workManagerData.putStringArray(UploadZapWorker.TEXTS, it) }
        if (selectedZapId.isNullOrEmpty()) {
            workManagerData.putString(UploadZapWorker.ARG_WORK_TYPE, "post_zap")
        } else {
            workManagerData.putString(UploadZapWorker.ARG_WORK_TYPE, UploadZapWorker.POST_ZAP_BACK)
            workManagerData.putString(UploadZapWorker.PARENT_ZAP_ID, selectedZapId)
        }
        uploadParentZapId = selectedZapId
        this.zapImageInfo = imageInfo
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED).build()

        workRequest = OneTimeWorkRequest.Builder(UploadZapWorker::class.java)
            .setInputData(workManagerData.build())
            .setConstraints(constraints)
            .addTag(BaseZapFragment.WORKER_TAG)
            .build()
        workManager?.getWorkInfoByIdLiveData(workRequest!!.id)?.observeForever(zapWorkerObserver)
        workManager?.enqueue(workRequest!!)
    }

    private val zapWorkerObserver: Observer<WorkInfo> = Observer<WorkInfo> { workInfo ->
        Log.d(BaseZapFragment.TAG, "uploadZap $workInfo ")
        if (workInfo?.state == WorkInfo.State.SUCCEEDED) {
            val progress = workInfo.outputData
            val value = progress.getInt(UploadZapWorker.ARG_PROGRESS, 0)
            val postedZapID = progress.getString(UploadZapWorker.POSTED_ZAP_ID)
            updateUploadState(UploadStatus(workInfo.state, value, postedZapID))
            saveLastPostedZapId(postedZapID)
        } else if (workInfo != null) {
            val progress = workInfo.progress
            val value = progress.getInt(UploadZapWorker.ARG_PROGRESS, 0)
            val postedZapID = progress.getString(UploadZapWorker.POSTED_ZAP_ID)
            val uri = progress.getString(FILE_URI) ?: workInfo.outputData.getString(
                FILE_URI
            )
            updateUploadState(UploadStatus(workInfo.state, value, postedZapID, fileUri = uri))
        }
    }

    private val aiZapWorkerObserver: Observer<WorkInfo> = Observer { workInfo ->
        Log.d(BaseZapFragment.TAG, "uploadZap $workInfo ")
        if (workInfo?.state == WorkInfo.State.SUCCEEDED) {
            val progress = workInfo.outputData
            val value = progress.getInt(UploadZapWorker.ARG_PROGRESS, 0)
            val postedZapID = progress.getString(UploadZapWorker.POSTED_ZAP_ID)
            updateUploadState(UploadStatus(workInfo.state, value, postedZapID, isAiZap = true))
        } else if (workInfo != null) {
            val progress = workInfo.progress
            val value = progress.getInt(UploadZapWorker.ARG_PROGRESS, 0)
            val postedZapID = progress.getString(UploadZapWorker.POSTED_ZAP_ID)
            updateUploadState(UploadStatus(workInfo.state, value, postedZapID, fileUri = null,  isAiZap = true))
        }
    }

    companion object {
        const val TAG = "HomeZapSharedVM"
    }

    private fun cleanJsonString(json: String): String {
        try {
            val obj = JSONObject(json)
            return obj.toString()
        } catch (t: Exception) {
        }
        return json
    }

}

@Keep
data class UploadStatus(
    val state: WorkInfo.State,
    val progressPercentage: Int = 0,
    val zapId: String?,
    val fileUri: String? = null,
    val isAiZap : Boolean = false
)