package com.rooms.ui.room.polls.response

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.network.data.poll.PollUserData

class PollResponseBottomsheet(
    private val audienceList: List<PollUserData>,
    private val title : String
) : BottomSheetDialogFragment() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, gg.turnip.streamer.R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_poll_responses,container,false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = PollResponseAdapter(requireContext(), audienceList)
        val recyclerView = view.findViewById<RecyclerView>(R.id.response_members)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
        view.findViewById<TextView>(R.id.text).text = title
        view.findViewById<TextView>(R.id.vote_count).text = getString(R.string.x_votes,audienceList.size.toString())
    }

    companion object {
        fun newInstance(audienceList: List<PollUserData>, title : String): PollResponseBottomsheet {
            return PollResponseBottomsheet(audienceList,title)
        }
    }
}