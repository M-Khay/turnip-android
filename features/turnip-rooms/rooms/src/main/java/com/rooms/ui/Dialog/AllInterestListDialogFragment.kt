package com.rooms.ui.Dialog

import android.content.DialogInterface
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.recyclerview.widget.GridLayoutManager
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.AllInterestListDialogFragmentBinding
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.rooms.ui.zap.adapter.AllUserInterestGridListAdapter
import com.rooms.ui.zap.adapter.OnItemClickListener
import com.rooms.ui.zap.home.HomeAllZapListFragment
import gg.turnip.auth.network.data.UserInterestObject
import kotlinx.android.synthetic.main.all_interest_list_dialog_fragment.*

class AllInterestListDialogFragment : TurnipBaseDialogFragment() {
    var allInterestList: MutableList<UserInterestObject> = ArrayList()
    var unselectedInterestList: MutableList<UserInterestObject> = ArrayList()
    var allInterestSelectedByUserList = emptyList<UserInterestObject>().toMutableList()
    var newInterestSelectedByUserList = emptyList<UserInterestObject>().toMutableList()
    lateinit var binding: AllInterestListDialogFragmentBinding
    var allInterestDialogInterface: AllInterestDialogInterface? = null
    var clickedInterestItem: UserInterestObject? = null
    var shouldShowDoneWithZeroInterest: Boolean? = null
    var shouldShowAllSelectedInterest: Boolean? = null
    var originalStateOfAllInterest: MutableList<UserInterestObject> = ArrayList()

    private var gridLayoutManager: GridLayoutManager? = null
    private var allUserInterestGridListAdapter: AllUserInterestGridListAdapter? = null
    private val MAX_SPAN_SIZE = 4

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        setWidthAndHeightPercent(95)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = AllInterestListDialogFragmentBinding.inflate(inflater)
        dialog?.window?.setBackgroundDrawable(ColorDrawable(resources.getColor(R.color.turnipBlackOpacity80)));
        return binding.root
    }

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        gridLayoutManager = GridLayoutManager(context, MAX_SPAN_SIZE)
        prepareData()
        setupAdapter()
        wireListener()
        // since adapter is not prepared until this point. can do thsi in prepareData\
        performClickOfSelectedItem()
        updateUIOnInterestSelection()

    }

    @RequiresApi(Build.VERSION_CODES.N)
    private fun performClickOfSelectedItem() {
        clickedInterestItem?.let { clickedInterestItem ->
            if (clickedInterestItem.isSelected) {
                this.allInterestSelectedByUserList.add(clickedInterestItem)
                this.newInterestSelectedByUserList.add(clickedInterestItem)
            } else {
                this.allInterestSelectedByUserList.removeIf { it._id == clickedInterestItem._id }
                this.newInterestSelectedByUserList.removeIf { it._id == clickedInterestItem._id }
            }
            allUserInterestGridListAdapter?.updateItem(clickedInterestItem)
        }
    }

    private fun setupAdapter() {
        allUserInterestGridListAdapter = AllUserInterestGridListAdapter(
            requireContext(),
            if (shouldShowAllSelectedInterest == true) allInterestList else unselectedInterestList,
            if (shouldShowAllSelectedInterest == true) allInterestList.size else unselectedInterestList.size,
            null
        )
        allUserInterestGridListAdapter?.setOnInterestItemClickListener(onInterestItemClickListener)
        userInterestRV.layoutManager = gridLayoutManager
        userInterestRV.adapter = allUserInterestGridListAdapter

    }

    @RequiresApi(Build.VERSION_CODES.N)
    private fun prepareData() {
        allInterestList.forEach {
            if (it.isSelected) {
                this.allInterestSelectedByUserList.add(it)
            } else {
                unselectedInterestList.add(it)
            }

        }


    }

    fun updateUIOnInterestSelection() {
        if (shouldShowDoneWithZeroInterest == true) {
            userInterestSelectionDone.isSelected = true
            userInterestSelectionDone.isEnabled = true
        } else {
            userInterestSelectionDone.isSelected = newInterestSelectedByUserList.size > 0
            userInterestSelectionDone.isEnabled = newInterestSelectedByUserList.size > 0
        }
        if (shouldShowAllSelectedInterest == true) {
            if (allInterestSelectedByUserList.size > 0 ) {
                selectInterestCount.text = resources.getString(
                    R.string.interest_selected_count_text,
                    if (shouldShowAllSelectedInterest == true) allInterestSelectedByUserList.size else newInterestSelectedByUserList.size
                )
            } else {
                selectInterestCount.text = resources.getString(R.string.pick_interest_text)
            }
        } else {
            if (newInterestSelectedByUserList.size > 0) {
                selectInterestCount.text = resources.getString(
                    R.string.interest_selected_count_text,
                    if (shouldShowAllSelectedInterest == true) allInterestSelectedByUserList.size else newInterestSelectedByUserList.size
                )
            } else {
                selectInterestCount.text = resources.getString(R.string.pick_interest_text)
            }
        }

    }

    private fun wireListener() {
        userInterestSelectionDone.setOnClickListener {
            allInterestDialogInterface?.onCompletedSelectingInterest(
                allInterestSelectedByUserList,
                newInterestSelectedByUserList
            )

            dismiss()
        }
        closeAddInteretWindow.setOnClickListener {
            undoSelectionOfInterest()
            allInterestDialogInterface?.onCancelSelectingInterest(newInterestSelectedByUserList)
            dismiss()
        }
    }

    private fun undoSelectionOfInterest() {
        originalStateOfAllInterest.forEach {
            allUserInterestGridListAdapter?.updateItem(it)
        }
    }

    override fun onCancel(dialog: DialogInterface) {
        allInterestDialogInterface?.onCancelSelectingInterest(newInterestSelectedByUserList)
        super.onCancel(dialog)
    }

    private val onInterestItemClickListener = object : OnItemClickListener<UserInterestObject> {
        override fun onItemClick(view: View?, position: Int, data: UserInterestObject) {
            Log.d(HomeAllZapListFragment.TAG, "OnUserInterestItemClickListener $data")
            data.isSelected = data.isSelected.not()
            if (data.isSelected) {
                allInterestSelectedByUserList.add(data)
                newInterestSelectedByUserList.add(data)
            } else {
                var foundInterest = allInterestSelectedByUserList.find { data._id == it._id }
                allInterestSelectedByUserList.remove(foundInterest)
                foundInterest = newInterestSelectedByUserList.find { data._id == it._id }
                newInterestSelectedByUserList.remove(foundInterest)
            }
            allUserInterestGridListAdapter?.updateItem(data)
            updateUIOnInterestSelection()
        }
    }

    companion object {
        val TAG: String = AllInterestListDialogFragment::class.java.name

        fun newInstance(
            allInterestList: List<UserInterestObject>?,
            clickedInterestItem: UserInterestObject?,
            shouldShowDoneWithZeroInterest: Boolean = false,
            shouldShowAllSelectedInterest: Boolean = false,
            allInterestDialogInterface: AllInterestDialogInterface,
        ): AllInterestListDialogFragment {
            return AllInterestListDialogFragment().apply {
                allInterestList?.forEach {
                    val userInterestObjectNew =
                        UserInterestObject(it._id, it.name, it.bgColor, it.imageUrl, it.isSelected)
                    this.originalStateOfAllInterest.add(userInterestObjectNew)
                }
                allInterestList?.let {
                    this.allInterestList = it as MutableList<UserInterestObject>
                }
                this.clickedInterestItem = clickedInterestItem
                this.shouldShowDoneWithZeroInterest = shouldShowDoneWithZeroInterest
                this.shouldShowAllSelectedInterest = shouldShowAllSelectedInterest
                this.allInterestDialogInterface = allInterestDialogInterface
            }
        }
    }

    interface AllInterestDialogInterface {
        fun onCompletedSelectingInterest(
            allSelectedInterest: List<UserInterestObject>?,
            newSelectedInterest: List<UserInterestObject>
        )

        fun onCancelSelectingInterest(allInterestSelectedByUserList: List<UserInterestObject>?)
    }
}