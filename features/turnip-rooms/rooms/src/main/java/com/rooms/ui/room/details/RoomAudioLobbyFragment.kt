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
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.GridLayoutManager.SpanSizeLookup
import androidx.recyclerview.widget.SimpleItemAnimator
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.FragmentRoomAudioLobbyBinding
import com.google.gson.Gson
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.rooms.firebaseDatabase.data.WatchPartyResponse
import com.rooms.network.data.audioLobby.ChangeUserAudioLobbyRoleRequest
import com.rooms.network.data.clubsettings.UpdateClubDetailsRequest
import com.rooms.network.data.editroom.EditAudioLobbySettings
import com.rooms.network.data.editroom.EditAudioLobbySettingsRequest
import com.rooms.network.data.pusher.RoomPusherEvent
import com.rooms.network.data.roomdetails.RoomDetailsResponse
import com.rooms.network.data.roomdetails.RoomInfo
import com.rooms.network.data.roomdetails.RoomMemberInfo
import com.rooms.network.reportUser.ReportUserRequest
import gg.turnip.realtime.firebaseDatabase.data.WatchPartyPlayerInfo
import com.rooms.service.RoomService
import com.rooms.service.event.*
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.bottomSheetDialog.AudioLobbyMemberOptionDialogFragment
import com.rooms.ui.bottomSheetDialog.AudioSource
import com.rooms.ui.bottomSheetDialog.ChangeAudioLobbySettingsDialogFragment
import com.rooms.ui.bottomSheetDialog.ChangeAudioSourceDialogFragment
import com.rooms.ui.main.RoomSharedViewModel
import com.rooms.ui.room.container.RoomDetailsContainerFragment
import com.rooms.ui.room.container.RoomDetailsContainerViewModel
import com.rooms.ui.room.report.ReportUserDialogFragment
import com.rooms.ui.room.report.RoomUserReportFragment
import com.rooms.ui.room.dialog.AddWatchPartyDialogFragment
import com.rooms.ui.room.roomreactions.RoomReactions
import com.rooms.ui.room.roomreactions.RoomReactionsPopUp
import com.rooms.ui.room.watchparty.utils.CustomUIController
import com.rooms.util.RoomCommonUtils
import com.rooms.util.RoomPrefsUtil
import com.rooms.util.RoomPrefsUtil.getUID
import com.skydoves.balloon.balloon
import com.turnip.rooms_api.RoomManager
import com.turnipstyle.util.RandomUtils.getYoutubeVideoIDFromURL
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.EventType
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import kotlinx.android.parcel.Parcelize
import kotlinx.android.synthetic.main.bottomview_room_details_control.*
import kotlinx.android.synthetic.main.bottomview_room_details_control.view.*
import kotlinx.android.synthetic.main.empty_audio_room_ghost_view.*
import kotlinx.android.synthetic.main.error_tryagain_room_details.*
import kotlinx.android.synthetic.main.fab_option_view.*
import kotlinx.android.synthetic.main.fragment_room_audio_lobby.*
import kotlin.collections.isNullOrEmpty as isNullOrEmpty1


private const val PERMISSIONS_REQUEST_CODE = 2121

@Parcelize
data class RoomDetailsArgs(
    val channelName: String,
    val channelKey: String,
    val roomID: String,
    val thumbnail: String,
    val token: String
) : Parcelable

const val ROOM_DETAILS_ARGS = "ROOM_DETIALS_ARGS"

class RoomAudioLobbyFragment : BaseNavFragment() {

    private val viewModel: RoomAudioLobbyViewModel by viewModels()
    private val sharedViewModel: RoomSharedViewModel by viewModels(ownerProducer = { requireActivity() })
    private val roomContainerViewModel: RoomDetailsContainerViewModel by viewModels(ownerProducer = { requireParentFragment() })

    private var args: RoomDetailsArgs? = null
    private var roomInfo: RoomInfo? = null
    private var rtmToken: String? = null
    private lateinit var binding: FragmentRoomAudioLobbyBinding
    private var micEnabled = false
    private var handRaised = false

    private var mRooMembersViewAdapter: RoomMembersViewAdapter? = null
    private var isJoined = false

    private val reactionBalloon by balloon(RoomReactionsPopUp::class)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        args = arguments?.getParcelable(ROOM_DETAILS_ARGS)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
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
        empty_room_invite_button.setOnClickListener {
            inviteUsingLink()
        }
        setUpReactionView()
    }

    private var customPlayerUiController : CustomUIController? = null

    private fun setUpYoutubeView(watchPartyResponse: WatchPartyResponse?) {
        val videoUrl: String? = watchPartyResponse?.url
        val youtubeID = getYoutubeVideoIDFromURL(videoUrl)
        if (youtubeID.isNotEmpty()) {
            playVideo(youtubeID,watchPartyResponse?.playerInfo)
        } else {
            closeYoutubePlayerOnEnd()
        }
    }

    private fun playVideo(youtubeID: String, playerInfo: WatchPartyPlayerInfo?) {
        youtube_player_view.visibility = View.VISIBLE
        if (customPlayerUiController == null) {
            cueVideo(youtubeID,playerInfo)
        } else {
            customPlayerUiController?.playVideo(getLifecycleForVideo(), youtubeID,  playerInfo)
        }
    }

    val watchPartyActions = object :CustomUIController.VideoCustomActions {

        override fun onCloseVideo() {
            removeWatchParty()
        }

        override fun onPlayerStateUpdate(playerInfo: WatchPartyPlayerInfo) {
            viewModel.updateWatchPartyPlayerInfo(args!!.channelKey,playerInfo)
        }

    }

    private fun removeWatchParty() {
        viewModel.deleteWatchParty(args!!.roomID)
    }

    private fun cueVideo(youtubeID: String, playerInfo: WatchPartyPlayerInfo?) {
        youtube_player_view.setOnDragListener { v, _ -> false }
        getLifecycleForVideo().addObserver(youtube_player_view)
        customPlayerUi = youtube_player_view.inflateCustomPlayerUi(R.layout.custom_youtube_controls)
        youtube_player_view.addYouTubePlayerListener(object : AbstractYouTubePlayerListener() {
            override fun onReady(youTubePlayer: YouTubePlayer) {
                customPlayerUiController = CustomUIController(
                    requireContext(),
                    customPlayerUi!!,
                    youTubePlayer,
                    youtube_player_view,
                    RoomCommonUtils.hasWatchPartyModifyAccess(roomInfo!!.permissions),
                    watchPartyActions
                )
                youtube_player_view.addFullScreenListener(customPlayerUiController!!)
                customPlayerUiController?.playVideo(getLifecycleForVideo(), youtubeID,  playerInfo)
            }
        })
    }

    var customPlayerUi : View? = null

    private fun getLifecycleForVideo() = lifecycle

    private fun setUpReactionView() {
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
                audio_room_reactions.isActivated = false
            }
        }
    }

    override fun onResume() {
        super.onResume()
        customPlayerUiController?.resumeIfPaused()
        updateView()
    }

    private fun updateView() {
        updateMembersView()
        updateSettingsView()
    }


    private fun initView() {
        initControlsView()
        val layoutManager = GridLayoutManager(requireContext(), 12)
        binding.membersView.layoutManager = layoutManager

        layoutManager.spanSizeLookup = object : SpanSizeLookup() {
            override fun getSpanSize(position: Int): Int {
                return when (mRooMembersViewAdapter?.getItemViewType(position)) {
                    RoomMemberViewType.PUBLISHER.value -> 4
                    RoomMemberViewType.AUDIENCE_HEADER.value -> 12
                    RoomMemberViewType.AUDIENCE.value -> 3
                    else -> 1
                }
            }
        }
        binding.membersView.layoutManager = layoutManager
        binding.roomContainerSwipe.setOnRefreshListener { onPullToRefresh() }
        binding.controlsView.watch_party_button.setOnClickListener { showWatchParty() }
    }

    private fun onPullToRefresh() {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.connectIfNotConnected()
        roomContainerViewModel.fetchRoomDetails(args?.roomID, requireActivity())
    }

    private fun updateMembersView() {
        Log.d(TAG, " #### updateMembersView: ")
        (parentFragment as RoomDetailsContainerFragment).updateHeaderView(roomInfo)
        if (roomInfo?.members?.isNotEmpty() == true) {
            entering_room.visibility = View.GONE
            //member's list
            roomInfo?.let {
                if (it.memberCount > 1) {
                    empty_room_invite_view.visibility = View.GONE
                } else {
                    empty_room_invite_view.visibility = View.VISIBLE
                    if (it.host) {
                        empty_room_invite_button.visibility = View.VISIBLE
                        empty_room_invite_image.setImageResource(R.drawable.owner_invite_icon)
                        empty_room_invite_text.text =
                            resources.getString(R.string.empty_audio_room_owner_invite_text)
                    }
                }
            }
            populateMembers()
        }
    }

    private fun populateMembers() {

        var muteState: Map<Int, Boolean>? = null
        var volumeState: Map<Int, Int>? = null
        var usersAudioOutputVolumeState: Map<Int, Int>? = null

        viewModel.roomStatusEvent.value?.let {
            if (it.channelKey == args?.channelKey) {
                muteState = it.userAudioState
                volumeState = it.userAudioVolume
                usersAudioOutputVolumeState = it.usersAudioOutputVolume
            }
        }

        if (mRooMembersViewAdapter == null) {
            mRooMembersViewAdapter = RoomMembersViewAdapter(
                requireContext(),
                emptyList<RoomMembersInfoWithViewType>().toMutableList(),
                muteState,
                volumeState,
                usersAudioOutputVolumeState,
                getUID(),
                object : RoomMembersViewAdapter.RoomMemberEventListener {
                    override fun onUserProfileClick(
                        user: RoomMemberInfo,
                        isMuted: Boolean
                    ) {
                        onUserImageTap(user, isMuted, roomInfo?.permissions)
                    }
                }
            )
            (binding.membersView.itemAnimator as SimpleItemAnimator).supportsChangeAnimations =
                false
            binding.membersView.adapter = mRooMembersViewAdapter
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
        mRooMembersViewAdapter?.updateMembersView(getMembersList())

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

    private fun getMembersList(): MutableList<RoomMemberInfo> {
        return roomInfo?.members?.toMutableList() ?: mutableListOf()
    }


    private fun wireObservers() {

        viewModel.memberRaiseHandResponse.observe(viewLifecycleOwner, Observer {
            when (it) {
                is Success -> {
                    binding.controlsView.hand_control.isEnabled = true
                    raiseHandToggleSuccess()
                }
                is Loading -> {
                    binding.controlsView.hand_control.isEnabled = false
                }
                is Error -> {
                    binding.controlsView.hand_control.isEnabled = true
                }
            }
        })

        roomContainerViewModel.roomDetails.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<RoomDetailsResponse>> { state ->
                when (state) {
                    is Success<RoomDetailsResponse> -> {
                        binding.roomContainerSwipe.isRefreshing = false
                        roomInfo = state.data.data
                        updateMicStatus()
                        updateSettingsView()
                        binding.errorView.visibility = View.GONE
                        binding.roomDetailsContainer.visibility = View.VISIBLE
                        if (roomInfo != null) {
                            if (roomInfo?.roomEntryAllowed == false) {
                                // if payment or registration is required,
                                // show locked view
                                if (roomInfo?.isBanned == true) {
                                    locked_state_view.visibility = View.VISIBLE
                                } else if (roomInfo?.hasRegistration == true) {
                                    getRegistrationItemDetails()?.run {
                                        if (registrationRequired || price > 0)
                                            locked_state_view.visibility = View.VISIBLE
                                    }
                                }

                                // else if roomEntryAllowed is false due to limited slot entry do nothing.
                                // we already make a background API call in RoomContainerFragment to buy a slot.
                                // Updated data will be available if, on that API call back and
                                // and the below else case will get executed.
                            } else {
                                if (roomInfo?.isBanned == true) {
                                    locked_state_view.visibility = View.VISIBLE
                                } else {
                                    rtmToken = roomInfo?.rtmToken
                                    joinAudioLobby()
                                }
                            }
                        }
                    }
                    is Loading -> {
                        entering_room.visibility = View.VISIBLE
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
            })

        viewModel.roomStatusEvent.observe(viewLifecycleOwner, Observer
        {
            updateView(it)
        })
        sharedViewModel.pusherRoomEvent.observe(viewLifecycleOwner, Observer {
            onPusherRoomEvent(it.getContentIfNotHandled())
        })
        viewModel.audioLobbySetting.observe(viewLifecycleOwner, Observer { state ->
            when (state) {
                is Success<RoomDetailsResponse> -> {
                    loading_view.visibility = View.GONE
                    roomContainerViewModel.updateRoomDetails(state.data)
                }
                is Loading -> {
                    loading_view.visibility = View.VISIBLE
                }
                is Failed -> {

                }
            }
        })
        viewModel.roomFirebaseDBData.observe(viewLifecycleOwner, Observer {
            if (it?.roomId == args?.roomID && it?.members != null) {
                roomInfo?.updateInfoFromFirebase(sortMemberList(it.members.values.toList()))

                updateView()
            }
        })

        viewModel.watchPartyFirebaseDBData.observe(viewLifecycleOwner, Observer {
            if (it == null && customPlayerUiController != null) {
                closeYoutubePlayerOnEnd()
            } else if (it?.roomId == args?.roomID ) {
                setUpYoutubeView(it)
            }
        })
    }

    private fun closeYoutubePlayerOnEnd() {
        customPlayerUiController?.onVideoEnd()
        youtube_player_view.visibility = View.GONE
        Toast.makeText(requireContext(),getString(R.string.watch_party_end),Toast.LENGTH_SHORT).show()
    }

    private fun sortMemberList(list: List<RoomMemberInfo>): List<RoomMemberInfo> {
        return list.sortedBy { it.score }
    }

    private fun toggleAudienceHand() {
        roomInfo?.let {
            viewModel.raiseHandForRoom(handRaised.not(), it._id, requireContext())
        }
    }

    private fun raiseHandToggleSuccess() {
        handRaised = !handRaised
        binding.controlsView.hand_control.isActivated = handRaised
    }

    private fun joinAudioLobby() {
        locked_state_view.visibility = View.GONE
        joinUpdateChannel(viewModel.roomStatusEvent.value)
        updateMembersView()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        customPlayerUiController?.onDestroy()
        customPlayerUiController = null
    }

    private fun onApiError() {
        binding.errorView.visibility = View.VISIBLE
        binding.roomDetailsContainer.visibility = View.GONE
        try_again_btn.setOnClickListener {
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
        }
        binding.controlsView.visibility = View.VISIBLE
    }

    private fun subscribeToFirebaseDB() {
        viewModel.subscribeToFirebaseDB(args?.channelKey)
    }

    private fun onPusherRoomEvent(event: RoomPusherEvent?) {
        event?.let {
            roomInfo?.let { info ->

                when (it.eventType) {
                    EventType.ROOM_UPDATE_MEMBERS.eventName -> {
                        if (it.payload?.members.isNullOrEmpty1().not()) {
                            info.updateData(it.payload)
                            updateMembersView()
                            updateControlView()
                        }
                    }
                    EventType.ROOM_TOGGLE_AUDIENCE.eventName -> {
                        info.updateAudienceSection(it.payload)
                        info.updatePublisher(it.payload)
                        updateView()

                    }
                }
            }
        }

    }

    private fun updateView(eventInfo: RoomEvent?) {
        Log.d(TAG, "#### updateView:")
        eventInfo?.let { roomEvent ->

            if (!roomEvent.isJoined && isJoined && roomEvent.channelKey == args?.channelKey) {
                viewModel.unsubscribeToFirebase(args!!.channelKey)
                onBackPressed()
                return
            } else {
                isJoined = true
            }

            when (roomEvent.updateType) {
                RoomUpdateType.MUTE_STATUS_CHANGE, RoomUpdateType.AUDIO_SOURCE_CHANGE -> {
                    binding.controlsView.mic_control.isActivated = roomEvent.micOn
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
                    //nothing
                }

                RoomUpdateType.USER_VOLUME_CHANGE -> {
                    mRooMembersViewAdapter?.updateUserAudioOutputVolumeInfo(roomEvent.usersAudioOutputVolume)
                }

                RoomUpdateType.REFRESH -> {
                    mRooMembersViewAdapter?.updateUserAudioOutputVolumeInfo(roomEvent.usersAudioOutputVolume)
                }


            }


            //hack to add self first
            val uid = getUID()

            if (roomInfo?.members?.isEmpty() == true || roomInfo?.members?.find { it.agoraUid == uid } == null) {
                roomInfo?.let { roomInfo ->
                    roomInfo.addMember(
                        RoomMemberInfo(
                            roomInfo._id,
                            RoomPrefsUtil.getUserFirstName(),
                            RoomPrefsUtil.getUserLastName(),
                            RoomPrefsUtil.getProfileUrl(),
                            getUID(),
                            roomInfo.publisher || !roomInfo.hasAudience,
                            roomInfo.host,
                            true,
                            roomInfo.role,
                            false,
                            1.0,
                            ""
                        )
                    )
                    Log.d(TAG, " #### added to list: ")

                    updateMembersView()
                }
            }
        }

    }

    private fun initControlsView() {
        updateMicStatus()
        binding.controlsView.mic_control.setOnClickListener { toggleMic() }
        binding.controlsView.hand_control.setOnClickListener { toggleAudienceHand() }
        binding.controlsView.leave.setOnClickListener { onLeaveChannelClick() }
        binding.controlsView.speaker_control.setOnClickListener {
            ChangeAudioSourceDialogFragment.newInstance(viewModel.audioSource).show(
                childFragmentManager, tag
            )
        }
        binding.controlsView.audio_room_reactions.setOnClickListener { onEmojiIconClicked() }
    }

    private fun updateMicStatus() {
        val event = RoomRxBus.getLatestValue()
        binding.controlsView.mic_control.isActivated =
            if (event is RoomEvent && event.channelKey == args?.channelKey) event.micOn else false
    }

    private fun onEmojiIconClicked() {
        reactionBalloon?.showAlignBottom(audio_room_reactions, 140, 0)
        audio_room_reactions.isActivated = true
    }

    private fun updateReaction(reaction: String) {
        viewModel.addReactionForRoom(args!!.roomID, reaction)
    }

    private fun updateSettingsView() {
        roomInfo?.let { roomInfo ->
            if (RoomCommonUtils.isAdminOrOwner(roomInfo.role)) {
                binding.controlsView.audio_room_settings.apply {
                    //TODO uncomment
                    //visibility = View.VISIBLE
                    setOnClickListener {
                        ChangeAudioLobbySettingsDialogFragment.newInstance(
                            roomInfo.hasAudience, roomInfo.memberCount,
                            audioRoomSettingListener
                        ).show(childFragmentManager, this@RoomAudioLobbyFragment.tag)
                    }
                }
            } else {
                binding.controlsView.audio_room_settings.visibility = View.GONE
            }
            binding.controlsView.watch_party_button.visibility = if (RoomCommonUtils.canAddWatchParty(roomInfo.permissions)) View.VISIBLE else View.GONE
            updateControlView()
        }
    }

    private fun updateMicControlVisibility(roomInfo: RoomInfo) {
        val showMic = roomInfo.publisher || !roomInfo.hasAudience
        if (showMic) {
            binding.controlsView.mic_control.visibility = View.VISIBLE
            binding.controlsView.hand_control.visibility = View.GONE
            if (handRaised) {
                raiseHandToggleSuccess()
            }
        } else {
            binding.controlsView.mic_control.visibility = View.GONE
            binding.controlsView.hand_control.visibility = View.VISIBLE
        }
    }

    private fun updateControlView() {
        roomInfo?.let {
            updateMicControlVisibility(it)
        }
    }

    private val audioRoomSettingListener = object :
        ChangeAudioLobbySettingsDialogFragment.AudioRoomSettingListener {
        override fun onDoneClicked(audienceEnabled: Boolean) {
            roomInfo?.let {
                if (audienceEnabled != it.hasAudience) {
                    viewModel.editAudioLobbySettings(
                        it._id, requireContext(),
                        EditAudioLobbySettingsRequest(
                            EditAudioLobbySettings(
                                "Room", audienceEnabled
                            )
                        )
                    )
                }
            }
        }

    }

    private fun onLeaveChannelClick() {
        requireActivity().startService(Intent(context, RoomService::class.java).apply {
            action = RoomService.RoomAction.LEAVE_ROOM.name
        })
    }

    private fun onInviteClicked() {
        inviteUsingLink()
    }

    private fun inviteUsingLink() {
        if (!TextUtils.isEmpty(roomInfo?.inviteDynamicLink)) {
            val shareRoomInviteLink = Intent(Intent.ACTION_SEND)
            shareRoomInviteLink.type = "text/*"
            shareRoomInviteLink.putExtra(
                Intent.EXTRA_TEXT,
                "Join ${roomInfo?.name} @ ${roomInfo?.inviteDynamicLink}"
            )
            val intent =
                Intent.createChooser(shareRoomInviteLink, "Invite Friends to your room")
            startActivity(intent)
        }
    }

    fun changeAudioSource(audioSource: AudioSource) {
        viewModel.audioSourceChanged(audioSource)
        requireActivity().startService(Intent(context, RoomService::class.java).apply {
            action =
                when (audioSource) {
                    AudioSource.SPEAKER -> {
                        binding.controlsView.speaker_control.setImageResource(R.drawable.ic_audio_speaker_enabled)
                        RoomService.RoomAction.SPEAKER_ON.name
                    }
                    AudioSource.PHONE -> {
                        binding.controlsView.speaker_control.setImageResource(R.drawable.ic_audio_phone_enabled)
                        RoomService.RoomAction.SPEAKER_OFF.name
                    }
                    AudioSource.AUDIO_OFF -> {
                        binding.controlsView.speaker_control.setImageResource(R.drawable.ic_audio_off_enabled)
                        RoomService.RoomAction.REMOTE_AUDIO_OFF.name
                    }
                }
        })
    }

    fun sendUserReport(userId: String, issue: String) {
        val reportUserRequest = ReportUserRequest(issue)
        roomInfo?._id?.let {
            RoomUserReportFragment.newInstance(reportUserRequest, it, userId).show(childFragmentManager, tag)
        }
    }

    private fun toggleMic() {
        requireActivity().startService(Intent(context, RoomService::class.java).apply {
            action =
                if (micEnabled) RoomService.RoomAction.MUTE_MIC.name else RoomService.RoomAction.ENABLE_MIC.name
        })
        micEnabled = !micEnabled
        binding.controlsView.mic_control.isActivated = micEnabled
    }

    private fun joinChannel() {
        val channelData = Bundle()
        channelData.putString(RoomService.AUTH_TOKEN, args?.token)
        channelData.putString(RoomService.CHANNEL_KEY, args?.channelKey)
        channelData.putString(RoomService.ROOM_ID, args?.roomID)
        channelData.putInt(RoomService.UID, getUID())
        channelData.putString(RoomService.CHANNEL_NAME, args?.channelName)
        channelData.putString(RoomService.THUMBNAIL, args?.thumbnail)
        channelData.putString(RoomService.RTM_TOKEN, rtmToken)
        channelData.putBoolean(RoomService.JOIN_CHANNEL_MUTED, shouldJoinMuted())
        channelData.putInt(RoomService.CLIENT_ROLE, clientRole())
        requireActivity().startService(Intent(context, RoomService::class.java).apply {
            action = RoomService.RoomAction.JOIN_ROOM.name
        }.putExtras(channelData))
        subscribeToFirebaseDB()
    }


    private fun shouldJoinMuted() = roomInfo?.joinMuted ?: true

    private fun clientRole(): Int {
        roomInfo?.let {
            if (RoomCommonUtils.isAdminOrOwner(it.role) || it.hasAudience.not() || roomInfo?.publisher == true) {
                return RoomManager.AGORA_CLIENT_ROLE_BROADCASTER
            }
            if (it.hasAudience)
                return RoomManager.AGORA_CLIENT_ROLE_AUDIENCE
        }

        return RoomManager.AGORA_CLIENT_ROLE_BROADCASTER
    }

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
            viewModel.removeMember(it._id, userId, requireContext())
        }
    }

    fun reportUser(userId: String) {
        ReportUserDialogFragment.newInstance(userId).show(childFragmentManager, tag)
    }

    fun banUser(userId: String) {
        roomInfo?.let {
            viewModel.banMember(it._id, userId, requireContext())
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
        viewModel.onDestroy()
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
        AddWatchPartyDialogFragment().show(childFragmentManager,tag)
    }

    fun addWatchParty(link: String) {
        viewModel.createWatchParty(args!!.roomID,link,getString(R.string.default_watchparty_title))
    }

}