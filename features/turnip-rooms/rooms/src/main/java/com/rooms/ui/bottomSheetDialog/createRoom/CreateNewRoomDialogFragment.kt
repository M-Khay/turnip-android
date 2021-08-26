package com.rooms.ui.bottomSheetDialog.createRoom

import android.content.Context
import android.graphics.PorterDuff
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import androidx.annotation.RequiresApi
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.gson.Gson
import com.rooms.database.RoomIcons
import com.rooms.database.TurnipRoomDatabaseClient
import com.rooms.network.data.createroom.CreateRoomResponse
import com.rooms.network.data.roomList.Room
import com.rooms.network.data.roomhome.Club
import com.rooms.network.remote.data.CreateNewRoom
import com.rooms.ui.bottomSheetDialog.CreateNewClubOrRoomViewModel
import com.rooms.ui.bottomSheetDialog.SelectClubDialogFragment
import com.rooms.ui.bottomSheetDialog.adapter.IconsOptionsAdapter
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.KEY_SUGGESTED_ROOM_NAME_LIST
import gg.turnip.streamer.utils.StreamerRemoteConfig
import kotlinx.android.synthetic.main.bottomsheet_create_new_room.*
import kotlinx.android.synthetic.main.no_club_owned_with_button_view.*
import kotlinx.coroutines.*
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

    var selectedIcon: String? = null

    var ownedClubList: List<Club>? = null

    var selectedClubId: String? = null

    var listener: CreateNewRoomListener? = null

    val suggestedRoomName = StringBuilder()

    companion object {
        fun newInstance(
            isAClubRoom: Boolean,
            clubId: String?,
            clubList: List<Club>,
            createNewRoomListener: CreateNewRoomListener
        ): CreateNewRoomDialogFragment =
            CreateNewRoomDialogFragment().apply {
                arguments = Bundle().apply {
                    putBoolean(IS_A_CLUB_ROOM, isAClubRoom)
                    putString(CLUB_ID, clubId)
                    ownedClubList = clubList
                    listener = createNewRoomListener
                }
            }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.MyBottomSheetDialogTheme)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_create_new_room, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

//        if (arguments?.getBoolean(IS_A_CLUB_ROOM) == true) {
//            showCreateRoomInsideClubFlow()
//        } else {
        showCreateRoomFromHomePageFlow()
//        }

        arguments?.getString(CLUB_ID)?.let {
            selectedClubId = it
        }




        wireListeners()


//
//        select_club_container.setOnClickListener {
//            SelectClubDialogFragment.newInstance(this, ownedClubList).show(
//                childFragmentManager, tag
//            )
//        }

        createNewClubOrRoomViewModel.createNewRoom.observe(
            viewLifecycleOwner,
            createNewRoomObserver
        )
    }

    private fun wireListeners() {
        empty_club_view_cta.setOnClickListener {
            listener?.startClubCreationFlow()
            dismiss()
        }
        create_bt.setOnClickListener {
//            room_or_club_name_et.text?.let {
//                if (it.isEmpty()) {
//                    Toast.makeText(
//                        requireContext(),
//                        "Please Enter a valid club name",
//                        Toast.LENGTH_SHORT
//                    ).show()
//                    return@let
//                }
            val type = "Room"
            val name = roomTitleTv.text.toString()
            val thumbnailType = "image"
            val thumbnailUrl = selectedIcon
            val clubID: String? = selectedClubId

            val createNewRoomRequest =
                CreateNewRoom(type, name, thumbnailType, thumbnailUrl ?: "", clubID)
            createNewClubOrRoomViewModel.createNewRoom(createNewRoomRequest)
        }

        create_bt_disabled.setOnClickListener {
            // do nothing.
        }


        with_viewers.setOnClickListener {
            suggestedRoomName.append(" w/ viewers")
            showSuggestedRoomNameView()
        }

        with_teammates.setOnClickListener {
            suggestedRoomName.append(" w/ teammates")
            showSuggestedRoomNameView()
        }

        deleteText.setOnClickListener {
            roomTitleTv.setText("")
            hideSoftKeyboard()
            showCreateRoomFromHomePageFlow()
        }

        roomTitleTv.addTextChangedListener(textWatcher)


    }

    private fun hideSoftKeyboard() {
        view?.let { v ->
            val imm =
                activity?.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager // or context
            imm.hideSoftInputFromWindow(v.windowToken, 0)
        }
    }


    private fun showSuggestedRoomNameView() {
        roomNameOptionsRV.visibility = View.GONE
        choose_with_container.visibility = View.GONE
        roomTitleContainer.visibility = View.VISIBLE

        if (arguments?.getBoolean(IS_A_CLUB_ROOM, false) == false)
            select_club_container.visibility = View.VISIBLE

        if (suggestedRoomName.isNotEmpty())
            roomTitleTv.setText(suggestedRoomName.toString())
        else {
            roomTitleTv.setText("")
        }
        if (selectedIcon == null) {
            var icon: RoomIcons? = null
            val value = scope.async {
                val result = TurnipRoomDatabaseClient.instance.roomIconsDao().getAllIcons()
                icon = getRandomIconForRoom(result)
                selectedIcon = icon?.activeDrawable
            }

//            scope.launch(Dispatchers.Main) {
//                value.await()
//                Glide.with(requireContext()).load(icon?.activeDrawable)
//                    .into(roomIV)
//            }
        }
    }

    private fun showCreateRoomFromHomePageFlow() {
        roomNameOptionsRV.visibility = View.VISIBLE
        choose_with_container.visibility = View.GONE
        select_club_container.visibility = View.GONE
        roomTitleContainer.visibility = View.GONE

//        if (ownedClubList?.isNotEmpty() == true) {
        selectedClubId = ownedClubList?.getOrNull(0)?._id
        select_club_container.visibility = View.GONE
        setupSuggestedRoomNamesList()
        val layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        rv_club_list.layoutManager = layoutManager

        rv_club_list.setOnTouchListener { v, event ->
            v.getParent().requestDisallowInterceptTouchEvent(true);
            v.onTouchEvent(event);
//                    return true

        }
        ownedClubList?.let { clubList ->
            val ownedClubListItem = mutableListOf<OwnedClubListItem>()
            clubList.forEachIndexed { index, club ->
                if (index == 0) {
                    selectedClubId = club._id
                    ownedClubListItem.add(OwnedClubListItem(club, true))
                } else {
                    ownedClubListItem.add(OwnedClubListItem(club, false))
                }
            }
            rv_club_list.adapter = OwnedClubListAdapter(
                ownedClubListItem,
                object : OwnedClubListAdapter.ClubListItemSelectedListener {
                    override fun onClubSelected(clubSelected: ClubSelected?) {

                        selectedClubId = clubSelected?._id
                    }
                })
        }
    }

    private fun setupSuggestedRoomNamesList() {
        val roomsNameList = StreamerRemoteConfig.getString(KEY_SUGGESTED_ROOM_NAME_LIST)
        val data: SuggestedRoomNamesList =
            Gson().fromJson(roomsNameList, SuggestedRoomNamesList::class.java)

        data.data.forEach { it.selectedState = SelectedState.HIGHLIGHTED }
        val layoutManager = GridLayoutManager(requireContext(), 2)
        roomNameOptionsRV.layoutManager = layoutManager
        roomNameOptionsRV.adapter = SuggestedRoomNamesListAdapter(
            data.data,
            object : SuggestedRoomNamesListAdapter.SuggestedRoomNameClickListener {
                override fun onRoomNameClicked(room: SuggestedRoomNames) {
                    when (room.type) {
                        SuggestedRoomNameType.DEFAULT.value -> {
                            choose_with_container.visibility = View.VISIBLE
                            suggestedRoomName?.clear()
                            suggestedRoomName?.append(room.room_title_text)
                            selectedIcon = room.room_icon
//                            selectedIconThumbnail = room.room_thumbnail_icon
                        }
                        SuggestedRoomNameType.CUSTOM.value -> {
                            suggestedRoomName?.clear()
                            selectedIcon = null
//                            selectedIconThumbnail = null
                            showSuggestedRoomNameView()

                        }
                    }

                }

            })

    }


    private fun showCreateRoomInsideClubFlow() {
        select_club_container.visibility = View.GONE
        create_room_title.text = resources.getString(R.string.name_your_room_text)
        create.text = resources.getString(R.string.create_club_room_button_text)
    }

    private fun showNoClubOwnedFlow() {
        no_owned_club_view.visibility = View.VISIBLE
        create_bt.visibility = View.GONE
    }

    private fun showRoomOrClubIconOptions(icons: List<RoomIcons>) {
        selectedIcon = icons[0].activeDrawable
        val layoutManager = GridLayoutManager(requireContext(), 5)
//        room_icon_options_rv.layoutManager = layoutManager
        val moodOptions = mutableListOf<IconsOptionsAdapter.SelectionData>()
        icons.forEach {
            moodOptions.add(
                IconsOptionsAdapter.SelectionData(
                    it.activeDrawable,
                    it.inactiveDrawable
                )
            )
        }
//        room_icon_options_rv.adapter = IconsOptionsAdapter(
//            requireContext(),
//            moodOptions,
//            object : IconsOptionsAdapter.OptionClickListener {
//                override fun onSelected(selectionData: IconsOptionsAdapter.SelectionData) {
//                    selectedIcon = selectionData.activeDrawable
//                }
//            }, 0
//        )

    }

    private fun getRandomIconForRoom(icons: List<RoomIcons>): RoomIcons {
        val randomIconNumber = (0..10).random()
        return icons[randomIconNumber]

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
        listener?.onNewRoomCreated(room)
        dismiss()
    }

    override fun selectedClub(club: Club) {
        selectedClubId = club._id
//        select_club_tv.text = club.name
//        Glide.with(requireContext()).load(club.thumbnailUrl)
//            .into(selected_club_iv)
    }

    private val textWatcher = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
        }

        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            if (s.isNullOrEmpty()) {
                create_bt_disabled.visibility = View.VISIBLE
            } else {
                create_bt_disabled.visibility = View.GONE
            }

        }

        override fun afterTextChanged(s: Editable?) {


        }

    }
}
