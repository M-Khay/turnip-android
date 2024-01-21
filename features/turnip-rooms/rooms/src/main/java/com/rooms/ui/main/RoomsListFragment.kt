package com.rooms.ui.main

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Html
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.example.rooms_ui.R.id.roomsListFragment
import com.google.android.gms.tasks.OnSuccessListener
import com.google.firebase.dynamiclinks.PendingDynamicLinkData
import com.rooms.appState.AppEventListener
import com.rooms.appState.UserStateManager
import com.rooms.database.ClubIcons
import com.rooms.database.RoomIcons
import com.rooms.network.data.clubdetail.ClubDetailsResponse
import com.rooms.network.data.pusher.RoomPusherEvent
import com.rooms.network.data.roomInvite.JoinRoomResponse
import com.rooms.network.data.roomInvite.RoomInviteResponse
import com.rooms.network.data.roomList.Room
import com.rooms.network.data.roomhome.ActivityType
import com.rooms.network.data.roomhome.Club
import com.rooms.network.data.roomhome.RoomShortInfo
import com.rooms.network.data.roomhome.RoomsActivity
import com.rooms.network.data.roomhome.RoomsHomeResponse
import com.rooms.service.RoomService
import com.rooms.service.event.RoomEvent
import com.rooms.service.event.RoomRxBus
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.bottomSheetDialog.CreateNewClubDialogFragment
import com.rooms.ui.bottomSheetDialog.RoomSwitchConfirmationDialogFragment
import com.rooms.ui.bottomSheetDialog.RoomSwitchConfirmationListener
import com.rooms.ui.bottomSheetDialog.SignupToJoinRoomDialogFragment
import com.rooms.ui.bottomSheetDialog.WhatAreClubsDialogFragment
import com.rooms.ui.bottomSheetDialog.createRoom.CreateNewRoomDialogFragment
import com.rooms.ui.coachmark.ClubOnboardingCoachmark
import com.rooms.ui.coachmark.RoomOnboardingCoachMark
import com.rooms.ui.inAppNotification.LoginSuccessFloatingNotificationView
import com.rooms.ui.navcontainer.ZapContainerFragment
import com.rooms.ui.onboarding.FEATURE_NAME
import com.rooms.ui.onboarding.ShowFeatureCoachmark
import com.rooms.ui.room.polls.PollBottomsheetViewModel
import com.rooms.ui.room.polls.PollSelectionListener
import com.rooms.ui.signInDialog.SignInDialogFragment
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.rooms.util.Analytics
import com.rooms.util.Analytics.DRAW_ANNOUNCEMENT
import com.rooms.util.Analytics.OPEN_ANNOUNCEMENT
import com.rooms.util.Analytics.RUN_CLUBS_OPEN_ANNOUNCEMENT
import com.rooms.util.AudioRoomCommonUtils.launchShareRoom
import com.rooms.util.Coachmark
import com.rooms.util.Coachmark.COACHMARK_1_ROOM_ONBOARDING
import com.rooms.util.Constants.INVITE_LINK_CODE
import com.rooms.util.Constants.IS_CLUB_INVITE
import com.rooms.util.Constants.ROOM_ANNOUNCEMENT
import com.rooms.util.Constants.SILENTLY_JOIN_INVITE_LINK
import com.rooms.util.KEY_ROOM_ANNOUNCEMENT
import com.rooms.util.KEY_ROOM_ANNOUNCEMENT_TITLE
import com.rooms.util.KEY_ROOM_ANNOUNCEMENT_TYPE
import com.rooms.util.RoomRemoteConfigHelper
import com.skydoves.balloon.balloon
import com.turnipstyle.bottomsheet.AnnouncementBottomSheet
import com.turnipstyle.data.AnnouncementType
import com.turnipstyle.util.RandomUtils
import gg.turnip.analytics.AnalyticsApi
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.auth.network.data.MyClubInfo
import gg.turnip.auth.network.data.MyClubsResponse
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.auth.util.AuthUtils
import gg.turnip.auth.util.Prefs
import gg.turnip.auth.util.UserUtil
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.in_app_notification.InAppNotificationApi
import gg.turnip.platform.App
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.LiveEvent
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.SOFT_UPDATE_COOLDOWN
import kotlinx.android.synthetic.main.error_tryagain_state_rooms.try_again_btn
import kotlinx.android.synthetic.main.fragment_rooms_list.clubList
import kotlinx.android.synthetic.main.fragment_rooms_list.create_fab
import kotlinx.android.synthetic.main.fragment_rooms_list.create_fab_option
import kotlinx.android.synthetic.main.fragment_rooms_list.error_view
import kotlinx.android.synthetic.main.fragment_rooms_list.fab_overlay
import kotlinx.android.synthetic.main.fragment_rooms_list.ivProfile
import kotlinx.android.synthetic.main.fragment_rooms_list.loading_view
import kotlinx.android.synthetic.main.fragment_rooms_list.login_signup_bottom_view
import kotlinx.android.synthetic.main.fragment_rooms_list.login_signup_view
import kotlinx.android.synthetic.main.fragment_rooms_list.roomList
import kotlinx.android.synthetic.main.fragment_rooms_list.room_announcement
import kotlinx.android.synthetic.main.fragment_rooms_list.room_list_swipe_container
import kotlinx.android.synthetic.main.fragment_rooms_list.what_are_clubs
import kotlinx.android.synthetic.main.rooms_login_signpu_view.claim_my_club_view
import kotlinx.android.synthetic.main.rooms_login_signpu_view.login_tv
import kotlinx.android.synthetic.main.rooms_login_signpu_view.what_are_club_view
import kotlinx.android.synthetic.main.rooms_login_signup_footer_view.tvSignupButton

class RoomsListFragment : BaseNavFragment(), RoomListAdapter.RoomListItemSelectedListener,
    ClubListAdapter.ClubListItemSelectedListener,
    AppEventListener, CreateNewRoomDialogFragment.CreateNewRoomListener {

    private val viewModel: RoomsListViewModel by viewModels()
    val pollsViewModel: PollBottomsheetViewModel by viewModels()

    private val sharedViewModel: RoomSharedViewModel by viewModels(ownerProducer = { requireActivity() })
    private val TAG = RoomsListFragment::javaClass.name

    private var ownedClubList = mutableListOf<Club>()
    private var personalRoomList = arrayListOf<RoomsActivity>()

    private var userUpdatedRoomList = mutableListOf<RoomsActivity>()
    private var updatedClubsList = mutableListOf<Club>()

    private var roomListAdapter: RoomListAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        subscribeToPusherChannels()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_rooms_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        AnalyticsApiImpl.setScreen(
            requireContext(),
            Constants.AUDIO_ROOMS,
            Constants.PROP_AUDIO_ROOMS_LIST
        )

        roomList.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        clubList.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        handleInviteCode()
        wireObservers()
        initListeners()
    }


    private fun handleInviteCode() {
        inviteCode?.let {
            if (AuthUtils.isUserTokenPresent()) {
                openInviteCode(it)
            } else {
                Prefs.putBoolean(SILENTLY_JOIN_INVITE_LINK, true)
                Prefs.putBoolean(IS_CLUB_INVITE, isClubInvite)
                Prefs.putString(INVITE_LINK_CODE, it)
                if (isClubInvite) {
                    initiateLogin(false)
                } else {
                    viewModel.getInvitedRoomDetails(it)
                }
            }
        }
        if (Prefs.getBoolean(SILENTLY_JOIN_INVITE_LINK, false)) {
            if (AuthUtils.isUserTokenPresent()) {
                Prefs.putBoolean(SILENTLY_JOIN_INVITE_LINK, false)
                joinFirstInvitedLinkSilently()
            }
        }
    }

    private fun openInviteCode(it: String) {
        if (isClubInvite) {
            viewModel.joinInvitedClub(it)
        } else {
            viewModel.joinInvitedRoom(it)
        }

        Prefs.putBoolean(SILENTLY_JOIN_INVITE_LINK, false)
        inviteCode = null
    }


    private fun joinFirstInvitedLinkSilently() {
        val isClubInvite = Prefs.getBoolean(IS_CLUB_INVITE, false)
        val inviteCode = Prefs.getString(INVITE_LINK_CODE, "")
        if (isClubInvite) {
            viewModel.joinInvitedClubSilently(inviteCode ?: "")
        } else {
            viewModel.joinInvitedRoomSilently(inviteCode ?: "")

        }

    }

    private fun initListeners() {
        tvSignupButton.setOnClickListener {
            initiateLogin(false)
        }
        ivProfile.setOnClickListener {
            if (AuthUtils.isUserTokenPresent()) {
                AnalyticsApiImpl.track(requireContext(), Constants.PROFILE)
                openClubDetails(AuthPrefsUtil.getPrimaryClubId())
            }
        }
        try_again_btn.setOnClickListener { fetchRoomsList() }
        create_fab.setOnClickListener {
            if (AuthUtils.isUserTokenPresent()) {
                if (create_fab_option.visibility == View.VISIBLE) {
                    dismissFab()
                } else {
                    showFab()
                }
            } else {
                initiateLogin(false)
            }
        }
        create_fab_option.findViewById<ConstraintLayout>(R.id.audio_room).setOnClickListener {
            dismissFab()
            CreateNewRoomDialogFragment.newInstance(
                true,
                AuthPrefsUtil.getPrimaryClubId(),
                emptyList(),
                this,
                com.rooms.network.data.roomdetails.RoomType.AUDIO

            ).show(
                childFragmentManager, tag
            )
        }

        create_fab_option.findViewById<ConstraintLayout>(R.id.chat_room).setOnClickListener {
            dismissFab()
            CreateNewRoomDialogFragment.newInstance(
                true,
                AuthPrefsUtil.getPrimaryClubId(),
                emptyList(),
                this,
                com.rooms.network.data.roomdetails.RoomType.CHAT
            ).show(
                childFragmentManager, tag
            )
        }

        fab_overlay.setOnClickListener {
            dismissFab()
        }

        claim_my_club_view.setOnClickListener {
            initiateLogin(false)
        }

        what_are_club_view.setOnClickListener {
            WhatAreClubsDialogFragment().show(
                this@RoomsListFragment.requireParentFragment()
                    .requireParentFragment().childFragmentManager, tag
            )
        }

        login_tv.setOnClickListener {
            initiateLogin(true)
        }

        what_are_clubs.setOnClickListener {
            WhatAreClubsDialogFragment().show(
                this@RoomsListFragment.requireParentFragment()
                    .requireParentFragment().childFragmentManager, tag
            )
        }
        room_list_swipe_container.setOnRefreshListener { fetchRoomsList() }

    }


    private fun checkForAnnouncements() {
        val announcement = RoomRemoteConfigHelper.getString(KEY_ROOM_ANNOUNCEMENT)
        val announcementTitle = RoomRemoteConfigHelper.getString(KEY_ROOM_ANNOUNCEMENT_TITLE)
        val announcementType = RoomRemoteConfigHelper.getString(KEY_ROOM_ANNOUNCEMENT_TYPE)


        announcement?.let {
            if (announcementType == AnnouncementType.UPDATE_PLAYSTORE.name || announcementType == AnnouncementType.UPDATE_IN_APP.name) {
                showAnnouncementBottomSheet(it, announcementTitle, announcementType)
            } else if (announcementType == AnnouncementType.UPDATE_PLAYSTORE_SOFT.name) {
                if (RandomUtils.showAppUpdateAnnouncement(
                        Prefs.getLong(
                            RandomUtils.APP_UPDATE_CHECK_TIMESTAMP,
                            0
                        ),
                        RoomRemoteConfigHelper.getLong(SOFT_UPDATE_COOLDOWN)?.toInt() ?: 120
                    )
                ) {
                    Prefs.putLong(
                        RandomUtils.APP_UPDATE_CHECK_TIMESTAMP,
                        System.currentTimeMillis()
                    )
                    showAnnouncementBottomSheet(it, announcementTitle, announcementType)
                }
            } else if (it.isNotEmpty()) {
                room_announcement.visibility = View.VISIBLE
                room_announcement.findViewById<TextView>(R.id.announcement_text).text =
                    if (announcementTitle.isNullOrEmpty()) it else announcementTitle
                room_announcement.setOnClickListener {
                    showAnnouncementBottomSheet(
                        announcement,
                        announcementTitle,
                        announcementType
                    )
                }

                TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)?.track(
                    requireContext(),
                    DRAW_ANNOUNCEMENT
                )
                if (Prefs.getString(ROOM_ANNOUNCEMENT) != it) {
                    Prefs.putString(ROOM_ANNOUNCEMENT, it)
                    showAnnouncementBottomSheet(it, announcementTitle, announcementType)
                }
            }
        }
    }

    private fun showAnnouncementBottomSheet(
        announcement: String,
        announcementTitle: String?,
        announcementType: String?
    ) {
        TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)?.track(
            requireContext(),
            OPEN_ANNOUNCEMENT
        )
        TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)?.track(
            requireContext(),
            RUN_CLUBS_OPEN_ANNOUNCEMENT
        )
        Handler(Looper.getMainLooper()).postDelayed({
            showAnnouncements(announcement, announcementTitle, announcementType)
        }, 500)
    }

    private fun showAnnouncements(
        announcement: String,
        announcementTitle: String?,
        announcementType: String?
    ) {
        if (isResumed) {
            val dialog =
                AnnouncementBottomSheet.newInstance(
                    announcement,
                    announcementTitle,
                    announcementType
                )
            if (announcementType == AnnouncementType.UPDATE_IN_APP.name || announcementType == AnnouncementType.UPDATE_PLAYSTORE.name) {
                dialog.isCancelable = false
            }
            dialog.show(childFragmentManager, "room_announcement_bottom_sheet")
        }
    }


    private fun wireObservers() {

        viewModel.linkSilentlyJoinSuccess.observe(viewLifecycleOwner) {
            if (it) {
                fetchRoomsList()
            }
        }
        viewModel.joinRoomDetails.observe(
            viewLifecycleOwner
        ) { state ->
            when (state) {
                is Success<JoinRoomResponse> -> {
                    gotoInvitedRoom(state.data)
                    viewModel._joinRoomDetails.value = null
                }
                is Loading -> {
                    loading_view.visibility = View.VISIBLE
                }
            }
        }
        with(viewModel) {
            joinClubDetails.observe(
                viewLifecycleOwner
            ) { state ->
                when (state) {
                    is Success<ClubDetailsResponse> -> {
                        onClubSelected(ClubSelected(state.data.data._id))
                        clearLastInvitedClubDetails()
                    }
                    is Loading -> {
                        loading_view.visibility = View.VISIBLE
                    }
                }
            }
            invitedRoomDetails.observe(
                viewLifecycleOwner
            ) { state ->
                when (state) {
                    is Success<RoomInviteResponse> -> {
                        showSignUpToJoinRoomDialog(state.data)
                        _invitedRoomDetails.value = null
                    }
                    is Loading -> {
                        loading_view.visibility = View.VISIBLE
                    }
                }
            }

            roomsHomeList.observe(
                viewLifecycleOwner,
                Observer { state ->
                    when (state) {
                        is Success<LiveEvent<RoomsHomeResponse>> -> {
                            room_list_swipe_container.isRefreshing = false
                            loading_view.visibility = View.GONE
                            error_view.visibility = View.GONE
                            roomList.visibility = View.VISIBLE
                            userUpdatedRoomList.clear()
                            val roomsHomeData = state.data.getContentIfNotHandled()
                            Log.d(
                                TAG,
                                "pusher channels  ${roomsHomeData?.data?.pusherChannels.toString()}"
                            )


                            roomsHomeData?.data?.activities?.let {
                                userUpdatedRoomList.addAll(it)
                                populateRoomList()
                            }

                            roomsHomeData?.data?.clubs?.toMutableList()?.let {
                                updatedClubsList = it
                                populateClubList()
                            }

                            val clubOptions = roomsHomeData?.data?.clubOptions
                            val clubIconsList = mutableListOf<ClubIcons>()
                            clubOptions?.iconUrls?.forEach {
                                clubIconsList.add(
                                    ClubIcons(
                                        0,
                                        it.iconSelectedUrl,
                                        it.iconUnselectedUrl
                                    )
                                )
                            }

                            saveClubIconsListInDB(clubIconsList)

                            val roomOptions = roomsHomeData?.data?.roomOptions
                            val roomIconsList = mutableListOf<RoomIcons>()
                            roomOptions?.iconUrls?.forEach {
                                roomIconsList.add(
                                    RoomIcons(
                                        0,
                                        it.iconSelectedUrl,
                                        it.iconUnselectedUrl
                                    )
                                )
                            }
                            saveRoomIconsListInDB(roomIconsList)
                            setupInAppHeaderNotification()

                            if (updatedClubsList.size > 0) {
                                Handler().postDelayed({
                                    showOnboardingCoachmark()
                                }, 3000)
                            }

                            roomsHomeData?.data?.pusherChannels?.let {
                                Prefs.putStringSet(Constants.ROOM_PUSHER_CHANNELS, it.toSet())
                            }
                        }
                        is Loading -> {
                            room_list_swipe_container.isRefreshing = true
                        }
                        else -> {
                            room_list_swipe_container.isRefreshing = false
                        }
                    }
                })
        }
        sharedViewModel.pusherRoomEvent.observe(viewLifecycleOwner) {
            onPusherRoomEvent(it.getContentIfNotHandled())
        }
        pollsViewModel.submitPollResponse.observe(viewLifecycleOwner) {
            if (it is Success<Any>) {
                roomListAdapter?.notifyDataSetChanged()
            }
        }

        viewModel.getMyClubs.observe(viewLifecycleOwner) {
            when (it) {
                is Success<MyClubsResponse> -> {
                    it.data.data?.let {
                        onMyClubsFetched(it.clubs)
                    }
                }
            }
        }
    }

    private fun showOnboardingCoachmark() {
        if (UserUtil.hasZapFeatureFlagEnabled()) {
            if (Coachmark.showCoachmark(COACHMARK_1_ROOM_ONBOARDING) && isVisible) {
                val clubOnboardingCoachmark by balloon(ClubOnboardingCoachmark::class)
//                    view, event -> Log.d("outside of ", "baloon touched") })
                val roomOnboardingCoachmark by balloon(RoomOnboardingCoachMark::class)
                clubOnboardingCoachmark?.showAlignBottom(
                    clubList?.findViewHolderForAdapterPosition(0)?.itemView ?: clubList
                )

                val next: TextView? =
                    clubOnboardingCoachmark?.getContentView()?.findViewById(R.id.next)
                val skip: TextView? =
                    clubOnboardingCoachmark?.getContentView()?.findViewById(R.id.skip)
                val done: TextView? =
                    roomOnboardingCoachmark?.getContentView()?.findViewById(R.id.done)

                next?.setOnClickListener {
                    clubOnboardingCoachmark?.dismiss()
                    roomList?.let {
                        roomOnboardingCoachmark?.showAlignBottom(
                            it.findViewHolderForAdapterPosition(0)?.itemView ?: it
                        )
                    }

                }

                skip?.setOnClickListener {
                    clubOnboardingCoachmark?.dismiss()
                }

                done?.setOnClickListener {
                    roomOnboardingCoachmark?.dismiss()
                }
            }
        }
    }

    private fun populateClubList() {
        val clubsList = mutableListOf<Club>()
        ownedClubList.clear()
        updatedClubsList.forEach {
            if (it.owner == true) {
                ownedClubList.add(it)
            }
        }
        clubsList.addAll(updatedClubsList)
        setUpClubAdapter(clubsList)
    }

    private fun onMyClubsFetched(myClubList: List<MyClubInfo>) {
        if (myClubList.isEmpty()) {
            setProfileIcon(null)
            return
        }
        if (AuthPrefsUtil.getPrimaryClubId().isEmpty()) {
            val primary = myClubList[0]
            setProfileIcon(primary.thumbnailUrl)
            saveDefaultClub(primary)
        } else {
            val primaryClub = myClubList.firstOrNull { it._id == AuthPrefsUtil.getPrimaryClubId() }
            if (primaryClub == null) {
                val primary = myClubList[0]
                setProfileIcon(primary.thumbnailUrl)
                saveDefaultClub(primary)
            } else {
                setProfileIcon(primaryClub.thumbnailUrl)
                saveDefaultClub(primaryClub)
            }
        }
        AuthPrefsUtil.saveClubsList(myClubList)
        if (UserUtil.hasZapFeatureFlagEnabled()) {

            if (ShowFeatureCoachmark.showNewFeatureCoachmark(FEATURE_NAME.COACHMARK_PROFILE_ICON)) {
                val sourceString =
                    "${getString(R.string.club_position_coachmark)}<b>${getString(R.string.explore_my_clubs)}</b>"
                showSimpleTextCoachmark(Html.fromHtml(sourceString), null, ivProfile)
            }
        }
    }

    fun saveDefaultClub(primary: MyClubInfo) {
        AuthPrefsUtil.savePrimaryClub(primary)
    }

    private fun setProfileIcon(uri: String?) {
        ivProfile.visibility = View.VISIBLE
        Glide.with(requireContext()).load(uri)
            .fitCenter()
            .error(R.drawable.ic_profile_placeholder)
            .transform(CenterCrop(), RoundedCorners(40))
            .placeholder(gg.turnip.streamer.R.drawable.ic_profile_placeholder)
            .into(ivProfile as ImageView)
    }

    private fun setUpClubAdapter(clubsList: MutableList<Club>) {
        if (clubList.adapter == null) {
            clubList.adapter = ClubListAdapter(
                context = requireContext(),
                clubList = clubsList,
                clubListItemSelectedListener = this
            )
        } else {
            (clubList.adapter as ClubListAdapter).onUpdatedClubList(clubsList)
        }
    }

    private fun populateRoomList() {
        val roomListWithType = mutableListOf<RoomsListWithType>()
        personalRoomList.clear()
        val allRoomsList = userUpdatedRoomList
        val currentJoinedChannel = getCurrentlyJoinedChannel()

        allRoomsList.let {
            login_signup_view.visibility = View.GONE

            what_are_clubs.visibility = View.VISIBLE
            if (AuthUtils.isUserTokenPresent()) {
                roomListWithType.add(
                    RoomsListWithType(
                        ContentType.ALL_ROOMS_HEADER,
                        "All Rooms"
                    )
                )
            } else {
                roomListWithType.add(
                    RoomsListWithType(
                        ContentType.ALL_ROOMS_HEADER,
                        "Explore Rooms"
                    )
                )
            }
            repeat(it.size) { count ->
                val roomActivity = allRoomsList[count]
                if (roomActivity.room == null) {
                    roomActivity.room = RoomShortInfo(
                        roomActivity._id,
                        roomActivity.name,
                        roomActivity.inviteDynamicLink,
                        roomActivity.thumbnailUrl,
                        roomActivity.agoraChannel,
                        false
                    )
                }
                roomActivity.room?.joined =
                    currentJoinedChannel == roomActivity.agoraChannel

                when (roomActivity.activityType) {
                    ActivityType.AUDIO_ROOM.type -> {
                        if (roomActivity.club == null) {
                            roomListWithType.add(
                                RoomsListWithType(
                                    ContentType.AUDIO_ROOMS_WITHOUT_CLUB,
                                    roomActivity
                                )
                            )
                        } else {
                            roomListWithType.add(
                                RoomsListWithType(
                                    ContentType.AUDIO_ROOMS_WITH_CLUB,
                                    roomActivity
                                )
                            )
                        }
                    }
                    ActivityType.CHAT_ROOM.type -> {
                        if (roomActivity.club == null) {
                            roomListWithType.add(
                                RoomsListWithType(
                                    ContentType.CHAT_ROOMS_WITHOUT_CLUB,
                                    roomActivity
                                )
                            )
                        } else {
                            roomListWithType.add(
                                RoomsListWithType(
                                    ContentType.CHAT_ROOMS_WITH_CLUB,
                                    roomActivity
                                )
                            )
                        }
                    }
                    ActivityType.POLL.type -> {
                        roomListWithType.add(
                            RoomsListWithType(
                                ContentType.POLL_ITEM,
                                roomActivity
                            )
                        )
                    }
                }
            }
            if (AuthUtils.isUserTokenPresent().not()) {
                login_signup_bottom_view.visibility = View.VISIBLE
                create_fab.visibility = View.GONE
                clubList.visibility = View.GONE

            } else {
                login_signup_bottom_view.visibility = View.GONE
                create_fab.visibility = View.VISIBLE
                clubList.visibility = View.VISIBLE
            }

            setRoomListAdapter(roomListWithType)
        }

    }

    private fun setRoomListAdapter(roomListWithType: MutableList<RoomsListWithType>) {
        if (roomListAdapter == null) {
            roomListAdapter = RoomListAdapter(
                requireContext(),
                roomListWithType,
                this,
                findNavController().currentDestination?.id,
                object : PollSelectionListener {
                    override fun onOptionSelection(pollId: String, optionId: String) {
                        roomListAdapter?.onPollResponseSubmitted(pollId)
                        pollsViewModel.submitPollResponse(
                            requireContext(),
                            pollId,
                            responseId = optionId
                        )
                    }

                    override fun deletePoll(pollId: String) {

                    }

                    override fun endPoll(pollId: String) {

                    }

                    override fun seeResponses(pollId: String) {

                    }

                }
            )
            roomList.adapter = roomListAdapter
        } else {
            roomList.adapter = roomListAdapter
            roomListAdapter?.updateRoomListData(roomListWithType)
        }
    }

    private fun onPusherRoomEvent(event: RoomPusherEvent?) {
        event?.payload?.let { eventMetadata ->
            var itemIndex = -1
            var roomInfo: RoomsActivity? = null
            userUpdatedRoomList.forEachIndexed { index, room ->
                if (eventMetadata._id == room._id) {
                    itemIndex = index
                    roomInfo = room
                }
            }
            if (itemIndex > -1 && roomInfo != null) {
                try {
                    userUpdatedRoomList[itemIndex] =
                        roomInfo!!.copy(
                            memberCount = eventMetadata.memberCount,
                            score = eventMetadata.score
                        )
                    userUpdatedRoomList.sortByDescending { it.score }
                } catch (e: Exception) {
                    Log.e(TAG, "onPusherRoomEvent: ${e.localizedMessage}", e)
                }
                populateRoomList()
            }
            var clubInfo: Club? = null
            var clubIndex = -1

            updatedClubsList.forEachIndexed { index, club ->
                if (club._id == eventMetadata.clubId) {
                    clubInfo = club
                    clubIndex = index
                }
            }
            if (clubIndex > -1 && clubInfo != null) {
                updatedClubsList[clubIndex] = clubInfo!!.copy(score = eventMetadata.clubScore)
                updatedClubsList.sortByDescending { it.score }
                populateClubList()
            }
        }
    }

    companion object {
        val dynamicLinkSuccessListener =
            OnSuccessListener<PendingDynamicLinkData> { pendingDynamicLinkData ->
                val deepLink = pendingDynamicLinkData.link
                handleDeeplinkURL(deepLink.toString())
            }

        val branchDeepLinkSuccessListener = { isClubInvite: Boolean, inviteCode: String ->
            this.isClubInvite = isClubInvite
            this.inviteCode = inviteCode
        }

        private fun handleDeeplinkURL(deepLink: String) {
            if (deepLink.contains("club")) {
                isClubInvite = true
                inviteCode = deepLink.replace("https://clubs.turnip.gg/", "")
            } else if (deepLink.contains("rooms")) {
                isClubInvite = false
                inviteCode = deepLink.replace("https://rooms.turnip.gg/", "")
            }
        }

        var inviteCode: String? = null
        var isClubInvite: Boolean = false
    }

    override fun onResume() {
        super.onResume()
        UserStateManager.registerAppStateListener(this)
        fetchRoomsList()
        try {
            setupInAppHeaderNotification()
        } catch (ise: IllegalStateException) {
            TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                ?.logExceptionWithMessage(ise, "RoomListFragment OnResume()")
        }
        checkForAnnouncements()
        if (AuthUtils.isUserTokenPresent()) {
            viewModel.getMyClubs()
        } else {
            setProfileIcon(null)
        }
        logFeedViewEvent()
    }

    private fun setupInAppHeaderNotification() {
        val currentlyJoinedRoomInfo = getCurrentJoinedRoomInfo()
        if (currentlyJoinedRoomInfo != null && currentlyJoinedRoomInfo.isJoined) {
            App.getAPI(InAppNotificationApi::class.java)?.showInAppHeaderNotification()
        } else {
            App.getAPI(InAppNotificationApi::class.java)?.hideInAppHeaderNotification()
        }

    }

    override fun onPause() {
        super.onPause()
        UserStateManager.removeAppStateListener(this)
        pageViewTimeStamp?.let {
            ZapEventTrackerHelper(requireContext()).trackPageViewDuration(
                eventName = Analytics.TRACK_VIEW_CLUBS_PAGE,
                startTime = pageViewTimeStamp,
                null,
                null
            )
        }
    }

    override fun onStop() {
        super.onStop()
        //to stop showing invited room details again and again in case when user is not logged in
        inviteCode = null
    }

    private fun showSignUpToJoinRoomDialog(roomInviteResponse: RoomInviteResponse) {
        if (!SignupToJoinRoomDialogFragment.newInstance(roomInviteResponse.data.room).isVisible)
            SignupToJoinRoomDialogFragment.newInstance(roomInviteResponse.data.room)
                .run {
                    show(
                        this@RoomsListFragment.requireParentFragment()
                            .requireParentFragment().childFragmentManager, tag
                    )
                }
    }

    private fun gotoInvitedRoom(data: JoinRoomResponse) {
        try {
            findNavController().navigate(
                RoomsListFragmentDirections.actionRoomsListFragmentToRoomDetailsContainerFragment(
                    data.data._id,
                    data.data.name,
                    data.data.agoraChannel,
                    data.data.thumbnailUrl,
                    false,
                    data.data.club?._id ?: ""
                )
            )
        } catch (e: Exception) {
            Log.e(TAG, "gotoInvitedRoom: ", e)
        }
    }

    override fun onRoomSelected(roomSelected: RoomSelected?, isNewleyCreatedRoom: Boolean) {
        if (AuthUtils.isUserTokenPresent()) {
            when {
                roomSelected == null -> {
                    initiateLogin(false)
                }
                isInAnotherRoom(roomSelected.agoraChannel) -> {
                    showSwitchChannelDialog(roomSelected, isNewleyCreatedRoom)
                }
                else -> launchRoomDetails(roomSelected, isNewleyCreatedRoom)
            }
        } else {
            initiateLogin(false)
        }
    }

    fun launchRoomDetails(roomSelected: RoomSelected, isNewleyCreatedRoom: Boolean) {
        if (UserUtil.checkExactAlarmPermissionGranted(requireActivity()).not()) {
            return
        }
        if (findNavController().currentDestination?.id == roomsListFragment) {
            val action =
                RoomsListFragmentDirections.actionRoomsListFragmentToRoomDetailsContainerFragment(
                    roomSelected._id,
                    roomSelected.name,
                    roomSelected.agoraChannel,
                    roomSelected.thumbnail_url,
                    isNewleyCreatedRoom,
                    roomSelected.clubId ?: ""
                )
            findNavController().navigate(action)

            AnalyticsApiImpl.trackOnFirebase(requireContext(), Analytics.FA_ENTER_ROOM, null)
            AnalyticsApiImpl.trackOnFacebook(requireContext(), Analytics.FA_ENTER_ROOM)
        }
    }

    private fun showSwitchChannelDialog(roomSelected: RoomSelected, isNewleyCreatedRoom: Boolean) {
        val dialog = RoomSwitchConfirmationDialogFragment.newInstance(roomSelected,
            object : RoomSwitchConfirmationListener {
                override fun onConfirmed(roomSelected: RoomSelected) {
                    leavePreviouslyJoinedRoom()
                    launchRoomDetails(roomSelected, isNewleyCreatedRoom)
                }
            })
        dialog.show(childFragmentManager, "room_switch_confirmation")
    }

    private fun leavePreviouslyJoinedRoom() {
        requireActivity().startService(Intent(context, RoomService::class.java).apply {
            action = RoomService.RoomAction.LEAVE_ROOM.name
        })
    }

    private fun initiateLogin(isLoggingIn: Boolean) {
        val loginDialog = SignInDialogFragment.newInstance(isLoggingIn)
        loginDialog.show(childFragmentManager, "login_fragment")
    }

    private fun getCurrentlyJoinedChannel(): String {
        val roomEvent = RoomRxBus.getLatestValue()
        if (roomEvent != null && roomEvent is RoomEvent && roomEvent.isJoined) {
            return roomEvent.channelKey ?: ""
        }
        return ""
    }

    // check if user has already joined any other channel currently
    private fun isInAnotherRoom(channel: String): Boolean {
        val roomEvent = RoomRxBus.getLatestValue()
        if (roomEvent != null && roomEvent is RoomEvent) {
            return roomEvent.channelKey != channel && roomEvent.isJoined
        }
        return false
    }


    private fun getCurrentJoinedRoomInfo(): RoomEvent? {
        val roomEvent = RoomRxBus.getLatestValue()
        if (roomEvent != null && roomEvent is RoomEvent && roomEvent.isJoined) {
            return roomEvent
        }
        return null
    }


    override fun onLoginStateChanged() {
        //refresh logic
        viewModel.reInitializeApiClient()
        if (Prefs.getBoolean(Constants.NEW_USER)) {
            showRoomClaimedFloatingNotification()
        }
        fetchRoomsList()
        if (Prefs.contains(Constants.ACCESS_TOKEN)) {
            subscribeToPusherChannels()
            viewModel.getMyClubs()
        }

        inviteCode?.let {
            openInviteCode(it)
        }

        if (Prefs.getBoolean(SILENTLY_JOIN_INVITE_LINK, false)) {
            if (AuthUtils.isUserTokenPresent()) {
                Prefs.putBoolean(SILENTLY_JOIN_INVITE_LINK, false)
                joinFirstInvitedLinkSilently()
            }
        }

    }

    override fun onUserLogout() {

    }

    private fun showRoomClaimedFloatingNotification() {
        val loginSuccessFloatingNotificationView =
            LoginSuccessFloatingNotificationView(requireContext())
        val view = loginSuccessFloatingNotificationView.getView()
        App.getAPI(InAppNotificationApi::class.java)?.setupInAppFloatingNotification(view)
        App.getAPI(InAppNotificationApi::class.java)?.showInAppFloatingNotification(5000)
    }

    private fun fetchRoomsList() {
        viewModel.getRoomsHomeList(requireActivity())
    }

    override fun onClubSelected(clubSelected: ClubSelected?) {
        openClubDetails(clubSelected?._id)
    }

    private fun openClubDetails(id: String?) {
        if (findNavController().currentDestination?.id == roomsListFragment) {
            val action =
                RoomsListFragmentDirections.actionRoomsListFragmentToClubDetailsFragment(
                    id ?: "")
            findNavController().navigate(action)
        }
    }

    private fun dismissFab() {
        create_fab.setImageResource(R.drawable.ic_fab_open)
        create_fab_option.visibility = View.GONE
        create_fab.backgroundTintList =
            ColorStateList.valueOf(resources.getColor(R.color.colorAccent))
        fab_overlay.visibility = View.GONE

    }

    private fun showFab() {
        create_fab.backgroundTintList =
            ColorStateList.valueOf(resources.getColor(R.color.turnipGreyBlack))
        create_fab.setImageResource(R.drawable.ic_fab_close)
        create_fab_option.visibility = View.VISIBLE
        fab_overlay.visibility = View.VISIBLE
    }


    override fun onShareButtonClicked(roomName: String, inviteDynamicLink: String) {
        if (!TextUtils.isEmpty(inviteDynamicLink)) {
            launchShareRoom(roomName,inviteDynamicLink,requireContext())
        }
    }

    override fun onNewRoomCreated(room: Room) {
        onRoomSelected(
            RoomSelected(
                room._id,
                room.agoraChannel,
                room.name,
                room.thumbnailUrl,
                room.club?._id
            ),
            true,
        )
    }

    fun onNewIntent(intent: Intent?) {
        intent?.let {
            val data = intent.dataString
            handleDeeplinkURL(data.toString())
            inviteCode?.let {
                handleInviteCode()
            }
        }
    }

    private fun subscribeToPusherChannels() {
        sharedViewModel.subscribeToSavedRoomChannels()
    }

    override fun startClubCreationFlow() {
        CreateNewClubDialogFragment.newInstance(true, null).show(
            childFragmentManager, tag
        )
    }

    private fun logFeedViewEvent() {
        pageViewTimeStamp = System.currentTimeMillis()
        ZapEventTrackerHelper(requireContext()).trackPageViewEvent(pageType = ZapContainerFragment.Companion.ZapFeedType.PROFILE.feedType)
    }

}