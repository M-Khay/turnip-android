package com.rooms.ui.zap.college

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rooms_ui.R
import com.google.android.material.appbar.AppBarLayout
import com.rooms.database.TurnipRoomDatabaseClient
import com.rooms.network.data.zap.ZapListForProfileResponse
import com.rooms.ui.navcontainer.ZapContainerFragment
import com.rooms.ui.zap.AllZapListFragmentViewModel
import com.rooms.ui.zap.AppBarStateChangeListener
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.rooms.ui.zap.adapter.PreCachingLayoutManager
import com.rooms.ui.zap.adapter.ZapListAdapter
import com.rooms.ui.zap.adapter.ZapType
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.LiveEvent
import gg.turnip.streamer.utils.Log
import kotlinx.android.synthetic.main.fragment_college_page.*
import kotlinx.android.synthetic.main.fragment_college_page.rvZaps
import kotlinx.android.synthetic.main.fragment_zap.*
import kotlinx.coroutines.launch


class CollegePageFragment : Fragment() {

    var zapListAdapter: ZapListAdapter? = null
    private var rvZapLayoutManager: PreCachingLayoutManager? = null
    val allZapListViewMode: AllZapListFragmentViewModel by viewModels({ requireActivity() })

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_college_page, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        appbar_layout.addOnOffsetChangedListener(object : AppBarStateChangeListener(){
            override fun onStateChanged(appBarLayout: AppBarLayout?, state: State?) {
                Log.d("CollapsingToolbarState", "${state?.name}")
                when(state) {
                    State.COLLAPSED -> {
                        expandedStateContainer.visibility= View.INVISIBLE
//                        member1.visibility = View.GONE
//                        member2.visibility = View.GONE
//                        member3.visibility = View.GONE
                    }
                    State.EXPANDED -> {
                        expandedStateContainer.visibility= View.VISIBLE

//                        member1.visibility = View.VISIBLE
//                        member2.visibility = View.VISIBLE
//                        member3.visibility = View.VISIBLE
                    }
                    State.IDLE -> { /* Do something */ }
                }
            }



        })

        setUpAdapter()
        wireObserver()
        rvZaps.recycledViewPool.setMaxRecycledViews(ZapType.ZAPBACK.value, 0)
        rvZaps.recycledViewPool.setMaxRecycledViews(ZapType.ORIGINAL.value, 0)

        allZapListViewMode.getAllZapList(
            "60feb1b492b2a40013fc93a1",
            null
        )
    }

    private fun wireObserver(){
        allZapListViewMode.allZapList.observe(viewLifecycleOwner) {
            when (it) {
                is Success<LiveEvent<ZapListForProfileResponse>> -> {
                    val data = it.data.getContentIfNotHandled()?.data
                    val zaps = data?.zapChains
                    val lastFetchedZapsToken = data?.nextToken
                    zaps?.toMutableList()?.let {
                        zapListAdapter?.setFreshZapList(it)
                        rvZaps.setZapList(it)
                        allZapListViewMode.setLastFetchedZapToken(lastFetchedZapsToken)

                    }
                }
                else -> {
                }
            }
        }

    }
    private fun setUpAdapter() {
        lifecycleScope.launch {
            rvZapLayoutManager =
                PreCachingLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
            rvZaps.layoutManager = rvZapLayoutManager
            val list = TurnipRoomDatabaseClient.instance.zapReactionsDao().getAll()
            zapListAdapter = ZapListAdapter(
                mutableListOf(),
                list,
                ZapContainerFragment.Companion.ZapFeedType.PROFILE.feedType
            )
            rvZaps.adapter = zapListAdapter
//            zapListAdapter?.setOnZapBackClickListener(zapBackClickListener)
//            zapListAdapter?.setViewOriginalZapListener(viewOriginalZapClickListener)
//            zapListAdapter?.setViewZapBackClickListener(viewOriginalZapClickListener)
//            zapListAdapter?.setOnZapOptionsClickListener(viewZapOptionsClickListener)
//            zapListAdapter?.setOnZapReactionClickListener(zapReactionClickListener)
//            zapListAdapter?.setOnZapReactionCountzClickListener(zapReactionCountClickListener)
//            zapListAdapter?.setOnTagClickListener(onTagClickListener)
//            zapListAdapter?.setOnLinkClickListener(onLinkClickListener)
//            zapListAdapter?.setOpenProfileClickListener(openProfileClickListener)
//            zapListAdapter?.setZapPageChangeListener(zapPageChangeListener)
//            zapListAdapter?.setCTAActionClickListener(zapCTAActionClickListener)


        }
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