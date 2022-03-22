package com.rooms.ui.room.polls

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.MutableLiveData
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.firebaseDatabase.data.PollInfoData
import kotlinx.android.synthetic.main.bottomsheet_polls.*

class PollsBottomsheetFragment(private val liveData: MutableLiveData<MutableList<PollInfoData>>) : BottomSheetDialogFragment() {

    private var mPollsAdapter : PollsAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, gg.turnip.streamer.R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_polls,container,false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initView()
    }

    private fun initView() {
        mPollsAdapter = PollsAdapter(requireContext(), mutableListOf(),
            object : PollSelectionListener {
                override fun onOptionSelection(pollId: String, optionId: String) {
                    
                }
            })

        polls_view.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        polls_view.adapter = mPollsAdapter

        liveData.observe(viewLifecycleOwner, {
            it?.let {
                populatePolls(it)
            }
        })

        minimize.setOnClickListener {
            dismiss()
        }

    }

    private fun populatePolls(mutableList: MutableList<PollInfoData>) {
        poll_count_text.text = getString(R.string.x_active_polls,mutableList.size.toString())
        mPollsAdapter?.updateItems(mutableList)
    }

    companion object {
        fun newInstance(liveData: MutableLiveData<MutableList<PollInfoData>>): PollsBottomsheetFragment {
            return PollsBottomsheetFragment(liveData)
        }
    }
}