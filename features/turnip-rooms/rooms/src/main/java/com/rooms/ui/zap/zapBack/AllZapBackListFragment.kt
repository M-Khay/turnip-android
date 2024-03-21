package com.rooms.ui.zap.zapBack

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import by.kirich1409.viewbindingdelegate.viewBinding
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.FragmentHomeAllZapListBinding
import com.example.turnip_media_creator.data.ProfileSource
import com.rooms.database.TurnipRoomDatabaseClient
import com.rooms.database.zapReaction.ZapReactionItem
import com.rooms.network.data.zap.AllReactionsOnZapResponse
import com.rooms.network.data.zap.AllZapBackListResponse
import com.rooms.network.data.zap.BaseZapDetails
import com.rooms.network.data.zap.LinkStickerSprites
import com.rooms.network.data.zap.TaggingStickerSprites
import com.rooms.network.data.zap.UsersZapReaction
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
import com.rooms.ui.zap.adapter.PreCachingLayoutManager
import com.rooms.ui.zap.adapter.ZapListAdapter
import com.rooms.ui.zap.adapter.ZapListAdapter.Companion.getDummyFeedItem
import com.rooms.ui.zap.adapter.ZapType
import com.rooms.ui.zap.reactions.ViewAllZapReactionAdapter
import com.rooms.ui.zap.reactions.ViewAllZapReactionsBottomsheet
import com.rooms.ui.zap.share.ShareLinkBottomSheet
import com.rooms.util.Analytics
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.Log
import kotlinx.coroutines.launch
import net.rbague.screenshotcallback.ScreenshotObserver
import okhttp3.ResponseBody


@Deprecated("This class has been deprecated in support of using a common class HomeAllZapBackListFragment," +
        "which can be navigated to from profile page or friends feed")
class AllZapBackListFragment : BaseZapFragment(R.layout.fragment_home_all_zap_list) {

    val allZapBackListViewModel: AllZapBackListViewModel by viewModels({ requireParentFragment() })
    val arguments: AllZapBackListFragmentArgs by navArgs()
    private var zapEventTrackerHelper: ZapEventTrackerHelper? = null
    var adapter: ZapListAdapter? = null

    private val binding : FragmentHomeAllZapListBinding by viewBinding(FragmentHomeAllZapListBinding::bind)
    private var mObserver: ScreenshotObserver? = null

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
            binding.rvZaps.layoutManager =
                PreCachingLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
            val list = TurnipRoomDatabaseClient.instance.zapReactionsDao().getAll()
            adapter = ZapListAdapter(
                mutableListOf(),
                list,
                ZapFeedType.ZAP_DETAILS.feedType
            )
            binding.rvZaps.adapter = adapter
            adapter?.setOnZapBackClickListener(zapBackClickListener)
            adapter?.setViewOriginalZapListener(viewOriginalZapClickListener)
            adapter?.setViewZapBackClickListener(viewOriginalZapClickListener)
            adapter?.setShareZapOptionClickListener(shareZapOptionsClickListener)
            adapter?.setDeleteZapOptionClickListener(deleteZapOptionsClickListener)
            adapter?.setOnZapReactionClickListener(zapReactionClickListener)
            adapter?.setOnZapReactionCountzClickListener(zapReactionCountClickListener)
            adapter?.setOpenProfileClickListener(openProfileClickListener)
            adapter?.setOnTagClickListener(onTagClickListener)
            adapter?.setOnLinkClickListener(onLinkClickListener)
            adapter?.setCTAActionClickListener(zapCTAActionClickListener)

        }

    }

    private val openProfileClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
            if (data.anonymous != true) {
                findNavController().navigate(
                    R.id.clubDetailsFragment, bundleOf(
                        "clubId" to data,
                    )
                )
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
            Log.d("SPRITEEE", data.options.metadata.toString())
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

    private fun wireClickListener() {
        binding.root.findViewById<View>(R.id.exit).setOnClickListener {
            findNavController().popBackStack()
        }
    }

    override fun onZapUploaded(postedZap: ZapDetails) {
        findNavController().navigate(
            AllZapBackListFragmentDirections.actionAllZapBackListFragmentSelf(
                postedZap._id
            )
        )
    }

    private fun wireObserver() {
        allZapBackListViewModel.allZapBackList.observe(viewLifecycleOwner) {
            when (it) {
                is Success<AllZapBackListResponse> -> {

//                    if (it.data.data.zaps.parentZap is ParentZapDetails) {
//                        allZapBackList.add(it.data.data.zaps.parentZap)
//                    } else {
//                        val zapBackDetails = it.data.data.zaps.parentZap as ZapBackDetails
//                        if(zapBackDetails.parentZapDetails !=null) {
//                            val grandParentZap = zapBackDetails.parentZapDetails
//                            grandParentZap?.type = ZapType.GRAND_PARENT.type
//                            grandParentZap?.let {
//                                allZapBackList.add(grandParentZap)
//                            }
//                        }
//
//                        var originalZapDetails =
//                            ParentZapDetails()
//                        originalZapDetails.copyZapBackDetailsIntoParentZapDetails( zapBackDetails)
//                        allZapBackList.add(originalZapDetails)
//                    }

                    val allZapBackList = mutableListOf<ZapFeedChainItem>()

                    allZapBackList.addAll(it.data.data.rootZapChain)
                    if (it.data.data.subChains.isNotEmpty()) {
                        val zapHeaderDetails = ZapHeaderDetails().apply {
                            it.data.data.rootZapChain[0].zaps!!.firstOrNull { it.keyZap == true }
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
                ZapFeedType.ZAP_DETAILS.feedType,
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
                    AllZapBackListFragmentDirections.actionAllZapBackListFragmentSelf(
                        data._id
                    )
                )
            }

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
                    ZapFeedType.ZAP_DETAILS.feedType,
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
                ZapFeedType.ZAP_DETAILS.feedType,
                position,
                xPosition,
                chainLength
            )
        }
    }


    private val deleteZapOptionsClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
                ZapEventTrackerHelper(requireContext()).logDeleteZap(zap_id = data._id,page_type = ZapFeedType.ZAP_DETAILS.feedType,feed_rank = position,chain_position = 1,
                    chain_length = 1, reaction_count = data.reactions?.count?.toString() ?: "0",zapback_count = data.zapBackCount?.toString() ?: "0",
                    cta_text = data.ctaDetails?.text ?: "",timestamp =  null,subtext = data.subText, analytics = data.analytics)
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
                data.footerCaption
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
                Pair("page_type", ZapFeedType.ZAP_DETAILS.feedType),
                Pair("zap_id", data._id),
                Pair("share_type", shareLinkBottomSheet?.shareType?.value ?: "")
            )
            ZapEventTrackerHelper(requireContext()).trackClickEventWithCustomProperties(
                "click_share", listOfProperties
            )
        }
    }


    private fun openProfile(profileId: String) {
        findNavController().navigate(
            R.id.clubDetailsFragment, bundleOf(
                "clubId" to profileId,
                "referrerPageType" to ZapFeedType.ZAP_DETAILS.feedType,
                "referrerZapId" to arguments.zapId
            )
        )
    }

    private fun logFeedViewEvent() {
        pageViewTimeStamp = System.currentTimeMillis()
        ZapEventTrackerHelper(requireContext()).trackPageViewEvent(pageType = ZapFeedType.ZAP_DETAILS.feedType)
    }

    override fun onResume() {
        super.onResume()
        logFeedViewEvent()
        mObserver = object : ScreenshotObserver() {
            override fun onScreenshotTaken(path: String?) {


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
                zap_id = arguments.zapId,
                null
            )
        }
        mObserver?.stopListening()

    }


    private fun showLoadingEffectWithShimmer() {
        binding.shimmerLayout.startShimmer()
        binding.shimmerLayout.visibility = View.VISIBLE
        binding.root.findViewById<View>(R.id.exit).visibility = View.GONE

    }

    private fun stopLoadingEffectWithShimmer() {
        binding.shimmerLayout?.stopShimmer()
        binding.shimmerLayout?.visibility = View.GONE
        binding.root.findViewById<View>(R.id.exit).visibility = View.VISIBLE

    }

    companion object {
        @JvmStatic
        fun newInstance() = AllZapBackListFragment()
    }
}