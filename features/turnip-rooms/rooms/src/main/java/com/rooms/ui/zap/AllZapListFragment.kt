package com.rooms.ui.zap

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import by.kirich1409.viewbindingdelegate.viewBinding
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.FragmentZapBinding
import com.example.tunrip_mqtt.TurnipMqttAPI
import com.example.turnip_media_creator.data.ProfileSource
import com.google.gson.Gson
import com.rooms.database.TurnipRoomDatabaseClient
import com.rooms.database.zapReaction.ZapReactionItem
import com.rooms.network.data.clubdetail.ClubDetails
import com.rooms.network.data.clubdetail.ClubDetailsResponse
import com.rooms.network.data.clubdetail.FollowState
import com.rooms.network.data.zap.AllReactionsOnZapResponse
import com.rooms.network.data.zap.BaseFeedObject
import com.rooms.network.data.zap.BaseZapDetails
import com.rooms.network.data.zap.ExploreWidgetObject
import com.rooms.network.data.zap.LinkStickerSprites
import com.rooms.network.data.zap.TaggingStickerSprites
import com.rooms.network.data.zap.UsersZapReaction
import com.rooms.network.data.zap.ZapBackDetails
import com.rooms.network.data.zap.ZapDetails
import com.rooms.network.data.zap.ZapFeedChainItem
import com.rooms.network.data.zap.ZapListForProfileResponse
import com.rooms.network.data.zap.invite.ShareLinkBottomSheetData
import com.rooms.network.data.zap.invite.SharedZapMetaData
import com.rooms.network.data.zap.reaction.ZapReactionResponse
import com.rooms.ui.club.ClubDetailsViewModel
import com.rooms.ui.navcontainer.ZapContainerFragment.Companion.ZapFeedType
import com.rooms.ui.navcontainer.ZapContainerFragment.Companion.ZapFeedType.PROFILE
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
import com.rooms.util.RoomRemoteConfigHelper
import com.rooms.util.ZAP_SEEN_THRESHOLD
import com.rooms.util.enforceSingleScrollDirection
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.LiveEvent
import gg.turnip.streamer.utils.Log
import kotlinx.coroutines.launch
import net.rbague.screenshotcallback.ScreenshotObserver
import okhttp3.ResponseBody

open class AllZapListFragment : BaseZapFragment(R.layout.fragment_zap) {

    val allZapListViewMode: AllZapListFragmentViewModel by viewModels({ requireActivity() })
    private var zapEventTrackerHelper: ZapEventTrackerHelper? = null

    private val clubDetailsViewModel: ClubDetailsViewModel by viewModels(ownerProducer = { requireActivity() })

    private var rvZapLayoutManager: PreCachingLayoutManager? = null
    private var mObserver: ScreenshotObserver? = null

    private var clubDetails: ClubDetails? = null
    var zapListAdapter: ZapListAdapter? = null

    private val binding : FragmentZapBinding by viewBinding(FragmentZapBinding::bind)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        allZapListViewMode._allZapList.postValue(null)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setUpAdapter()
        wireObserver()
        wireListener()
        binding.rvZaps.recycledViewPool.setMaxRecycledViews(ZapType.ZAPBACK.value, 0)
        binding.rvZaps.recycledViewPool.setMaxRecycledViews(ZapType.ORIGINAL.value, 0)
        binding.rvZaps.enforceSingleScrollDirection()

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

    private fun setUpAdapter() {
        lifecycleScope.launch {
            zapEventTrackerHelper = ZapEventTrackerHelper(requireContext())
            rvZapLayoutManager =
                PreCachingLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
            binding.rvZaps.layoutManager = rvZapLayoutManager
            val list = TurnipRoomDatabaseClient.instance.zapReactionsDao().getAll()
            zapListAdapter = ZapListAdapter(mutableListOf(), list, PROFILE.feedType)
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
            zapListAdapter?.setZapPageChangeListener(zapPageChangeListener)
            zapListAdapter?.setCTAActionClickListener(zapCTAActionClickListener)


        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            binding.rvZaps.addOnScrollListener(object : PaginationScrollListener(rvZapLayoutManager!!) {

                override fun loadMoreItems() {
                    isLoadingMoreZaps = true
                    allZapListViewMode.getMoreZapListForCurrentProfile(
                        clubDetails?._id ?: "",
                        allZapListViewMode.getLastFetchedZapToken()
                    )
                    Log.d(
                        TAG,
                        "Load next set of zaps with token ${allZapListViewMode.fetchedZapToken}"
                    )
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

    private fun setupUI() {
    }

    override fun onZapUploaded(postedZap: ZapDetails) {
        zapListAdapter?.onZapUploaded(postedZap)
        binding.rvZaps.scrollToPosition(0)
        //allZapListViewMode.getAllZapList(clubDetails?._id ?: "")
    }

    private fun wireListener() {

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
                            it.swipeFromZapId,
                            it.chainId
                        )
                    }
                    else -> {

                    }
                }
            }
            zapInFocus = ZapStateData(
                zap as ZapDetails,
                xPosition,
                yPosition,
                chainLength,
                swipeFromZapId = swipeFromZapId,
                chainId = chainId,
                maxScroll = null
            )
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
        val feed = PROFILE.feedType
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
            arguments?.getString(CLUB_ID)
        )

    }

    private fun logExploreWidgetViewEvent(currentPosition: Int, time: Long) {
        ZapEventTrackerHelper(context).trackViewWidget(
            ZapType.EXPLORE_REDIRECT.type,
            currentPosition,
            getFeedType().feedType,
            time,
            "explore_widget"
        )
    }


    private val viewOriginalZapClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
            findNavController().navigate(
                R.id.homeAllZapBackListFragment,
                bundleOf("zapId" to data._id)
            )
        }
    }

    private val deleteZapOptionsClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
            zapInFocus?.let {
                ZapEventTrackerHelper(requireContext()).logDeleteZap(zap_id = data._id,page_type = getFeedType().feedType,feed_rank = position,chain_position = it.xPosition,
                    chain_length = it.chainLength, reaction_count = data.reactions?.count?.toString() ?: "0",zapback_count = data.zapBackCount?.toString() ?: "0",
                    cta_text = data.ctaDetails?.text ?: "",timestamp =  it.timestamp,subtext = data.subText, analytics = data.analytics)
            }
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
                data.fileUrl, shareLinkBottomSheet, sharedZapMetaData, PROFILE, data._id
            ).show(childFragmentManager, tag)
            val listOfProperties = listOf<Pair<String, String>>(
                Pair("page_type", ZapFeedType.PROFILE.feedType),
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

                zapEventTrackerHelper?.trackAddZapReaction(
                    data,
                    getFeedType().feedType,
                    position,
                    reaction.tag,
                    xPosition,
                    chainLength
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
            selectedZapId = data._id
            homeZapSharedViewModel.getAllReactionsOnZap(data._id)
            zapEventTrackerHelper?.trackClickViewZapReaction(
                data,
                getFeedType().feedType,
                position,
                xPosition,
                chainLength
            )
        }
    }

    private val onTagClickListener = object : OnItemClickListener<TaggingStickerSprites> {
        override fun onItemClick(view: View?, position: Int, data: TaggingStickerSprites) {
            Log.d("SPRITEEE", data.options.metadata.toString())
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

    private val zapBackClickListener = object : OnZapClickListener<ZapDetails> {
        override fun onItemClick(
            view: View?,
            position: Int,
            data: ZapDetails,
            xPosition: Int,
            chainLength: Int
        ) {
            val userUpdatedZap = ZapBackDetails()
//            userUpdatedZap.parentZapId = data
//            userUpdatedZap.clubId = data.clubId
//            userUpdatedZap.type = ZapType.ZAPBACK.type
//            userUpdatedZap.userUsername = Prefs.getString(USER_NAME)
//            userUpdatedZap.userId = Prefs.getString(USER_ID)
//            (rvZaps.adapter as ZapListAdapter).addNewZap(userUpdatedZap)
//            rvZaps.scrollToPosition(0)

            zapEventTrackerHelper?.trackAddZapBack(
                data,
                getFeedType().feedType,
                position,
                xPosition,
                chainLength
            )
            selectedZapId = data._id
            launchZapMediaCreator(
                data.userUsername,
                data.userProfilePic,
                null,
                null
            )


            // get upload Urls
            // after getting uploadUrls upload Images on them
            // after that create PostZapBackRequest and call method in view model.
        }
    }


    private fun wireObserver() {
        allZapListViewMode.allZapList.observe(viewLifecycleOwner) {
            when (it) {
                is Success<LiveEvent<ZapListForProfileResponse>> -> {
                    isLoadingMoreZaps = false
                    val data = it.data.getContentIfNotHandled()?.data
                    val zaps = data?.zapChains
                    val lastFetchedZapsToken = data?.nextToken
                    zaps?.toMutableList()?.let {
                        zapListAdapter?.setFreshZapList(it)
                        binding.rvZaps.setZapList(it)
                        allZapListViewMode.setLastFetchedZapToken(lastFetchedZapsToken)
                        if (zapListAdapter?.itemCount == 0) {
                            if (clubDetails?.owner == false) {
                                binding.iconImage.setImageResource(R.drawable.no_zap_to_see)
                                binding.textTitle.text = getString(R.string.title_nothing_to_see)
                                binding.textDesc.text = getString(R.string.zap_invite_friends)
                            }
                            binding.emptyZaps.visibility = View.VISIBLE
                        } else {
                            binding.emptyZaps.visibility = View.GONE
                        }
                    }
                    stopLoadingEffectWithShimmer()
                }
                else -> {
                    showLoadingEffectWithShimmer()
                }
            }
        }

        allZapListViewMode.nextPageZapList.observe(viewLifecycleOwner) {
            when (it) {
                is Success<LiveEvent<ZapListForProfileResponse>> -> {
                    it.data.getContentIfNotHandled()?.let {
                        isLoadingMoreZaps = false
                        val list = mutableListOf<ZapFeedChainItem>()
                        if (it.data.zapChains.isNullOrEmpty().not()) {
                            it.data.zapChains.forEach { item ->
                                list.add(item)
                            }
                            zapListAdapter?.addNextPageZapList(it.data.zapChains)
                        }
                        allZapListViewMode.setLastFetchedZapToken(it.data.nextToken)
                    }
                }

                else -> {}
            }
        }
        clubDetailsViewModel.clubDetails.observe(viewLifecycleOwner, clubDetailsObserver)
        allZapListViewMode.deleteZapResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<ResponseBody> -> {
                    clubDetails?._id?.let {
                        allZapListViewMode.getAllZapList(
                            it,
                            allZapListViewMode.getLastFetchedZapToken()
                        )
                    }
                }

                else -> {}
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

    private fun openProfile(profileId: String, zapId: String) {
        findNavController().navigate(
            R.id.clubDetailsFragment, bundleOf(
                "clubId" to profileId,
                "referrerPageType" to getFeedType().feedType, "referrerZapId" to zapId
            )
        )
    }


    private val clubDetailsObserver =
        Observer<StatefulResult<LiveEvent<ClubDetailsResponse>>> { state ->
            when (state) {
                is Success<LiveEvent<ClubDetailsResponse>> -> {
                    clubDetails = state.data.peekContent().data
                    if (clubDetails?.myFollowState == FollowState.FOLLOWING.state || clubDetails?.private == false) {
                        allZapListViewMode.getAllZapList(
                            clubDetails?._id ?: "",
                            null
                        )
                        binding.rvZaps.visibility = View.VISIBLE
                    } else {
                        binding.iconImage.setImageResource(R.drawable.knocking_door)
                        binding.textTitle.text = getString(R.string.this_is_private_profile)
                        binding.textDesc.text = getString(R.string.follow_to_see_zapping)
                        binding.emptyZaps.visibility = View.VISIBLE
                        binding.rvZaps.visibility = View.GONE
                    }
                    setupUI()
                    stopLoadingEffectWithShimmer()

                }
                is Loading -> {
                    showLoadingEffectWithShimmer()

                }
                is Failed -> {
                    showLoadingEffectWithShimmer()

                }

                else -> {}
            }
        }


    private fun getFeedType(): ZapFeedType {
        return PROFILE
    }

    override fun onPause() {
        super.onPause()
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

    fun launchZapCreation() {
        ZapEventTrackerHelper(context).trackCreateNewZap(getFeedType().feedType)
        launchZapMediaCreator(null, null)
    }

    private fun showLoadingEffectWithShimmer() {
//        if (zapListAdapter?.zapList?.size == 0) {
        binding.shimmerLayout.visibility = View.VISIBLE
        binding.shimmerLayout.startShimmer()
//        }
    }

    private fun stopLoadingEffectWithShimmer() {
        binding.shimmerLayout?.stopShimmer()
        binding.shimmerLayout?.visibility = View.GONE
    }


    companion object {
        final val CLUB_ID = "club_id"

        @JvmStatic
        fun newInstance(clubId: String) =
            AllZapListFragment().apply {
                arguments = Bundle().apply {
                    putString(CLUB_ID, clubId)
                }
            }

        const val TAG = "AllZapListFragment"
    }
}