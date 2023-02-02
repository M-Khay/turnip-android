package com.rooms.ui.zap

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rooms_ui.R
import com.rooms.database.TurnipRoomDatabaseClient
import com.rooms.database.zapReaction.ZapReactionItem
import com.rooms.network.data.clubdetail.ClubDetails
import com.rooms.network.data.clubdetail.ClubDetailsResponse
import com.rooms.network.data.zap.*
import com.rooms.network.data.zap.reaction.ZapReactionResponse
import com.rooms.ui.club.ClubDetailsViewModel
import com.rooms.ui.navcontainer.ZapContainerFragment
import com.rooms.ui.navcontainer.ZapContainerFragment.Companion.ZapFeedType.PROFILE
import com.rooms.ui.zap.adapter.*
import com.rooms.ui.zap.reactions.ViewAllZapReactionAdapter
import com.rooms.ui.zap.reactions.ViewAllZapReactionsBottomsheet
import com.rooms.util.enforceSingleScrollDirection
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.LiveEvent
import gg.turnip.streamer.utils.Log
import kotlinx.android.synthetic.main.fragment_zap.*
import kotlinx.coroutines.launch
import okhttp3.ResponseBody

open class AllZapListFragment : BaseZapFragment() {

    val allZapListViewMode: AllZapListFragmentViewModel by viewModels({ requireParentFragment() })
    private var zapEventTrackerHelper: ZapEventTrackerHelper? = null
    var itemTouchHelper: ItemTouchHelper? = null

    private val clubDetailsViewModel: ClubDetailsViewModel by viewModels(ownerProducer = { requireActivity() })

    private var clubDetails: ClubDetails? = null
    var firstVisibleInListview: Int = 0
    var zapListAdapter: ZapListAdapter? = null


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_zap, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setUpAdapter()
        wireObserver()
        wireListener()
        rvZaps.recycledViewPool.setMaxRecycledViews(ZapType.ZAPBACK.value, 0)
        rvZaps.recycledViewPool.setMaxRecycledViews(ZapType.ORIGINAL.value, 0)

        rvZaps.enforceSingleScrollDirection()

    }

    private fun setUpAdapter() {
        lifecycleScope.launch {
            zapEventTrackerHelper = ZapEventTrackerHelper(requireContext())
            rvZaps.layoutManager =
                PreCachingLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
            val list = TurnipRoomDatabaseClient.instance.zapReactionsDao().getAll()
            zapListAdapter = ZapListAdapter(mutableListOf(), list)
            rvZaps.adapter = zapListAdapter
            zapListAdapter?.setOnZapBackClickListener(zapBackClickListener)
            zapListAdapter?.setViewOriginalZapListener(viewOriginalZapClickListener)
            zapListAdapter?.setViewZapBackClickListener(viewOriginalZapClickListener)
            zapListAdapter?.setOnZapOptionsClickListener(viewZapOptionsClickListener)
            zapListAdapter?.setOnZapReactionClickListener(zapReactionClickListener)
            zapListAdapter?.setOnZapReactionCountzClickListener(zapReactionCountClickListener)
            zapListAdapter?.setOpenProfileClickListener(openProfileClickListener)
        }

    }

    private fun setupUI() {
        if (clubDetails?.userId == AuthPrefsUtil.getUserId()) {
            createZapFAB.visibility = View.VISIBLE
        } else {
            createZapFAB.visibility = View.GONE
        }
    }

    override fun onZapUploaded(postedZap: ZapDetails) {
        zapListAdapter?.onZapUploaded(postedZap)
        rvZaps.scrollToPosition(0)
        //allZapListViewMode.getAllZapList(clubDetails?._id ?: "")
    }

    private fun wireListener() {
        createZapFAB.setOnClickListener {
            zapEventTrackerHelper?.trackCreateNewZap()
            launchZapMediaCreator()
        }
    }

    private val viewOriginalZapClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
            zapEventTrackerHelper?.trackClickZap(data, getFeedType().toString(), position)

            findNavController().navigate(R.id.allZapBackListFragment, bundleOf("zapId" to data._id))
        }
    }

    private val viewZapOptionsClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
            allZapListViewMode.deleteZap(data._id)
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
                    getFeedType().toString(),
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
                getFeedType().toString(),
                position,
                xPosition,
                chainLength
            )
        }
    }

    private val openProfileClickListener = object : OnItemClickListener<String> {
        override fun onItemClick(view: View?, position: Int, data: String) {
            findNavController().navigate(R.id.clubDetailsFragment, bundleOf("clubId" to data))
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
                getFeedType().toString(),
                position,
                xPosition,
                chainLength
            )
            selectedZapId = data._id
            launchZapMediaCreator()


            // get upload Urls
            // after getting uploadUrls upload Images on them
            // after that create PostZapBackRequest and call method in view model.
        }
    }


    private fun wireObserver() {
        allZapListViewMode.allZapList.observe(viewLifecycleOwner) {
            when (it) {
                is Success<LiveEvent<ZapListForProfileResponse>> -> {
                    val zaps = it.data.getContentIfNotHandled()?.data?.zaps
                    zaps?.let {
                        val zapsList = mutableListOf<ZapDetails>()
                        zapsList.addAll(zaps)
                        zapEventTrackerHelper?.trackOpenProfileFeed(
                            createTimestamp,
                            clubDetails?._id ?: ""
                        )
                        rvZaps.adapter?.let {
                            (rvZaps.adapter as ZapListAdapter).setFreshZapList(zapsList)
                            rvZaps.setZapList(zapsList)
                        }
                    }
                }
            }
        }
        clubDetailsViewModel.clubDetails.observe(viewLifecycleOwner, clubDetailsObserver)
        allZapListViewMode.deleteZapResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<ResponseBody> -> {
                    clubDetails?._id?.let {
                        allZapListViewMode.getAllZapList(it)
                    }
                }
            }
        }

        homeZapSharedViewModel.zapReactionResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<ZapReactionResponse> -> {
                    (rvZaps.adapter as ZapListAdapter?)?.updateZap(it.data.data)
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
                    selectedZapId = null
                    homeZapSharedViewModel._allReactionsOnZapResponse.value = null
                }
            }
        }
    }

    private fun openProfile(profileId: String) {
        findNavController().navigate(R.id.clubDetailsFragment, bundleOf("clubId" to profileId))
    }


    private val clubDetailsObserver =
        Observer<StatefulResult<LiveEvent<ClubDetailsResponse>>> { state ->
            when (state) {
                is Success<LiveEvent<ClubDetailsResponse>> -> {
                    clubDetails = state.data.peekContent().data
                    allZapListViewMode.getAllZapList(clubDetails?._id ?: "")
                    setupUI()
                }
                is Loading -> {

                }
                is Failed -> {

                }
            }


        }


    private fun getFeedType(): ZapContainerFragment.Companion.ZapFeedType? {
        return PROFILE
    }

    override fun onDestroy() {
        super.onDestroy()
    }


    companion object {
        @JvmStatic
        fun newInstance() =
            AllZapListFragment().apply {
            }

        const val TAG = "AllZapListFragment"
    }
}