package com.rooms.ui.zap.home

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rooms_ui.R
import com.rooms.database.TurnipRoomDatabaseClient
import com.rooms.database.zapReaction.ZapReactionItem
import com.rooms.network.data.zap.*
import com.rooms.network.data.zap.reaction.ZapReactionResponse
import com.rooms.ui.zap.BaseZapFragment
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.rooms.ui.zap.adapter.*
import com.rooms.ui.zap.reactions.ViewAllZapReactionAdapter
import com.rooms.ui.zap.reactions.ViewAllZapReactionsBottomsheet
import com.rooms.ui.zap.zapBack.AllZapBackListViewModel
import gg.turnip.streamer.network.remote.Success
import kotlinx.android.synthetic.main.fragment_all_zap_back_list.*
import kotlinx.coroutines.launch
import okhttp3.ResponseBody

class HomeAllZapBackListFragment : BaseZapFragment() {

    val allZapBackListViewModel: AllZapBackListViewModel by viewModels()
    private var zapEventTrackerHelper: ZapEventTrackerHelper? = null

    val arguments: HomeAllZapBackListFragmentArgs by navArgs()

    var adapter: ZapListAdapter? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_home_all_zap_back_list, container, false)
    }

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

            rvZaps.layoutManager =
                PreCachingLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
            val list = TurnipRoomDatabaseClient.instance.zapReactionsDao().getAll()
            adapter = ZapListAdapter(mutableListOf(), list)
            rvZaps.adapter = adapter
            adapter?.setOnZapBackClickListener(zapBackClickListener)
            adapter?.setViewZapBackClickListener(viewOriginalZapClickListener)
            adapter?.setOnZapOptionsClickListener(viewZapOptionsClickListener)
            adapter?.setOnZapDepthClickListener(viewZapDepthClickListener)
            adapter?.setOnZapReactionClickListener(zapReactionClickListener)
            adapter?.setOnZapReactionCountzClickListener(zapReactionCountClickListener)
            adapter?.setOpenProfileClickListener(openProfileClickListener)
        }

    }

    private fun wireClickListener() {
        exit.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                findNavController().popBackStack()
                //while (findNavController().currentDestination?.id != R.id.homeAllZapListFragment && findNavController().currentDestination?.id != R.id.inAppNotificationsFragment)
            }
        })

    }

    override fun onZapUploaded(postedZap: ZapDetails) {
        findNavController().navigate(
            HomeAllZapBackListFragmentDirections.actionHomeAllZapBackListFragmentSelf3(
                postedZap._id
            )
        )
    }

    override fun reloadFeedOnReaction(reactions: MutableList<ZapReactionItem>) {
        adapter?.updateReactionList(reactions)
        Log.d(HomeAllZapListFragment.TAG, "reloadFeedOnReaction: ")
    }

    private fun wireObserver() {
        allZapBackListViewModel.allZapBackList.observe(viewLifecycleOwner) { it ->
            when (it) {
                is Success<AllZapBackListResponse> -> {
                    val allZapBackList = mutableListOf<ZapDetails>()
                    if (it.data.data.zaps.parentZap is ParentZapDetails) {
                        allZapBackList.add(it.data.data.zaps.parentZap)
                    } else {
                        val zapBackDetails = it.data.data.zaps.parentZap as ZapBackDetails
                        if (zapBackDetails.parentZapDetails != null) {
                            val grandParentZap = zapBackDetails.parentZapDetails
                            grandParentZap?.type = ZapType.GRAND_PARENT.type
                            grandParentZap?.let {
                                allZapBackList.add(grandParentZap)
                            }
                        }
                        var originalZapDetails =
                            ParentZapDetails()
                        originalZapDetails.copyZapBackDetailsIntoParentZapDetails(zapBackDetails)
                        allZapBackList.add(originalZapDetails)
                    }

                    val zapHeaderDetails = ZapHeaderDetails()
                    zapHeaderDetails.headerTitle = "Showing All ${it.data.data.zaps.zaps.size} Zaps"
                    zapHeaderDetails.type = ZapType.HEADER.type
                    allZapBackList.add(zapHeaderDetails)

                    it.data.data.zaps.zaps.forEach {
                        var originalZapDetails =
                            ParentZapDetails()
                        originalZapDetails.copyZapDetailsIntoParentZapDetails(it)

                        allZapBackList.add(originalZapDetails)
                    }
                    rvZaps.adapter?.let {
                        (rvZaps.adapter as ZapListAdapter).setFreshZapList(
                            allZapBackList,
                            forceRefresh
                        )
                    }
                    forceRefresh = false
                    rvZaps.smoothScrollBy(0, 5)
                }
            }
        }
        allZapBackListViewModel.deleteZapResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<ResponseBody> -> {
                    forceRefresh = true
                    allZapBackListViewModel.getAllZapBackForZap(arguments.zapId)
                }
            }
        }
        homeZapSharedViewModel.zapReactionResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<ZapReactionResponse> -> {
                    rvZaps.adapter?.let { adapter ->

                        (rvZaps.adapter as ZapListAdapter).updateReactionOnZap(it.data.data)
                    }
                }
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
                "zap_page",
                position,
                xPosition,
                chainLength
            )
            selectedZapId = data._id
            launchZapMediaCreator()
        }

    }

    val viewOriginalZapClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
            // only navigate when user is clicking on some zap other then current zap whose zap back list is already showing.
            if (arguments.zapId != data._id) {
                zapEventTrackerHelper?.trackClickZap(data, "zap_page", position)
                findNavController().navigate(
                    HomeAllZapBackListFragmentDirections.actionHomeAllZapBackListFragmentSelf3(
                        data._id
                    )
                )
            }

        }
    }

    private val viewZapDepthClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
            findNavController().navigate(
                HomeAllZapBackListFragmentDirections.actionHomeAllZapBackListFragmentToHomeAllZapListInDepthOfZapFragment(
                    data._id,
                    data.profileId
                )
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
                    "zap_page",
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
            zapEventTrackerHelper?.trackClickViewZapReaction(
                data,
                "zap_page",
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

    private val viewZapOptionsClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
            allZapBackListViewModel.deleteZap(data._id)
        }
    }

    private val openProfileClickListener = object : OnItemClickListener<String> {
        override fun onItemClick(view: View?, position: Int, data: String) {
            openProfile(data)
        }
    }

    private fun openProfile(data: String) {
        findNavController().navigate(R.id.clubDetailsFragment, bundleOf("clubId" to data))
    }


    companion object {

        @JvmStatic
        fun newInstance() =
            HomeAllZapBackListFragment()

        const val TAG = "HomeAllZapBackList"
    }


}