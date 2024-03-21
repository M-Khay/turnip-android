package com.rooms.ui.zap.college

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.graphics.drawable.toBitmap
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.FragmentCollegePageBinding
import com.example.tunrip_mqtt.TurnipMqttAPI
import com.example.turnip_media_creator.data.ProfileSource
import com.google.android.material.appbar.AppBarLayout
import com.google.gson.Gson
import com.rooms.database.TurnipRoomDatabaseClient
import com.rooms.database.zapReaction.ZapReactionItem
import com.rooms.network.data.zap.AllReactionsOnZapResponse
import com.rooms.network.data.zap.BaseFeedObject
import com.rooms.network.data.zap.BaseZapDetails
import com.rooms.network.data.zap.ExploreWidgetObject
import com.rooms.network.data.zap.LinkStickerSprites
import com.rooms.network.data.zap.TaggingStickerSprites
import com.rooms.network.data.zap.UserInterestFeedObject
import com.rooms.network.data.zap.UsersZapReaction
import com.rooms.network.data.zap.ZapBackDetails
import com.rooms.network.data.zap.ZapDetails
import com.rooms.network.data.zap.ZapFeedChainItem
import com.rooms.network.data.zap.invite.ShareLinkBottomSheetData
import com.rooms.network.data.zap.invite.SharedZapMetaData
import com.rooms.network.data.zap.reaction.ZapReactionResponse
import com.rooms.network.data.zap.tagFeed.TagFeedDetailsResponse
import com.rooms.network.data.zap.tagFeed.TagFeedDetailsResponseBody
import com.rooms.network.data.zap.tagFeed.TagFeedResponse
import com.rooms.ui.navcontainer.ZapContainerFragment
import com.rooms.ui.navcontainer.ZapContainerFragment.Companion.ZapFeedType
import com.rooms.ui.zap.AllZapListFragmentViewModel
import com.rooms.ui.zap.AppBarStateChangeListener
import com.rooms.ui.zap.BaseZapFragment
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.rooms.ui.zap.adapter.OnItemClickListener
import com.rooms.ui.zap.adapter.OnZapClickListener
import com.rooms.ui.zap.adapter.OnZapReactionClickListener
import com.rooms.ui.zap.adapter.OnZapScrollListener
import com.rooms.ui.zap.adapter.PaginationScrollListener
import com.rooms.ui.zap.adapter.PreCachingLayoutManager
import com.rooms.ui.zap.adapter.ZapListAdapter
import com.rooms.ui.zap.adapter.ZapType
import com.rooms.ui.zap.home.ZapStateData
import com.rooms.ui.zap.reactions.ViewAllZapReactionAdapter
import com.rooms.ui.zap.reactions.ViewAllZapReactionsBottomsheet
import com.rooms.ui.zap.share.ShareLinkBottomSheet
import com.rooms.ui.zap.viewHolder.TurnipZapBackViewHolder
import com.rooms.util.ImageUtil
import com.rooms.util.RoomRemoteConfigHelper
import com.rooms.util.ZAP_SEEN_THRESHOLD
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.LiveEvent
import gg.turnip.streamer.utils.Log
import kotlinx.coroutines.launch
import net.rbague.screenshotcallback.ScreenshotObserver


class CollegePageFragment : BaseZapFragment(R.layout.fragment_college_page) {
    //"6597d869ba49b74701f2e930"
    private var feedTagId: String? = null
    var zapListAdapter: ZapListAdapter? = null
    private var rvZapLayoutManager: PreCachingLayoutManager? = null
    val collegePageViewModel: CollegePageViewModel by viewModels({ requireActivity() })
    val allZapListViewMode: AllZapListFragmentViewModel by viewModels({ requireActivity() })
    lateinit var binding: FragmentCollegePageBinding
    private var rootView: View? = null
    var zapInFocus: ZapStateData? = null

    private val args: CollegePageFragmentArgs by navArgs()
    private var mObserver: ScreenshotObserver? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        if (rootView == null) {
            binding = FragmentCollegePageBinding.inflate(inflater)
            rootView = binding.root
        } else {
            (rootView?.getParent() as? ViewGroup)?.removeView(rootView)
        }
        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        feedTagId = args.feedTagId
        binding.appbarLayout?.addOnOffsetChangedListener(object : AppBarStateChangeListener() {
            override fun onStateChanged(appBarLayout: AppBarLayout?, state: State?) {
                Log.d("CollapsingToolbarState", "${state?.name}")
                when (state) {
                    State.COLLAPSED -> {
                        binding.expandedStateContainer.visibility = View.INVISIBLE
                    }
                    State.EXPANDED -> {
                        binding.expandedStateContainer.visibility = View.VISIBLE
                    }
                    State.IDLE -> {
                        /* Do something */
                    }

                    else -> {}
                }
            }


        })

        setUpAdapter()
        wireObserver()
        wireListener()
        binding.rvZaps.recycledViewPool.setMaxRecycledViews(ZapType.ZAPBACK.value, 0)
        binding.rvZaps.recycledViewPool.setMaxRecycledViews(ZapType.ORIGINAL.value, 0)

    }

    override fun onResume() {
        super.onResume()
        mObserver = object : ScreenshotObserver() {
            override fun onScreenshotTaken(path: String?) {
                if (zapInFocus?.zap is ZapDetails) {
                    logScreenshotEvent(zapInFocus?.zap as ZapDetails, zapInFocus?.yPosition)
                }
            }
        }
        mObserver?.startListnening()
    }

    override fun onPause() {
        super.onPause()
        mObserver?.stopListening()
    }

    private fun wireListener() {
        binding?.backButton?.setOnClickListener {
            onBackPressed()
        }
    }

    private fun wireObserver() {
        collegePageViewModel.tagFeed.observe(viewLifecycleOwner) {
            when (it) {
                is Success<LiveEvent<TagFeedResponse>> -> {
                    isLoadingMoreZaps = false

                    val data = it.data.getContentIfNotHandled()?.data
                    val zaps = data?.rows
                    val lastFetchedZapsToken = data?.nextToken
                    zaps?.toMutableList()?.let {
                        zapListAdapter?.setFreshZapList(it)
                        binding.rvZaps.setZapList(it)
                        collegePageViewModel.setLastFetchedZapToken(lastFetchedZapsToken)
                    }
                }
                else -> {
                }
            }
        }
        collegePageViewModel.tagFeedNextPage.observe(viewLifecycleOwner) {
            when (it) {
                is Success<LiveEvent<TagFeedResponse>> -> {
                    isLoadingMoreZaps = false

                    val data = it.data.getContentIfNotHandled()?.data
                    val zaps = data?.rows
                    val lastFetchedZapsToken = data?.nextToken
                    zaps?.toMutableList()?.let {
                        zapListAdapter?.addNextPageZapList(it)
                    }
                    collegePageViewModel.setLastFetchedZapToken(lastFetchedZapsToken)
                }
                else -> {
                }
            }
        }

        collegePageViewModel._tagFeedDetails.observe(viewLifecycleOwner) {
            when (it) {
                is Success<LiveEvent<TagFeedDetailsResponse>> -> {
                    it.data.getContentIfNotHandled()?.let {

                        setupTagFeedPageHeaderUI(it.data)
                    }
                }
                is Loading -> {

                }
                is Failed -> {

                }
                else -> {

                }
            }
        }

        homeZapSharedViewModel.zapReactionResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<ZapReactionResponse> -> {
                    zapListAdapter?.updateReactionOnZap(it.data.data)
                }

                else -> {}
            }
        }
        homeZapSharedViewModel.allReactionsOnZapResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<AllReactionsOnZapResponse> -> {
                    Log.d("AlReactionsResponse", it.data.data.toString())
                    val allUserReactions = ArrayList(it.data.data)
                    val zapId = selectedZapId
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
                                openProfile(profileId, zapId ?: "")
                            }
                        }).show(childFragmentManager, tag)
                    selectedZapId = null
                    homeZapSharedViewModel._allReactionsOnZapResponse.value = null
                }

                else -> {}
            }
        }
    }

    private fun setupTagFeedPageHeaderUI(data: TagFeedDetailsResponseBody) {
        binding?.collegeName?.text = data.name
        binding?.zapPostedCount?.text = data.zapCount.toString()
        binding?.zapPostedText?.text = data.zapText
        binding?.membersCount?.text = data.memberCount.toString()
        binding?.membersText?.text = data.memberText
        if (data.imageUrl.isNullOrEmpty()) {
            val resource = resources.getDrawable(R.drawable.ic_default_college_icon).toBitmap()
            val blurBitmap = ImageUtil.blur(requireContext(), resource)
            Glide.with(requireContext()).load(blurBitmap)
                .into(binding!!.toolbarBackground)
        } else {
            binding?.collegeImage?.background =
                resources.getDrawable(R.drawable.background_rounded_corner_white_16dp)
            binding?.collegeImage?.let {
                Glide.with(requireContext()).load(data.imageUrl)
                    .into(it)
            }

            Glide.with(this)
                .asBitmap()
                .load(data.imageUrl)
                .circleCrop()
                .into(object : CustomTarget<Bitmap>() {
                    override fun onResourceReady(
                        resource: Bitmap,
                        transition: Transition<in Bitmap>?
                    ) {
                        val blurBitmap = ImageUtil.blur(requireContext(), resource)
                        Glide.with(requireContext()).load(blurBitmap)
                            .into(binding!!.toolbarBackground)
                    }

                    override fun onLoadCleared(placeholder: Drawable?) {
                    }
                })
        }
        val listOfMemberIv = listOf(binding?.member1, binding?.member2, binding?.member3)
        data.profileImages.forEachIndexed { index, item ->
            if (index < 3) {
                listOfMemberIv[index]?.let {
                    Glide.with(requireContext()).load(item)
                        .transform(RoundedCorners(20))
                        .into(it)
                    it.visibility = View.VISIBLE
                }
            }
        }
        if (data.profileText.isNullOrEmpty()) {
            binding?.memberZappingText?.visibility = View.GONE
        } else {
            binding?.memberZappingText?.visibility = View.VISIBLE
            binding?.memberZappingText?.text = data.profileText
        }

    }


    private fun setUpAdapter() {
        lifecycleScope.launch {
            if (zapListAdapter == null) {
                rvZapLayoutManager =
                    PreCachingLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
                binding.rvZaps.layoutManager = rvZapLayoutManager
                val list = TurnipRoomDatabaseClient.instance.zapReactionsDao().getAll()
                zapListAdapter = ZapListAdapter(
                    mutableListOf(),
                    list,
                    ZapFeedType.FEED_PAGE.feedType
                )
                binding.rvZaps.adapter = zapListAdapter
                zapListAdapter?.setOnZapBackClickListener(zapBackClickListener)
                zapListAdapter?.setViewOriginalZapListener(viewOriginalZapClickListener)
                zapListAdapter?.setViewZapBackClickListener(viewOriginalZapClickListener)
                zapListAdapter?.setShareZapOptionClickListener(shareZapOptionsClickListener)
                zapListAdapter?.setDeleteZapOptionClickListener(deleteZapOptionsClickListener)
                zapListAdapter?.setOnZapReactionClickListener(zapReactionClickListener)
                zapListAdapter?.setOnZapReactionCountzClickListener(zapReactionCountClickListener)
                zapListAdapter?.setOnTagClickListener(onTagClickListener)
                zapListAdapter?.setOnLinkClickListener(onLinkClickListener)
                zapListAdapter?.setOpenProfileClickListener(openProfileClickListener)
                zapListAdapter?.setCTAActionClickListener(zapCTAActionClickListener)
                zapListAdapter?.setZapPageChangeListener(zapPageChangeListener)

            }
            collegePageViewModel.getTagFeedDetails(feedTagId ?: "", requireContext())
            collegePageViewModel.getTagFeed(feedTagId ?: "", requireContext())
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            binding.rvZaps.addOnScrollListener(object : PaginationScrollListener(rvZapLayoutManager!!) {

                override fun loadMoreItems() {
                    isLoadingMoreZaps = true
                    collegePageViewModel.getTagFeedNextPage(
                        feedTagId ?: "",
                        collegePageViewModel.getLastFetchedZapToken(),
                        requireContext()
                    )
                }

                override fun isLastPage(): Boolean {
                    if (collegePageViewModel.getLastFetchedZapToken().isNullOrEmpty()) {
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
                    if (!isLoading() && !isLastPage()) {
                        if (visibleItemCount + firstVisibleItemPosition >= totalItemCount - 3
                            && firstVisibleItemPosition >= 0
                        ) {
                            loadMoreItems()
                        }
                    }
                    val viewHolder =
                        binding.rvZaps.findViewHolderForAdapterPosition(firstVisibleItemPosition)


                    val chainLength: Int = if (viewHolder is TurnipZapBackViewHolder) {
                        viewHolder.getZapChainLength()
                    } else {
                        1
                    }

                    zapListAdapter?.getZapInFocus(firstVisibleItemPosition, viewHolder)?.let {
                        onZapInFocusUpdated(
                            it,
                            0,
                            firstVisibleItemPosition,
                            chainLength,
                            "",
                            it.chainId
                        )
                    }
                }

                private fun getChainLengthForZap(details: ZapDetails): Int {
                    return if (details is ZapBackDetails) {
                        (details.parents?.size ?: 0) + 1
                    } else {
                        1
                    }
                }
            })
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

    private val zapReactionCountClickListener = object : OnZapReactionClickListener<ZapDetails> {
        override fun onZapReactionClick(
            view: View?,
            position: Int,
            data: ZapDetails,
            reaction: ZapReactionItem?,
            xPosition: Int,
            chainLength: Int
        ) {
            selectedZapId = data._id
            homeZapSharedViewModel.getAllReactionsOnZap(data._id)
        }
    }


    private val viewOriginalZapClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
            findNavController().navigate(R.id.allZapBackListFragment, bundleOf("zapId" to data._id))
        }
    }

    private val deleteZapOptionsClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
            allZapListViewMode.deleteZap(data._id)

        }
    }

    private val shareZapOptionsClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
            val shareLinkBottomSheet = ShareLinkBottomSheetData(
                data.shareHeader,
                data.shareSubHeader,
                data.shareText,
                data.shareUrl,
                data.baseGradientColor,
                data.dominantColor,
                BaseZapDetails.ZapCategory.getZapShareTypeValue(data.category),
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
            ShareLinkBottomSheet.newInstance(
                data.fileUrl, shareLinkBottomSheet, sharedZapMetaData,
                ZapFeedType.FEED_PAGE, data._id
            ).show(childFragmentManager, tag)

            val listOfProperties = listOf<Pair<String, String>>(
                Pair("page_type", ZapFeedType.FEED_PAGE.feedType),
                Pair("zap_id", data._id),
                Pair("share_type", shareLinkBottomSheet?.shareType?.value ?: "")
            )
            ZapEventTrackerHelper(requireContext()).trackClickEventWithCustomProperties(
                "click_share", listOfProperties
            )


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
            if (reaction != null && data.reactions?.userReaction?.reactionId != reaction.id) {
                homeZapSharedViewModel.postZapReaction(data._id, reaction.id, reaction.thumbnailUrl)
            } else {
                homeZapSharedViewModel.deleteZapReaction(data._id)
            }
        }
    }

    private val onTagClickListener = object : OnItemClickListener<TaggingStickerSprites> {
        override fun onItemClick(view: View?, position: Int, data: TaggingStickerSprites) {
            if (data.options.metadata.source != ProfileSource.CONTACT.value) {
                openProfile(data.options.metadata.profileId, "")
            }
        }
    }

    private val onLinkClickListener = object : OnItemClickListener<LinkStickerSprites> {
        override fun onItemClick(view: View?, position: Int, data: LinkStickerSprites) {
            var url = data.options.metadata.link
            if (!url.startsWith("https://") && !url.startsWith("http://")) {
                "http://$url".also { url = it };
            }
            val openURL = Intent(Intent.ACTION_VIEW)
            openURL.data = Uri.parse(url)
            startActivity(openURL)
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
            selectedZapId = data._id
            launchZapMediaCreator(
                data.userUsername,
                data.userProfilePic,
                null,
                null
            )
        }
    }

    private val openProfileClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
            if (data.anonymous != true) {
                findNavController().navigate(
                    R.id.clubDetailsFragment,
                    bundleOf("clubId" to data.profileId)
                )
            }
        }
    }

    private fun openProfile(profileId: String, zapId: String) {
        findNavController().navigate(
            R.id.clubDetailsFragment, bundleOf(
                "clubId" to profileId,
                "referrerPageType" to getFeedType().feedType, "referrerZapId" to zapId
            )
        )
    }

    private fun getFeedType(): ZapFeedType {
        return ZapFeedType.FEED_PAGE
    }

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
//                        logExploreWidgetViewEvent(it.yPosition, it.timestamp)
                    }
                    is UserInterestFeedObject -> {
//                        logInterestWidgetViewEvent(it.yPosition, it.timestamp)
//                        storeUserInterestWidgetViewCount()
                    }
                    is ZapDetails -> {
                        if (it.zap.type == "widget") {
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
                        if (it.zap is ZapFeedChainItem && it.zap.cards.isNotEmpty()) {
//                            logWidgetViewEvent(it.zap, it.timestamp,it.yPosition, it.maxScroll)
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
                zapListAdapter?.removeDuplicateForId(zap._id, yPosition)
            }
        }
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
        val feed = "profile_page"
        ZapEventTrackerHelper(context).trackViewZap(
            zap,
            time,
            feed,
            currentPosition,
            xPosition,
            chainLength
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
            feedTagId
        )

    }


    companion object {
        @JvmStatic
        fun newInstance() =
            CollegePageFragment().apply {
                arguments = Bundle().apply {

                }
            }
    }
}