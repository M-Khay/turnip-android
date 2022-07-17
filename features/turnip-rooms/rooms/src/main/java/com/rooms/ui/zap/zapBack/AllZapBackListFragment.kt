package com.rooms.ui.zap.zapBack

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rooms_ui.R
import com.rooms.network.data.zap.AllZapBackListResponse
import com.rooms.network.data.zap2.ParentZapDetails
import com.rooms.network.data.zap2.ZapBackDetails
import com.rooms.network.data.zap2.ZapDetails
import com.rooms.network.data.zap2.ZapHeaderDetails
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.zap.adapter.OnZapItemClickListener
import com.rooms.ui.zap.adapter.ZapListAdapter
import com.rooms.ui.zap.adapter.ZapType
import gg.turnip.streamer.network.remote.Success
import kotlinx.android.synthetic.main.fragment_all_zap_back_list.*

class AllZapBackListFragment : BaseNavFragment() {

    val allZapBackListViewModel: AllZapBackListViewModel by viewModels({ requireParentFragment() })
    val arguments: AllZapBackListFragmentArgs by navArgs()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_all_zap_back_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        rvZaps.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        val adapter = ZapListAdapter()
        rvZaps.adapter = adapter
        adapter.setOnZapBackClickListener(zapBackClickListener)
        adapter.viewOriginalZapListener(viewOriginalZapClickListener)
        wireObserver()
        wireClickListener()
        val zapBackId = arguments.zapId
        allZapBackListViewModel.getAllZapBackForZap(zapBackId)
    }

    private fun wireClickListener() {
        exit.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun wireObserver() {
        allZapBackListViewModel.allZapBackList.observe(viewLifecycleOwner) {
            when (it) {
                is Success<AllZapBackListResponse> -> {
                    val allZapBackList = mutableListOf<ZapDetails>()
                    Log.d("Zapss", it.data.data.toString())
                    if (it.data.data.zaps.parentZap is ParentZapDetails) {
                        allZapBackList.add(it.data.data.zaps.parentZap)
                    } else {
                        val zapBackDetails = it.data.data.zaps.parentZap as ZapBackDetails
                        val grandParentZap = zapBackDetails.parentZapId
                        grandParentZap.type = ZapType.GRAND_PARENT.type
                        allZapBackList.add(grandParentZap)
                        val originalZapDetails =
                            ParentZapDetails()
                        originalZapDetails._id = zapBackDetails._id
                        originalZapDetails.deleted = zapBackDetails.deleted
                        originalZapDetails.contentType = zapBackDetails.contentType
                        originalZapDetails.clubId = zapBackDetails.clubId
                        originalZapDetails.imageUrl = zapBackDetails.imageUrl
                        originalZapDetails.imageThumbnailUrl = zapBackDetails.imageThumbnailUrl
                        originalZapDetails.type = ZapType.ORIGINAL.type
                        originalZapDetails.userProfilePic = zapBackDetails.userProfilePic
                        originalZapDetails.userUsername = zapBackDetails.userUsername
                        originalZapDetails.userId = zapBackDetails.userId
                        originalZapDetails.timestamp = zapBackDetails.timestamp
                        allZapBackList.add(originalZapDetails)
                    }
                    val zapHeaderDetails = ZapHeaderDetails()
                    zapHeaderDetails.headerTitle = "All 2 Zaps"
                    zapHeaderDetails.type = ZapType.HEADER.type
                    allZapBackList.add(zapHeaderDetails)
                    it.data.data.zaps.zaps.forEach {
                        val originalZapDetails =
                            ParentZapDetails()
                        originalZapDetails._id = it._id
                        originalZapDetails.deleted = it.deleted
                        originalZapDetails.contentType = it.contentType
                        originalZapDetails.clubId = it.clubId
                        originalZapDetails.imageUrl = it.imageUrl
                        originalZapDetails.imageThumbnailUrl = it.imageThumbnailUrl
                        originalZapDetails.type = ZapType.ORIGINAL.type
                        originalZapDetails.userProfilePic = it.userProfilePic
                        originalZapDetails.userUsername = it.userUsername
                        originalZapDetails.userId = it.userId
                        originalZapDetails.timestamp = it.timestamp
                        allZapBackList.add(originalZapDetails)
                    }
                    (rvZaps.adapter as ZapListAdapter).setZapList(allZapBackList)
                }
            }
        }
    }

    val zapBackClickListener = object : OnZapItemClickListener<ZapDetails> {
        override fun onZapItemClick(view: View?, position: Int, data: ZapDetails) {
            // get upload Urls
            // after getting uploadUrls upload Images on them
            // after that create PostZapBackRequest and call method in view model.

        }

    }


    val viewOriginalZapClickListener = object : OnZapItemClickListener<ZapDetails> {
        override fun onZapItemClick(view: View?, position: Int, data: ZapDetails) {
            findNavController().navigate(
                AllZapBackListFragmentDirections.actionAllZapBackListFragmentSelf(
                    data._id
                )
            )
        }

    }

    companion object {
        @JvmStatic
        fun newInstance() = AllZapBackListFragment()
    }
}