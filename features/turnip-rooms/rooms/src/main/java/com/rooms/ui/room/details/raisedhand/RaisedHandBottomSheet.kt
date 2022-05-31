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

class RaisedHandBottomSheet(
    private val audienceList: MutableList<RoomMemberInfo>?,
    private val itemClickListener: RaisedHandAdapter.ItemClickListener?
    ) : BottomSheetDialogFragment() {

    constructor():this(null,null)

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

        val members = audienceList?.filter { it.handRaised == true }
        members?.let {
        val adapter = RaisedHandAdapter(requireContext(), members,itemClickListener)
        val recyclerView = view.findViewById<RecyclerView>(R.id.raised_hand_members)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
        }

        view.findViewById<TextView>(R.id.text).text = getString(R.string.raised_hand_count,members?.size.toString())
    }

    companion object {
        fun newInstance(audienceList: MutableList<RoomMemberInfo>,
                        itemClickListener: RaisedHandAdapter.ItemClickListener): RaisedHandBottomSheet {
            return RaisedHandBottomSheet(audienceList,itemClickListener)
        }
    }
}