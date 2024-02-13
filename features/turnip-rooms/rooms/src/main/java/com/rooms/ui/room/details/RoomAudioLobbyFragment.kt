package com.rooms.ui.room.details

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Parcelable
import android.text.TextUtils
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.GridLayoutManager.SpanSizeLookup
import androidx.recyclerview.widget.SimpleItemAnimator
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.FragmentRoomAudioLobbyBinding
import com.google.gson.Gson
import com.rooms.network.data.audioLobby.ChangeUserAudioLobbyRoleRequest
import com.rooms.network.data.clubsettings.UpdateClubDetailsRequest
import com.rooms.network.data.pusher.RoomPusherEvent
import com.rooms.network.data.roomdetails.RoomDetailsResponse
import com.rooms.network.data.roomdetails.RoomInfo
import com.rooms.network.data.roomdetails.RoomMemberInfo
import com.rooms.network.data.roomhome.RoomShortInfo
import com.rooms.network.reportUser.ReportUserRequest
import com.rooms.service.RoomService
import com.rooms.service.event.RoomEvent
import com.rooms.service.event.RoomRxBus
import com.rooms.service.event.RoomServiceEvent
import com.rooms.service.event.RoomServiceEventType
import com.rooms.service.event.RoomUpdateType
import com.rooms.service.event.UserVolumeUpdate
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.bottomSheetDialog.AudioLobbyMemberOptionDialogFragment
import com.rooms.ui.bottomSheetDialog.AudioSource
import com.rooms.ui.bottomSheetDialog.BlockUserBottomSheet
import com.rooms.ui.bottomSheetDialog.ChangeAudioSourceDialogFragment
import com.rooms.ui.bottomSheetDialog.RoomStatsBottomsheet
import com.rooms.ui.inAppNotification.InsideRoomHeaderNotificationView
import com.rooms.ui.main.RoomSharedViewModel
import com.rooms.ui.onboarding.FEATURE_NAME
import com.rooms.ui.onboarding.ShowFeatureCoachmark
import com.rooms.ui.onboarding.club.NewClubProfileIntroBottomSheet
import com.rooms.ui.room.container.RoomDetailsContainerFragment
import com.rooms.ui.room.container.RoomDetailsContainerViewModel
import com.rooms.ui.room.details.raisedhand.RaisedHandAdapter
import com.rooms.ui.room.details.raisedhand.RaisedHandBottomSheet
import com.rooms.ui.room.dialog.AddWatchPartyDialogFragment
import com.rooms.ui.room.report.ReportUserDialogFragment
import com.rooms.ui.room.report.RoomUserReportFragment
import com.rooms.ui.room.roomreactions.RoomReactions
import com.rooms.ui.room.roomreactions.RoomReactionsPopUp
import com.rooms.util.Analytics
import com.rooms.util.AudioRoomCommonUtils
import com.rooms.util.AudioRoomCommonUtils.clientRole
import com.rooms.util.AudioRoomCommonUtils.isAdminOrOwner
import com.skydoves.balloon.Balloon
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.in_app_notification.InAppNotificationApi
import gg.turnip.platform.App
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.EventType
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import kotlinx.parcelize.Parcelize
import kotlin.collections.isNullOrEmpty as isNullOrEmpty1


private const val PERMISSIONS_REQUEST_CODE = 2121

@Parcelize
data class RoomDetailsArgs(
    val channelName: String,
    val channelKey: String,
    val roomID: String,
    val thumbnail: String,
    val clubId: String
) : Parcelable

const val ROOM_DETAILS_ARGS = "ROOM_DETIALS_ARGS"

class RoomAudioLobbyFragment : BaseNavFragment(R.layout.fragment_room_audio_lobby) {

    private val viewModel: RoomAudioLobbyViewModel by viewModels(ownerProducer = { requireParentFragment().requireParentFragment() })
    private val sharedViewModel: RoomSharedViewModel by viewModels(ownerProducer = { requireActivity() })
    private val roomContainerViewModel: RoomDetailsContainerViewModel by viewModels(ownerProducer = { requireParentFragment() })

    private var args: RoomDetailsArgs? = null
    private var roomInfo: RoomInfo? = null
    private var rtmToken: String? = null
    private lateinit var binding: FragmentRoomAudioLobbyBinding
    private var micEnabled = false
    private var handRaised = false

    private var mRooMembersViewAdapter: RoomMembersViewAdapter? = null

    private var reactionBalloon: Balloon? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        args = arguments?.getParcelable(ROOM_DETAILS_ARGS)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        subscribeToFirebaseDB()

        binding =
            DataBindingUtil.inflate(inflater, R.layout.fragment_room_audio_lobby, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mRooMembersViewAdapter = null
        wireObservers()
        initView()
        viewModel.onCreate()
        binding.root.findViewById<View>(R.id.empty_room_invite_button).setOnClickListener {
            inviteUsingLink()
        }
        initializeRoomAdapter(null,null,null)
        if (ShowFeatureCoachmark.showNewFeatureCoachmark(FEATURE_NAME.BOTTOMSHEET_PROFILE_ONBOARDING)) {
            showClubProfileOnboarding()
        }
    }

    private fun showClubProfileOnboarding() {
        NewClubProfileIntroBottomSheet.newInstance().show(childFragmentManager,NewClubProfileIntroBottomSheet::class.java.simpleName)
    }

    private fun setUpReactionView() {

            reactionBalloon = RoomReactionsPopUp(isRoomModerator()).create(
                requireContext(),
                viewLifecycleOwner
            )
            reactionBalloon?.let {
                val reactionClickListener: View.OnClickListener = View.OnClickListener { view ->
                    when (view.id) {
                        R.id.love -> {
                            updateReaction(RoomReactions.LOVE.reaction)
                        }
                        R.id.laugh -> {
                            updateReaction(RoomReactions.LAUGH.reaction)
                        }
                        R.id.claps -> {
                            updateReaction(RoomReactions.CLAPS.reaction)
                        }
                        R.id.hundred -> {
                            updateReaction(RoomReactions.HUNDRED.reaction)
                        }
                        R.id.down_hand -> {
                            updateReaction(RoomReactions.HAND_DOWN.reaction)
                        }
                        R.id.poop -> {
                            updateReaction(RoomReactions.POOP.reaction)
                        }
                        else -> {
                            updateReaction(RoomReactions.NONE.reaction)
                        }
                    }
                    it.dismiss()
                }
                it.getContentView().findViewById<ImageView>(R.id.love)
                    .setOnClickListener(reactionClickListener)
                it.getContentView().findViewById<ImageView>(R.id.laugh)
                    .setOnClickListener(reactionClickListener)
                it.getContentView().findViewById<ImageView>(R.id.hundred)
                    .setOnClickListener(reactionClickListener)
                it.getContentView().findViewById<ImageView>(R.id.claps)
                    .setOnClickListener(reactionClickListener)
                it.getContentView().findViewById<ImageView>(R.id.poop)
                    .setOnClickListener(reactionClickListener)
                it.getContentView().findViewById<ImageView>(R.id.down_hand)
                    .setOnClickListener(reactionClickListener)
                it.getContentView().findViewById<ImageView>(R.id.none)
                    .setOnClickListener(reactionClickListener)

                it.setOnBalloonDismissListener {
                    updateExpandIcon(false, reactionsOpened = false)
                }
            }
    }

    private fun isRoomModerator() = isAdminOrOwner(roomInfo?.role ?: "")

    override fun onResume() {
        super.onResume()
        trackEnterAudioLobbyEvent()
        updateView()
    }

    private fun updateView() {
        updateMembersView()
        updateSettingsView()
    }


    private fun initView() {
        setUpReactionView()
        initControlsView()
        val layoutManager = GridLayoutManager(requireContext(), 12)
        binding.membersView.layoutManager = layoutManager

        layoutManager.spanSizeLookup = object : SpanSizeLookup() {
            override fun getSpanSize(position: Int): Int {
                return when (mRooMembersViewAdapter?.getItemViewType(position)) {
                    RoomMemberViewType.PUBLISHER.value -> 4
                    RoomMemberViewType.AUDIENCE_HEADER.value -> 12
                    RoomMemberViewType.AUDIENCE.value -> 3
                    else -> 3
                }
            }
        }
        binding.membersView.layoutManager = layoutManager
        binding.roomContainerSwipe.setOnRefreshListener { onPullToRefresh() }
        binding.root.findViewById<View>(R.id.watch_party_button).setOnClickListener { showWatchParty() }
    }

    private fun onPullToRefresh() {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.connectIfNotConnected()
        roomContainerViewModel.fetchRoomDetails(args?.roomID, requireActivity())
    }

    private fun updateMembersView() {
        Log.d(TAG, " #### updateMembersView: ")
        if (roomContainerViewModel.getMembersCount() > 0) {
            updateViewOnMemberCountUpdate()
            populateMembers()
        }
    }

    private fun updateViewOnMemberCountUpdate() {
        roomInfo?.let {
            if (roomContainerViewModel.getMembersCount() > 1) {
                binding.root.findViewById<View>(R.id.empty_room_invite_view).visibility = View.GONE
            } else {
                binding.root.findViewById<View>(R.id.empty_room_invite_view).visibility = View.VISIBLE
                if (it.host) {
                    binding.emptyRoomInviteView.emptyRoomInviteButton.visibility = View.VISIBLE
                    binding.emptyRoomInviteView.emptyRoomInviteImage.setImageResource(R.drawable.owner_invite_icon)
                    binding.emptyRoomInviteView.emptyRoomInviteText.text =
                        resources.getString(R.string.empty_audio_room_owner_invite_text)
                }
            }
            (parentFragment as RoomDetailsContainerFragment?)?.updateHeaderView(it)
        }
    }

    private fun populateMembers() {
        var muteState: Map<Int, Boolean>? = null
        var volumeState: Map<Int, Int>? = null
        var usersAudioOutputVolumeState: Map<Int, Int>? = null

        val data = RoomRxBus.getLatestValue();
        if (data is RoomEvent) {
                if (data.channelKey == args?.channelKey) {
                    muteState = data.userAudioState
                    volumeState = data.userAudioVolume
                    usersAudioOutputVolumeState = data.usersAudioOutputVolume
                }
        }

        if (mRooMembersViewAdapter == null) {
            initializeRoomAdapter(muteState, volumeState, usersAudioOutputVolumeState)
        } else {
            muteState?.let {
                mRooMembersViewAdapter?.muteStatusInfo = it
            }
            volumeState?.let {
                mRooMembersViewAdapter?.audioVolumeInfo = it
            }
            usersAudioOutputVolumeState?.let {
                mRooMembersViewAdapter?.usersAudioOutputVolumeInfo = it
            }
        }

        mRooMembersViewAdapter?.toggleAudienceSection(roomInfo?.hasAudience)
        mRooMembersViewAdapter?.updateMembersView()
    }

    private fun initializeRoomAdapter(
        muteState: Map<Int, Boolean>?,
        volumeState: Map<Int, Int>?,
        usersAudioOutputVolumeState: Map<Int, Int>?
    ) {
        mRooMembersViewAdapter = RoomMembersViewAdapter(
            requireActivity(),
            roomContainerViewModel.publisherList,
            roomContainerViewModel.audienceList,
            muteState,
            volumeState,
            usersAudioOutputVolumeState,
            AuthPrefsUtil.getUID(),
            object : RoomMembersViewAdapter.RoomMemberEventListener {
                override fun onUserProfileClick(
                    user: RoomMemberInfo,
                    isMuted: Boolean
                ) {
                    onUserImageTap(user, isMuted, roomInfo?.permissions)
                }
            },
            roomContainerViewModel.MEMBER_LIMIT,
            roomInfo?.roleIconMap
        )
        (binding.membersView.itemAnimator as SimpleItemAnimator).supportsChangeAnimations =
            false
        binding.membersView.adapter = mRooMembersViewAdapter
    }

    private fun onUserImageTap(
        user: RoomMemberInfo,
        isMuted: Boolean,
        permissionsList: List<String>?
    ) {
//        if (RoomCommonUtils.isAdminOrOwner(roomInfo?.role ?: "")) {
        AudioLobbyMemberOptionDialogFragment(
            user,
            roomInfo?.hasAudience ?: false,
            isMuted,
            permissionsList
        ).show(
            childFragmentManager,
            tag
        )
//        }
    }

    private fun wireObservers() {

        viewModel.memberRaiseHandResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success -> {
                    binding.controlsView.handControl.isEnabled = true
                }
                is Loading -> {
                    binding.controlsView.handControl.isEnabled = false
                }
                is Error -> {
                    binding.controlsView.handControl.isEnabled = true
                }

                else -> {}
            }
        }

        roomContainerViewModel.roomDetails.observe(
            viewLifecycleOwner
        ) { state ->
            when (state) {
                is Success<RoomDetailsResponse> -> {
                    binding.roomContainerSwipe.isRefreshing = false
                    val newRoomInfo = state.data.data
                    // retain publisher value
                    if (roomInfo != null) {
                        newRoomInfo.publisher = roomInfo!!.publisher
                    }
                    roomInfo = newRoomInfo
                    onRoomInfoUpdated()
                }
                is Loading -> {
                    Log.d(TAG, "room details Loading ")
                    binding.roomContainerSwipe.isRefreshing = true
                }
                is Failed -> {
                    onApiError()
                    binding.roomContainerSwipe.isRefreshing = false
                }
                else -> {
                    binding.roomContainerSwipe.isRefreshing = false
                }
            }
        }

        viewModel.roomStatusEvent.observe(viewLifecycleOwner) {
            updateView(it)
        }
        sharedViewModel.pusherRoomEvent.observe(viewLifecycleOwner) {
            onPusherRoomEvent(it.getContentIfNotHandled())
        }
        roomContainerViewModel.audioLobbySetting.observe(viewLifecycleOwner) { state ->
            when (state) {
                is Success<RoomDetailsResponse> -> {
                    binding.loadingView.rootView.visibility = View.GONE
                    roomContainerViewModel.updateRoomDetails(state.data)
                }
                is Loading -> {
                    binding.loadingView.rootView.visibility = View.VISIBLE
                }
                is Failed -> {

                }

                else -> {}
            }
        }

        roomContainerViewModel.roomMemberCountLiveData.observe(viewLifecycleOwner) { value ->
            onMemberCountUpdated()
            mRooMembersViewAdapter?.onMemberCountUpdated(value)
        }

        viewModel.audioReactionsData.observe(viewLifecycleOwner) {
            mRooMembersViewAdapter?.onLobbyReaction(it.userId,it.payload)
        }
    }

    private fun onRoomInfoUpdated() {
        updateMicStatus()
        updateSettingsView()
        binding.errorView.visibility = View.GONE
        binding.roomDetailsContainer.visibility = View.VISIBLE
        binding.enteringRoom.visibility = View.GONE
        if (roomInfo != null) {
            if (roomInfo?.isRoomEnded() == true) {
                showViewForEndedRoom()
            } else if (roomInfo?.roomEntryAllowed == false) {
                // if payment or registration is required,
                // show locked view
                if (roomInfo?.isBanned == true) {
                    binding.lockedStateView.visibility = View.VISIBLE
                } else if (roomInfo?.hasRegistration == true) {
                    getRegistrationItemDetails()?.run {
                        if (registrationRequired || price > 0)
                            binding.lockedStateView.visibility = View.VISIBLE
                    }
                }

                // else if roomEntryAllowed is false due to limited slot entry do nothing.
                // we already make a background API call in RoomContainerFragment to buy a slot.
                // Updated data will be available if, on that API call back and
                // and the below else case will get executed.
            } else {
                if (roomInfo?.isBanned == true) {
                    binding.lockedStateView.visibility = View.VISIBLE
                } else {
                    rtmToken = roomInfo?.rtmToken
                    joinAudioLobby()
                }
            }
            mRooMembersViewAdapter?.setRoleIcons(roomInfo?.roleIconMap)
            mRooMembersViewAdapter?.toggleAudienceSection(roomInfo?.hasAudience)
        }
    }

    private fun showViewForEndedRoom() {
        binding.roomDetailsContainer.visibility = View.GONE
        if (binding.roomEndedView.viewStub?.parent != null) {
            binding.roomEndedView.viewStub?.inflate()
        }
        if (AudioRoomCommonUtils.isAuthorisedToEndRoom(roomInfo?.permissions)) {
            binding.root.findViewById<View>(R.id.see_stats_cta).setOnClickListener {
                showRoomStatsBottomsheet()
            }
            binding.root.findViewById<View>(R.id.see_stats_btn).setOnClickListener {
                showRoomStatsBottomsheet()
            }
            binding.root.findViewById<TextView>(R.id.room_ended_title).text = getString(R.string.you_ended_room)
        } else {
            binding.root.findViewById<View>(R.id.see_stats_cta).visibility = View.GONE
            binding.root.findViewById<View>(R.id.see_stats_footer).visibility = View.GONE
        }
        
    }

    private fun showRoomStatsBottomsheet() {
        roomInfo?.let {
            RoomStatsBottomsheet.newInstance(it).show(childFragmentManager,RoomStatsBottomsheet::class.java.simpleName)
        }
    }


    private fun toggleAudienceHand() {
        roomInfo?.let {
            viewModel.raiseHandForRoom(handRaised.not(), it._id, requireContext())
        }
        trackRaiseHandEvent(if (handRaised) Analytics.TA_RAISE_HAND_EVENT else Analytics.TA_LOWER_HAND_EVENT)
    }


    private fun joinAudioLobby() {
        binding.lockedStateView.visibility = View.GONE
        joinUpdateChannel(viewModel.roomStatusEvent.value)
    }

    private fun onApiError() {
        binding.errorView.visibility = View.VISIBLE
        binding.roomDetailsContainer.visibility = View.GONE
        binding.errorView.findViewById<View>(R.id.try_again_btn).setOnClickListener {
            roomContainerViewModel.fetchRoomDetails(
                args?.roomID,
                requireActivity()
            )
        }
    }

    private fun joinUpdateChannel(event: RoomEvent?) {
        if (checkAudioPermission() && (event == null || !event.isJoined || event.channelKey != roomInfo?.agoraChannel)) {
            sharedViewModel.subscribeToSavedRoomChannels()
            joinChannel()
            setUpHeaderNotification()
        }
        binding.controlsView.root.visibility = View.VISIBLE
    }

    private fun setUpHeaderNotification() {
        roomInfo?.let {
            val insideRoomNotificationView = InsideRoomHeaderNotificationView(requireContext(), RoomShortInfo(_id = it._id,
                name = it.name,inviteDynamicLink = it.inviteDynamicLink,
                thumbnailUrl = it.thumbnailUrl, agoraChannel = it.agoraChannel,
                joined = true), it.club?._id ?: "")
            val view = insideRoomNotificationView.getView(true)
            App.getAPI(InAppNotificationApi::class.java)?.setupInAppHeaderNotification(view)
        }
    }

    private fun subscribeToFirebaseDB() {
        roomContainerViewModel.subscribeToFirebaseDB(args?.channelKey, args?.clubId,args?.roomID,object : RoomDetailsContainerViewModel.MembersEventListener {
            override fun onMemberJoined(memberInfo: RoomMemberInfo) {
                mRooMembersViewAdapter?.onMemberJoined(memberInfo)
                if (uid == memberInfo.agoraUid) {
                    selfUserUpdate(memberInfo)
                }
                onMemberCountUpdated()
            }

                override fun onMemberLeft(memberInfo: RoomMemberInfo) {
                    mRooMembersViewAdapter?.onMemberLeft(memberInfo)
                    onMemberCountUpdated()
                }

                override fun onMemberUpdated(memberInfo: RoomMemberInfo) {
                    mRooMembersViewAdapter?.onMemberUpdated(memberInfo)
                    if (uid == memberInfo.agoraUid) {
                        selfUserUpdate(memberInfo)
                    }
                }
            })

        args?.let {
            viewModel.subscribeForLobbyReactions(it.clubId,it.roomID)

        }
    }

    private fun selfUserUpdate(memberInfo: RoomMemberInfo) {
            roomInfo?.updateDataOnMemberUpdated(memberInfo)
            memberInfo.handRaised?.let {
                handRaised = it
            }
            updateSettingsView()
    }

    private fun onMemberCountUpdated() {
        updateViewOnMemberCountUpdate()
    }

    private fun onPusherRoomEvent(event: RoomPusherEvent?) {
        event?.let {
            roomInfo?.let { info ->

                when (it.eventType) {
                    EventType.ROOM_UPDATE_MEMBERS.eventName -> {
                        if (it.payload?.members.isNullOrEmpty1().not()) {
                            info.updateData(it.payload)
                        }
                    }

                    EventType.ROOM_TOGGLE_AUDIENCE_V2.eventName -> {
                        info.updateAudienceSection(it.payload)
                    }
                }
            }

        }

    }

    private fun updateView(eventInfo: RoomEvent?) {
        Log.d(TAG, "#### updateView:")
        eventInfo?.let { roomEvent ->
            when (roomEvent.updateType) {
                RoomUpdateType.MUTE_STATUS_CHANGE, RoomUpdateType.AUDIO_SOURCE_CHANGE -> {
                    binding.controlsView.micControl.isActivated = roomEvent.micOn
                    val audioSource =
                        if (!roomEvent.remoteAudioOn) AudioSource.AUDIO_OFF else if (roomEvent.speakerOn) AudioSource.SPEAKER else AudioSource.PHONE
                    if (audioSource != viewModel.audioSource) {
                        changeAudioSource(audioSource)
                    }
                    mRooMembersViewAdapter?.updateMuteInfo(roomEvent.userAudioState)
                }
                RoomUpdateType.AUDIO_INFO_CHANGE -> {
                    mRooMembersViewAdapter?.updateAudioInfo(roomEvent.userAudioVolume)
                }
                RoomUpdateType.MEMBER_COUNT_CHANGE, RoomUpdateType.JOIN_CHANNEL, RoomUpdateType.LEAVE_CHANNEL -> {
                    updateMicControlVisibility(eventInfo.isPublisher)
                }

                RoomUpdateType.USER_VOLUME_CHANGE -> {
                    mRooMembersViewAdapter?.updateUserAudioOutputVolumeInfo(roomEvent.usersAudioOutputVolume)
                }

                RoomUpdateType.REFRESH -> {
                    mRooMembersViewAdapter?.updateUserAudioOutputVolumeInfo(roomEvent.usersAudioOutputVolume)
                }
                RoomUpdateType.ROLE_CHANGE -> {
                    updateMicControlVisibility(eventInfo.isPublisher)
                }
            }
            //updateMembersView()
        }

    }

    val uid = AuthPrefsUtil.getUID()


    private fun initControlsView() {
        updateMicStatus()
        binding.controlsView.micControl.setOnClickListener { toggleMic() }
        binding.controlsView.handControl.setOnClickListener { toggleAudienceHand() }
        binding.controlsView.speakerControl.setOnClickListener {
            ChangeAudioSourceDialogFragment.newInstance(viewModel.audioSource).show(
                childFragmentManager, tag
            )
        }
        binding.controlsView.audioRoomReactions.setOnClickListener { onEmojiIconClicked() }
        binding.controlsView.raisedHands.setOnClickListener { onRaisedHandClicked() }
        binding.controlsView.shareRoom.setOnClickListener { onInviteClicked() }
    }


    private fun updateMicStatus() {
        val event = RoomRxBus.getLatestValue()
        binding.controlsView.micControl.isActivated =
            if (event is RoomEvent && event.channelKey == args?.channelKey) event.micOn else false
    }

    private fun onEmojiIconClicked() {
        updateExpandIcon(true, true)
        reactionBalloon?.showAlignBottom(requireView().findViewById(R.id.audio_room_reactions), 140, -16)
    }

    private fun onRaisedHandClicked() {
        RaisedHandBottomSheet.newInstance(args!!.channelKey,
            object : RaisedHandAdapter.ItemClickListener {
                override fun makeSpeakerClicked(roomMemberInfo: RoomMemberInfo) {
                    changeUserRole(
                        userId = roomMemberInfo.id,
                        isPublisher = roomMemberInfo.publisher.not()
                    )
                }
            }).show(childFragmentManager, "RaisedHandBottomSheet")
    }

    private fun updateExpandIcon(optionsOpened: Boolean, reactionsOpened: Boolean) {
        val resource = when {
            reactionsOpened -> {
                R.drawable.ic_emoji_icon_active
            }
            optionsOpened.not() -> {
                R.drawable.ic_more_actions
            }
            else -> {
                R.drawable.ic_more_actions_expanded
            }
        }
    }

    private fun updateReaction(reaction: String) {
        viewModel.addReactionForRoom(args!!.clubId,args!!.roomID, reaction)
    }

    private fun updateSettingsView() {
        roomInfo?.let { roomInfo ->
            binding.controlsView.watchPartyButton.visibility =
                if (AudioRoomCommonUtils.canAddWatchParty(roomInfo.permissions)) View.VISIBLE else View.GONE
            if (isRoomModerator() && roomInfo.hasAudience) {
                binding.controlsView.raisedHands.visibility = View.VISIBLE
            }
            updateControlView(roomInfo.publisher)
        }
    }

    private fun updateMicControlVisibility(isPublisher: Boolean) {
        if (isPublisher) {
            binding.controlsView.micControl.visibility = View.VISIBLE
            binding.controlsView.handControl.visibility = View.GONE
            handRaised = false
        } else {
            binding.controlsView.micControl.visibility = View.GONE
            binding.controlsView.handControl.visibility = View.VISIBLE
            binding.controlsView.handControl.isEnabled = true
            binding.controlsView.handControl.isActivated = handRaised
        }
    }

    private fun updateControlView(publisher: Boolean) {
            updateMicControlVisibility(publisher)
    }

    private fun onInviteClicked() {
        inviteUsingLink()
    }

    private fun inviteUsingLink() {
        if (!TextUtils.isEmpty(roomInfo?.inviteDynamicLink)) {
            AudioRoomCommonUtils.launchShareRoom(roomInfo!!.name, roomInfo!!.inviteDynamicLink, requireContext())
        }
    }

    fun changeAudioSource(audioSource: AudioSource) {
        viewModel.audioSourceChanged(audioSource)
        requireActivity().startService(Intent(context, RoomService::class.java).apply {
            action =
                when (audioSource) {
                    AudioSource.SPEAKER -> {
                        binding.controlsView.speakerControl.setImageResource(R.drawable.ic_audio_speaker_enabled)
                        RoomService.RoomAction.SPEAKER_ON.name
                    }
                    AudioSource.PHONE -> {
                        binding.controlsView.speakerControl.setImageResource(R.drawable.ic_audio_phone_enabled)
                        RoomService.RoomAction.SPEAKER_OFF.name
                    }
                    AudioSource.AUDIO_OFF -> {
                        binding.controlsView.speakerControl.setImageResource(R.drawable.ic_audio_off_enabled)
                        RoomService.RoomAction.REMOTE_AUDIO_OFF.name
                    }
                }
        })
    }

    fun sendUserReport(userId: String, issue: String) {
        val reportUserRequest = ReportUserRequest(issue)
        roomInfo?._id?.let {
            RoomUserReportFragment.newInstance(reportUserRequest, it, userId)
                .show(childFragmentManager, tag)
        }
    }

    private fun toggleMic() {
        requireActivity().startService(Intent(context, RoomService::class.java).apply {
            action =
                if (micEnabled) RoomService.RoomAction.MUTE_MIC.name else RoomService.RoomAction.ENABLE_MIC.name
        })
        micEnabled = !micEnabled
        binding.controlsView.micControl.isActivated = micEnabled
    }

    private fun joinChannel() {
        val channelData = Bundle()
        channelData.putString(RoomService.AUTH_TOKEN, roomInfo?.token)
        channelData.putString(RoomService.CHANNEL_KEY, args?.channelKey)
        channelData.putString(RoomService.ROOM_ID, args?.roomID)
        channelData.putString(RoomService.CLUB_ID, args?.clubId)
        channelData.putInt(RoomService.UID, AuthPrefsUtil.getUID())
        channelData.putString(RoomService.CHANNEL_NAME, args?.channelName)
        channelData.putString(RoomService.THUMBNAIL, args?.thumbnail)
        channelData.putString(RoomService.RTM_TOKEN, rtmToken)
        channelData.putBoolean(RoomService.JOIN_CHANNEL_MUTED, shouldJoinMuted())
        channelData.putInt(RoomService.CLIENT_ROLE, clientRole(roomInfo))
        requireActivity().startService(Intent(context, RoomService::class.java).apply {
            action = RoomService.RoomAction.JOIN_ROOM.name
        }.putExtras(channelData))
        populateMembers()
    }


    private fun shouldJoinMuted() = roomInfo?.joinMuted ?: true

    private fun checkAudioPermission(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.RECORD_AUDIO
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(
                arrayOf(Manifest.permission.RECORD_AUDIO),
                PERMISSIONS_REQUEST_CODE
            )
            return false
        }
        return true
    }

    fun kickUser(userId: String) {
        roomInfo?.let {
            roomContainerViewModel.removeMember(it._id, userId, requireContext())
        }
    }

    fun reportUser(userId: String) {
        ReportUserDialogFragment.newInstance(userId).show(childFragmentManager, tag)
    }

    fun banUser(userId: String) {
        roomInfo?.let {
            roomContainerViewModel.banMember(it._id, userId, requireContext())
        }
    }

    fun muteUser(userId: String) {
        roomInfo?.let {
            viewModel.muteMember(it._id, userId, requireContext())
        }

    }

    fun changeUserRole(userId: String, isPublisher: Boolean) {
        roomInfo?.let {
            viewModel.changeMemberRole(
                it._id,
                userId,
                ChangeUserAudioLobbyRoleRequest(isPublisher),
                requireContext()
            )
        }
    }

    fun updateUserClubLevelRole(userId: String, makeAdmin: Boolean) {
        roomInfo?.club?._id?.let {
            viewModel.updateRole(
                it, userId,
                UpdateClubDetailsRequest(if (makeAdmin) "admin" else "user"),
                requireContext()
            )
        }

    }

    fun blockUser(userName: String?) {
        BlockUserBottomSheet.newInstance(
            userName ?: "user",
            object : BlockUserBottomSheet.BlockUSerBottomSheetListener {
                override fun showBlockUserNotification(userName: String?) {
                    (parentFragment as RoomDetailsContainerFragment).showInternalNotificationView(
                        "$userName is blocked and won’t be able to see your profile or send you a direct message.",
                        R.color.turnipLightYellow
                    )

                }

            }).show(childFragmentManager, tag)
    }

    fun changeOtherMemberAudioVolume(uid: String, agorId: Int, volume: Int) {
        val userVolumeUpdate = Gson().toJson(UserVolumeUpdate(uid, agorId, volume))
        RoomRxBus.publish(
            RoomServiceEvent(
                userVolumeUpdate,
                RoomServiceEventType.USER_VOLUME_CHANGED
            )
        )
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSIONS_REQUEST_CODE && grantResults.isNotEmpty()
            && grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            joinChannel()
        }
    }

    override fun onDestroy() {
        args?.let {
            viewModel.unSubscribeToLobbyReactions(it.clubId,it.roomID)
        }
        super.onDestroy()
    }

    companion object {
        const val TAG = "RoomsDetailsFragment"

        fun newInstance(roomDetailsArgs: RoomDetailsArgs?) =
            RoomAudioLobbyFragment().apply {
                roomInfo = null
                arguments = Bundle().apply {
                    putParcelable(ROOM_DETAILS_ARGS, roomDetailsArgs)
                }
            }
    }

    private fun getRegistrationItemDetails() =
        roomInfo?.registrationDetails?.firstOrNull { it.type == "roomEntry" }

    private fun showWatchParty() {
        AddWatchPartyDialogFragment().show(childFragmentManager, tag)
    }

    fun addWatchParty(link: String) {
        roomContainerViewModel.createWatchParty(
            args!!.roomID,
            link,
            getString(R.string.default_watchparty_title)
        )
    }

    fun trackRaiseHandEvent(eventName: String) {
        roomInfo?.let {
            val properties = listOf<Property>(
                Property("club_id", it.club?._id ?: ""),
                Property("room_id", it._id),
                Property("current_users", roomContainerViewModel.getMembersCount().toString())
            )
            context?.let { it -> AnalyticsApiImpl.trackOnFirebase(it, eventName, properties) }
        }
    }

    fun trackEnterAudioLobbyEvent() {

        roomInfo?.let {
            val properties = listOf<Property>(
                Property("club_id", it.club?._id ?: ""),
                Property("room_id", it._id),
                Property("current_users", roomContainerViewModel.getMembersCount().toString()),
                Property("user_id", AuthPrefsUtil.getUserId())
            )
            AnalyticsApiImpl.trackOnFirebase(
                requireContext(),
                Analytics.TA_ENTER_AUDIO_LOBBY_V2,
                properties
            )
        }
    }


}