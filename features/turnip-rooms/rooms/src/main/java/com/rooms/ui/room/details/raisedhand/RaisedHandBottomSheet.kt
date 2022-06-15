package com.rooms.ui.room.details.raisedhand

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.network.data.roomdetails.RoomMemberInfo
import com.rooms.util.HAND_RAISED_MAX_COUNT
import com.rooms.util.RoomRemoteConfigHelper
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi

class RaisedHandBottomSheet(private val channelKey : String,
    private val itemClickListener: RaisedHandAdapter.ItemClickListener?
    ) : BottomSheetDialogFragment() {

    constructor():this("",null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, gg.turnip.streamer.R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_raised_hands,container,false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        fetchMembersWithRaisedHand()
    }

    private fun fetchMembersWithRaisedHand() {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)?.getRaisedHandMembers(channelKey,
            RoomRemoteConfigHelper.getDouble(HAND_RAISED_MAX_COUNT)?.toInt() ?: 500) {
            if (it.isSuccessful) {
                val members = mutableListOf<RoomMemberInfo>()
                it.result?.let {
                    it.children.forEach { item ->
                        item.getValue(RoomMemberInfo::class.java)?.let { info ->
                            if (info.handRaised == true) {
                                members.add(info)
                            }
                        }
                    }
                }
                view?.let { fragmentView -> onMembersFetched(fragmentView,members) }
            }
        }
    }

    private fun onMembersFetched(view: View, members: MutableList<RoomMemberInfo>) {
        val adapter = RaisedHandAdapter(requireContext(), members, itemClickListener)
        val recyclerView = view.findViewById<RecyclerView>(R.id.raised_hand_members)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
        view.findViewById<TextView>(R.id.text).text =
            getString(R.string.raised_hand_count, members.size.toString())
    }

    companion object {
        fun newInstance( channelKey : String,
                        itemClickListener: RaisedHandAdapter.ItemClickListener): RaisedHandBottomSheet {
            return RaisedHandBottomSheet(channelKey,itemClickListener)
        }
    }
}