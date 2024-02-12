package com.rooms.ui.zap.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rooms_ui.R
import com.rooms.database.TurnipRoomDatabaseClient
import com.rooms.network.data.zap.AllZapInDepthOfZapResponse
import com.rooms.network.data.zap.BaseFeedObject
import com.rooms.network.data.zap.ZapDetails
import com.rooms.network.data.zap.ZapHeaderDetails
import com.rooms.ui.navcontainer.ZapContainerFragment
import com.rooms.ui.zap.BaseZapFragment
import com.rooms.ui.zap.adapter.OnItemClickListener
import com.rooms.ui.zap.adapter.OnZapClickListener
import com.rooms.ui.zap.adapter.PreCachingLayoutManager
import com.rooms.ui.zap.adapter.ZapListAdapter
import com.rooms.ui.zap.adapter.ZapListAdapter.Companion.getDummyFeedItem
import com.rooms.ui.zap.adapter.ZapType
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.streamer.network.remote.Success
import kotlinx.android.synthetic.main.fragment_home_all_zap_list_in_depth_of_zap.exit
import kotlinx.android.synthetic.main.fragment_home_all_zap_list_in_depth_of_zap.rvZaps
import kotlinx.coroutines.launch

class HomeAllZapListInDepthOfZapFragment : BaseZapFragment() {

    private var selectedZap: ZapDetails? = null

    private val allZapListInDepthOfZapViewModel: HomeAllZapInDepthOfZapViewModel by viewModels({ requireParentFragment() })
    private val arguments: HomeAllZapListInDepthOfZapFragmentArgs by navArgs()

    private val binding : FragmentRoomFilesListBindings by viewBinding(FragmentRoomFilesListBindings::bind)


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(
            R.layout.fragment_home_all_zap_list_in_depth_of_zap,
            container,
            false
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
//        allZapListInDepthOfZapViewModel.getAllZapInDepthOf(arguments.zapId)
        initAdapter()
        wireObserver()
        wireListener()
    }

    private fun initAdapter() {
        lifecycleScope.launch {
            rvZaps.layoutManager =
                PreCachingLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
            val list = TurnipRoomDatabaseClient.instance.zapReactionsDao().getAll()
            val adapter = ZapListAdapter(mutableListOf(),list,ZapContainerFragment.Companion.ZapFeedType.ZAP_DETAILS.feedType)
            rvZaps.adapter = adapter
            adapter.setOnZapBackClickListener(zapBackClickListener)
            adapter.setViewZapBackClickListener(viewOriginalZapClickListener)
            adapter.setShareZapOptionClickListener(viewZapOptionsClickListener)
            adapter.setOnZapDepthClickListener(viewZapDepthClickListener)
            adapter.setCTAActionClickListener(zapCTAActionClickListener)
        }

    }

    private fun wireListener() {
        exit.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    override fun onZapUploaded(postedZap: ZapDetails) {
        findNavController().navigate(
            HomeAllZapListInDepthOfZapFragmentDirections.actionHomeAllZapListInDepthOfZapFragmentToHomeAllZapBackListFragment(
                selectedZap?._id!!
            )
        )
    }

    private fun wireObserver() {
        allZapListInDepthOfZapViewModel.zapDepthResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<AllZapInDepthOfZapResponse> -> {
                    /* clubDetails?._id?.let { */
                    val allZapBackList = mutableListOf<BaseFeedObject>();
                    if (it.data.data.zaps.zap != null) {
                    val zapBackDetails = it.data.data.zaps.zap
                        allZapBackList.add(getDummyFeedItem().apply { type = ZapType.ORIGINAL.type })
                    }

                    val zapHeaderDetails = ZapHeaderDetails()
                    zapHeaderDetails.headerTitle =  "showing zap tree"
                    zapHeaderDetails.type = ZapType.HEADER.type
                    allZapBackList.add(zapHeaderDetails)

                    if (it.data.data.zaps.parents.isNullOrEmpty().not()) {
                        it.data.data.zaps.parents?.forEach {
                            allZapBackList.add(getDummyFeedItem().apply { type = ZapType.ORIGINAL.type })
                        }
                    }
                    //TODO
                    //(rvZaps.adapter as ZapListAdapter).setFreshZapList(allZapBackList)
                    rvZaps.smoothScrollBy(0,1)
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
            selectedZap = data
            launchZapMediaCreator(
                data.userUsername,
                data.userProfilePic
            )
        }

    }


    private val viewZapDepthClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
            findNavController().navigate(
                HomeAllZapListInDepthOfZapFragmentDirections.actionHomeAllZapListInDepthOfZapFragmentSelf(
                    data._id,
                    AuthPrefsUtil.getPrimaryClubId()
                )
            )
        }
    }

    val viewOriginalZapClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
            findNavController().navigate(
                HomeAllZapListInDepthOfZapFragmentDirections.actionHomeAllZapListInDepthOfZapFragmentToHomeAllZapBackListFragment(
                    data._id
                )
            )

        }

    }
    private val viewZapOptionsClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
        }
    }


    companion object {
        @JvmStatic
        fun newInstance() =
            HomeAllZapListInDepthOfZapFragment()
    }
}