package com.rooms.ui.bottomSheetDialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.GridLayoutManager
import com.bumptech.glide.Glide
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.database.RoomIcons
import com.rooms.database.TurnipRoomDatabaseClient
import com.rooms.network.data.createroom.CreateRoomResponse
import com.rooms.network.data.roomList.Room
import com.rooms.network.data.roomhome.Club
import com.rooms.network.remote.data.CreateNewRoom
import com.rooms.ui.bottomSheetDialog.adapter.IconsOptionsAdapter
import com.rooms.ui.personal.PersonalRoomListFragment
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import kotlinx.android.synthetic.main.bottomsheet_create_new_room.*
import kotlinx.android.synthetic.main.no_club_owned_with_button_view.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

const val IS_A_CLUB_ROOM = "is_a_club_room"
const val CLUB_NAME = "club_name"
const val CLUB_ID = "club_name"

class CreateNewRoomDialogFragment : BottomSheetDialogFragment(),
    SelectClubDialogFragment.SelectedClubListener {

    interface CreateNewRoomListener {
        fun onNewRoomCreated(room: Room)
        fun startClubCreationFlow()
    }

    private val createNewClubOrRoomViewModel: CreateNewClubOrRoomViewModel by viewModels(
        ownerProducer = { requireParentFragment() })
    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    lateinit var selectedIcon: String

    lateinit var ownedClubList: List<Club>

    var selectedClubId: String? = null

    lateinit var listener: CreateNewRoomListener

    companion object {
        fun newInstance(
            isAClubRoom: Boolean,
            clubName: String?,
            clubId: String?,
            clubList: List<Club>,
            createNewRoomListener: CreateNewRoomListener
        ): CreateNewRoomDialogFragment =
            CreateNewRoomDialogFragment().apply {
                arguments = Bundle().apply {
                    putBoolean(IS_A_CLUB_ROOM, isAClubRoom)
                    putString(CLUB_NAME, clubName ?: "")
                    putString(CLUB_ID, clubId)
                    ownedClubList = clubList
                    listener = createNewRoomListener
                }
            }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.MyBottomSheetDialogTheme)
        if (!this::listener.isInitialized)
            throw Exception("Initialized the CreateNewRoomListener")
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_create_new_room, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (arguments?.getBoolean(IS_A_CLUB_ROOM) == true) {
            showCreateRoomInsideClubFlow()
        } else {
            showPersonalRoomCreationFlow()
        }

        arguments?.getString(CLUB_ID)?.let {
            selectedClubId = it
        }

        if(parentFragment is PersonalRoomListFragment){
            room_category_container.visibility = View.GONE
        }

        personal_room_tv.setOnClickListener {
            personal_room_tv.isSelected = true
            club_room_tv.isSelected = false
            select_club_container.visibility = View.GONE
            create_bt.text = resources.getString(R.string.create_personal_room_button_text)
            no_owned_club_view.visibility = View.GONE
            selectedClubId  = null
            create_bt.visibility= View.VISIBLE

        }
        club_room_tv.setOnClickListener {
            if (ownedClubList.isEmpty()) {
                // hide entire view and show empty ghost view.
                no_owned_club_view.visibility = View.VISIBLE
                create_bt.visibility= View.GONE

            } else {
                selectedClubId = ownedClubList[0]._id
                select_club_container.visibility = View.VISIBLE
                select_club_tv.text = ownedClubList[0].name
                Glide.with(requireContext()).load(ownedClubList[0].thumbnailUrl)
                    .into(selected_club_iv)
            }
            create_bt.text = resources.getString(R.string.create_club_room_button_text)
            personal_room_tv.isSelected = false
            club_room_tv.isSelected = true
        }
        scope.launch {
            val result = TurnipRoomDatabaseClient.instance.roomIconsDao().getAllIcons()
            showRoomOrClubIconOptions(result)
        }

        empty_club_view_cta.setOnClickListener {
            listener.startClubCreationFlow()
            dismiss()
        }
        create_bt.setOnClickListener {
            room_or_club_name_et.text?.let {
                if (it.isEmpty()) {
                    Toast.makeText(
                        requireContext(),
                        "Please Enter a valid club name",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@let
                }
                val type = "Room"
                val name = it.toString()
                val thumbnailType = "image"
                val thumbnailUrl = selectedIcon
                var clubID: String? = selectedClubId ?: null

                val createNewRoomRequest =
                    CreateNewRoom(type, name, thumbnailType, thumbnailUrl, clubID)
                createNewClubOrRoomViewModel.createNewRoom(createNewRoomRequest)
            }
        }

        select_club_container.setOnClickListener {
            SelectClubDialogFragment.newInstance(this, ownedClubList).show(
                childFragmentManager, tag
            )
        }

        createNewClubOrRoomViewModel.createNewRoom.observe(
            viewLifecycleOwner,
            createNewRoomObserver
        )
    }

    private fun showPersonalRoomCreationFlow() {
        personal_room_tv.isSelected = true
        select_club_container.visibility = View.GONE
    }


    private fun showCreateRoomInsideClubFlow() {
        room_category_container.visibility = View.GONE
        select_club_container.visibility = View.GONE
        bottom_sheet_title.text = resources.getString(R.string.create_a_club_room_title)
        create_room_title.text = resources.getString(R.string.name_your_room_text)
        create_bt.text = resources.getString(R.string.create_club_room_button_text)

    }

    private fun showRoomOrClubIconOptions(icons: List<RoomIcons>) {
        selectedIcon = icons[0].activeDrawable
        val layoutManager = GridLayoutManager(requireContext(), 5)
        room_icon_options_rv.layoutManager = layoutManager
        val moodOptions = mutableListOf<IconsOptionsAdapter.SelectionData>()
        icons.forEach {
            moodOptions.add(
                IconsOptionsAdapter.SelectionData(
                    it.activeDrawable,
                    it.inactiveDrawable
                )
            )
        }
        room_icon_options_rv.adapter = IconsOptionsAdapter(
            requireContext(),
            moodOptions,
            object : IconsOptionsAdapter.OptionClickListener {
                override fun onSelected(selectionData: IconsOptionsAdapter.SelectionData) {
                    selectedIcon = selectionData.activeDrawable
                }
            }, 0
        )

    }

    private val createNewRoomObserver = Observer<StatefulResult<CreateRoomResponse>> { state ->
        when (state) {
            is Success<CreateRoomResponse> -> {
                onNewRoomCreated(state.data.data)
                createNewClubOrRoomViewModel.resetCreateNewRoomState()
            }
            is Loading -> {

            }
            is Failed -> {

            }
        }
    }


    private fun onNewRoomCreated(room: Room) {
//        (parentFragment as? RoomsListFragment)?.onLoginStateChanged()
//        (parentFragment as? ClubDetailsFragment)?.refreshRoomList()
//        (parentFragment as? PersonalRoomListFragment)?.refreshRoomList()
        listener.onNewRoomCreated(room)
        dismiss()
    }

    override fun selectedClub(club: Club) {
        selectedClubId = club._id
        select_club_tv.text = club.name
        Glide.with(requireContext()).load(club.thumbnailUrl)
            .into(selected_club_iv)
    }

}
