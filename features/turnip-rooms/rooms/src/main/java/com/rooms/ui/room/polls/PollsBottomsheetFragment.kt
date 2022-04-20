package com.rooms.ui.room.polls

import android.app.Dialog
import android.content.Context
import android.graphics.Rect
import android.os.Bundle
import android.util.Log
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
import androidx.recyclerview.widget.RecyclerView
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import gg.turnip.streamer.utils.RandomUtils.dpToPx


class PollsBottomsheetFragment(private val liveData: MutableLiveData<MutableList<PollInfoData>>, private val isAdmin : Boolean) : BottomSheetDialogFragment() {

    private var mPollsAdapter : PollsAdapter? = null
    val viewModel : PollBottomsheetViewModel by viewModels()

    private var scrollToUnVoted = true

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

}

class MyLinearLayoutManager(context: Context?, orientation: Int, reverseLayout: Boolean) :
    LinearLayoutManager(context, orientation, reverseLayout) {
    private val mMeasuredDimension = IntArray(2)
    override fun onMeasure(
        recycler: RecyclerView.Recycler, state: RecyclerView.State,
        widthSpec: Int, heightSpec: Int
    ) {
        val widthMode = View.MeasureSpec.getMode(widthSpec)
        val heightMode = View.MeasureSpec.getMode(heightSpec)
        val widthSize = View.MeasureSpec.getSize(widthSpec)
        val heightSize = View.MeasureSpec.getSize(heightSpec)
        var width = 0
        var height = 0
        for (i in 0 until itemCount) {
            measureScrapChild(
                recycler, i,
                View.MeasureSpec.makeMeasureSpec(i, View.MeasureSpec.UNSPECIFIED),
                View.MeasureSpec.makeMeasureSpec(i, View.MeasureSpec.UNSPECIFIED),
                mMeasuredDimension
            )
            if (orientation == HORIZONTAL) {
                width = width + mMeasuredDimension[0]
                if (i == 0) {
                    height = mMeasuredDimension[1]
                }
            } else {
                height = height + mMeasuredDimension[1]
                if (i == 0) {
                    width = mMeasuredDimension[0]
                }
            }
        }

        // If child view is more than screen size, there is no need to make it wrap content. We can use original onMeasure() so we can scroll view.
        if (height < heightSize && width < widthSize) {
            when (widthMode) {
                View.MeasureSpec.EXACTLY -> width = widthSize
                View.MeasureSpec.AT_MOST, View.MeasureSpec.UNSPECIFIED -> {
                }
            }
            when (heightMode) {
                View.MeasureSpec.EXACTLY -> height = heightSize
                View.MeasureSpec.AT_MOST, View.MeasureSpec.UNSPECIFIED -> {
                }
            }
            setMeasuredDimension(width, height)
        } else {
            super.onMeasure(recycler, state, widthSpec, heightSpec)
        }
        Log.d(TAG, "onMeasure: $height $width")
    }

    private fun measureScrapChild(
        recycler: RecyclerView.Recycler, position: Int, widthSpec: Int,
        heightSpec: Int, measuredDimension: IntArray
    ) {
        try {
            val view = recycler.getViewForPosition(position)


            // For adding Item Decor Insets to view
            super.measureChildWithMargins(view, 0, 0)
            if (view != null) {
                val p = view.layoutParams as RecyclerView.LayoutParams
                val childWidthSpec = ViewGroup.getChildMeasureSpec(
                    widthSpec,
                    paddingLeft + paddingRight + getDecoratedLeft(view) + getDecoratedRight(view),
                    p.width
                )
                val childHeightSpec = ViewGroup.getChildMeasureSpec(
                    heightSpec,
                    paddingTop + paddingBottom + paddingBottom + getDecoratedBottom(view), p.height
                )
                view.measure(childWidthSpec, childHeightSpec)

                // Get decorated measurements
                measuredDimension[0] =
                    getDecoratedMeasuredWidth(view) + p.leftMargin + p.rightMargin
                measuredDimension[1] =
                    getDecoratedMeasuredHeight(view) + p.bottomMargin + p.topMargin
                recycler.recycleView(view)
            }
        } catch (e : Exception) {
            Log.e(TAG, "measureScrapChild: ", e)
        }
        Log.d(TAG, "measureScrapChild: $width $height")
    }

    companion object {
        const val TAG = " PollsBottomsheet"
    }


}
