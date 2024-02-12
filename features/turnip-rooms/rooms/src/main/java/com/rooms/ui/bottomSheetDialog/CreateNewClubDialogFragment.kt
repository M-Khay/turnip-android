package com.rooms.ui.bottomSheetDialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.GridLayoutManager
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.BottomsheetCreateNewClubBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.database.ClubIcons
import com.rooms.database.TurnipRoomDatabaseClient
import com.rooms.network.data.clubdetail.ClubDetailsResponse
import com.rooms.network.remote.data.CreateNewClub
import com.rooms.ui.bottomSheetDialog.adapter.IconsOptionsAdapter
import com.rooms.ui.main.ClubSelected
import com.rooms.ui.main.RoomsListFragment
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

class CreateNewClubDialogFragment : BottomSheetDialogFragment() {

    private val createNewClubOrRoomViewModel: CreateNewClubOrRoomViewModel by viewModels(
        ownerProducer = { requireParentFragment() })
    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    lateinit var selectedIcon: String

    val mBinding : BottomsheetCreateNewClubBinding by viewBinding(
        BottomsheetCreateNewClubBinding::bind)

    companion object {
        fun newInstance(isAClubRoom: Boolean, clubName: String?): CreateNewClubDialogFragment =
            CreateNewClubDialogFragment().apply {
                arguments = Bundle().apply {
                }
            }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.TurnipTransparentBottomSheetDialogTheme)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_create_new_club, container, false)

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        scope.launch {
            val result = TurnipRoomDatabaseClient.instance.clubIconsDao().getAllIcons()
            showClubIconOptions(result)
        }
        mBinding.createBt.setOnClickListener {
            mBinding.createBt.isEnabled = false
            mBinding.createBt.isClickable = false
            mBinding.roomOrClubNameEt.text?.let {
                if (it.isEmpty()) {
                    Toast.makeText(
                        requireContext(),
                        "Please Enter a valid club name",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@let
                }
                val type = "Club"
                val name = it.toString()
                val thumbnailType = "image"
                val thumbnailUrl = selectedIcon
                val createNewClubRequest =
                    CreateNewClub(type, name, thumbnailType, thumbnailUrl)
                createNewClubOrRoomViewModel.createNewClub(createNewClubRequest)
            }


        }
        createNewClubOrRoomViewModel.createNewClub.observe(
            viewLifecycleOwner,
            createNewClubObserver
        )
    }

    private fun showClubIconOptions(icons: List<ClubIcons>) {
        selectedIcon = icons[0].activeDrawable
        val layoutManager = GridLayoutManager(requireContext(), 5)
        mBinding.roomIconOptionsRv.layoutManager = layoutManager
        val moodOptions = mutableListOf<IconsOptionsAdapter.SelectionData>()
        icons.forEach {
            moodOptions.add(
                IconsOptionsAdapter.SelectionData(
                    it.activeDrawable,
                    it.inactiveDrawable
                )
            )
        }
        mBinding.roomIconOptionsRv.adapter = IconsOptionsAdapter(
            requireContext(),
            moodOptions,
            object : IconsOptionsAdapter.OptionClickListener {
                override fun onSelected(selectionData: IconsOptionsAdapter.SelectionData) {
                    selectedIcon = selectionData.activeDrawable
                }
            },
            0
        )
    }

    private val createNewClubObserver = Observer<StatefulResult<ClubDetailsResponse>> { state ->
        when (state) {
            is Success<ClubDetailsResponse> -> {
                onNewClubCreated(ClubSelected(state.data.data._id))
                    createNewClubOrRoomViewModel.resetCreateNewClubState()
            }
            is Loading -> {

            }
            is Failed -> {
            }

            else -> {}
        }
    }


    private fun onNewClubCreated(clubSelected: ClubSelected) {
        (parentFragment as? RoomsListFragment)?.onClubSelected(clubSelected)
        dismiss()
    }
}
