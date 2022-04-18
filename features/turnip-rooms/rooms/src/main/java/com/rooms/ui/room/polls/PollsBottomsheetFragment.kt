package com.rooms.ui.room.polls

import android.graphics.Rect
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.MutableLiveData
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.firebaseDatabase.data.PollInfoData
import com.rooms.ui.room.container.RoomDetailsContainerFragmentDirections
import kotlinx.android.synthetic.main.bottomsheet_polls.*
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.RecyclerView
import com.example.rooms_ui.R
import gg.turnip.streamer.utils.RandomUtils.dpToPx


class PollsBottomsheetFragment(private val liveData: MutableLiveData<MutableList<PollInfoData>>, private val isAdmin : Boolean) : BottomSheetDialogFragment() {

    private var mPollsAdapter : PollsAdapter? = null
    val viewModel : PollBottomsheetViewModel by viewModels()

    private var scrollToUnVoted = true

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

        mPollsAdapter = PollsAdapter(requireContext(), mutableListOf(), isAdmin,
            object : PollSelectionListener {
                override fun onOptionSelection(pollId: String, optionId: String) {
                    viewModel.submitPollResponse(requireContext(),pollId,optionId)
                }

                override fun deletePoll(pollId: String) {
                    viewModel.deletePoll(requireContext(),pollId)
                }

                override fun endPoll(pollId: String) {
                    viewModel.endPoll(requireContext(),pollId)
                }

                override fun seeResponses(pollId: String) {
                    launchPollResponseFragment(pollId)
                }
            })

        polls_view.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        
        polls_view.addItemDecoration(SpacesItemDecoration(dpToPx(16f,requireContext())))

        polls_view.adapter = mPollsAdapter

        liveData.observe(viewLifecycleOwner, {
            if (it.isNullOrEmpty().not()) {
                populatePolls(it)
            } else {
                dismiss()
            }
        })

        minimize.setOnClickListener {
            dismiss()
        }

    }

    private fun launchPollResponseFragment(pollId: String) {
        findNavController().navigate(RoomDetailsContainerFragmentDirections.actionRoomDetailsContainerFragmentToPollsResponseFragment(pollId,isAdmin))
    }

    private fun populatePolls(mutableList: MutableList<PollInfoData>) {
        poll_count_text.text = getString(R.string.x_active_polls,mutableList.size.toString())
        mutableList.sortByDescending { it._id }
        mPollsAdapter?.updateItems(mutableList)

            if (scrollToUnVoted) {
                val index = mutableList.indexOfFirst { it.userResponse.option == "" }
                if (index > -1 && index < mutableList.size) {
                    polls_view.smoothScrollToPosition(index)
                    scrollToUnVoted = false
            }
        }

    }

    companion object {
        fun newInstance(liveData: MutableLiveData<MutableList<PollInfoData>>, isAdmin : Boolean): PollsBottomsheetFragment {
            return PollsBottomsheetFragment(liveData, isAdmin)
        }
        const val TAG = "PollsBottomsheetFragment"
    }

}

class SpacesItemDecoration(val space: Int) : RecyclerView.ItemDecoration() {

    override fun getItemOffsets(
        outRect: Rect,
        view: View,
        parent: RecyclerView,
        state: RecyclerView.State
    ) {

        //outRect.left = space
        outRect.right = space
        //outRect.bottom = space

        // Add top margin only for the first item to avoid double space between items
        if (parent.getChildAdapterPosition(view) == 0) {
            outRect.left = space
        }
    }

}
