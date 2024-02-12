package com.rooms.ui.room.polls

import android.app.Dialog
import android.graphics.Rect
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.viewModels
import androidx.lifecycle.MutableLiveData
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.firebaseDatabase.data.PollInfoData
import com.rooms.ui.room.container.RoomDetailsContainerFragmentDirections
import kotlinx.android.synthetic.main.bottomsheet_polls.*
import androidx.recyclerview.widget.RecyclerView
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.turnipstyle.UiUtil
import com.turnipstyle.UiUtil.dpToPx
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import kotlinx.android.synthetic.main.fragment_room_files_list.*
import kotlinx.android.synthetic.main.item_members_list_view.view.*
import kotlinx.android.synthetic.main.item_poll_view.view.*


class PollsBottomsheetFragment(private val liveData: MutableLiveData<MutableList<PollInfoData>>?, private val isAdmin : Boolean?) : BottomSheetDialogFragment() {

    constructor(): this(null,null)
    private var mPollsAdapter : PollsAdapter? = null
    val viewModel : PollBottomsheetViewModel by viewModels()

    private var scrollToUnVoted = true

    private val binding : FragmentRoomFilesListBindings by viewBinding(FragmentRoomFilesListBindings::bind)


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, gg.turnip.streamer.R.style.BottomSheetDialog)
        Log.d(TAG, "onCreate: ")
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_polls,container,false)
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        Log.d(TAG, "onCreateDialog: ")
        val dialog = super.onCreateDialog(savedInstanceState) as BottomSheetDialog
        dialog.setOnShowListener {
            val dialog = it as BottomSheetDialog
            dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)?.apply {
                val behavior = BottomSheetBehavior.from(this)
                behavior.isFitToContents = true
                BottomSheetBehavior.from(this).state = BottomSheetBehavior.STATE_EXPANDED
            }
        }
        return dialog
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        Log.d(TAG, "onViewCreated: ")
    }

    private fun initView() {
        Log.d(TAG, "initView: ")

        mPollsAdapter = PollsAdapter(requireContext(), mutableListOf(), isAdmin?:false,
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

        liveData?.observe(viewLifecycleOwner, {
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
        findNavController().navigate(RoomDetailsContainerFragmentDirections.actionRoomDetailsContainerFragmentToPollsResponseFragment(pollId,isAdmin?:false))
    }

    private fun populatePolls(mutableList: MutableList<PollInfoData>) {
        poll_count_text.text = getString(R.string.x_active_polls,mutableList.size.toString())
        determineViewHeight(mutableList)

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

    private fun determineViewHeight(mutableList: MutableList<PollInfoData>) {
            var longestPollIndex = -1
            var defaultOptions = 1
            var textLength = 0
            mutableList.forEachIndexed { index, data ->
                if (data.options?.isNotEmpty() == true) {
                    if (data.options!!.size > defaultOptions) {
                        defaultOptions = data.options!!.size
                        textLength = data.title.length
                        longestPollIndex = index
                    } else if (data.options!!.size == defaultOptions && data.title.length > textLength) {
                        longestPollIndex = index
                        textLength = data.title.length
                    }
                }
            }
            if (longestPollIndex > -1) {
                val item = mutableList[longestPollIndex]
                val view = ConstraintLayout.inflate(
                    context,R.layout.item_poll_view,
                    null
                ) as ConstraintLayout

                view.findViewById<TextView>(R.id.question).text = item.title


                view.optionsContainer.removeAllViews()

                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(0, 8, 0, 8)
                }

                val optionsListSorted = item.options?.toSortedMap(compareBy { it })

                optionsListSorted?.forEach {
                    val option = ConstraintLayout.inflate(
                        context,
                        R.layout.item_voted_poll_option,
                        null
                    ) as ConstraintLayout
                    option.layoutParams = params
                    option.findViewById<TextView>(R.id.option_text).text = it.value.text
                    view.optionsContainer.addView(option)
                    view.vote_ended_et.visibility = View.VISIBLE
                }
                poll_container.removeAllViews()
                poll_container.addView(view)
            }
        child_container.requestLayout()
    }

    companion object {
        fun newInstance(liveData: MutableLiveData<MutableList<PollInfoData>>, isAdmin : Boolean): PollsBottomsheetFragment {
            return PollsBottomsheetFragment(liveData, isAdmin)
        }
        const val TAG = "PollsBottomsheet"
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


    companion object {
        const val TAG = " PollsBottomsheet"
    }


}
