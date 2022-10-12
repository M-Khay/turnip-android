package com.rooms.ui.home

import android.app.Activity
import android.graphics.Canvas
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.res.ResourcesCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.work.Data
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager
import com.anggrayudi.storage.file.mimeType
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.esafirm.imagepicker.model.Image
import com.example.rooms_ui.R
import com.example.turnip_media_creator.api.MediaCreatorAPI
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.database.DataSnapshot
import com.rooms.appState.AppEventListener
import com.rooms.appState.UserStateManager
import com.rooms.network.data.zap.AllReactionsOnZapResponse
import com.rooms.network.data.zap.UsersZapReaction
import com.rooms.network.data.zap.ZapDetails
import com.rooms.network.data.zap.ZapListForHome
import com.rooms.network.data.zap.reaction.ZapReactionResponse
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.navcontainer.ZapContainerFragment.Companion.FEED_TYPE
import com.rooms.ui.navcontainer.ZapContainerFragment.Companion.ZapFeedType
import com.rooms.ui.signInDialog.SignInDialogFragment
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.rooms.ui.zap.adapter.OnItemClickListener
import com.rooms.ui.zap.adapter.OnZapReactionClickListener
import com.rooms.ui.zap.adapter.ZapListAdapter
import com.rooms.ui.zap.reactions.ViewAllZapReactionAdapter
import com.rooms.ui.zap.reactions.ViewAllZapReactionsBottomsheet
import com.rooms.ui.zap.viewHolder.ZapBackViewHolder
import com.rooms.ui.zap.viewHolder.ZapType
import com.rooms.ui.zap.worker.UploadZapWorker
import com.rooms.ui.zap.worker.UploadZapWorker.Companion.PARENT_ZAP_ID
import com.rooms.util.StorageUtils
import com.rooms.util.StorageUtils.getImageIdForPath
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.auth.util.AuthUtils
import gg.turnip.chat.ui.data.RoomChatMessage
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.Prefs
import kotlinx.android.synthetic.main.empty_zap_feed_view.*
import kotlinx.android.synthetic.main.fragment_home_all_zap_list.*
import kotlinx.android.synthetic.main.fragment_video_player.view.*
import kotlinx.android.synthetic.main.zaps_login_signup_footer_view.*
import okhttp3.ResponseBody

class HomeAllZapListFragment : BaseNavFragment(), AppEventListener {
    val allZapListViewMode: HomeAllZapListViewModel by viewModels()
    val homeZapSharedViewModel: HomeZapSharedViewModel by viewModels()
    var itemTouchHelper: ItemTouchHelper? = null
    private var selectedMedia: Image? = null
    private var selectedZapId: String? = null
    var adapter: ZapListAdapter? = null

    var forceRefresh: Boolean = false
    var isFetchingMoreZaps: Boolean = false
    var firstVisibleInListview: Int = 0

    private var selectedZap: ZapDetails? = null
    private var zapEventTrackerHelper: ZapEventTrackerHelper? = null


    private fun onImageSelected() {
        val file = StorageUtils.copyFileIntoFilesDir(requireContext(), selectedMedia?.uri!!)
        val mimeTypes = listOf(
            "video/mp4",
            "video/quicktime",
            "video/x-msvideo",
            "video/x-ms-wmv"
        )
        val workManager = WorkManager.getInstance(requireContext())
        val workManagerData: Data.Builder = Data.Builder()
        if (mimeTypes.contains(file?.mimeType)) {
            workManagerData.putString(UploadZapWorker.CONTENT_TYPE, "video")
            workManagerData.putString("image_uri", file?.path)

        } else {
            workManagerData.putString(UploadZapWorker.CONTENT_TYPE, "image")
            workManagerData.putString("image_uri", selectedMedia?.uri.toString())
        }
        workManagerData.putString("club_id", AuthPrefsUtil.getPrimaryClubId())
        if (selectedZapId == null) {
            workManagerData.putString(UploadZapWorker.ARG_WORK_TYPE, "post_zap")
        } else {
            workManagerData.putString(UploadZapWorker.ARG_WORK_TYPE, "post_zap_back")
            workManagerData.putString(PARENT_ZAP_ID, selectedZapId)
            selectedZapId = null
        }
        val workRequest = OneTimeWorkRequest.Builder(UploadZapWorker::class.java)
            .setInputData(workManagerData.build())
            .build()

        workManager.getWorkInfoByIdLiveData(workRequest.id)
            .observe(this.viewLifecycleOwner) { workInfo ->
                if (workInfo != null) {
                    val progress = workInfo.progress
                    val value = progress.getInt(UploadZapWorker.ARG_PROGRESS, 0)
                    val postedZapID = progress.getString(UploadZapWorker.POSTED_ZAP_ID)
                    Log.d("PostedZapDetails", "$value $postedZapID")
                    if (value == 100) {
                        homeZapSharedViewModel.saveLastPostedZapId(postedZapID)
                        zapPostedContainer.visibility = View.VISIBLE
                        Handler(Looper.getMainLooper()).postDelayed({
                            zapPostedContainer?.visibility = View.GONE
                        }, 3000)
                        forceRefresh = true
                    }
                }
            }
        workManager.enqueue(workRequest)
    }


    var touchHelperCallback: ItemTouchHelper.SimpleCallback =
        object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {


            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                return false
            }

            override fun getSwipeThreshold(viewHolder: RecyclerView.ViewHolder): Float {
                return .1f
            }


            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.layoutPosition
                itemTouchHelper?.attachToRecyclerView(null)
                itemTouchHelper?.attachToRecyclerView(rvZaps)
                val vh = rvZaps.findViewHolderForAdapterPosition(position)
                when (direction) {
                    ItemTouchHelper.LEFT -> {
                        if (vh is ZapBackViewHolder) {
                            vh.swipeLeft()
                        }
                    }
                    ItemTouchHelper.RIGHT -> {
                        if (vh is ZapBackViewHolder) {
                            vh.swipeRight()
                        }
                    }
                }
            }

            override fun onChildDraw(
                c: Canvas,
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                dX: Float,
                dY: Float,
                actionState: Int,
                isCurrentlyActive: Boolean
            ) {
                super.onChildDraw(
                    c,
                    recyclerView,
                    viewHolder,
                    0f,
                    dY,
                    actionState,
                    true
                )
            }


        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_home_all_zap_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        zapEventTrackerHelper = ZapEventTrackerHelper(requireContext())
        rvZaps.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        if (adapter == null) {
            adapter = ZapListAdapter()
        }
        rvZaps.adapter = adapter
        adapter?.stateRestorationPolicy =
            RecyclerView.Adapter.StateRestorationPolicy.PREVENT_WHEN_EMPTY
        adapter?.setOnZapBackClickListener(zapBackClickListener)
        adapter?.setViewOriginalZapListener(viewOriginalZapClickListener)
        adapter?.setViewZapBackClickListener(viewOriginalZapClickListener)
        adapter?.setOnZapOptionsClickListener(viewZapOptionsClickListener)
        adapter?.setOnZapDepthClickListener(viewZapDepthClickListener)
        adapter?.setOnZapReactionClickListener(zapReactionClickListener)
        adapter?.setOnZapReactionCountzClickListener(zapReactionCountClickListener)
        adapter?.setOpenProfileClickListener(openProfileClickListener)

        wireObserver()
        wireListener()
        rvZaps.recycledViewPool.setMaxRecycledViews(ZapType.ZAPBACK.value, 0)
        rvZaps.recycledViewPool.setMaxRecycledViews(ZapType.ORIGINAL.value, 0)
        rvZaps.apply {
            fixSwipeToRefresh(zap_list_swipe_container)
        }
        itemTouchHelper = ItemTouchHelper(touchHelperCallback)
        itemTouchHelper?.attachToRecyclerView(rvZaps)

        fetchZapForFeed()
        setupViews()
    }

    private fun fetchZapForFeed() {
        val feedtype = arguments?.getSerializable(FEED_TYPE)?.let {
            it as ZapFeedType
        }
        when (feedtype) {
            ZapFeedType.HOME -> {
                if (AuthUtils.isUserLoggedIn()) {
                    allZapListViewMode.getFreshZapList(ZapFeedType.HOME)
                }
            }
            ZapFeedType.EXPLORE -> {
                if (AuthUtils.isUserLoggedIn()) {
                    allZapListViewMode.getFreshZapList(ZapFeedType.EXPLORE)
                } else {
                    allZapListViewMode.getFreshZapList(ZapFeedType.OPEN_EXPLORE)
                }
            }
        }

    }

    override fun onResume() {
        super.onResume()
        UserStateManager.registerAppStateListener(this)
        initNotificationsView(ivNotificationsZap)
    }

    private fun initNotificationsView(view: ImageView) {
        val resourceContext = requireContext().resources
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.fetchNotificationsCount(
                AuthPrefsUtil.getPrimaryClubId(),
                AuthPrefsUtil.getUserId()
            ) { snapshot ->
                if (snapshot.isSuccessful) {
                    snapshot.result?.getValue(Int::class.java)?.let {
                        view.setImageDrawable(
                            ResourcesCompat.getDrawable(
                                resourceContext,
                                if (it > 0) R.drawable.ic_notifications_unread else R.drawable.ic_notifications,
                                null
                            )
                        )
                    }

                }
            }
        view.setOnClickListener {
            findNavController().navigate(R.id.inAppNotifications)
        }
    }

    private fun setupViews() {
        if (AuthPrefsUtil.getPrimaryClubId().isNotEmpty()) {
            setProfileIcon(AuthPrefsUtil.getPrimaryClubIcon())
        }else {
            setProfileIcon(Prefs.getString(Constants.PROFILE_PIC))
        }

        if (AuthUtils.isUserLoggedIn().not()) {
            zap_list_swipe_container.isEnabled = false
        }

        manageLoginFlowOnZapsFeed()
    }


    private val intentLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val uri = result.data?.getStringExtra("uri")
                Log.d(TAG, "uri: $uri")
                uri?.let {
                    selectedMedia = Image(getImageIdForPath(it), "zaps_file2", it)
                    onImageSelected()
                }
            }
        }

    private fun wireListener() {
        btnSignup.setOnClickListener {
            initiateLogin(false)
        }
        tvSignupButton.setOnClickListener {
            initiateLogin(false)
        }
        zapPostedContainer.setOnClickListener {
            homeZapSharedViewModel.getLastPostedZapId()?.let {
                findNavController().navigate(
                    HomeAllZapListFragmentDirections.actionHomeAllZapListFragmentToHomeAllZapBackListFragment(
                        it
                    )
                )
            }
        }
        ivProfile.setOnClickListener {
                AnalyticsApiImpl.track(requireContext(), Constants.PROFILE)
                if (AuthUtils.isUserLoggedIn())
                    openClubDetails(AuthPrefsUtil.getPrimaryClubId())
                else
                    initiateLogin(false)
        }
        createZapFAB.setOnClickListener {
            if (AuthUtils.isUserLoggedIn()) {
                zapEventTrackerHelper?.trackCreateNewZap()
                launchZapMediaCreator()
            } else {
                initiateLogin(false)
            }
        }

        zap_list_swipe_container.setOnRefreshListener {
            forceRefresh = true
            fetchZapForFeed()
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            rvZaps.addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)
                    val visibleItemCount = rvZaps.layoutManager?.childCount
                    val pastVisibleItem =
                        (rvZaps.layoutManager as LinearLayoutManager).findFirstCompletelyVisibleItemPosition()
                    val total = adapter?.itemCount!!
                    if (((rvZaps.layoutManager as LinearLayoutManager).findLastVisibleItemPosition() == total - 2) && isFetchingMoreZaps.not()) {
                        isFetchingMoreZaps = true
                        val feedtype = arguments?.getSerializable(FEED_TYPE)?.let {
                            it as ZapFeedType
                        }
                        when (feedtype) {
                            ZapFeedType.HOME -> {
                                if (AuthUtils.isUserLoggedIn()) {
                                    allZapListViewMode.getMoreZapsForExistingZapList(ZapFeedType.HOME)
                                }
                            }
                            ZapFeedType.EXPLORE -> {
                                if (AuthUtils.isUserLoggedIn()) {
                                    allZapListViewMode.getMoreZapsForExistingZapList(ZapFeedType.EXPLORE)
                                } else {
                                    allZapListViewMode.getMoreZapsForExistingZapList(ZapFeedType.OPEN_EXPLORE)
                                }
                            }
                        }
                    }
                }
            })
        }
    }

    private fun openClubDetails(id: String?) {
        findNavController().navigate(R.id.clubDetailsFragment, bundleOf("clubId" to id))
    }

    fun launchZapMediaCreator() {
        TurnipPlatformApiImpl.getApp().getAPI(MediaCreatorAPI::class.java)
            ?.launchZapMediaCreator(intentLauncher, requireActivity())
    }

    private fun wireObserver() {
        allZapListViewMode.allZapList.observe(viewLifecycleOwner) {
            when (it) {
                is Success<ZapListForHome> -> {
                    manageLoginFlowOnZapsFeed()
                    zap_list_swipe_container.isEnabled = true
                    zap_list_swipe_container.isRefreshing = false
                    rvZaps.pauseAllVideoPlayer()
                    rvZaps.resetVideoPlayer()
                    val zapListViewUpdated = (rvZaps.adapter as ZapListAdapter).setFreshZapList(
                        it.data.data.zaps,
                        forceRefresh
                    )

                    val feedtype = arguments?.getSerializable(FEED_TYPE)?.let {
                        it as ZapFeedType
                    }
                    when (feedtype) {
                        ZapFeedType.HOME -> zapEventTrackerHelper?.trackOpenFriendsFeed()

                        ZapFeedType.EXPLORE -> zapEventTrackerHelper?.trackOpenExploreFeed()
                    }

                    // only update these meta data if newly fetched zap list shown to user.
                    if (zapListViewUpdated) {
                        allZapListViewMode.setFetchedZapListMeta(
                            it.data.data.zaps.size,
                            it.data.data.nextToken,
                            it.data.data.feedId
                        )
                    }
                    forceRefresh = false
                    isFetchingMoreZaps = false
                    //  rvZaps.smoothScrollBy(0, 2)
                }
                is Failed -> {
                    zap_list_swipe_container.isRefreshing = false
                }
                else -> {
                    zap_list_swipe_container.isRefreshing = true
                }
            }
        }
        allZapListViewMode.nextPageZapList.observe(viewLifecycleOwner) {
            when (it) {
                is Success<ZapListForHome> -> {
                    rvZaps.pauseAllVideoPlayer()
                    rvZaps.resetVideoPlayer()
                    (rvZaps.adapter as ZapListAdapter).addNextPageZapList(it.data.data.zaps)
                    allZapListViewMode.updateFetchedZapListMeta(
                        it.data.data.zaps.size,
                        it.data.data.nextToken,
                        it.data.data.feedId
                    )
                    isFetchingMoreZaps = false
                }
            }
        }
        allZapListViewMode.deleteZapResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<ResponseBody> -> {
                    forceRefresh = true
                    allZapListViewMode.getFreshZapList(arguments?.getSerializable(FEED_TYPE)?.let {
                        it as ZapFeedType
                    } ?: ZapFeedType.HOME)
                }
            }
        }

        homeZapSharedViewModel.zapReactionResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<ZapReactionResponse> -> {
                    (rvZaps.adapter as ZapListAdapter).updateZap(it.data.data)
                }
            }
        }
        homeZapSharedViewModel.allReactionsOnZapResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<AllReactionsOnZapResponse> -> {
                    Log.d("AlReactionsResponse", it.data.data.toString())
                    val allUserReactions = ArrayList(it.data.data)
                    ViewAllZapReactionsBottomsheet.newInstance(
                        selectedZapId,
                        allUserReactions,
                        object :
                            ViewAllZapReactionAdapter.ItemClickListener {
                            override fun removeReactionClicked(
                                zapId: String?,
                                usersZapReaction: UsersZapReaction
                            ) {
                                zapId?.let {
                                    homeZapSharedViewModel.deleteZapReaction(zapId)
                                }
                            }

                            override fun onProfileClick(profileId: String) {
                                openProfile(profileId)
                            }
                        }).show(childFragmentManager, tag)
                    homeZapSharedViewModel._allReactionsOnZapResponse.value = null
                }

            }
        }

    }


    override fun onPause() {
        super.onPause()
        rvZaps.pauseAllVideoPlayer()
        rvZaps.resetVideoPlayer()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Imp: attach listener onPause, but remove it onDestroyView only.
        UserStateManager.removeAppStateListener(this)
    }

    override fun onDestroy() {
        super.onDestroy()
        rvZaps?.releasePlayer()
    }

    private val viewOriginalZapClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
            if (AuthUtils.isUserLoggedIn()) {
                val feedtype = arguments?.getSerializable(FEED_TYPE)?.let {
                    it as ZapFeedType
                }
                zapEventTrackerHelper?.trackClickZap(data, feedtype.toString(), position)
                findNavController().navigate(
                    HomeAllZapListFragmentDirections.actionHomeAllZapListFragmentToHomeAllZapBackListFragment(
                        data._id,
                    )
                )
            } else {
                initiateLogin(false)
            }

        }
    }

    private val viewZapOptionsClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
            if (AuthUtils.isUserLoggedIn()) {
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

    private val zapReactionClickListener = object : OnZapReactionClickListener<ZapDetails> {
        override fun onZapReactionClick(
            view: View?,
            position: Int,
            data: ZapDetails,
            reactionKey: String
        ) {
            if (AuthUtils.isUserLoggedIn()) {
                if (data?.reactions?.userReaction?.reactionId != reactionKey) {
                    val feedtype = arguments?.getSerializable(FEED_TYPE)?.let {
                        it as ZapFeedType
                    }
                    zapEventTrackerHelper?.trackAddZapReaction(
                        data,
                        feedtype.toString(),
                        position,
                        reactionKey
                    )
                    homeZapSharedViewModel.postZapReaction(data._id, reactionKey)
                } else {
                    homeZapSharedViewModel.deleteZapReaction(data._id)
                }
            } else {
                initiateLogin(false)
            }
        }
    }

    private val zapReactionCountClickListener = object : OnZapReactionClickListener<ZapDetails> {
        override fun onZapReactionClick(
            view: View?,
            position: Int,
            data: ZapDetails,
            reactionKey: String
        ) {
            Log.d(
                "ReactionClicked",
                "Zap info : $data , reaction info : $reactionKey reaction Position $position"
            )
            // TODO,
            // remove this selectedZapId and rather get this in the api response
            if (AuthUtils.isUserLoggedIn()) {
                selectedZapId = data._id

                homeZapSharedViewModel.getAllReactionsOnZap(data._id)
                val feedtype = arguments?.getSerializable(FEED_TYPE)?.let {
                    it as ZapFeedType
                }
                zapEventTrackerHelper?.trackClickViewZapReaction(
                    data,
                    feedtype.toString(),
                    position,
                )
            } else {
                initiateLogin(false)
            }

        }
    }

    private val zapBackClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
            if (AuthUtils.isUserLoggedIn()) {
                val feedtype = arguments?.getSerializable(FEED_TYPE)?.let {
                    it as ZapFeedType
                }
                zapEventTrackerHelper?.trackAddZapBack(data, feedtype.toString(), position)
                selectedZapId = data._id
                launchZapMediaCreator()
            } else {
                initiateLogin(false)
            }
        }
    }

    private val openProfileClickListener = object : OnItemClickListener<String> {
        override fun onItemClick(view: View?, position: Int, data: String) {
            openProfile(data)
        }
    }

    private fun openProfile(data: String) {
        if (AuthUtils.isUserLoggedIn()) {
            findNavController().navigate(R.id.clubDetailsFragment, bundleOf("clubId" to data))
        } else {
            initiateLogin(false)
        }
    }

    private fun manageLoginFlowOnZapsFeed() {
        val feedtype = arguments?.getSerializable(FEED_TYPE)?.let {
            it as ZapFeedType
        }
        if (!AuthUtils.isUserLoggedIn()) {
            when (feedtype) {
                ZapFeedType.HOME -> {
                    emptyZapsFeedView.visibility = View.VISIBLE
                    zap_login_signup_bottom_view.visibility = View.GONE
                }
                ZapFeedType.EXPLORE -> {
                    emptyZapsFeedView.visibility = View.GONE
                    zap_login_signup_bottom_view.visibility = View.VISIBLE
                }
            }
        } else {
            emptyZapsFeedView.visibility = View.GONE
            zap_login_signup_bottom_view.visibility = View.GONE
        }
    }


    private fun initiateLogin(isLoggingIn: Boolean) {
        val loginDialog = SignInDialogFragment.newInstance(isLoggingIn)
        loginDialog.show(childFragmentManager, "login_fragment")
    }

    private fun setProfileIcon(profileIcon: String) {
        Glide.with(requireContext()).load(profileIcon)
            .fitCenter()
            .error(R.drawable.ic_profile_placeholder)
            .transform(CenterCrop(), RoundedCorners(40))
            .placeholder(gg.turnip.streamer.R.drawable.ic_profile_placeholder)
            .into(ivProfile as ImageView)    }


    companion object {
        @JvmStatic
        fun newInstance() = HomeAllZapListFragment()

        const val TAG = "HomeAllZapListFragment"
    }

    override fun onLoginStateChanged() {
        fetchZapForFeed()
        setupViews()

    }
}