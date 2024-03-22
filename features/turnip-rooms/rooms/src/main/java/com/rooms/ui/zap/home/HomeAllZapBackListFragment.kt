package com.rooms.ui.zap.home

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import by.kirich1409.viewbindingdelegate.viewBinding
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.FragmentHomeAllZapBackListBinding
import com.example.tunrip_mqtt.TurnipMqttAPI
import com.example.turnip_media_creator.data.ProfileSource
import com.google.gson.Gson
import com.rooms.database.TurnipRoomDatabaseClient
import com.rooms.database.zapReaction.ZapReactionItem
import com.rooms.network.data.zap.AllReactionsOnZapResponse
import com.rooms.network.data.zap.AllZapBackListResponse
import com.rooms.network.data.zap.BaseFeedObject
import com.rooms.network.data.zap.BaseZapDetails
import com.rooms.network.data.zap.ExploreWidgetObject
import com.rooms.network.data.zap.LinkStickerSprites
import com.rooms.network.data.zap.TaggingStickerSprites
import com.rooms.network.data.zap.UsersZapReaction
import com.rooms.network.data.zap.ZapBackDetails
import com.rooms.network.data.zap.ZapDetails
import com.rooms.network.data.zap.ZapFeedChainItem
import com.rooms.network.data.zap.ZapHeaderDetails
import com.rooms.network.data.zap.invite.ShareLinkBottomSheetData
import com.rooms.network.data.zap.invite.SharedZapMetaData
import com.rooms.network.data.zap.reaction.ZapReactionResponse
import com.rooms.ui.navcontainer.ZapContainerFragment.Companion.ZapFeedType
import com.rooms.ui.zap.BaseZapFragment
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.rooms.ui.zap.adapter.OnItemClickListener
import com.rooms.ui.zap.adapter.OnZapClickListener
import com.rooms.ui.zap.adapter.OnZapReactionClickListener
import com.rooms.ui.zap.adapter.PaginationScrollListener
import com.rooms.ui.zap.adapter.PreCachingLayoutManager
import com.rooms.ui.zap.adapter.ZapListAdapter
import com.rooms.ui.zap.adapter.ZapListAdapter.Companion.getDummyFeedItem
import com.rooms.ui.zap.adapter.ZapType
import com.rooms.ui.zap.reactions.ViewAllZapReactionAdapter
import com.rooms.ui.zap.reactions.ViewAllZapReactionsBottomsheet
import com.rooms.ui.zap.share.ShareLinkBottomSheet
import com.rooms.ui.zap.viewHolder.TurnipZapBackViewHolder
import com.rooms.ui.zap.zapBack.AllZapBackListViewModel
import com.rooms.util.Analytics
import com.rooms.util.RoomRemoteConfigHelper
import com.rooms.util.ZAP_SEEN_THRESHOLD
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.remote.Success
import kotlinx.coroutines.launch
import net.rbague.screenshotcallback.ScreenshotObserver
import okhttp3.ResponseBody

class HomeAllZapBackListFragment : BaseZapFragment(R.layout.fragment_home_all_zap_back_list) {

    val allZapBackListViewModel: AllZapBackListViewModel by viewModels()
    private var zapEventTrackerHelper: ZapEventTrackerHelper? = null

    val arguments: HomeAllZapBackListFragmentArgs by navArgs()
    private var mObserver: ScreenshotObserver? = null


    private var rvZapLayoutManager: PreCachingLayoutManager? = null
    var adapter: ZapListAdapter? = null

    private val binding : FragmentHomeAllZapBackListBinding by viewBinding(FragmentHomeAllZapBackListBinding::bind)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        zapEventTrackerHelper = ZapEventTrackerHelper(requireContext())

        initAdapter()
        wireObserver()
        wireClickListener()
        val zapBackId = arguments.zapId
        allZapBackListViewModel.getAllZapBackForZap(zapBackId)
    }

    private fun initAdapter() {
        lifecycleScope.launch {
            rvZapLayoutManager =
                PreCachingLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
            binding.rvZaps.layoutManager = rvZapLayoutManager
            val list = TurnipRoomDatabaseClient.instance.zapReactionsDao().getAll()

            adapter = ZapListAdapter(
                mutableListOf(), list,
                getFeedType()
            )
            binding.rvZaps.adapter = adapter
            adapter?.setOnZapBackClickListener(zapBackClickListener)
            adapter?.setViewZapBackClickListener(viewOriginalZapClickListener)
            adapter?.setShareZapOptionClickListener(shareZapOptionsClickListener)
            adapter?.setDeleteZapOptionClickListener(deleteZapOptionsClickListener)
            adapter?.setOnZapDepthClickListener(viewZapDepthClickListener)
            adapter?.setOnZapReactionClickListener(zapReactionClickListener)
            adapter?.setOnZapReactionCountzClickListener(zapReactionCountClickListener)
            adapter?.setOpenProfileClickListener(openProfileClickListener)
            adapter?.setOnTagClickListener(onTagClickListener)
            adapter?.setOnLinkClickListener(onLinkClickListener)
            adapter?.setCTAActionClickListener(zapCTAActionClickListener)
        }

    }

    private fun wireClickListener() {
        binding.exit.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                findNavController().popBackStack()
                //while (findNavController().currentDestination?.id != R.id.homeAllZapListFragment && findNavController().currentDestination?.id != R.id.inAppNotificationsFragment)
            }
        })

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            binding.rvZaps.addOnScrollListener(object : PaginationScrollListener(rvZapLayoutManager!!) {

                override fun loadMoreItems() {
                }

                override fun isLastPage(): Boolean {
                    return true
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

                    adapter?.getZapInFocus(firstVisibleItemPosition, viewHolder)?.let {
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

    override fun onZapUploaded(postedZap: ZapDetails) {
//        findNavController().navigate(
////            HomeAllZapBackListFragmentDirections.actionHomeAllZapBackListFragmentSelf2(
////                postedZap._id
////            )
//        )
    }

    override fun reloadFeedOnReaction(reactions: MutableList<ZapReactionItem>) {
        adapter?.updateReactionList(reactions)
        Log.d(HomeAllZapListFragment.TAG, "reloadFeedOnReaction: ")
    }

    private fun wireObserver() {
        allZapBackListViewModel.allZapBackList.observe(viewLifecycleOwner) { it ->
            when (it) {
                is Success<AllZapBackListResponse> -> {

//                    if (it.data.data.zaps.parentZap is ParentZapDetails) {
//                        allZapBackList.add(it.data.data.zaps.parentZap)
//                    } else {
//                        val zapBackDetails = it.data.data.zaps.parentZap as ZapBackDetails
//                        if (zapBackDetails.parentZapDetails != null) {
//                            val grandParentZap = zapBackDetails.parentZapDetails
//                            grandParentZap?.type = ZapType.GRAND_PARENT.type
//                            grandParentZap?.let {
//                                allZapBackList.add(grandParentZap)
//                            }
//                        }
//                        var originalZapDetails =
//                            ParentZapDetails()
//                        originalZapDetails.copyZapBackDetailsIntoParentZapDetails(zapBackDetails)
//                        allZapBackList.add(originalZapDetails)
//                    }

//                    val zapHeaderDetails = ZapHeaderDetails()
//                    zapHeaderDetails.headerTitle = "Showing All ${it.data.data.zaps.zaps.size} Zaps"
//                    zapHeaderDetails.type = ZapType.HEADER.type
//                    allZapBackList.add(zapHeaderDetails)
//
//                    it.data.data.zaps.zaps.forEach {
//                        var originalZapDetails =
//                            ParentZapDetails()
//                        originalZapDetails.copyZapDetailsIntoParentZapDetails(it)
//
//                        allZapBackList.add(originalZapDetails)
//                    }
                    val allZapBackList = mutableListOf<ZapFeedChainItem>()

                    allZapBackList.addAll(it.data.data.rootZapChain)
                    if (it.data.data.subChains.isNotEmpty()) {
                        val zapHeaderDetails = ZapHeaderDetails().apply {
                            it.data.data.rootZapChain[0].zaps?.firstOrNull { it._id == arguments.zapId }
                                ?.let {
                                    headerTitle = "Showing All ${it.zapBackCount ?: ""} Zaps"
                                }
                            type = ZapType.HEADER.type
                        }
                        allZapBackList.add(getDummyFeedItem().apply { metaData = zapHeaderDetails })
                        it.data.data.subChains.forEach {
                            allZapBackList.add(it)
                        }
                    }

                    adapter?.setFreshZapList(allZapBackList)

                    forceRefresh = false
                    binding.rvZaps.smoothScrollBy(0, 5)

                    stopLoadingEffectWithShimmer()
                }
                else -> {
                    showLoadingEffectWithShimmer()

                }
            }
        }
        allZapBackListViewModel.deleteZapResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<ResponseBody> -> {
                    forceRefresh = true
                    allZapBackListViewModel.getAllZapBackForZap(arguments.zapId)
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
                    gg.turnip.streamer.utils.Log.d("AlReactionsResponse", it.data.data.toString())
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
                    selectedZapId = null
                }

                else -> {}
            }
        }

    }

    private fun showLoadingEffectWithShimmer() {
        binding.shimmerLayout.startShimmer()
        binding.shimmerLayout.visibility = View.VISIBLE
        binding.exit.visibility = View.GONE

    }

    private fun stopLoadingEffectWithShimmer() {
        binding.shimmerLayout?.stopShimmer()
        binding.shimmerLayout?.visibility = View.GONE
        binding.exit.visibility = View.VISIBLE

    }

    val zapBackClickListener = object : OnZapClickListener<ZapDetails> {
        override fun onItemClick(
            view: View?,
            position: Int,
            data: ZapDetails,
            xPosition: Int,
            chainLength: Int
        ) {
            // get upload Urls
            // after getting uploadUrls upload Images on them
            // after that create PostZapBackRequest and call method in view model.

//            val userUpdatedZap = ZapBackDetails()
//            userUpdatedZap.parentZapId = data
//            userUpdatedZap.clubId = data.clubId
//            userUpdatedZap.type = ZapType.ZAPBACK.type
//            userUpdatedZap.userUsername = Prefs.getString(USER_NAME)
//            userUpdatedZap.userId = Prefs.getString(USER_ID)
//            (rvZaps.adapter as ZapListAdapter).addNewZap(userUpdatedZap)
//            rvZaps.scrollToPosition(0)

//            selectedZapId = data._id

            zapEventTrackerHelper?.trackAddZapBack(
                data,
                feedType = getFeedType(),
                position,
                xPosition,
                chainLength
            )
            selectedZapId = data._id
            launchZapMediaCreator(
                data.userUsername,
                data.userProfilePic
            )
        }

    }

    val viewOriginalZapClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
            // only navigate when user is clicking on some zap other then current zap whose zap back list is already showing.
            if (arguments.zapId != data._id) {
                findNavController().navigate(
                    R.id.homeAllZapBackListFragment,
                    bundleOf("zapId" to data._id)
                )

            }

        }
    }

    private val viewZapDepthClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
//            findNavController().navigate(
//                HomeAllZapBackListFragmentDirections.actionHomeAllZapBackListFragmentToHomeAllZapListInDepthOfZapFragment(
//                    data._id,
//                    data.profileId
//                )
//            )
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

                zapEventTrackerHelper?.trackAddZapReaction(
                    data,
                    getFeedType(), position, reaction.tag, xPosition, chainLength
                )
                homeZapSharedViewModel.postZapReaction(data._id, reaction.id, reaction.thumbnailUrl)
            } else {
                homeZapSharedViewModel.deleteZapReaction(data._id)

            }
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
            zapEventTrackerHelper?.trackClickViewZapReaction(
                data,
                feedType = getFeedType(),
                position,
                xPosition,
                chainLength
            )
            // TODO,
            // remove this selectedZapId and rather get this in the api response
            selectedZapId = data._id
            homeZapSharedViewModel.getAllReactionsOnZap(data._id)

        }
    }

    private val deleteZapOptionsClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
            zapInFocus?.let {
                ZapEventTrackerHelper(requireContext()).logDeleteZap(zap_id = data._id,page_type = getFeedType(),feed_rank = position,chain_position = it.xPosition,
                    chain_length = it.chainLength, reaction_count = data.reactions?.count?.toString() ?: "0",zapback_count = data.zapBackCount?.toString() ?: "0",
                    cta_text = data.ctaDetails?.text ?: "",timestamp =  it.timestamp,subtext = data.subText, analytics = data.analytics)
            }
            allZapBackListViewModel.deleteZap(data._id)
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
            ShareLinkBottomSheet.newInstance(
                data.fileUrl, shareLinkBottomSheet, sharedZapMetaData,
                ZapFeedType.ZAP_DETAILS, data._id
            ).show(childFragmentManager, tag)
            val listOfProperties = listOf<Pair<String, String>>(
                Pair("page_type",  ZapFeedType.ZAP_DETAILS.feedType),
                Pair("zap_id", data._id),
                Pair("share_type", shareLinkBottomSheet?.shareType?.value ?: "")
            )
            ZapEventTrackerHelper(requireContext()).trackClickEventWithCustomProperties(
                "click_share", listOfProperties
            )

        }
    }


    private val openProfileClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
            if (data.anonymous != true) {
                openProfile(data.profileId)
            }
        }
    }


    private val onTagClickListener = object : OnItemClickListener<TaggingStickerSprites> {
        override fun onItemClick(view: View?, position: Int, data: TaggingStickerSprites) {
            gg.turnip.streamer.utils.Log.d("SPRITEEE", data.options.metadata.toString())
//            if (data.options.metadata is Profile) {
            if (data.options.metadata.source != ProfileSource.CONTACT.value) {

                openProfile(data.options.metadata.profileId)
            }
//            }else if (data.options.metadata is CustomLinkStickerMetaData){
//
//            }

        }

    }

    private val onLinkClickListener = object : OnItemClickListener<LinkStickerSprites> {
        override fun onItemClick(view: View?, position: Int, data: LinkStickerSprites) {
            gg.turnip.streamer.utils.Log.d("SPRITEEE", data.options.metadata.toString())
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

    private fun openProfile(data: String) {
        findNavController().navigate(
            R.id.clubDetailsFragment, bundleOf(
                "clubId" to data,
                "referrerPageType" to ZapFeedType.NOTIFICATIONS.feedType,
                "referrerZapId" to ""
            )
        )
    }


    var zapInFocus: ZapStateData? = null

    private fun onZapInFocusUpdated(
        zap: BaseFeedObject,
        xPosition: Int,
        yPosition: Int,
        chainLength: Int,
        swipeFromZapId: String,
        chainId: String
    ) {
        if (zap._id != zapInFocus?.zap?._id) {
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
                            swipeFromZapId,
                            chainId)
                        if (binding.rvZaps.isComputingLayout.not()) {
                            adapter?.removeDuplicateForId(zap._id, yPosition)
                        }
                    }
                    else -> {

                    }
                }
            }
            zapInFocus = ZapStateData(zap,xPosition,yPosition,chainLength, swipeFromZapId = swipeFromZapId, chainId = chainId, maxScroll = null)
            if (binding.rvZaps.isComputingLayout.not()) {
                adapter?.removeDuplicateForId(zap._id, yPosition)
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
        Log.d(HomeAllZapListFragment.TAG, "publishZapSeen: ${zap.userUsername} ")
        val feed = getFeedType()
        ZapEventTrackerHelper(context).trackViewZap(
            zap,
            time,
            feed,
            currentPosition,
            xPosition,
            chainLength
        )
        if (duration > (RoomRemoteConfigHelper.getLong(ZAP_SEEN_THRESHOLD) ?: 1500)) {
            TurnipPlatformApiImpl.getApp().getAPI(TurnipMqttAPI::class.java)
                ?.publishZapSeenEvent(zap._id!!, zap.timestamp!!, feed, swipeFromZapId, chainId)
        }

    }

    private fun logExploreWidgetViewEvent(currentPosition: Int, time: Long) {
        ZapEventTrackerHelper(context).trackViewWidget(
            ZapType.EXPLORE_REDIRECT.type,
            currentPosition,
            getFeedType(),
            time,
            "explore_widget"
        )
    }

    private fun logFeedViewEvent() {
        pageViewTimeStamp = System.currentTimeMillis()
        ZapEventTrackerHelper(requireContext()).trackPageViewEvent(pageType = getFeedType())
    }

    private fun getFeedType() = ZapFeedType.ZAP_DETAILS.feedType

    override fun onResume() {
        super.onResume()
        logFeedViewEvent()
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
        pageViewTimeStamp?.let {
            ZapEventTrackerHelper(requireContext()).trackPageViewDuration(
                eventName = Analytics.TRACK_VIEW_ZAP_DETAIL,
                startTime = pageViewTimeStamp,
                arguments.zapId,
                null
            )
        }
        mObserver?.stopListening()

    }


    override fun onStop() {
        super.onStop()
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
                        "",
                        ""
                    )
                }
                else -> {

                }
            }
        }
        zapInFocus = null
    }


    private fun logScreenshotEvent(
        zap: ZapDetails,
        currentPosition: Int?,
    ) {
        val feed = getFeedType()
        ZapEventTrackerHelper(context).trackScreenShotEvent(
            zap,
            feed,
            currentPosition,
            null
        )

    }

    companion object {

        @JvmStatic
        fun newInstance() =
            HomeAllZapBackListFragment()

        const val TAG = "HomeAllZapBackList"
    }


}