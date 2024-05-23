package com.rooms.ui.zap.home

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Html
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.core.os.bundleOf
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.FragmentHomeAllZapListBinding
import com.example.tunrip_mqtt.TurnipMqttAPI
import com.example.turnip_media_creator.data.AICoverZapInfo
import com.example.turnip_media_creator.data.ProfileSource
import com.google.android.gms.tasks.OnSuccessListener
import com.google.firebase.dynamiclinks.PendingDynamicLinkData
import com.google.gson.Gson
import com.rooms.appState.AppEventListener
import com.rooms.appState.UserStateManager
import com.rooms.database.TurnipRoomDatabaseClient
import com.rooms.database.zapReaction.ZapReactionItem
import com.rooms.network.data.clubdetail.ClubDetailsResponse
import com.rooms.network.data.clubdetail.FollowProfileResponse
import com.rooms.network.data.clubdetail.FollowState
import com.rooms.network.data.zap.AllReactionsOnZapResponse
import com.rooms.network.data.zap.BaseFeedObject
import com.rooms.network.data.zap.BaseZapDetails
import com.rooms.network.data.zap.ExploreWidgetObject
import com.rooms.network.data.zap.LinkStickerSprites
import com.rooms.network.data.zap.Profile
import com.rooms.network.data.zap.RecommendedProfileList
import com.rooms.network.data.zap.RecommendedProfileListResponse
import com.rooms.network.data.zap.TaggingStickerSprites
import com.rooms.network.data.zap.UserInterestFeedObject
import com.rooms.network.data.zap.UsersZapReaction
import com.rooms.network.data.zap.WidgetType
import com.rooms.network.data.zap.ZapDetails
import com.rooms.network.data.zap.ZapFeedChainItem
import com.rooms.network.data.zap.ZapListForHome
import com.rooms.network.data.zap.ZapListForHomeBody
import com.rooms.network.data.zap.invite.ShareLinkBottomSheetData
import com.rooms.network.data.zap.invite.SharedZapMetaData
import com.rooms.network.data.zap.isSupportedWidget
import com.rooms.network.data.zap.reaction.ZapReactionResponse
import com.rooms.network.data.zap.upload.ZapUploadStateResponse
import com.rooms.ui.Dialog.AllInterestListDialogFragment
import com.rooms.ui.navcontainer.ZapContainerFragment
import com.rooms.ui.navcontainer.ZapContainerFragment.Companion.ZapFeedType
import com.rooms.ui.signInDialog.SignInDialogFragment
import com.rooms.ui.zap.BaseZapFragment
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.rooms.ui.zap.adapter.OnFeedItemClickListener
import com.rooms.ui.zap.adapter.OnItemClickListener
import com.rooms.ui.zap.adapter.OnZapClickListener
import com.rooms.ui.zap.adapter.OnZapReactionClickListener
import com.rooms.ui.zap.adapter.OnZapScrollListener
import com.rooms.ui.zap.adapter.PaginationScrollListener
import com.rooms.ui.zap.adapter.PreCachingLayoutManager
import com.rooms.ui.zap.adapter.ZapListAdapter
import com.rooms.ui.zap.adapter.ZapType
import com.rooms.ui.zap.reactions.ViewAllZapReactionAdapter
import com.rooms.ui.zap.reactions.ViewAllZapReactionsBottomsheet
import com.rooms.ui.zap.share.ShareLinkBottomSheet
import com.rooms.ui.zap.viewHolder.BannersViewHolder
import com.rooms.ui.zap.viewHolder.TurnipZapBackViewHolder
import com.rooms.util.Analytics
import com.rooms.util.Analytics.CLICK_CROSS_BUTTON
import com.rooms.util.Analytics.CLICK_DONE_BUTTON
import com.rooms.util.Analytics.TRACK_VIEW_EXPLORE_FEED
import com.rooms.util.Analytics.TRACK_VIEW_FRIENDS_FEED
import com.rooms.util.ImageUtil
import com.rooms.util.RoomRemoteConfigHelper
import com.rooms.util.ZAP_SEEN_THRESHOLD
import com.rooms.util.enforceSingleScrollDirection
import com.turnipstyle.UiUtil
import com.turnipstyle.util.RandomUtils.clickWithDebounce
import com.turnipstyle.util.RandomUtils.isInternetAvailable
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.auth.network.data.UserInterestObject
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.auth.util.AuthUtils
import gg.turnip.auth.util.Constants.HAS_SHOWN_ZAP_INTRODUCTION_PAGE
import gg.turnip.auth.util.Prefs
import gg.turnip.auth.util.UserUtil
import gg.turnip.platform.TurnipActivity
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.remote.Cached
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.FailedWithCachedData
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Constants.APP_HEADER_TEXT
import gg.turnip.streamer.utils.Constants.APP_ICON_URL
import gg.turnip.streamer.utils.LiveEvent
import gg.turnip.streamer.utils.PermissionHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import net.rbague.screenshotcallback.ScreenshotObserver
import okhttp3.ResponseBody
import java.io.File
import kotlin.coroutines.CoroutineContext

class HomeAllZapListFragment : BaseZapFragment(R.layout.fragment_home_all_zap_list), AppEventListener {

    private var rvZapLayoutManager: PreCachingLayoutManager? = null

    val allZapListViewMode: HomeAllZapListViewModel by viewModels()
    var adapter: ZapListAdapter? = null

    private var zapEventTrackerHelper: ZapEventTrackerHelper? = null

    var shareLinkBottomSheet: ShareLinkBottomSheet? = null

    private var mObserver: ScreenshotObserver? = null
    //maintains current zap list in view
    var zapList: MutableList<ZapFeedChainItem>? = null

    private var rootView: View? = null
    private var layoutInflater: LayoutInflater? = null
    private var container: ViewGroup? = null
    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Main
    private val scope = CoroutineScope(coroutineContext)

    private lateinit var binding : FragmentHomeAllZapListBinding

    // Does not reply on BaseFragment to handle backpress on zaps home and explore page.
    val callback: OnBackPressedCallback =
        object : OnBackPressedCallback(true /* enabled by default */) {
            override fun handleOnBackPressed() {
                val feedtype = getFeedType()
                when (feedtype) {
                    ZapFeedType.HOME -> {
                        onBackPressed()
                    }

                    ZapFeedType.EXPLORE -> {
                        (requireActivity() as TurnipActivity).switchBottomNaviationTab(
                            0
                        )
                    }

                    else -> {}
                }
            }
        }

    override fun onStart() {
        super.onStart()
        if (Prefs.getBoolean(HAS_SHOWN_ZAP_INTRODUCTION_PAGE)) {
            subscribeToNewZapsMqtt()
        }


    }



    private fun subscribeToNewZapsMqtt() {
        allZapListViewMode.subscribeForNewZapsMqtt()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        if (rootView == null) {
            // Inflate the layout for this fragment

            binding = DataBindingUtil.inflate(inflater,R.layout.fragment_home_all_zap_list, container, false)
            rootView = binding.root
        } else {
            // Do not inflate the layout again.
            // The returned View of onCreateView will be added into the fragment.
            // However it is not allowed to be added twice even if the parent is same.
            // So we must remove rootView from the existing parent view group
            // (it will be added back).
            (rootView?.getParent() as? ViewGroup)?.removeView(rootView)
        }

        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        zapEventTrackerHelper = ZapEventTrackerHelper(requireContext())
        wireListener()
        initAdapter()
        wireObserver()
        handleInviteCode()
    }

    private fun handleInviteCode() {
        inviteCode?.let {
            allZapListViewMode.joinInvitedClub(it)
            inviteCode = null
        }
    }

    private fun logFeedViewEvent() {
        if (getFeedType() == ZapFeedType.EXPLORE) {
            allZapListViewMode.addExploreFeedVisitCount()
        }
        pageViewTimeStamp = System.currentTimeMillis()
        ZapEventTrackerHelper(requireContext()).trackPageViewEvent(pageType = getFeedType().feedType)
    }

    private fun initAdapter() {
        lifecycleScope.launch {
            if (adapter == null) {
                allZapListViewMode.setExploreWidgetFeedIndex()
                allZapListViewMode.setUserInterestWidgetFeedIndex()
                val list = TurnipRoomDatabaseClient.instance.zapReactionsDao().getAll()

                Log.d(TAG, "initAdapter: LIST $list")
                rvZapLayoutManager =
                    PreCachingLayoutManager(requireActivity(), LinearLayoutManager.VERTICAL, false)
                binding.rvZaps.layoutManager = rvZapLayoutManager

                binding.rvZaps.apply {
                    fixSwipeToRefresh(binding.zapListSwipeContainer)
                }
                binding.rvZaps.enforceSingleScrollDirection()

                adapter =
                    ZapListAdapter(getZapsList(), list, getFeedType().feedType)
//                adapter?.stateRestorationPolicy =
//                    RecyclerView.Adapter.StateRestorationPolicy.PREVENT_WHEN_EMPTY
                adapter?.setOnZapBackClickListener(zapBackClickListener)
                adapter?.setViewOriginalZapListener(viewOriginalZapClickListener)
                adapter?.setViewZapBackClickListener(viewOriginalZapClickListener)
                adapter?.setShareZapOptionClickListener(shareZapOptionsClickListener)
                adapter?.setDeleteZapOptionClickListener(deleteZapOptionsClickListener)
                adapter?.setOnZapDepthClickListener(viewZapDepthClickListener)
                adapter?.setOnZapReactionClickListener(zapReactionClickListener)
                adapter?.setOnRecommendationCtaClickListener(onRecommendationCTAClickListener)
                adapter?.setOnRemoveRecommendationClickListener(removeRecommendationClickListener)
                adapter?.setOnUserProfileClickListener(onRecommendedUserProfileClickListener)
                adapter?.setOnSeeAllRecommendedProfileClickListener(
                    onSeeAllRecommendedProfileClickListener
                )
                adapter?.setOnViewExploreClickListener(
                    setOnViewExploreClickListener
                )
                adapter?.setOnAddInterestViewDoneClickListener(
                    onAddInterestViewDoneClickListener
                )
                adapter?.setOnSeeAllRecommendedProfileClickListener(
                    onSeeAllRecommendedProfileClickListener
                )
                adapter?.setOnZapReactionCountzClickListener(zapReactionCountClickListener)
                adapter?.setOpenProfileClickListener(openProfileClickListener)
                adapter?.setZapPageChangeListener(zapPageChangeListener)
                adapter?.setOnTagClickListener(onTagClickListener)
                adapter?.setOnLinkClickListener(onLinkClickListener)
                adapter?.setCTAActionClickListener(zapCTAActionClickListener)
                adapter?.setOnUndoRecommendLessClickListener(undoRecommendLessClickListener)
                adapter?.setOnRecommendLessClickListener(recommendLessClickListener)
                adapter?.setCTAActionClickListener(zapCTAActionClickListener)
                adapter?.setOnUserInterestItemClickListener(onUserInterestItemClickListener)
                adapter?.setSeeAllInterestItemClickListener(seeAllInterestItemClickListener)

                addScrollListenerToRV()
                binding.rvZaps.adapter = adapter
                fetchZapForFeed()
            }
        }


    }


    override fun onZapUploaded(postedZap: ZapDetails) {

//        if (getFeedType() == ZapFeedType.HOME) {
//
//            val zapPresent = zapList?.firstOrNull { it.zaps[0]._id == postedZap._id }
//            if (zapPresent == null) {
//                zapList?.add(0, listOf(postedZap) )
//                //rvZaps.scrollToPosition(0)
//                adapter?.onZapUploaded(postedZap)
//            }
//        }

    }

    override fun reloadFeedOnReaction(reactions: MutableList<ZapReactionItem>) {
        adapter?.updateReactionList(reactions)
        Log.d(TAG, "reloadFeedOnReaction: ")
    }

    private fun updateUploadStatusView(uploadStatus: UploadStatus?) {
        binding.uploadSuccessView.visibility = View.GONE
        binding.uploadProgressView.visibility = View.GONE
        binding.uploadFailedView.visibility = View.GONE
        binding.aiUploadSuccessView.visibility = View.GONE
        binding.aiUploadProgress.visibility = View.GONE
        binding.aiUploadFailedView.visibility = View.GONE
        if (uploadStatus == null || uploadStatus.state == WorkInfo.State.CANCELLED) {
            binding.zapContainerView.visibility = View.GONE
            binding.aiZapContainerView.visibility = View.GONE
        } else if (uploadStatus.isAiZap){
            updateAIZapUploadStatus(uploadStatus)
        } else {
            updateZapUploadStatus(uploadStatus)
        }

    }

    private fun updateZapUploadStatus(uploadStatus: UploadStatus) {
        if (uploadStatus.state == WorkInfo.State.RUNNING || uploadStatus.state == WorkInfo.State.ENQUEUED) {
            binding.zapContainerView.visibility = View.VISIBLE
            binding.uploadProgressView.visibility = View.VISIBLE
            binding.uploadSeekbar.isEnabled = false
            if (uploadStatus.state == WorkInfo.State.ENQUEUED) {
                if (isInternetAvailable(requireContext()).not()) {
                    Toast.makeText(context, "Hold up! Waiting for internet ⏳", Toast.LENGTH_LONG)
                        .show()
                }
                binding.uploadSeekbar.progress = 0
            } else {
                binding.uploadSeekbar.progress = uploadStatus.progressPercentage
            }
        } else if (uploadStatus.state == WorkInfo.State.FAILED) {
            binding.uploadFailedView.visibility = View.VISIBLE
            binding.uploadSeekbar.progress = 0
        } else if (uploadStatus.state == WorkInfo.State.SUCCEEDED) {
            binding.uploadProgressView.visibility = View.VISIBLE
            scheduleStatusUpdate(uploadStatus.zapId!!)
        }
    }


    private fun updateAIZapUploadStatus(uploadStatus: UploadStatus) {
        if (uploadStatus.state == WorkInfo.State.RUNNING || uploadStatus.state == WorkInfo.State.ENQUEUED) {
            binding.aiZapContainerView.visibility = View.VISIBLE
            binding.aiUploadProgress.visibility = View.VISIBLE
            binding.aiUploadSeekbar.isEnabled = false
            if (uploadStatus.state == WorkInfo.State.ENQUEUED) {
                if (isInternetAvailable(requireContext()).not()) {
                    Toast.makeText(context, "Hold up! Waiting for internet ⏳", Toast.LENGTH_LONG)
                        .show()
                }
                binding.aiUploadSeekbar.progress = 0
            } else {
                binding.aiUploadSeekbar.progress = uploadStatus.progressPercentage
            }
            if (binding.uploadLoader.isAnimating.not()) {
                binding.uploadLoader.setAnimation(R.raw.gradient_loop)
            }
        } else if (uploadStatus.state == WorkInfo.State.FAILED) {
            binding.aiUploadFailedView.visibility = View.VISIBLE
            binding.aiUploadSeekbar.progress = 0
            binding.uploadLoader.clearAnimation()
        } else if (uploadStatus.state == WorkInfo.State.SUCCEEDED) {
            binding.aiUploadProgress.visibility = View.VISIBLE
            uploadStatus.zapId?.let {
                scheduleStatusUpdate(it)
            }
        }
    }


    private fun fetchZapForFeed() {
        if (isAdded.not()) {
            return
        }
        // if recyclerview has already got some items in the list, don't fetch fresh list again unless its a force refresh.
        // New data will be loaded when user scrolls to bottom of list
        if (binding.rvZaps.layoutManager?.itemCount?.compareTo(0) != 0 && forceRefresh.not()) {
            return
        }
        val feedtype = getFeedType()
        when (feedtype) {
            ZapFeedType.HOME -> {
                if (AuthUtils.isUserLoggedIn()) {
                    allZapListViewMode.getFreshZapList(ZapFeedType.HOME)
                }
            }

            ZapFeedType.EXPLORE -> {
                allZapListViewMode.getFreshZapList(ZapFeedType.EXPLORE)
            }

            else -> {}
        }
    }

    fun onNewIntent(intent: Intent?) {
        intent?.let {
            val data = intent.dataString
        }
    }

    override fun onResume() {
        super.onResume()
        UserStateManager.registerAppStateListener(this)
        setupViews()
        requireActivity().onBackPressedDispatcher.addCallback(this.viewLifecycleOwner, callback)
        if (adapter != null && zapList != null && zapList!!.size > adapter!!.zapList.size) {
            adapter!!.setFreshZapList(getZapsList())
        }
        logFeedViewEvent()
        mObserver = object : ScreenshotObserver() {
            override fun onScreenshotTaken(path: String?) {

                if(zapInFocus?.zap is ZapDetails){
                    logScreenshotEvent(zapInFocus?.zap as ZapDetails,zapInFocus?.yPosition)
                }
            }
        }
        mObserver?.startListnening()
        //homeZapSharedViewModel.uploadStatusData.postValue(UploadStatus(WorkInfo.State.RUNNING,50,"","",true))
    }

    private fun setupViews() {
        if (AuthPrefsUtil.getPrimaryClubId().isNotEmpty()) {
            setProfileIcon(AuthPrefsUtil.getPrimaryClubIcon())
        }
        if (AuthUtils.isUserLoggedIn().not()) {
            binding.zapListSwipeContainer.isEnabled = false
            binding.createZapFAB.visibility = View.GONE
            binding.ivSearchProfile.visibility = View.GONE
        } else {
            binding.createZapFAB.visibility = View.VISIBLE
            binding.ivSearchProfile.visibility = View.VISIBLE
        }
        setHeaderView()
        if (UserUtil.hasUserSyncedContactList().not()) {
            if (PermissionHelper.shouldAskPermission() && !PermissionHelper.hasPermissionsGranted(
                    requireContext(),
                    listOf(Manifest.permission.READ_CONTACTS)
                )
            ) {
                binding.emptyHomeZapsFeedView.addFriends.visibility = View.VISIBLE
                binding.emptyHomeZapsFeedView.explore.visibility = View.GONE
            } else {
                binding.emptyHomeZapsFeedView.addFriends.visibility = View.GONE
                binding.emptyHomeZapsFeedView.explore.visibility = View.VISIBLE
            }
        } else {
            binding.emptyHomeZapsFeedView.addFriends.visibility = View.GONE
            binding.emptyHomeZapsFeedView.explore.visibility = View.VISIBLE
        }
        val canInvitePeople = UserUtil.shouldShowInvitePeopleIcon()
        if (canInvitePeople) {
            binding.ivInviteContact.visibility = View.VISIBLE
        }
//        manageLoginFlowOnZapsFeed()
    }

    private fun setHeaderView() {
        val headerText = Prefs.getString(APP_HEADER_TEXT)
        val iconUrl = Prefs.getString(APP_ICON_URL)
        if (iconUrl.isNotEmpty()) {
            Glide.with(requireContext()).load(iconUrl).into(binding.logoHeader)
        }
        if (headerText.isNotEmpty()) {
            binding.headerText.text = headerText
        }
    }

    private fun manageZapFeedView() {
        stopLoadingEffectWithShimmer()
        if ((adapter?.itemCount ?: -1) <= 0) {
            showEmptyZapFeedView()
        } else {
            hideEmptyZapFeedView()
        }
    }

    private fun hideEmptyZapFeedView() {
        when (getFeedType()) {
            ZapFeedType.HOME -> {
                binding.emptyHomeZapsFeedView.root.visibility = View.GONE
            }
            ZapFeedType.EXPLORE -> {
                binding.emptyExploreZapsFeedView.root.visibility = View.GONE
            }

            else -> {}
        }
    }

    private fun showEmptyZapFeedView() {
        when (getFeedType()) {
            ZapFeedType.HOME -> {
                binding.emptyHomeZapsFeedView.root.visibility = View.VISIBLE
            }
            ZapFeedType.EXPLORE -> {
                binding.emptyExploreZapsFeedView.root.visibility = View.VISIBLE
            }

            else -> {}
        }
    }

    private fun wireListener() {
        binding.ivInviteContact.setOnClickListener {
            findNavController().navigate(R.id.action_homeAllZapListFragment_to_inviteContactsFragment)
        }

        binding.emptyHomeZapsFeedView.explore.setOnClickListener {
            (requireActivity() as TurnipActivity).switchBottomNaviationTab(1)
        }

        binding.emptyHomeZapsFeedView.addFriends.setOnClickListener {
            findNavController().navigate(R.id.action_homeAllZapListFragment_to_profileSearchFragment)
        }

        binding.ivProfile.setOnClickListener {
            AnalyticsApiImpl.track(requireContext(), Constants.PROFILE)
            if (AuthUtils.isUserLoggedIn())
                openClubDetails(AuthPrefsUtil.getPrimaryClubId(), "")
            else
                initiateLogin(false)
        }

        binding.createZapFAB.setOnClickListener {
            if (AuthUtils.isUserLoggedIn()) {
                ZapEventTrackerHelper(context).trackCreateNewZap(getFeedType().feedType)
                launchZapMediaCreator(null, null)
            } else {
                initiateLogin(false)
            }
        }

        binding.zapListSwipeContainer.setOnRefreshListener {
            forceRefresh = true
            fetchZapForFeed()
            sendZapEventOnPullToRefresh()
        }

        binding.cancelButton.setOnClickListener {
            WorkManager.getInstance(requireContext()).cancelAllWorkByTag(WORKER_TAG)
        }

        binding.retryButton.clickWithDebounce {
            homeZapSharedViewModel.zapImageInfo?.let {
                val parentZapId = homeZapSharedViewModel.uploadParentZapId ?: ""
                ZapEventTrackerHelper(context).trackClickRetryPostZap(parentZapId)
                homeZapSharedViewModel.startZapUploadJob(parentZapId, it)
            }
        }

        binding.retryButton2.clickWithDebounce {
            homeZapSharedViewModel.aiZapInfo?.let {
                homeZapSharedViewModel.startAiCoverUpload(it, selectedZapId)
            }
        }

        binding.ivSearchProfile.setOnClickListener {
            findNavController().navigate(R.id.action_homeAllZapListFragment_to_profileSearchFragment)
        }

        binding.newZapsNotification.setOnClickListener {
            onShowNewZapsClicked()
        }
        
    }

    private fun addScrollListenerToRV() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            binding.rvZaps.addOnScrollListener(object : PaginationScrollListener(rvZapLayoutManager!!) {

                override fun loadMoreItems() {

                    when (getFeedType()) {
                        ZapFeedType.HOME -> {
                            if (AuthUtils.isUserLoggedIn()) {
                                allZapListViewMode.getMoreZapsForExistingZapList(ZapFeedType.HOME)
                            }
                        }

                        ZapFeedType.EXPLORE -> {
                            allZapListViewMode.getMoreZapsForExistingZapList(ZapFeedType.EXPLORE)
                        }

                        else -> {}
                    }
                }

                override fun isLastPage(): Boolean {
                    if (allZapListViewMode.getLastFetchedZapToken().isNullOrEmpty()) {
                        return true
                    }
                    return false
                }

                override fun isLoading(): Boolean {
                    return isLoadingMoreZaps
                }

                override fun onListScrolled(
                    firstVisibleItemPosition: Int,
                    visibleItemCount: Int,
                    totalItemCount: Int
                ) {
                    //fetch items
                    //TODO
                    // we can add a new condition here if the current feed type is cached
                    // so on any scroll start calling the fetch new zap API.
                    if (!isLoading() && !isLastPage()) {
                        if (visibleItemCount + firstVisibleItemPosition >= totalItemCount - 3
                            && firstVisibleItemPosition >= 0
                        ) {
                            loadMoreItems()
                        }
                    }

                    if (isLastPage() && allZapListViewMode.shouldAddFooterItemOnFriendsFeed(
                            getFeedType()
                        )
                    ) {
                        adapter?.addFooterItemOnZapList()
                    }

                    val viewHolder =
                        binding.rvZaps.findViewHolderForAdapterPosition(firstVisibleItemPosition)
                    val chainLength: Int = if (viewHolder is TurnipZapBackViewHolder) {
                        viewHolder.getZapChainLength()
                    } else {
                        1
                    }

                    adapter?.getZapInFocus(firstVisibleItemPosition, viewHolder)?.let {
                        onZapInFocusUpdated(
                            it,
                            0,
                            firstVisibleItemPosition,
                            chainLength,
                            "",
                            it.chainId
                        )
                        return
                    }
                    val widgetInFocus = adapter?.getWidgetInFocus(firstVisibleItemPosition)
                    widgetInFocus?.let {
                        onZapInFocusUpdated(
                            it,
                            0,
                            firstVisibleItemPosition,
                            1, "",
                            widgetInFocus._id,
                            (viewHolder as? BannersViewHolder)?.getLastVisibleIndex()
                        )
                    }
                }
            })
        }
    }

    private fun onShowNewZapsClicked() {
        allZapListViewMode.newZapsInfo.postValue(null)
        allZapListViewMode.getFreshZapList(getFeedType())
        binding.rvZaps.scrollToPosition(0)
    }

    var zapInFocus: ZapStateData? = null

    private fun onZapInFocusUpdated(
        zap: BaseFeedObject,
        xPosition: Int,
        yPosition: Int,
        chainLength: Int,
        swipeFromZapId: String,
        chainId: String,
        maxScroll: Int? = null
    ) {
        if (zap._id != zapInFocus?.zap?._id) {
            zapInFocus?.let {
                when (it.zap) {
                    is ExploreWidgetObject -> {
                        logExploreWidgetViewEvent(it.yPosition, it.timestamp)
                    }
                    is UserInterestFeedObject -> {
                        logInterestWidgetViewEvent(it.yPosition, it.timestamp)
                        storeUserInterestWidgetViewCount()
                    }
                    is ZapDetails -> {
                        if (it.zap.type == "widget") {
                            Log.d(TAG, "onZapInFocusUpdated: ${it.zap.type}")
                        } else {
                            logZapViewEvent(
                                it.zap,
                                it.timestamp,
                                it.yPosition,
                                it.xPosition,
                                it.chainLength,
                                it.swipeFromZapId,
                                it.chainId
                            )
                        }
                    }
                    else -> {
                        if (it.zap is ZapFeedChainItem) {
                            when(it.zap.widgetType){
                                 WidgetType.FOLLOW_RECOMMENDATION.type->{
                                    logFollowProfileWidgetViewEvent(it.yPosition, it.timestamp)
                                 }
                                WidgetType.USER_INTEREST_TOPIC.type->{
                                    logInterestWidgetViewEvent(it.yPosition, it.timestamp)
                                }
                                WidgetType.USER_TOPIC.type->{
                                    logInterestWidgetViewEvent(it.yPosition, it.timestamp)
                                }
                                WidgetType.BANNER.type->{
                                    logBannerWidgetViewEvent(it.zap, it.timestamp, it.yPosition, it.maxScroll)
                                }
                                else->{
                                    // do nothing.
                                }
                            }
                        }else{
                            // do nothing.
                        }
                    }
                }
            }
            zapInFocus = ZapStateData(
                zap,
                xPosition,
                yPosition,
                chainLength,
                swipeFromZapId = swipeFromZapId,
                chainId = chainId,
                maxScroll = maxScroll
            )
            if (binding.rvZaps.isComputingLayout.not()) {
                adapter?.removeDuplicateForId(zap._id, yPosition)
            }
        }
    }

 
    private fun logBannerWidgetViewEvent(
        zapFeedChainItem: ZapFeedChainItem,
        timestamp: Long,
        yPosition: Int,
        maxScroll: Int?,
    ) {
        val feed = getFeedType().feedType
        ZapEventTrackerHelper(context).trackBannerViewWidget(
            yPosition,
            feed,
            timestamp,
            widgetName = zapFeedChainItem.name,
            maxScroll,
            zapFeedChainItem.cards.size,
            zapFeedChainItem
        )
    }

    private fun logZapViewEvent(
        zap: ZapDetails,
        time: Long,
        currentPosition: Int,
        xPosition: Int,
        chainLength: Int,
        swipeFromZapId: String,
        chainId: String
    ) {
        val duration = System.currentTimeMillis() - time
        val feed = getFeedType().feedType
        ZapEventTrackerHelper(context).trackViewZap(
            zap,
            time,
            feed,
            currentPosition,
            xPosition,
            chainLength,
            allZapListViewMode.isShowingCachedFeed()
        )
        if (swipeFromZapId.isNotEmpty() || duration > (RoomRemoteConfigHelper.getLong(
                ZAP_SEEN_THRESHOLD
            ) ?: 1500)
        ) {
            TurnipPlatformApiImpl.getApp().getAPI(TurnipMqttAPI::class.java)
                ?.publishZapSeenEvent(zap._id!!, zap.timestamp!!, feed, swipeFromZapId, chainId)
        }

    }

    private fun logScreenshotEvent(
        zap: ZapDetails,
        currentPosition: Int?,
    ) {
        val feed = getFeedType().feedType
        ZapEventTrackerHelper(context).trackScreenShotEvent(
            zap,
            feed,
            currentPosition,
            null
        )

    }

    private fun logExploreWidgetViewEvent(
        currentPosition: Int, time: Long,
    ) {
        ZapEventTrackerHelper(context).trackViewWidget(
            ZapType.EXPLORE_REDIRECT.type,
            currentPosition,
            getFeedType().feedType,
            time,
            "explore_widget"
        )
    }
    
    private fun logFollowProfileWidgetViewEvent(
        currentPosition: Int, time: Long,
    ) {
        ZapEventTrackerHelper(context).trackViewWidget(
            ZapType.SUGGESTED_PROFILE.type,
            currentPosition,
            getFeedType().feedType,
            time,
            "follow_widget"
        )
    }
    
    
    private fun logInterestWidgetViewEvent(
        currentPosition: Int, time: Long,
    ) {
        ZapEventTrackerHelper(context).trackViewWidget(
            ZapType.USER_INTEREST_WIDGET.type,
            currentPosition,
            getFeedType().feedType,
            time,
            "interest_widget"
        )
    }

    private fun logInterestWidgetClickEvent(currentPosition: Int, clickShowAll: Boolean) {
        ZapEventTrackerHelper(context).trackClickWidget(
            ZapType.USER_INTEREST_WIDGET.type,
            currentPosition,
            getFeedType().feedType,
            clickShowAll
        )
    }
    private fun logFollowWidgetClickEvent(currentPosition: Int) {
        ZapEventTrackerHelper(context).trackClickWidget(
            ZapType.SUGGESTED_PROFILE.type,
            currentPosition,
            getFeedType().feedType,
            null
        )
    }

    private fun logInterestWidgetDismissEvent(
        currentPosition: Int,
        dismissAction: String,
        allInterestSelectedByUserList: MutableList<UserInterestObject>?,
        time: Long?
    ) {
        ZapEventTrackerHelper(context).trackDismissWidget(
            ZapType.USER_INTEREST_WIDGET.type,
            currentPosition,
            getFeedType().feedType,
            dismissAction,
            allInterestSelectedByUserList,
            time
        )
    }

    private fun storeUserInterestWidgetViewCount() {
        Log.d(
            TAG,
            "InterestWidget View ${allZapListViewMode.getUserInterestWidgetImpressionCount()}"
        )
        allZapListViewMode.addUserInterestWidgetImpressionCount()
    }

    private fun storeUserInterestWidgetClickCount() {
        Log.d(
            TAG,
            "InterestWidget Click ${allZapListViewMode.getUserInterestWidgetClickCount()}"
        )
        allZapListViewMode.addUserInterestWidgetClickCount()
    }


    private fun openClubDetails(id: String?, zapId: String) {
        findNavController().navigate(
            R.id.clubDetailsFragment,
            bundleOf(
                "clubId" to id,
                "referrerPageType" to "club_member_page",
                "referrerZapId" to zapId
            )
        )
    }


    private fun getZapsList(): MutableList<ZapFeedChainItem> {
        if (homeZapSharedViewModel.recommendedProfileListForFollow.value is RecommendedProfileListResponse) {
            val recommendationList = RecommendedProfileList().apply {
                profileList =
                    (homeZapSharedViewModel.recommendedProfileListForFollow.value as RecommendedProfileListResponse).profileList
            }
            zapList?.forEach {
                if (it.widgetType == WidgetType.FOLLOW_RECOMMENDATION.type) {
                    it.metaData = recommendationList
                }
            }
        }
        val newZaps: MutableList<ZapFeedChainItem> = mutableListOf()
        zapList?.forEach {
            if (homeZapSharedViewModel.recommendedProfileListForFollow.value is RecommendedProfileListResponse) {
                val recommendationList = RecommendedProfileList().apply {
                    profileList =
                        (homeZapSharedViewModel.recommendedProfileListForFollow.value as RecommendedProfileListResponse).profileList
                }
                if (it.widgetType == WidgetType.FOLLOW_RECOMMENDATION.type) {
                    it.metaData = recommendationList
                }
            }
            if (it.type == "widget") {
                if (isSupportedWidget(it.widgetType) && (it.widgetType != WidgetType.USER_INTEREST_TOPIC.type || allZapListViewMode.shouldAddUserInterestWidgetAsHeader(
                        getFeedType()
                    ))
                ) {
                    newZaps.add(it)
                } else {
                    Log.d(TAG, "getZapsList: widgetNotSupported ${it.widgetType}")
                }
            } else {
                newZaps.add(it)
            }
        }

        return newZaps
    }

    fun showZapSuccessToast() {
        Log.d(ZapContainerFragment.TAG, "showZapSuccessToast: ")
        if (homeZapSharedViewModel.uploadStatusData.value?.isAiZap == true) {
            binding.aiZapContainerView.visibility = View.VISIBLE
            binding.aiUploadSuccessView.visibility = View.VISIBLE

            binding.uploadLoader.clearAnimation()
            binding.uploadLoaderSuccess.setAnimation(R.raw.gradient_loop)

            binding.successText.text = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                Html.fromHtml(getString(R.string.ai_upload_success), Html.FROM_HTML_MODE_COMPACT)
            } else {
                Html.fromHtml(getString(R.string.ai_upload_success))
            }
        } else {
            binding.zapContainerView.visibility = View.VISIBLE
            binding.uploadSuccessView.visibility = View.VISIBLE
        }
        binding.uploadProgressView.visibility = View.GONE
        binding.aiUploadProgress.visibility = View.GONE

        binding.uploadSuccessView.setOnClickListener {
            onShowNewZapsClicked()
            homeZapSharedViewModel.uploadStatusData.postValue(null)
        }
        binding.aiUploadSuccessView.setOnClickListener {
            onShowNewZapsClicked()
        }

        Handler(Looper.getMainLooper()).postDelayed({
            if (isAdded) {
                binding.zapContainerView.visibility = View.GONE
                binding.aiZapContainerView.visibility = View.GONE
                binding.uploadSuccessView.visibility = View.GONE
                binding.aiUploadSuccessView.visibility = View.GONE
                binding.uploadLoaderSuccess.clearAnimation()
                homeZapSharedViewModel.aiZapInfo = null
                homeZapSharedViewModel.uploadStatusData.postValue(null)
            }
        }, 8000)
    }

    private fun scheduleStatusUpdate(id: String) {
        Handler(Looper.getMainLooper()).postDelayed({
            if (isAdded) {
                homeZapSharedViewModel.getZapStatusForId(id, requireContext())
            }
        }, 300)
    }

    private fun wireObserver() {

        homeZapSharedViewModel.updateRecommendZap.observe(viewLifecycleOwner) {
            adapter?.updateViewOnZap(it)
        }
        if (getFeedType() == ZapFeedType.EXPLORE) {
            homeZapSharedViewModel.setUserInterestResponse.observe(viewLifecycleOwner) {
                when (it) {
                    is Success<ResponseBody> -> {
                        val userAlreadySelectedInterestCount =
                            UserUtil.getUserSelectedInterestList(AuthPrefsUtil.getPrimaryClubId())?.size
                                ?: 0
                        if (userAlreadySelectedInterestCount > 0) {
                            adapter?.refreshUserInterestWidget()
                            scrollToTop()
                            forceRefresh = true
                            fetchZapForFeed()
                            homeZapSharedViewModel._setUserInterestResponse.postValue(null)
                        }

                    }

                    else -> {}
                }
            }
            homeZapSharedViewModel.setUserInterestResponseOnWidget.observe(viewLifecycleOwner) {
                when (it) {
                    is Loading -> {
                        if (it.isLoading) {
                            scrollToTop()
                            forceRefresh = true
                            fetchZapForFeed()
                            homeZapSharedViewModel._setUserInterestResponseOnWidget.value =
                                Loading(false)
                        }
                    }

                    else -> {}
                }

            }
        }

        homeZapSharedViewModel.uploadStatusData.observe(viewLifecycleOwner) { uploadStatus ->
            updateUploadStatusView(uploadStatus)
        }

        homeZapSharedViewModel.recommendedProfileListForFollow.observe(viewLifecycleOwner) { recommendedProfileList ->
            adapter?.addRecommendedProfilesToZapList(
                recommendedProfileList.profileList
            )
        }

        homeZapSharedViewModel.storedRecommendedProfileListForFollow.observe(viewLifecycleOwner) { recommendedProfileList ->
            adapter?.updateRecommendedProfileOnProfileList(
                recommendedProfileList.profileList
            )
        }

        allZapListViewMode.allZapList.observe(viewLifecycleOwner) { it ->
            when (it) {
                is Success<LiveEvent<ZapListForHome>> -> {
                    scope.launch {
                        allZapListViewMode.trackFeedViewInStateEvent(getFeedType().feedType)
                        stopLoadingEffectWithShimmer()
                        binding.zapListSwipeContainer.isEnabled = true
                        binding.zapListSwipeContainer.isRefreshing = false
//                        rvZaps.visibility = View.VISIBLE
                        forceRefresh = false
                        isLoadingMoreZaps = false
                        val getZapListData = it.data.getContentIfNotHandled()?.data
                        getZapListData?.let {

                            zapList = it.rows
                            binding.rvZaps.adapter = adapter
                            binding.rvZaps.setHasFixedSize(true)
                            val zapListViewUpdated = adapter?.setFreshZapList(getZapsList())
//                            if (allZapListViewMode.shouldAddGotoExploreWidgetOnFriendsFeed()) {
//                                adapter?.addExploreWidgetOnZapList(allZapListViewMode.getExploreWidgetFeedIndex())
//                            }
                            //only do this if newly fetched zap list shown to user
                            if (zapListViewUpdated == true && it.rows != null) {
                                allZapListViewMode.setFetchedZapListMeta(
                                    it.rows.size,
                                    it.nextToken,
                                    it.feedId,
                                )

                                homeZapSharedViewModel.getRecommendedProfilesForHomeFeed()
                                val userInterestList = homeZapSharedViewModel.getAllInterestList();

                                //adapter?.addPostInterestAddedCardOnExploreFeed(userInterestList?.data)
                                //rvZaps.scrollToPosition(0)
//                                    scope.launch(Dispatchers.Main) {
//                                        delay(8000)
//                                        adapter?.removeUserInterestWidgetOnZapList(0)
//                                    }
                                adapter?.adduserInterestWidgetOnZapList(userInterestList?.data)
                                adapter?.addHeaderOnExploreFeed(userInterestList?.data)
                            }
                        }
                        manageZapFeedView()
                    }
                }
                is Failed -> {
                    ZapEventTrackerHelper(requireContext()).trackEvent(Analytics.TRACK_SHOW_NO_INTERNET_TOAST)
                    binding.rvZaps.visibility = View.GONE
                    binding.zapListSwipeContainer.isRefreshing = false
                    manageZapFeedView()
                    adapter?.removeLoadingIndicator()
                    isLoadingMoreZaps = false
                }
                is Loading -> {
//                    rvZaps.visibility = View.GONE
                    isLoadingMoreZaps = true
                    binding.zapListSwipeContainer.isRefreshing = true
                }
                is Cached<LiveEvent<ZapListForHome>> -> {

                    allZapListViewMode.trackStartTimeOfFeedView()
                    stopLoadingEffectWithShimmer()
                    binding.zapListSwipeContainer.isEnabled = false
                    binding.zapListSwipeContainer.isRefreshing = true
                    forceRefresh = false
                    isLoadingMoreZaps = true
                    val getZapListData = it.data.getContentIfNotHandled()?.data

                    showCachedData(getZapListData)

                }
                is FailedWithCachedData<LiveEvent<ZapListForHome>> -> {
                    ZapEventTrackerHelper(requireContext()).trackEvent(Analytics.TRACK_SHOW_NO_INTERNET_TOAST)

                    allZapListViewMode.trackStartTimeOfFeedView()
                    adapter?.removeLoadingIndicator()
                    binding.zapListSwipeContainer.isEnabled = false
                    binding.zapListSwipeContainer.isRefreshing = false
                    isLoadingMoreZaps = false
                    val getZapListData = it.data?.getContentIfNotHandled()?.data
                    showCachedData(getZapListData)


                }

            }
        }
        allZapListViewMode.nextPageZapList.observe(viewLifecycleOwner) {
            when (it) {
                is Success<LiveEvent<ZapListForHome>> -> {
                    it.data.getContentIfNotHandled()?.let {
                        adapter?.removeLoadingIndicator()

                        if (it.data.rows != null) {
                            adapter?.addNextPageZapList(it.data.rows)
                            allZapListViewMode.setFetchedZapListMeta(
                                it.data.rows.size,
                                it.data.nextToken,
                                it.data.feedId,
                            )
                        }
                    }
                    isLoadingMoreZaps = false
                }
                is Loading -> {
                    adapter?.addLoadingIndicator()
                    isLoadingMoreZaps = true
                }
                is Failed -> {
                    ZapEventTrackerHelper(requireContext()).trackEvent(Analytics.TRACK_SHOW_NO_INTERNET_TOAST)

                    adapter?.removeLoadingIndicator()
                    isLoadingMoreZaps = false
                }
                else -> {
                    ZapEventTrackerHelper(requireContext()).trackEvent(Analytics.TRACK_SHOW_NO_INTERNET_TOAST)

                }

            }
        }
        allZapListViewMode.deleteZapResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<ResponseBody> -> {
                    forceRefresh = true
                    allZapListViewMode.getFreshZapList(getFeedType() ?: ZapFeedType.HOME)
                }

                else -> {}
            }
        }

        homeZapSharedViewModel.zapReactionResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<ZapReactionResponse> -> {
                    adapter?.updateReactionOnZap(it.data.data)
                }

                else -> {}
            }
        }
        homeZapSharedViewModel.allReactionsOnZapResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<AllReactionsOnZapResponse> -> {
                    val allUserReactions = ArrayList(it.data.data)
                    val zapId = selectedZapId
                    ViewAllZapReactionsBottomsheet.newInstance(
                        selectedZapId,
                        allUserReactions,
                        object :
                            ViewAllZapReactionAdapter.ItemClickListener {
                            override fun removeReactionClicked(
                                zapId: String?,
                                userReactionValue: UsersZapReaction
                            ) {
                                zapId?.let {
                                    homeZapSharedViewModel.deleteZapReaction(zapId)
                                }
                            }

                            override fun onProfileClick(profileId: String) {
                                openProfile(profileId, zapId ?: "")
                            }
                        }).show(childFragmentManager, tag)
                    homeZapSharedViewModel._allReactionsOnZapResponse.value = null
                    selectedZapId = null
                }

                else -> {}
            }
        }


        homeZapSharedViewModel.uploadStateResponse.observe(viewLifecycleOwner) { data ->
            Log.d("UploadState", "Data ${data} feedType : ${getFeedType()}")

            if (data is Success<ZapUploadStateResponse>) {

                val state = data.data.data.state
                if (state == "processed") { // zap posting successful
                    Log.d("" +
                            "UploadState", "ZapUploadStatus $state, feedType : ${getFeedType()}")
                    // need to check if fragment is visible , because same fragment is used in home page ,
                    // explore page and if its not in paused state it can received this callback
                    if (isVisible) {
                        //onZapUploaded(data.data.data)
                        val receivedZapDetailsData = data.data.data
                        if (receivedZapDetailsData.forceShareSheet == true) {
                                forceRefresh = true
                                fetchZapForFeed()
                            openShareLinkBottomSheet(receivedZapDetailsData,false)
                        }
                        if (data.data.data.forceSaveZap == true ) {
                            Glide.with(this)
                                .asBitmap()
                                .load(receivedZapDetailsData.fileUrl)
                                .transform(CenterCrop(), RoundedCorners(40))
                                .into(object : CustomTarget<Bitmap>() {
                                    override fun onResourceReady(
                                        resource: Bitmap,
                                        transition: Transition<in Bitmap>?
                                    ) {
                                        val blurBitmap = ImageUtil.blur(requireContext(), resource)
                                        saveZapOnDevice(
                                            receivedZapDetailsData,
                                            resource,
                                            blurBitmap
                                        )
                                    }

                                    override fun onLoadCleared(placeholder: Drawable?) {
                                    }
                                })
                        }
                    }
                    showZapSuccessToast()
                    data.data.data.let { zapDetails ->
                        homeZapSharedViewModel.zapImageInfo?.let { zapUploadInfo ->
                            ZapEventTrackerHelper(requireContext()).trackPostNewZap(
                                zapDetails._id,
                                zapUploadInfo.timestamp,
                                zapDetails.parentZapDetails?._id ?: "",
                                zapUploadInfo.coverId,
                                zapUploadInfo.coverType,
                                zapUploadInfo.attributes,
                                zapUploadInfo.sourceCtaSubType,
                                zapDetails.analytics
                            )
                            homeZapSharedViewModel.zapImageInfo = null
                        }

                        homeZapSharedViewModel.aiZapInfo?.let { zapUploadInfo ->
                            val imageInfo = Gson().fromJson(zapUploadInfo, AICoverZapInfo::class.java)

                            ZapEventTrackerHelper(requireContext()).trackPostNewZap(
                                zapDetails._id,
                                imageInfo.timestamp,
                                zapDetails.parentZapDetails?._id ?: "",
                                imageInfo.coverId,
                                imageInfo.coverType,
                                imageInfo.properties.toString(),
                                "",
                                zapDetails.analytics
                            )
                            homeZapSharedViewModel.aiZapInfo = null
                        }
                    }
                    homeZapSharedViewModel._uploadStateResponse.postValue(null)
                } else if (state == "processing" || state == "uploading" && getFeedType() == ZapFeedType.HOME) {
                    scheduleStatusUpdate(data.data.data._id)
                }
            } else if (data is Failed) {
                //hiding the state
                homeZapSharedViewModel.updateUploadState(null)
            }
        }

        allZapListViewMode.joinClubDetails.observe(viewLifecycleOwner) { state ->
            when (state) {
                is Success<ClubDetailsResponse> -> {
                    openClubDetails(state.data.data._id, "")
                    allZapListViewMode._joinClubDetails.postValue(Failed(null, null, false))
                }

                else -> {}
            }
        }

        if (getFeedType() == ZapFeedType.HOME) {
            allZapListViewMode.newZapsInfo.observe(viewLifecycleOwner) { list ->
                if (list.isNullOrEmpty()) {
                    binding.newZapsNotification.visibility = View.GONE
                } else {
                    val profiles = mutableListOf<String>()
                    list.forEach {
                        it.payload?.thumbnailUrl?.let { profileUrl ->
                            if (profiles.contains(profileUrl).not()) {
                                profiles.add(profileUrl)
                            }
                        }
                    }
                    setProfileForPeople(profiles, binding.zapProfiles)
                    binding.newZapsNotification.visibility = View.VISIBLE
                }
            }
        }

        homeZapSharedViewModel.followRecommendedProfileResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<LiveEvent<FollowProfileResponse>> -> {
                    it.data.getContentIfNotHandled()?.data?.let { response ->
                        adapter?.findProfilesForId(response.followedProfileIds)
                            ?.forEach { profile ->
                                ZapEventTrackerHelper(context).trackFollowAPI(
                                    page_type = getFeedType().feedType,
                                    referrer_page_type = "",
                                    referrer_zap_id = "",
                                    viewing_profile_id = profile.profileId,
                                    viewing_profile_name = profile.name,
                                    viewing_profile_follow_state = profile.profileFollowState,
                                    my_profile_follow_state = profile.myFollowState,
                                    isFollow = response.state == "following" || response.state == "requested",
                                    analytics = response.analytics
                                )
                            }
                    }

                }

                else -> {}
            }
        }

        homeZapSharedViewModel.removeRecommendZap.observe(viewLifecycleOwner) {
            adapter?.removeChain(it.chainId)
        }
    }

    private fun saveZapOnDevice(
        zap: ZapDetails,
        selectedZapAsBitmap: Bitmap,
        selectedZapBlurredAsBitmap: Bitmap
    ) {

        binding.aiZapShareView.root.visibility = View.INVISIBLE
        binding.aiZapShareView.sharedImageAI.setImageBitmap(selectedZapAsBitmap)
        binding.aiZapShareView.sharedImageAIBackground.setImageBitmap(selectedZapBlurredAsBitmap.let {
            ImageUtil.roundCornerOfBitmap(it, 5)
        })
        binding.aiZapShareView.footerCaption.text = zap.footerCaption
        binding.aiZapShareView.baseCaption.text = zap.baseCaption

        Handler(Looper.getMainLooper()).postDelayed({
            val saveZapViewAsBitmap = ImageUtil.getBitmapFromViewUsingCanvas(binding.aiZapShareView.root)
            saveZapViewAsBitmap?.let { bitmap ->
                val filename = "savedZap_" + File.separator + System.currentTimeMillis() + ".jpg"
                ImageUtil.saveImageInGalleryAndGetUri(
                    requireContext(),
                    bitmap,
                    filename,
                    "turnip-zaps",
                    requireContext().contentResolver,
                    false
                )
            }
        }, 2000)

    }

    private fun showCachedData(getZapListData: ZapListForHomeBody?) {
        getZapListData?.let {
            zapList = it.rows
            binding.rvZaps.adapter = adapter
            val zapListViewUpdated = adapter?.setFreshZapList(getZapsList())
//            if (allZapListViewMode.shouldAddGotoExploreWidgetOnFriendsFeed()) {
//                adapter?.addExploreWidgetOnZapList(allZapListViewMode.getExploreWidgetFeedIndex())
//            }
            //only do this if newly fetched zap list shown to user
            if (zapListViewUpdated == true && it.rows != null) {
                allZapListViewMode.setFetchedZapListMeta(
                    it.rows.size,
                    it.nextToken,
                    it.feedId,
                )
            }
            if (isInternetAvailable(requireContext()))
                adapter?.addLoadingIndicator()
            else
                adapter?.removeLoadingIndicator()


        }
        manageZapFeedView()
    }

    private fun sendZapEventOnPullToRefresh() {
        zapInFocus?.let {
            when (it.zap) {
                is ExploreWidgetObject -> {
                    logExploreWidgetViewEvent(it.yPosition, it.timestamp)
                }

                is ZapDetails -> {
                    logZapViewEvent(
                        it.zap,
                        it.timestamp,
                        it.yPosition,
                        it.xPosition,
                        it.chainLength,
                        it.swipeFromZapId,
                        it.chainId
                    )
                }

                else -> {

                }
            }
        }
        zapInFocus = null
        // zap_list_swipe_container.isRefreshing = true
        showLoadingEffectWithShimmer()
    }

    private fun setProfileForPeople(
        profileList: List<String>,
        container: RelativeLayout
    ) {
        container.removeAllViews()
        if (profileList.size == 1) {
            container.addView(getSplitScreenProfileIV(profileList[0], 0f))
        } else if (profileList.size == 2) {
            container.addView(getSplitScreenProfileIV(profileList[1], 16f))
            container.addView(getSplitScreenProfileIV(profileList[0], 0f))
        } else if (profileList.size >= 2) {
            container.addView(getSplitScreenProfileIV(profileList[2], 32f))
            container.addView(getSplitScreenProfileIV(profileList[1], 16f))
            container.addView(getSplitScreenProfileIV(profileList[0], 0f))
        }
    }

    private fun getSplitScreenProfileIV(url: String, marginLeft: Float): View {
        val context = requireContext()
        val inflater =
            context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
        val view: View? =
            inflater.inflate(R.layout.item_imageview_white_stroke_24_24, null, false)
        val imageView: ImageView = view!!.findViewById(R.id.profile_icon)

        val params = RelativeLayout.LayoutParams(
            UiUtil.dpToPx(24f, context),
            UiUtil.dpToPx(24f, context)
        ).apply {
            setMargins(
                UiUtil.dpToPx(marginLeft, context),
                0, 0, 0
            )
        }
        view.layoutParams = params

        Glide.with(context).load(url)
            .transform(CircleCrop())
            .into(imageView)

        return view
    }


    override fun onPause() {
        super.onPause()
        zapInFocus?.let {
            when (it.zap) {
                is ExploreWidgetObject -> {
                    logExploreWidgetViewEvent(it.yPosition, it.timestamp)
                }
                is ZapDetails -> {
                    logZapViewEvent(
                        it.zap,
                        it.timestamp,
                        it.yPosition,
                        it.xPosition,
                        it.chainLength,
                        it.swipeFromZapId,
                        it.chainId
                    )
                }
                else -> {
                    if (it.zap is ZapFeedChainItem) {
                        when(it.zap.widgetType){
                            WidgetType.FOLLOW_RECOMMENDATION.type->{
                                logFollowProfileWidgetViewEvent(it.yPosition, it.timestamp)
                            }
                            WidgetType.USER_INTEREST_TOPIC.type->{
                                logInterestWidgetViewEvent(it.yPosition, it.timestamp)
                            }
                            WidgetType.USER_TOPIC.type->{
                                logInterestWidgetViewEvent(it.yPosition, it.timestamp)
                            }
                            WidgetType.BANNER.type->{
                                logBannerWidgetViewEvent(it.zap, it.timestamp, it.yPosition, it.maxScroll)
                            }
                            else->{
                                // do nothing.
                            }
                        }
                    }else{
                        // do nothing.
                    }
                }
            }
            zapInFocus = null
        }
        pageViewTimeStamp?.let {
            val extraProps  = mutableListOf<Pair<String, String?>>();
            extraProps.add(Pair("feed_response_count",(adapter?.zapList?.size ?: 0).toString()))
            ZapEventTrackerHelper(requireContext()).trackPageViewDurationWithCount(
                eventName = if (getFeedType() == ZapFeedType.HOME) TRACK_VIEW_FRIENDS_FEED else TRACK_VIEW_EXPLORE_FEED,
                startTime = pageViewTimeStamp,
                pairList = extraProps
            )
            pageViewTimeStamp = System.currentTimeMillis()
        }

        mObserver?.stopListening()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        Log.d(TAG, "onDestroyView: ")
        // Imp: attach listener onResume, but remove it onDestroyView only.
        UserStateManager.removeAppStateListener(this)
    }


    private val viewOriginalZapClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
            if (AuthUtils.isUserLoggedIn()) {
                findNavController().navigate(R.id.homeAllZapBackListFragment,
                    bundleOf("zapId" to data._id ))
            } else {
                initiateLogin(false)
            }
        }
    }

    private val shareZapOptionsClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
            openShareLinkBottomSheet(data)

        }
    }

    fun openShareLinkBottomSheet(data: ZapDetails,shouldTrackShareEvent:Boolean=true) {

        if (shareLinkBottomSheet == null || shareLinkBottomSheet?.isVisible?.not() == true) {
            val shareLinkBottomSheetData = ShareLinkBottomSheetData(
                data.shareHeader,
                data.shareSubHeader,
                data.shareText,
                data.shareUrl,
                data.baseGradientColor,
                data.dominantDarkColor,
                BaseZapDetails.ZapCategory.getZapShareTypeValue(data.category),
                data.baseCaption,
                data.footerCaption,
                analytics = Gson().toJson(data.analytics)
            )
            val top2ReactionsList = mutableListOf<String?>()
            data.reactions?.topReactions?.forEachIndexed { index, reactionUrl ->
                if (index < 2) {
                    top2ReactionsList.add(reactionUrl.reactionUrl)
                }
            }
            val sharedZapMetaData = SharedZapMetaData(
                data.userUsername,
                data.userProfilePic,
                data.subText,
                data.zapBackCount,
                top2ReactionsList
            )
            shareLinkBottomSheet = ShareLinkBottomSheet.newInstance(
                data.fileUrl, shareLinkBottomSheetData, sharedZapMetaData,
                getFeedType(), data._id
            )
            shareLinkBottomSheet?.show(childFragmentManager, tag)
            if(shouldTrackShareEvent) {
                val listOfProperties = listOf<Pair<String, String>>(
                    Pair("page_type", getFeedType().feedType),
                    Pair("zap_id", data._id),
                    Pair("share_type", shareLinkBottomSheetData?.shareType?.value ?: "")
                )
                ZapEventTrackerHelper(requireContext()).trackClickEventWithCustomProperties(
                    "click_share", listOfProperties
                )
            }
        }

    }


    private val deleteZapOptionsClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
            if (AuthUtils.isUserLoggedIn()) {
                    ZapEventTrackerHelper(requireContext()).logDeleteZap(zap_id = data._id,page_type = getFeedType().feedType,feed_rank = position,chain_position = zapInFocus?.xPosition ?: 1,
                        chain_length = zapInFocus?.chainLength ?: 1, reaction_count = data.reactions?.count?.toString() ?: "0",zapback_count = data.zapBackCount?.toString() ?: "0",
                        cta_text = data.ctaDetails?.text ?: "",timestamp =  zapInFocus?.timestamp,subtext = data.subText, analytics = data.analytics)
                allZapListViewMode.deleteZap(data._id)
            } else {
                initiateLogin(false)
            }
        }
    }


    private val viewZapDepthClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
            if (AuthUtils.isUserLoggedIn()) {
                findNavController().navigate(
                    HomeAllZapListFragmentDirections.actionHomeAllZapListFragmentToHomeAllZapListInDepthOfZapFragment(
                        data._id,
                        data.profileId
                    )
                )
            } else {
                initiateLogin(false)
            }
        }
    }
    private val recommendLessClickListener = object : OnItemClickListener<ZapFeedChainItem> {
        override fun onItemClick(view: View?, position: Int, data: ZapFeedChainItem) {
            homeZapSharedViewModel.removeRecommendedZap(data)
        }
    }

    private val undoRecommendLessClickListener = object : OnItemClickListener<ZapFeedChainItem> {
        override fun onItemClick(view: View?, position: Int, data: ZapFeedChainItem) {
            homeZapSharedViewModel.undoRemovingRecommendedZap(data)

        }
    }

    private val onUserInterestItemClickListener = object : OnItemClickListener<UserInterestObject> {
        override fun onItemClick(view: View?, position: Int, data: UserInterestObject) {
            logInterestWidgetClickEvent(position, false)
            storeUserInterestWidgetClickCount()
            Log.d(TAG, "OnUserItenerITemClickListener $data")
            // add this data into userExisting interest list and send it to the dialog fragment
            // where it can show all of them as selected already.
            val openTime = System.currentTimeMillis()
            val clickedItem = UserInterestObject(
                data._id,
                data.name,
                data.bgColor,
                data.imageUrl,
                data.isSelected.not()
            )
            AllInterestListDialogFragment.newInstance(
                homeZapSharedViewModel.allInterestList?.data?.topics,
                clickedItem,
                false,
                false,
                object : AllInterestListDialogFragment.AllInterestDialogInterface {
                    override fun onCompletedSelectingInterest(
                        allInterestSelectedByUserList: List<UserInterestObject>?,
                        newSelectedInterest: List<UserInterestObject>
                    ) {
                        allInterestSelectedByUserList?.let {
                            homeZapSharedViewModel.setUserInterestFromWidget(it)
                            adapter?.updateUserInterestList(it)
                        }
                        adapter?.updateUserInterestWidgetOnZapList(position)
                        ZapEventTrackerHelper(context).trackInterestDetails(
                            allInterestSelectedByUserList?.toMutableList(),
                            newSelectedInterest,
                            position,
                            getFeedType().feedType,
                            ZapType.USER_INTEREST_WIDGET.type,
                        )
                        logInterestWidgetDismissEvent(
                            position,
                            CLICK_DONE_BUTTON, allInterestSelectedByUserList?.toMutableList(),
                            openTime
                        )

                    }

                    override fun onCancelSelectingInterest(newInterestSelectedByUser: List<UserInterestObject>?) {
                        logInterestWidgetDismissEvent(
                            position,
                            CLICK_CROSS_BUTTON,
                            newInterestSelectedByUser?.toMutableList(),
                            openTime
                        )
                    }

                }
            ).apply {
                this.isCancelable = false
            }.show(childFragmentManager, tag)
        }
    }

    private val seeAllInterestItemClickListener = object : OnItemClickListener<Any> {
        override fun onItemClick(view: View?, position: Int, data: Any) {
            Log.d(TAG, "OnAllInterestItemClickListener $data")
            logInterestWidgetClickEvent(position, true)
            storeUserInterestWidgetClickCount()
            val openTime = System.currentTimeMillis()

            val allInterestDialog = AllInterestListDialogFragment.newInstance(
                homeZapSharedViewModel.allInterestList?.data?.topics,
                null,
                false,
                false,
                object : AllInterestListDialogFragment.AllInterestDialogInterface {
                    override fun onCompletedSelectingInterest(
                        allInterestSelectedByUserList: List<UserInterestObject>?,
                        newSelectedInterest: List<UserInterestObject>
                    ) {
                        allInterestSelectedByUserList?.let {
                            homeZapSharedViewModel.setUserInterestFromWidget(it)
                            adapter?.updateUserInterestList(it)
                        }
                        adapter?.updateUserInterestWidgetOnZapList(position)
                        /*   scope.launch(Dispatchers.Main) {
                               delay(8000)
                               adapter?.removeUserInterestWidgetOnZapList(position)
                           }*/
                        ZapEventTrackerHelper(context).trackInterestDetails(
                            allInterestSelectedByUserList?.toMutableList(),
                            newSelectedInterest,
                            position,
                            getFeedType().feedType,
                            ZapType.USER_INTEREST_WIDGET.type,
                        )
                        logInterestWidgetDismissEvent(
                            position,
                            CLICK_DONE_BUTTON, allInterestSelectedByUserList?.toMutableList(),
                            openTime
                        )
                    }

                    override fun onCancelSelectingInterest(newInterestSelectedByUser: List<UserInterestObject>?) {
                        logInterestWidgetDismissEvent(
                            position,
                            CLICK_CROSS_BUTTON,
                            newInterestSelectedByUser?.toMutableList(),
                            openTime
                        )
                    }

                }
            ).apply {
                this.isCancelable = false
            }
            allInterestDialog.show(childFragmentManager, tag)

        }
    }

    private val zapReactionClickListener = object : OnZapReactionClickListener<ZapDetails> {
        override fun onZapReactionClick(
            view: View?,
            position: Int,
            data: ZapDetails,
            reaction: ZapReactionItem?,
            xPosition: Int,
            chainLength: Int
        ) {
            if (AuthUtils.isUserLoggedIn()) {
                if (reaction != null) {
                    val feedtype = getFeedType()
                    zapEventTrackerHelper?.trackAddZapReaction(
                        data,
                        feedtype.feedType,
                        position,
                        reaction.tag,
                        xPosition,
                        chainLength
                    )
                    homeZapSharedViewModel.postZapReaction(
                        data._id,
                        reaction.id,
                        reaction.thumbnailUrl
                    )
                } else {
                    homeZapSharedViewModel.deleteZapReaction(data._id)
                }
            } else {
                initiateLogin(false)
            }
        }
    }

    private val zapReactionCountClickListener =
        object : OnZapReactionClickListener<ZapDetails> {
            override fun onZapReactionClick(
                view: View?,
                position: Int,
                data: ZapDetails,
                reaction: ZapReactionItem?,
                xPosition: Int,
                chainLength: Int
            ) {
                // TODO
                // remove this selectedZapId and rather get this in the api response
                if (AuthUtils.isUserLoggedIn()) {
                    selectedZapId = data._id
                    homeZapSharedViewModel.getAllReactionsOnZap(data._id)
                    val feedtype = getFeedType()
                    zapEventTrackerHelper?.trackClickViewZapReaction(
                        data,
                        feedtype.feedType,
                        position,
                        xPosition,
                        chainLength
                    )
                } else {
                    initiateLogin(false)
                }

            }
        }

    private val zapBackClickListener = object : OnZapClickListener<ZapDetails> {
        override fun onItemClick(
            view: View?,
            position: Int,
            data: ZapDetails,
            xPosition: Int,
            chainLength: Int
        ) {
            if (AuthUtils.isUserLoggedIn()) {
                val feedtype = getFeedType()

                zapEventTrackerHelper?.trackAddZapBack(
                    data,
                    feedtype.feedType,
                    position,
                    xPosition,
                    chainLength
                )
                selectedZapId = data._id
                launchZapMediaCreator(
                    data.userUsername,
                    data.userProfilePic
                )
            } else {
                initiateLogin(false)
            }


        }
    }

    private val openProfileClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
            if (data.anonymous != true) {
                openProfile(data.profileId, data._id)
            }
        }
    }


    private val onRecommendationCTAClickListener = object : OnFeedItemClickListener<Profile> {
        override fun onItemClick(view: View?, position: Int, feedPosition: Int, data: Profile) {
            logFollowWidgetClickEvent(position)
            ZapEventTrackerHelper(context).trackClickFollow(
                page_type = getFeedType().feedType,
                referrer_page_type = "",
                referrer_zap_id = "",
                viewing_profile_id = data.profileId,
                viewing_profile_name = data.name,
                viewing_profile_follow_state = data.profileFollowState,
                my_profile_follow_state = data.myFollowState,
                isFollow = data.myFollowState == FollowState.NOT_FOLLOWING.state,
                widget_feed_rank = feedPosition,
                widget_position = position,
                widget_type = "follow_widget"
            )
            homeZapSharedViewModel.followRecommendedProfile(data, data.profileId, requireContext())
        }
    }

    private val removeRecommendationClickListener = object : OnItemClickListener<Profile> {
        override fun onItemClick(view: View?, position: Int, data: Profile) {
            homeZapSharedViewModel.removeRecommendedProfile(
                data,
                data.profileId,
                requireContext()
            )
            adapter?.removeRecommendedProfileFromList(data)
        }
    }

    private val onRecommendedUserProfileClickListener = object : OnItemClickListener<Profile> {
        override fun onItemClick(view: View?, position: Int, data: Profile) {
            openProfile(data.profileId, "")

        }
    }

    private val onSeeAllRecommendedProfileClickListener = object : OnItemClickListener<Any> {
        override fun onItemClick(view: View?, position: Int, data: Any) {
            //show All Recommended Profiles page.

            findNavController().navigate(
                R.id.action_homeAllZapListFragment_to_allRecommendedProfileFragment,
                bundleOf("widget_feed_rank" to position.toString())
            )
            Log.d(TAG, "show all recommendation page")

        }
    }

    private val setOnViewExploreClickListener = object : OnItemClickListener<Any> {
        override fun onItemClick(view: View?, position: Int, data: Any) {
            ZapEventTrackerHelper(context).trackClickWidget(
                ZapType.EXPLORE_REDIRECT.type,
                position,
                getFeedType().feedType,
                null
            )
            (requireActivity() as TurnipActivity).switchBottomNaviationTab(1)
        }
    }

    private val onAddInterestViewDoneClickListener = object : OnItemClickListener<Any> {
        override fun onItemClick(view: View?, position: Int, data: Any) {
            adapter?.removeUserInterestWidgetOnZapList(position)

        }
    }


    private val onTagClickListener = object : OnItemClickListener<TaggingStickerSprites> {
        override fun onItemClick(view: View?, position: Int, data: TaggingStickerSprites) {
//            if (data.options.metadata is Profile) {
            if (data.options.metadata.source != ProfileSource.CONTACT.value) {
                openProfile(data.options.metadata.profileId, data.referrerZapID ?: "")
            }
        }

    }

    private val onLinkClickListener = object : OnItemClickListener<LinkStickerSprites> {
        override fun onItemClick(view: View?, position: Int, data: LinkStickerSprites) {
//            if (data.options.metadata is Profile) {
//            openProfile(data.options.metadata.profileId)
//            }else if (data.options.metadata is CustomLinkStickerMetaData){
//
//            }

            var url = data.options.metadata.link
            if (!url.startsWith("https://") && !url.startsWith("http://")) {
                "http://$url".also { url = it };
            }
            val openURL = Intent(Intent.ACTION_VIEW)
            openURL.data = Uri.parse(url)
            startActivity(openURL)

        }

    }
    private val zapPageChangeListener = object : OnZapScrollListener<ZapDetails> {

        override fun onZapFocusChanged(
            yPosition: Int,
            xPosition: Int,
            data: ZapDetails,
            chainLength: Int,
            swipeFromZapId: String,
            chainId: String
        ) {
            onZapInFocusUpdated(data, xPosition, yPosition, chainLength, swipeFromZapId, chainId)
        }
    }


    private fun openProfile(data: String, zapId: String) {
        if (AuthUtils.isUserLoggedIn()) {
            findNavController().navigate(
                R.id.clubDetailsFragment, bundleOf(
                    "clubId" to data,
                    "referrerPageType" to getFeedType().feedType, "referrerZapId" to zapId
                )
            )
        } else {
            initiateLogin(false)
        }
    }

    private fun showLoadingEffectWithShimmer() {
        if (adapter?.zapList?.size == 0) {
            binding.shimmerLayout.visibility = View.VISIBLE
            binding.shimmerLayout.startShimmer()
        }
    }

    private fun stopLoadingEffectWithShimmer() {
        binding.shimmerLayout?.stopShimmer()
        binding.shimmerLayout?.visibility = View.GONE
    }


    private fun getFeedType(): ZapFeedType {
        return (parentFragment?.parentFragment as? ZapContainerFragment)?.feedType
            ?: ZapFeedType.HOME
    }

    private fun initiateLogin(isLoggingIn: Boolean) {
        val loginDialog = SignInDialogFragment.newInstance(isLoggingIn)
        loginDialog.show(childFragmentManager, "login_fragment")
    }

    private fun setProfileIcon(profileIcon: String) {
        Glide.with(requireActivity()).load(profileIcon)
            .fitCenter()
            .error(R.drawable.ic_profile_placeholder)
            .transform(CircleCrop())
            .placeholder(gg.turnip.streamer.R.drawable.ic_profile_placeholder)
            .into(binding.ivProfile)
        binding.proIcon.visibility = if (AuthPrefsUtil.isPrimaryClubAiSubscribed()) View.VISIBLE else View.GONE
    }

    companion object {
        var inviteCode: String? = null

        @JvmStatic
        fun newInstance() = HomeAllZapListFragment()
        const val TAG = "HomeAllZapListFragment"
        val dynamicLinkSuccessListener =
            OnSuccessListener<PendingDynamicLinkData> { pendingDynamicLinkData ->
                val deepLink = pendingDynamicLinkData.link
                handleDeeplinkURL(deepLink.toString())
            }

        private fun handleDeeplinkURL(deepLink: String) {
            if (deepLink.contains("club")) {
                inviteCode = deepLink.replace("https://clubs.turnip.gg/", "")
            }
        }
    }

    override fun onLoginStateChanged() {
        if (this.isAdded) {
            forceRefresh = true
//            fetchZapForFeed()
            setupViews()
            fetchStickersOverlays()
        }
    }

    override fun onUserLogout() {

    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        when (requestCode) {
            PermissionHelper.REQUEST_CODE_PERMISSION_READ_CONTACTS -> {
                var allPermissionGranted: Boolean = true
                for (result in grantResults) {
                    if (result != PackageManager.PERMISSION_GRANTED) {
                        allPermissionGranted = false
                        break
                    }
                }
                if (allPermissionGranted) {
                    (requireActivity() as TurnipActivity).startContactSyncWorker()
                }
            }
            else -> {
                super.onRequestPermissionsResult(requestCode, permissions, grantResults)
            }
        }

    }

    fun scrollToTop() {
        binding.rvZaps?.layoutManager?.let {
            if ((it as LinearLayoutManager).findFirstVisibleItemPosition() < 10) {
                binding.rvZaps.smoothScrollToPosition(0)
            } else {
                binding.rvZaps.scrollToPosition(0)
            }
        }
    }

    override fun onStop() {
        super.onStop()
        allZapListViewMode.unSubscribeForNewZapsMqtt()
        allZapListViewMode.trackFeedViewInStateEvent(getFeedType().feedType)
    }

}
