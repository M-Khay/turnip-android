package com.rooms.ui.bottomSheetDialog.createRoom

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.gson.Gson
import com.rooms.database.RoomIcons
import com.rooms.database.TurnipRoomDatabaseClient
import com.rooms.network.data.createroom.CreateRoomResponse
import com.rooms.network.data.roomList.Room
import com.rooms.network.data.roomdetails.RoomType
import com.rooms.network.data.roomhome.Club
import com.rooms.network.remote.data.CreateNewRoom
import com.rooms.ui.bottomSheetDialog.CreateNewClubOrRoomViewModel
import com.rooms.ui.bottomSheetDialog.SelectClubDialogFragment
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

    var privilegedChatDisabled:Boolean = true

    var roomType: RoomType? = null

    var listener: CreateNewRoomListener? = null

    val suggestedRoomName = StringBuilder()

    val defaultRoomsNameList = listOf<SuggestedRoomNames>(
        SuggestedRoomNames("Gaming Together",
            "🎮 Gaming Together",
            "https://turnip-public.s3.ap-south-1.amazonaws.com/room-icons/Room/room_controller_b.webp",
            "https://turnip-public.s3.ap-south-1.amazonaws.com/room-icons/Room/room_controller_a.webp",
            "#ffd1f2",
            "default"),
        SuggestedRoomNames( "Practice Session",
            "🎯 Practice Session",
            "https://turnip-public.s3.ap-south-1.amazonaws.com/room-icons/Room/room_hand_b.webp",
            "https://turnip-public.s3.ap-south-1.amazonaws.com/room-icons/Room/room_hand_a.webp",
            "#c6ffee",
            "default"),
        SuggestedRoomNames( "Live Casting",
            "🎙 Live Casting",
            "https://turnip-public.s3.ap-south-1.amazonaws.com/room-icons/Room/room_megaphone_b.webp",
            "https://turnip-public.s3.ap-south-1.amazonaws.com/room-icons/Room/room_megaphone_a.webp",
            "#fffacf",
            "default"),
        SuggestedRoomNames( "Let's Raid",
            "👀 Let’s Raid",
            "https://turnip-public.s3.ap-south-1.amazonaws.com/room-icons/Room/room_star_b.webp",
            "https://turnip-public.s3.ap-south-1.amazonaws.com/room-icons/Room/room_star_a.webp",
            "#ffd3c6",
            "default"),
        SuggestedRoomNames(  "Talk Show",
            "📺 Talk Show",
            "https://turnip-public.s3.ap-south-1.amazonaws.com/room-icons/Room/room_mic_b.webp",
            "https://turnip-public.s3.ap-south-1.amazonaws.com/room-icons/Room/room_mic_a.webp",
            "#d1eafe",
            "default"),
        SuggestedRoomNames(  "Set own topic",
            "",
            "https://turnip-public.s3.ap-south-1.amazonaws.com/room-icons/Room/room_pencil_a.webp",
            "https://turnip-public.s3.ap-south-1.amazonaws.com/room-icons/Room/room_pencil_a.webp",
            "#27323d",
            "custom")

    )


    companion object {
        fun newInstance(
            isAClubRoom: Boolean,
            clubId: String?,
            clubList: List<Club>,
            createNewRoomListener: CreateNewRoomListener,
            roomType : RoomType?
        ): CreateNewRoomDialogFragment =
            CreateNewRoomDialogFragment().apply {
                arguments = Bundle().apply {
                    putBoolean(IS_A_CLUB_ROOM, isAClubRoom)
                    putString(CLUB_ID, clubId)
                    listener = createNewRoomListener
                }
                    this.roomType = roomType
                    ownedClubList = clubList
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
        return inflater.inflate(R.layout.bottomsheet_create_new_room, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        when(roomType){
            RoomType.AUDIO->{
                 showCreateAudioRoomFromHomePageFlow()
            }
            RoomType.CHAT->{
                showCreateChatRoomFromHomePageFlow()
            }
            else ->{
                showCreateAudioRoomFromHomePageFlow()
            }
        }

        arguments?.getString(CLUB_ID)?.let {
            selectedClubId = it
        }

        wireListeners()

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
            create_bt.isClickable = false
            val type = "Room"
            val name = roomTitleTv.text.toString()
            val thumbnailType = "image"
            val thumbnailUrl = selectedIcon
            val clubID: String? = selectedClubId
            val privilegedChatEnabled: Boolean = this.privilegedChatDisabled.not()

            val createNewRoomRequest =
                CreateNewRoom(type, name, thumbnailType, thumbnailUrl ?: "", clubID,roomType?.value?:RoomType.AUDIO.value, privilegedChatEnabled)
            createNewClubOrRoomViewModel.createNewRoom(createNewRoomRequest)
        }

        create_bt_disabled.setOnClickListener {
            // do nothing.
        }

//
//        with_viewers.setOnClickListener {
//            suggestedRoomName.append(" w/ viewers")
//            showSuggestedRoomNameView()
//        }
//
//        with_teammates.setOnClickListener {
//            suggestedRoomName.append(" w/ teammates")
//            showSuggestedRoomNameView()
//        }

        deleteText.setOnClickListener {
            roomTitleTv.setText("")
            hideSoftKeyboard()
            showCreateAudioRoomFromHomePageFlow()
        }

        roomTitleTv.addTextChangedListener(textWatcher)

        privilegedChatSwitch.setOnCheckedChangeListener { _, isChecked ->
            privilegedChatDisabled = isChecked

            privilegedChatNote.text = requireContext().getString( if(isChecked) R.string.anyone_can_post_enable_note else R.string.anyone_can_post_disbale_note)
        }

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
//        choose_with_container.visibility = View.GONE
        roomTitleContainer.visibility = View.VISIBLE
        anyone_can_post_container.visibility = View.VISIBLE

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

        }
    }
    private fun showCreateChatRoomFromHomePageFlow() {
        roomNameOptionsRV.visibility = View.GONE
//        choose_with_container.visibility = View.GONE
        select_club_container.visibility = View.GONE
        roomTitleContainer.visibility = View.GONE
        deleteText.visibility = View.GONE

//        anyone_can_post_container.visibility = View.VISIBLE
        create_room_title.text = requireContext().getString(R.string.set_topic_text)
//        if (ownedClubList?.isNotEmpty() == true) {
        selectedClubId = ownedClubList?.getOrNull(0)?._id
        select_club_container.visibility = View.GONE
        val layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        rv_club_list.layoutManager = layoutManager

        rv_club_list.setOnTouchListener { v, event ->
            v.getParent().requestDisallowInterceptTouchEvent(true);
            v.onTouchEvent(event);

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

        showSuggestedRoomNameView()
    }

    private fun showCreateAudioRoomFromHomePageFlow() {
        roomNameOptionsRV.visibility = View.VISIBLE
//        choose_with_container.visibility = View.GONE
        select_club_container.visibility = View.GONE
        roomTitleContainer.visibility = View.GONE
        anyone_can_post_container.visibility = View.GONE

//        if (ownedClubList?.isNotEmpty() == true) {
        selectedClubId = ownedClubList?.getOrNull(0)?._id
        select_club_container.visibility = View.GONE
        setupSuggestedRoomNamesList()
        val layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        rv_club_list.layoutManager = layoutManager

        rv_club_list.setOnTouchListener { v, event ->
            v.getParent().requestDisallowInterceptTouchEvent(true);
            v.onTouchEvent(event);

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
        val data =
            Gson().fromJson(roomsNameList, SuggestedRoomNamesList::class.java)

        data?.data?.forEach { it.selectedState = SelectedState.HIGHLIGHTED }
        val layoutManager = GridLayoutManager(requireContext(), 2)
        roomNameOptionsRV.layoutManager = layoutManager
        roomNameOptionsRV.adapter = SuggestedRoomNamesListAdapter(
            data?.data?: defaultRoomsNameList ,
            object : SuggestedRoomNamesListAdapter.SuggestedRoomNameClickListener {
                override fun onRoomNameClicked(room: SuggestedRoomNames) {
                    when (room.type) {
                        SuggestedRoomNameType.DEFAULT.value -> {

//                            choose_with_container.visibility = View.VISIBLE

                            suggestedRoomName?.clear()
                            suggestedRoomName?.append(room.room_title_text)
                            selectedIcon = room.room_icon
                            showSuggestedRoomNameView()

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

    private fun getRandomIconForRoom(icons: List<RoomIcons>): RoomIcons {
        val randomIconNumber = (0..10).random()
        return icons[randomIconNumber]

    }

    private val createNewRoomObserver = Observer<StatefulResult<CreateRoomResponse>> { state ->
        when (state) {
            is Success<CreateRoomResponse> -> {
                create_bt.isClickable = true
                onNewRoomCreated(state.data.data)
                createNewClubOrRoomViewModel.resetCreateNewRoomState()
            }
            is Loading -> {


            }
            is Failed -> {
                create_bt.isClickable = true
            }
        }
    }


    private fun onNewRoomCreated(room: Room) {
        listener?.onNewRoomCreated(room)
        dismiss()
    }

    override fun selectedClub(club: Club) {
        selectedClubId = club._id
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
