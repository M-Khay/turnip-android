package com.rooms.ui.club.zap

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rooms_ui.R
import com.rooms.network.data.zap2.ZapDetails
import com.rooms.network.data.zap.ZapListForClubResponse
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.club.zap.adapter.ZapListAdapter
import gg.turnip.streamer.network.remote.Success
import kotlinx.android.synthetic.main.fragment_zap.*

class AllZapListFragment : BaseNavFragment() {

    val allZapListViewMode: AllZapListFragmentViewModel by viewModels({ requireParentFragment() })
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_zap, container, false)

    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        rvZaps.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        val adapter = ZapListAdapter()
        rvZaps.adapter = adapter
        wireObserver()
        allZapListViewMode.getAllZapList("62b0469c77e3c90006d05b12")


    }

    private fun wireObserver() {
        allZapListViewMode.allZapList.observe(viewLifecycleOwner) {
            when (it) {
                is Success<ZapListForClubResponse> -> {
//                    it.data.data.zaps.forEach {
////                        val allZaps = mutableListOf<ZapDetails>()
////                        Log.d("Zapss", it.toString())
////                        if(it.type.equals("zapBack")){
////                            val zapBackDetails : ZapBackDetails = it
//////                            Log.d("Zapss", zapBackDetails.toString())
////                        }else{
//////                            val originalZapDetails = it as com.rooms.network.data.zap2.OriginalZapDetails
//////                            Log.d("Zapss", originalZapDetails.toString())
////                        }
//
//                    }
                        (rvZaps.adapter as ZapListAdapter).setZapList(it.data.data.zaps)
                }
            }
        }
    }

    companion object {
        @JvmStatic
        fun newInstance() =
            AllZapListFragment().apply {
            }
    }
}