package com.rooms.ui.room.container

import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.util.DisplayMetrics
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.viewpager2.widget.ViewPager2
import by.kirich1409.viewbindingdelegate.viewBinding
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.FragmentRoomDetailsContainerBinding
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.FullscreenListener
import com.rooms.appState.PusherEventListener
import com.rooms.firebaseDatabase.data.PollInfoData
import com.rooms.firebaseDatabase.data.WatchPartyResponse
import com.rooms.network.data.editroom.ChatSettingData
import com.rooms.network.data.editroom.EditAudioLobbySettings
import com.rooms.network.data.editroom.EditAudioLobbySettingsRequest
import com.rooms.network.data.editroom.EditChatSettingsRequest
import com.rooms.network.data.pusher.RoomPusherEvent
import com.rooms.network.data.registration.DoRegistrationResponse
import com.rooms.network.data.registration.DoRoomRegistrationRequest
import com.rooms.network.data.roomdetails.ChatModeration
import com.rooms.network.data.roomdetails.RegistrationDetails
import com.rooms.network.data.roomdetails.RegistrationState
import com.rooms.network.data.roomdetails.RoomDetailsResponse
import com.rooms.network.data.roomdetails.RoomInfo
import com.rooms.network.data.roomdetails.RoomState
import com.rooms.network.data.roomdetails.RoomType
import com.rooms.service.RoomService
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.bottomSheetDialog.ChangeAudioLobbySettingsDialogFragment
import com.rooms.ui.bottomSheetDialog.ChangeChatSettingsDialogFragment
import com.rooms.ui.bottomSheetDialog.ConfirmEndRoomClubBottomsheet
import com.rooms.ui.bottomSheetDialog.RoomEndedBottomsheet
import com.rooms.ui.room.chat.RoomChatFragment
import com.rooms.ui.room.details.RoomAudioLobbyFragment
import com.rooms.ui.room.details.RoomDetailsArgs
import com.rooms.ui.room.dialog.LeaveRoomDialogFragment
import com.rooms.ui.room.dialog.RoomOptionDialogFragment
import com.rooms.ui.room.donation.RoomDonationFragment
import com.rooms.ui.room.info.RoomInfoFragment
import com.rooms.ui.room.leaderboard.RoomLeaderboardFragment
import com.rooms.ui.room.polls.PollsBottomsheetFragment
import com.rooms.ui.room.report.ReportClubOrRoomFragment
import com.rooms.ui.room.report.ReportRoomOrClubBottomSheet
import com.rooms.ui.room.watchparty.utils.CustomUIController
import com.rooms.ui.settings.DeleteConfirmBottomSheet
import com.rooms.ui.settings.RoomSettingsFragment
import com.rooms.util.Analytics
import com.rooms.util.AudioRoomCommonUtils
import com.turnipstyle.UiUtil.dpToPx
import com.turnipstyle.util.RandomUtils
import com.turnipstyle.util.RandomUtils.isLandscapeMode
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.auth.util.Prefs
import gg.turnip.in_app_notification.InAppNotificationApi
import gg.turnip.platform.App
import gg.turnip.realtime.EventType
import gg.turnip.realtime.firebaseDatabase.data.WatchPartyPlayerInfo
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.ui.overlay.expanded.panel.donationOverlay.DonationEntity
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.RandomUtils.getScreenHeight
import gg.turnip.streamer.utils.RandomUtils.getScreenWidth
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers
import io.reactivex.rxjava3.disposables.Disposable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch


class RoomDetailsContainerFragment : BaseNavFragment(R.layout.fragment_room_details_container),
    RoomOptionDialogFragment.RoomOptionDialogListener {

    val navigationArgs: RoomDetailsContainerFragmentArgs by navArgs()

    private val roomDetailsContainerViewModel: RoomDetailsContainerViewModel by viewModels(ownerProducer = { this })
    private val headerTextList = mutableListOf<TextView>()

    private var roomInfo: RoomInfo? = null
    private var badgeCounter = 0
    private var lastSelectedPage = 0
    var roomPusherEventDisposable: Disposable? = null
    var donationPusherEventDisposable: Disposable? = null
    lateinit var roomDetailsFragmentList: MutableList<Fragment>
    var navigationHeaderSize: Int = 0

    val mBinding : FragmentRoomDetailsContainerBinding by viewBinding(
        FragmentRoomDetailsContainerBinding::bind)


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        roomDetailsContainerViewModel.subscribeToPolls(navigationArgs.roomID,navigationArgs.clubId)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        App.getAPI(InAppNotificationApi::class.java)?.hideInAppHeaderNotification()
        mBinding.backIcon.setOnClickListener {
            if(roomInfo?.roomType == RoomType.CHAT.value) {
                val properties = listOf<Property>(
                    Property("club_id", roomInfo?.club?._id ?: ""),
                    Property("room_id", roomInfo?._id?:""),
                    Property("user_id", AuthPrefsUtil.getUserId())
                )
                AnalyticsApiImpl.trackOnFirebase(requireContext(), Analytics.TA_LEAVE_CHATROOM, properties)

            }
            onBackPressed()
        }
        roomDetailsContainerViewModel.onCreate()
        wireObserver()
        wireListeners()
        subscribeToPusherEvent()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        updateOnOrientation()
    }

    private fun updateOnOrientation() {
        val params = mBinding.youtubePlayerViewContainer.layoutParams
        if (isLandscapeMode(this)) {
            mBinding.infoContainer.visibility = View.GONE
            mBinding.viewPager.visibility = View.GONE
            val height = getScreenHeight()
            val width = getScreenWidth()
            Log.d(TAG, "updateOnOrientation: height $height width : $width")
            params.height = height - dpToPx(60f, requireContext())
            mBinding.pollCountContainer.visibility = View.GONE
        } else {
            params.height = FrameLayout.LayoutParams.WRAP_CONTENT
            mBinding.infoContainer.visibility = View.VISIBLE
            mBinding.viewPager.visibility = View.VISIBLE
            mBinding.pollCountContainer.visibility = if (roomDetailsContainerViewModel.isPollsAdded()) View.VISIBLE else View.GONE
        }
        customPlayerUiController?.toggleFullScreen()
        mBinding.youtubePlayerViewContainer.layoutParams = params
    }

    private var customPlayerUiController: CustomUIController? = null

    val watchPartyActions = object : CustomUIController.VideoCustomActions {

        override fun onCloseVideo() {
            removeWatchParty()
        }

        override fun onPlayerStateUpdate(playerInfo: WatchPartyPlayerInfo) {
            roomDetailsContainerViewModel.updateWatchPartyPlayerInfo(
                navigationArgs.channelKey,
                playerInfo
            )
        }

        override fun requestOrientationChange() {
            toggleOrientation()
        }

    }

    fun toggleOrientation() {
        requireActivity().requestedOrientation =
            if (isLandscapeMode(this@RoomDetailsContainerFragment))
                ActivityInfo.SCREEN_ORIENTATION_PORTRAIT else ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
    }

    private fun removeWatchParty() {
        roomDetailsContainerViewModel.deleteWatchParty(navigationArgs.roomID)
    }

    private fun cueVideo(youtubeID: String, playerInfo: WatchPartyPlayerInfo?) {
        mBinding.youtubePlayerView.setOnDragListener { v, _ -> false }
        getLifecycleForVideo().addObserver(mBinding.youtubePlayerView)
        customPlayerUi = mBinding.youtubePlayerView.inflateCustomPlayerUi(R.layout.custom_youtube_controls)
        customPlayerUiController = CustomUIController(
            requireContext(),
            customPlayerUi!!,
            mBinding.youtubePlayerView,
            AudioRoomCommonUtils.hasWatchPartyModifyAccess(roomInfo?.permissions ?: emptyList()),
            watchPartyActions,
            getLifecycleForVideo()
        )
        customPlayerUiController?.playVideoOnReady(youtubeID, playerInfo)

        mBinding.youtubePlayerView.addYouTubePlayerListener(customPlayerUiController!!)
        mBinding.youtubePlayerView.addFullscreenListener(object : FullscreenListener {
            override fun onEnterFullscreen(fullscreenView: View, exitFullscreen: () -> Unit) {
            }

            override fun onExitFullscreen() {
            }
        })

    }

    var customPlayerUi: View? = null

    private fun getLifecycleForVideo() = lifecycle

    private fun setUpYoutubeView(watchPartyResponse: WatchPartyResponse?) {
        val videoUrl: String? = watchPartyResponse?.url
        val youtubeID = RandomUtils.getYoutubeVideoIDFromURL(videoUrl)
        if (youtubeID.isNotEmpty()) {
            playVideo(youtubeID, watchPartyResponse?.playerInfo)
        } else {
            closeYoutubePlayerOnEnd()
        }
        mBinding.viewPager.isUserInputEnabled = false
    }

    private fun closeYoutubePlayerOnEnd() {
        customPlayerUiController?.onVideoEnd()
        mBinding.youtubePlayerViewContainer.visibility = View.GONE
        Toast.makeText(requireContext(), getString(R.string.watch_party_end), Toast.LENGTH_SHORT)
            .show()
        mBinding.viewPager.isUserInputEnabled = true
        if (isLandscapeMode(this)) {
            toggleOrientation()
        }
    }

    private fun playVideo(youtubeID: String, playerInfo: WatchPartyPlayerInfo?) {
        mBinding.youtubePlayerViewContainer.visibility = View.VISIBLE
        if (customPlayerUiController == null) {
            cueVideo(youtubeID, playerInfo)
        } else {
            customPlayerUiController?.playVideoOnReady(youtubeID, playerInfo)
        }
    }

    override fun onDestroyView() {
        Log.d(TAG, "onDestroyView: ")
        super.onDestroyView()
        if (roomPusherEventDisposable?.isDisposed == false) {
            roomPusherEventDisposable?.dispose()
        }
        customPlayerUiController?.onDestroy()
        customPlayerUiController = null
    }


    private fun subscribeToPusherEvent() {
        roomPusherEventDisposable = PusherEventListener.getRoomPusherEventObservable()
            .subscribeOn(AndroidSchedulers.mainThread()).subscribe {
                onRoomPusherEvent(it)
            }

        donationPusherEventDisposable = PusherEventListener.getDonationPusherEventObservable()
            .subscribeOn(AndroidSchedulers.mainThread()).subscribe {
                onDonationPusherEvent(it)
            }
    }

    private fun onDonationPusherEvent(donationPusherEvent: DonationEntity?) {
        donationPusherEvent?.let {
            when (it.eventType) {
                EventType.DONATION.eventName -> {
                    if (isVisible)
                        showDonationToast(it.user?.name, it.payload?.donation?.imageUrlApp)

                }
            }
        }

    }

    private fun onRoomPusherEvent(pusherEvent: RoomPusherEvent?) {
        pusherEvent?.let {
            val isSameClub = it.payload?.clubId == roomInfo?.club?._id
            val isSameRoom = it.payload?._id == roomInfo?._id

            when (it.eventType) {
                EventType.UPDATE_PUBLISHER.eventName -> {
                    Log.d("RoleSwitched", " ${it}")
                    if (it.payload?.publisher == true) {
                        activity?.runOnUiThread {
                            showInternalNotificationView(
                                it.payload.toast,
                                R.color.green_internal_notification_background
                            )
                        }
                    } else {
                        activity?.runOnUiThread {
                            showInternalNotificationView(
                                it.payload?.toast,
                                R.color.turnipPink
                            )
                        }
                        Log.d("RoleSwitched", " ${it}")
                    }
                }
                EventType.ROOM_UPDATE.eventName -> {
                    if (isSameRoom) {
                        it.payload?.let { meta ->
                            roomInfo?.updateAllData(meta)
                            updateViewOnRoomInfoUpdate()
                        }
                    }
                    return
                }
                EventType.CLUB_ROLE_CHANGE.eventName -> {
                    if (isSameClub) {
                        roomInfo?.updateRole(payload = it.payload)
                        updateViewOnRoomInfoUpdate()
                    }
                    return
                }
                EventType.KICK_ROOM.eventName -> {
                    onLeaveChannelClick()
                }

                else -> {
                    // do Nothing
                }
            }
        }
    }

    private fun showDonationToast(userName: String?, donationStickerUrl: String?) {
        context?.let {
            GlobalScope.launch(Dispatchers.Main) {
                val layoutInflater =
                    LayoutInflater.from(it)
                        .inflate(
                            R.layout.donation_custom_toast_message_view,
                            null
                        ) as ConstraintLayout
                (layoutInflater.findViewById<TextView>(R.id.donationToastTv)).text =
                    "$userName donated a sticker"

                Glide.with(it).load(donationStickerUrl)
                    .transform(CenterCrop(), RoundedCorners(88))
                    .into(layoutInflater.findViewById<ImageView>(R.id.donationToastIv))
                val toast = Toast(it)
                toast.duration = Toast.LENGTH_LONG
                toast.setGravity(Gravity.BOTTOM or Gravity.HORIZONTAL_GRAVITY_MASK, 0, 300)
                toast.view = layoutInflater //setting the view of custom toast layout
                Log.d(TAG, "Toast.show() called")
                toast.show()
            }
        }

    }

    private fun updateChildFragmentsView() {
        updateHeaderView(roomInfo)
        setupView()
        if (this::roomDetailsFragmentList.isInitialized) {
            roomDetailsFragmentList.forEach { fragment ->
                if (fragment.isResumed) {
                    fragment.onResume()
                }
            }
        }
    }


    private fun updateViewOnRoomInfoUpdate() {
        Handler(Looper.getMainLooper()).post {
            updateChildFragmentsView()
        }
    }

     fun showInternalNotificationView(text: String?, backgroundColor: Int) {
        mBinding.notificationView.notificationText.text = text
         mBinding.notificationView.notificationText.setBackgroundColor(resources.getColor(backgroundColor))
        mBinding.notificationView.root.visibility = View.VISIBLE
        Handler(Looper.getMainLooper()).postDelayed({
            mBinding.notificationView.root.visibility = View.GONE
        }, 5000)
    }


    override fun onResume() {
        super.onResume()
        customPlayerUiController?.resumeIfPaused()
        fetchRoomDetails()
    }

    private fun wireListeners() {
        mBinding.header.setOnClickListener {
            findNavController().apply {
                try {
                    navigate(
                        RoomDetailsContainerFragmentDirections.actionRoomDetailsContainerFragmentToClubDetailsFragment(
                            roomInfo?.club?._id ?: "")
                    )
                    popBackStack(R.id.roomDetailsContainerFragment, true)
                } catch (e : Exception) {
                    Log.e(TAG, "wireListeners: header", e)
                }
            }
        }
        mBinding.roomRegistrationView.register.setOnClickListener {
            findNavController().navigate(
                RoomDetailsContainerFragmentDirections.actionRoomDetailsContainerFragmentToRoomRegistrationFragment(
                    getRegistrationItemDetails()
                )
            )
        }

        mBinding.leave.setOnClickListener {
            onLeaveClicked()
        }

        mBinding.pollCountContainer.setOnClickListener {
            openPollsBottomSheet()
        }
    }


    fun onLeaveClicked() {
        if (AudioRoomCommonUtils.isAuthorisedToEndRoom(roomInfo?.permissions)) {
            val params = mBinding.leave.layoutParams as ViewGroup.MarginLayoutParams
            LeaveRoomDialogFragment(params.rightMargin,params.topMargin).show(childFragmentManager, tag)
        } else {
            onLeaveChannelClick()
        }
    }

    fun onLeaveChannelClick() {
        disconnectAudioChannel()
        Handler(Looper.getMainLooper()).postDelayed({
            lifecycleScope.launchWhenResumed {
                findNavController().popBackStack()
            }
        }, 500)
    }

    fun openEndRoomBottomsheet() {
        roomInfo?.let {
            ConfirmEndRoomClubBottomsheet.newInstance(it.isChatRoom()).show(childFragmentManager, tag)
        }
    }

    fun endRoomConfirm() {
        roomDetailsContainerViewModel.endRoom(navigationArgs.roomID,requireContext())
    }

    private fun openPollsBottomSheet() {
        if (isAdded && isResumed) {
            val isAdmin = AudioRoomCommonUtils.isAdminOrOwner(roomInfo?.role ?: "")
            PollsBottomsheetFragment.newInstance(roomDetailsContainerViewModel.roomPollsInfo, isAdmin).show(childFragmentManager,"PollsBottomsheetFragment")
        }
    }

    private fun wireObserver() {
        roomDetailsContainerViewModel.roomDetails.observe(
            viewLifecycleOwner
        ) { state ->
            when (state) {
                is Success<RoomDetailsResponse> -> {
                    roomInfo = state.data.data
                    checkForOpenPolls()
                    setupFragments()
                    updateHeaderView()
                    mBinding.loadingView.visibility = View.GONE
                    showRoomInfoOnce()
                }
                is Loading -> {
                    mBinding.loadingView.visibility = View.VISIBLE
                }
                is Failed -> {
                    mBinding.loadingView.visibility = View.GONE
                }

                else -> {}
            }
        }

        roomDetailsContainerViewModel.roomRegistrationResponse.observe(
            viewLifecycleOwner,
            Observer {
                when (it) {
                    is Success<DoRegistrationResponse> -> {
                        fetchRoomDetails()
                    }
                    is Loading -> {
                    }
                    is Failed -> {
                    }

                    else -> {}
                }
            })

        roomDetailsContainerViewModel.roomDeleteResponse.observe(
            viewLifecycleOwner,
            Observer { state ->
                when (state) {
                    is Success<Any> -> {
                        onDeleteRoomSuccess()
                    }
                    is Loading -> {
                        android.util.Log.d(RoomSettingsFragment.TAG, "room delete Loading ")
                    }
                    is Failed -> {
                        android.util.Log.d(RoomSettingsFragment.TAG, "room delete api failed")
                    }

                    else -> {}
                }
            })

        roomDetailsContainerViewModel.watchPartyFirebaseDBData.observe(
            viewLifecycleOwner
        ) {
            Log.d(TAG, "watchPartyFirebaseDBData: $it")
            if (it == null && customPlayerUiController != null) {
                closeYoutubePlayerOnEnd()
            } else if (it?.roomId == navigationArgs.roomID) {
                setUpYoutubeView(it)
            }
        }

        roomDetailsContainerViewModel.chatSettings.observe(
            viewLifecycleOwner,
            Observer {
                when (it) {
                    is Success<RoomDetailsResponse> -> {
                        roomDetailsContainerViewModel.updateRoomDetails(it.data)

                    }

                    else -> {}
                }

            })

        roomDetailsContainerViewModel.roomPollsInfo.observe(viewLifecycleOwner) {
            it?.let {
                Log.d(TAG, "wireObserver: $it")
                onPollDataUpdated(it)
            }
        }

        roomDetailsContainerViewModel.roomStatusEndedValue.observe(viewLifecycleOwner) {
            if (it == true) {
                onRoomEnded()
            }
        }

        viewLifecycleOwner.lifecycleScope.launchWhenStarted {
            roomDetailsContainerViewModel.onlineMemberCount.collectLatest { onlineMembers ->
                if (onlineMembers > 0) {
                    mBinding.memberOnline.visibility = View.VISIBLE
                    mBinding.dot.visibility = View.VISIBLE
                    mBinding.memberOnline.text = "$onlineMembers here"
                } else {
                    mBinding.memberOnline.visibility = View.GONE
                    mBinding.dot.visibility = View.GONE
                }
            }
        }

    }

    private fun showRoomInfoOnce() {
        AudioRoomCommonUtils.shouldShowRoomInfoSheet()
    }

    private fun updateHeaderView() {
        if (roomInfo?.isRoomEnded() == true) {
            mBinding.leave.visibility = View.GONE
            mBinding.roomEndedTv.visibility = View.VISIBLE
            mBinding.memberCount.visibility = View.GONE
            mBinding.memberOnline.visibility = View.GONE
        } else {
            //leave.visibility = if (roomInfo?.roomType == RoomType.CHAT.value) View.GONE else View.VISIBLE
        }
    }

    private fun checkForOpenPolls() {
        if (openPollsViewTimes > 0 && (roomInfo?.showActivePollsView == true)) {
            Handler(Looper.getMainLooper()).postDelayed({
                if (roomDetailsContainerViewModel.shouldOpenPollView() ) {
                    openPollsBottomSheet()
                }
            }, 3000)
            openPollsViewTimes--
        }
    }

    var openPollsViewTimes : Int = 1

    private fun onPollDataUpdated(it: MutableList<PollInfoData>) {
        if (it.isEmpty()) {
            mBinding.pollCountContainer.visibility = View.GONE
        } else {
            var notVotedPolls  = 0
            it.forEach {
                if (it.userResponse.option.isEmpty()) {
                    notVotedPolls++
                }
            }
            if (notVotedPolls == 0) {
                mBinding.pollCount.visibility = View.GONE
            } else {
                checkForOpenPolls()
                mBinding.pollCount.text = notVotedPolls.toString()
                mBinding.pollCount.visibility = View.VISIBLE
            }
            if (isLandscapeMode(this).not()) {
                mBinding.pollCountContainer.visibility = View.VISIBLE
            }

        }
    }


    private fun onDeleteRoomSuccess() {
        disconnectAudioChannel()
        findNavController().popBackStack(R.id.roomsListFragment, false)
    }

    private fun disconnectAudioChannel() {
        requireActivity().startService(Intent(context, RoomService::class.java).apply {
            action = RoomService.RoomAction.LEAVE_ROOM.name
        })
    }

    private fun setupFragments() {
        if (mBinding.viewPager.adapter == null) {
            roomDetailsFragmentList = mutableListOf()
            val mRoomDetailsArgs = RoomDetailsArgs(
                navigationArgs.channelName,
                navigationArgs.channelKey,
                navigationArgs.roomID,
                navigationArgs.thumbnail,
                navigationArgs.clubId
            )
//            roomDetailsFragmentList.add(RoomInfoFragment.newInstance(navigationArgs.isNewelyCreatedRoom))
//            basic_info.visibility = View.VISIBLE
            // If its Audio Room type
            if (roomInfo?.roomType == RoomType.AUDIO.value) {
                roomDetailsFragmentList.add(RoomAudioLobbyFragment.newInstance(mRoomDetailsArgs))
                mBinding.registration.visibility = View.VISIBLE
                mBinding.chat.visibility = View.VISIBLE
            } else {
                mBinding.chat.visibility = View.GONE
                if (AudioRoomCommonUtils.isAuthorisedToEndRoom(roomInfo?.permissions)) {
                    mBinding.leave.text = getString(R.string.end)
                } else {
                    mBinding.leave.visibility = View.GONE
                }
                mBinding.dot.visibility = if (roomInfo?.isRoomEnded() == true) View.VISIBLE else View.GONE
            }
            roomDetailsFragmentList.add(RoomChatFragment.newInstance(mRoomDetailsArgs))


            // If its Audio room type then only add Donations fragment.
            if (roomInfo?.roomType == RoomType.AUDIO.value) {
                roomDetailsFragmentList.add(RoomDonationFragment.newInstance(mRoomDetailsArgs))
                mBinding.donations.visibility = View.VISIBLE
            }
            if (!roomInfo?.leaderBoard?.imageUrls.isNullOrEmpty()) {
                mBinding.leaderboard.visibility = View.VISIBLE
                mBinding.leaderboardTextHeader.text = roomInfo?.leaderBoard?.title?: "Leaderboard"
                roomDetailsFragmentList.add(RoomLeaderboardFragment.newInstance())
            }


            val adapter = ContainerFragmentPagerAdapter(this, roomDetailsFragmentList)
            adapter.setRoomDetailsArgs(
                RoomDetailsArgs(
                    navigationArgs.channelName,
                    navigationArgs.channelKey,
                    navigationArgs.roomID,
                    navigationArgs.thumbnail,
                    navigationArgs.clubId
                )
            )
            mBinding.viewPager.adapter = adapter
            mBinding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    super.onPageSelected(position)
                    when (position) {
                        0 -> highlightSelectedPageHeader(0)
                        1 -> highlightSelectedPageHeader(1)
                        2 -> {
                            resetAndHideChatBadge()
                            highlightSelectedPageHeader(2)
                        }
                        3 -> {
                            highlightSelectedPageHeader(3)
                        }
                    }
                }
            })

            if (roomInfo?.roomType == RoomType.AUDIO.value) {
                setupNavigatonHeaderForAudioRooms()
            } else {
                setupNavigatonHeaderForChatRooms()
            }
            initFragmentHeaderView()

//            if (roomInfo?.roomEntryAllowed == true) {
//                viewPager.currentItem = 0
//            }
        }

        setupView()
    }

//    private fun showFeatureCoachMark() {
//        if (ShowFeatureCoachmark().showNewFeatureCoachmark(FEATURE_NAME.FEATURE_DONATION)) {
//            if (RoomCommonUtils.isOwner(roomInfo?.role ?: "")) {
//                val donationCoachmarkOwner by balloon(DonationCoachmarkRoomOwner::class)
//                donationCoachmarkOwner?.showAlignBottom(donations, -300, -20)
//            } else {
//                val donationCoachmarkParticipant by balloon(DonationCoachmarkRoomParticipant::class)
//                donationCoachmarkParticipant?.showAlignBottom(donations, -300, -20)
//            }
//        }
//    }

//    private fun hideNewTag() {
//        newDonationTag.visibility = View.GONE
//        Prefs.putBoolean(Constants.DONATION_NEW_BADGE, false)
//    }

    private fun setupView() {
        if (roomInfo?.roomEntryAllowed == false) {
            getRegistrationItemDetails()?.let { registrationDetails ->
                if (registrationDetails.state == RegistrationState.ACTIVE.value)
                    if (registrationDetails.registrationRequired || registrationDetails.price > 0) {
                        setupRegisterOrPaymentBottomView(registrationDetails)
                    } else if (registrationDetails.limitedInventory) {
                        // room entry was not allowed, cuz of its limited slots, so make a background api call.
                        mBinding.roomRegistrationView.root.visibility = View.GONE
                        val roomRegistrationRequest =
                            DoRoomRegistrationRequest(registrationDetails._id, null)
                        roomDetailsContainerViewModel.doRoomRegistration(
                            roomRegistrationRequest,
                            requireContext()
                        )
                    }
            }
        } else {
            mBinding.roomRegistrationView.root.visibility = View.GONE
        }

//        if (RoomCommonUtils.hasEditRoomPermissions(roomInfo?.permissions ?: arrayListOf())) {
        mBinding.settings.visibility = View.VISIBLE
        mBinding.settings.setOnClickListener { onSettingsClicked() }
//        } else {
//            settings?.visibility = View.GONE
//        }


    }

    private fun onSettingsClicked() {

        val roomType =
            if (roomInfo?.roomType == RoomType.CHAT.value) RoomType.CHAT else RoomType.AUDIO
        roomInfo?.let {
            roomDetailsContainerViewModel.delayedFetch = true
            RoomOptionDialogFragment(
                it,
                roomType,
                this
            ).show(childFragmentManager, tag)
        }
    }


    override fun reportRoom() {
        ReportRoomOrClubBottomSheet.newInstance(object : ReportRoomOrClubBottomSheet.ReportRoomOrClubBottomsheetListener{
            override fun reportRoomOrClub() {
                ReportClubOrRoomFragment.newInstance().show(childFragmentManager, tag)
            }

        }

        ).show(childFragmentManager, tag)

    }
    private fun setupRegisterOrPaymentBottomView(registrationDetails: RegistrationDetails) {
        mBinding.roomRegistrationView.root.visibility = View.VISIBLE
        if (registrationDetails.registrationRequired) {
            if (registrationDetails.price > 0) {
                mBinding.roomRegistrationView.paymentContainer.visibility = View.VISIBLE
                mBinding.roomRegistrationView.entryFee.text =
                    resources.getString(
                        R.string.entry_amount_text,
                        registrationDetails.price.toInt()
                    )
            }
            // or if payment is require show payment wala view.
        } else if (registrationDetails.price > 0) {
            mBinding.roomRegistrationView.entryFee.text =
                resources.getString(R.string.entry_amount_text, registrationDetails.price.toInt())
            mBinding.roomRegistrationView.register.text = "Proceed to pay"
            mBinding.roomRegistrationView.paymentContainer.visibility = View.VISIBLE
        }
    }

    private fun initFragmentHeaderView() {
        mBinding.memberCount.text = "0"
        mBinding.channelName.text = navigationArgs.channelName
        Glide.with(this).load(navigationArgs.thumbnail)
            .transform(CenterCrop(), RoundedCorners(28))
            .error(
                Glide.with(this).load(R.drawable.ic_placeholder_room_club)
                    .transform(CenterCrop(), RoundedCorners(28))
            )
            .into(mBinding.profileIcon)

        mBinding.clubName?.text = roomInfo?.club?.name
        roomInfo?.club?.thumbnailUrl?.let {
            Glide.with(requireContext()).load(it)
                .transform(CenterCrop(), RoundedCorners(48))
                .into(mBinding.clubIcon)
        }

        if (roomInfo?.roomType == RoomType.CHAT.value) {
            mBinding.memberCount.visibility = View.GONE
//            member_online.visibility = View.VISIBLE
        } /*else {
            member_count.visibility = View.VISIBLE
            member_online.visibility = View.GONE
        }*/
    }

    private fun fetchRoomDetails() {
        if (isAdded) {
            roomDetailsContainerViewModel.getRoomDetails(navigationArgs.roomID, requireActivity())
        }
    }

    fun updateHeaderView(roomInfo: RoomInfo?) {
        mBinding.memberCount?.text =
            roomDetailsContainerViewModel.getMembersCount().toString()
        mBinding.channelName?.text = roomInfo?.name
        mBinding.clubName?.text = roomInfo?.club?.name
        if (mBinding.clubIcon != null && mBinding.clubIcon.drawable == null) {
            roomInfo?.club?.thumbnailUrl?.let {
                Glide.with(requireContext()).load(it)
                    .transform(CenterCrop(), RoundedCorners(48))
                    .into(mBinding.clubIcon)
            }
        }
    }

    fun showChatBadge() {
        badgeCounter++
        mBinding.chatBadge.text = "$badgeCounter"
        mBinding.chatBadge.visibility = View.VISIBLE
    }

    fun resetAndHideChatBadge() {
        badgeCounter = 0
        mBinding.chatBadge.visibility = View.GONE
    }


    fun highlightSelectedPageHeader(selectedPage: Int) {
        val displacement = (selectedPage - lastSelectedPage) * 120
        lastSelectedPage = selectedPage
        mBinding.viewPagerHeader.scrollBy(displacement, 0)
        for (i in 0 until navigationHeaderSize) {
            if (i == selectedPage) {
                //highlighterList[i].isEnabled = true
                headerTextList[i].isSelected = true
//                if (i == 0) {
//                    // if the first page of view pager is selected don't show header.
//                    // Or if its  a chat room don't show header.
//                    header.visibility = View.INVISIBLE
//                } else {
//                    // header should only be visible in Audio rooms
//                    header.visibility = View.VISIBLE
//                }
            } else {
                headerTextList[i].isSelected = false
            }
        }
    }


    private fun setupNavigatonHeaderForAudioRooms() {
        val headerList = mutableListOf<View>()

        headerList.add(mBinding.registration)
        headerList.add(mBinding.chat)
        headerList.add(mBinding.donations)
        headerList.add(mBinding.leaderboard)

        headerTextList.add(0, mBinding.audioLobbyText)
        headerTextList.add(1, mBinding.chatTextHeader)
        headerTextList.add(2, mBinding.donationTextHeader)
        headerTextList.add(3, mBinding.leaderboardTextHeader)

        setupHeaderOnClickListener(headerList)
    }

    private fun setupNavigatonHeaderForChatRooms() {
        val headerList = mutableListOf<View>()

        headerList.add(mBinding.chat)
        headerList.add(mBinding.leaderboard)

        headerTextList.add(0, mBinding.chatTextHeader)
        headerTextList.add(1, mBinding.leaderboardTextHeader)

        setupHeaderOnClickListener(headerList)
    }

    fun setupHeaderOnClickListener(headerList: MutableList<View>) {
        for ((items, i) in (0 until headerList.size).withIndex()) {
            when (items) {
                0 -> {
                    headerList[0].setOnClickListener {
                        mBinding.viewPager.currentItem = 0
                    }
                }
                1 -> {
                    headerList[1].setOnClickListener {
                        mBinding.viewPager.currentItem = 1
                    }
                }
                2 -> {
                    headerList[2].setOnClickListener {
                        mBinding.viewPager.currentItem = 2
                    }
                }
                3 -> {
                    headerList[3].setOnClickListener {
                        mBinding.viewPager.currentItem = 3
                    }
                }
            }
        }

        navigationHeaderSize = headerList.size

    }


    override fun onDestroy() {
        super.onDestroy()
        roomDetailsContainerViewModel.unsubscribeToFirebase(navigationArgs.channelKey, navigationArgs.clubId,navigationArgs.roomID)
        roomDetailsContainerViewModel.unSubscribeToPolls(navigationArgs.roomID,navigationArgs.clubId)
        if (roomInfo?.roomEntryAllowed == true)
            Prefs.putBoolean(navigationArgs.roomID, true)
    }

    override fun deleteRoom() {
        val dialog = DeleteConfirmBottomSheet.newInstance(isDeleteRoom = true)
        dialog.show(childFragmentManager, "delete_room_bottom_sheet")

    }

    fun deleteRoomConfirmed() {
        roomInfo?.let {
            roomDetailsContainerViewModel.deleteRoom(it._id, requireActivity())
        }
    }

    override fun shareRoomInvite() {
        inviteUsingLink()

    }

    override fun editRoom() {
        roomInfo?.let {
            findNavController().navigate(
                RoomDetailsContainerFragmentDirections.actionRoomDetailsContainerFragmentToRoomSettingsFragment(
                    it._id,
                    it.name,
                    it.thumbnailUrl,
                    it.inviteDynamicLink,
                    it.permissions.toTypedArray(),
                    AudioRoomCommonUtils.isOwner(it.role),
                    it.privilegedChat,
                    it
                )
            )
        }
    }

    override fun showRoomMembersList() {
        roomInfo?.let {
            findNavController().navigate(
                RoomDetailsContainerFragmentDirections.actionRoomDetailsContainerFragmentToRoomMembersFragment(
                    it._id,
                    AudioRoomCommonUtils.isOwner(it.role),
                    it.roomType,
                    it.club?._id ?: ""
                )
            )
        }
    }

    override fun audioLobbySettingsClicked() {
        roomInfo?.let {
            ChangeAudioLobbySettingsDialogFragment.newInstance(
                it.hasAudience, roomDetailsContainerViewModel.getMembersCount(),
                audioRoomSettingListener
            ).show(childFragmentManager, this.tag)
        }

    }

    override fun chatSettingsClicked() {
        roomInfo?.let {
            ChangeChatSettingsDialogFragment.newInstance(
                it.slowModeChatInterval > 0,it.chatModeration.linksAllowed,
                chatSettingListener
            ).show(childFragmentManager, this.tag)
        }

    }

    override fun auditLogClicked() {
        findNavController().navigate(
            RoomDetailsContainerFragmentDirections.actionRoomDetailsContainerFragmentToAuditLogFragment(navigationArgs.roomID,false))

    }

    override fun viewAllFilesClicked() {
        findNavController().navigate(
            RoomDetailsContainerFragmentDirections.actionRoomDetailsContainerFragmentToRoomFilesListFragment(navigationArgs.roomID,roomInfo?.club?._id?:""))
//    findNavController().navigate(
//            RoomDetailsContainerFragmentDirections.actionRoomDetailsContainerFragmentToRoomAllImageListFragment(navigationArgs.roomID,roomInfo?.club?._id?:""))

    }

    override fun viewAllImagesClicked() {

        findNavController().navigate(
            RoomDetailsContainerFragmentDirections.actionRoomDetailsContainerFragmentToRoomAllImageListFragment(navigationArgs.roomID,roomInfo?.club?._id?:""))

    }

    override fun onClickedViewAllPoll() {
        roomInfo?.club?._id?.let {
            val isAdmin = AudioRoomCommonUtils.isAdminOrOwner(roomInfo?.role ?: "")
            findNavController().navigate(RoomDetailsContainerFragmentDirections
                .actionRoomDetailsContainerFragmentToRoomAllPollsFragment(it,roomInfo!!._id,isAdmin))
        }
    }

    override fun onRoomInfoClicked() {
        roomInfo?.let {
            RoomInfoFragment.newInstance(navigationArgs.isNewelyCreatedRoom,it).show(childFragmentManager, RoomInfoFragment::class.java.simpleName)
        }
    }

    override fun onEndRoomClicked() {
        openEndRoomBottomsheet()
    }

    private val audioRoomSettingListener = object :
        ChangeAudioLobbySettingsDialogFragment.AudioRoomSettingListener {
        override fun onDoneClicked(audienceEnabled: Boolean) {
            roomInfo?.let {
                if (audienceEnabled != it.hasAudience) {
                    roomDetailsContainerViewModel.editAudioLobbySettings(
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

    private val chatSettingListener = object :
        ChangeChatSettingsDialogFragment.ChatSettingListener {
        override fun onDoneClicked(slowModeValue: Boolean, linkSendingAllowed: Boolean) {
            roomInfo?.let {
                roomDetailsContainerViewModel.editChatRoomSettings(
                    it._id, EditChatSettingsRequest(ChatSettingData(slowModeValue,ChatModeration(linkSendingAllowed)))
                )
            }
        }
    }

    private fun inviteUsingLink() {
        if (!TextUtils.isEmpty(roomInfo?.inviteDynamicLink)) {
            AudioRoomCommonUtils.launchShareRoom(roomInfo!!.name, roomInfo!!.inviteDynamicLink, requireContext())
        }
    }

    private fun getRegistrationItemDetails() =
        roomInfo?.registrationDetails?.firstOrNull { it.type == "roomEntry" }


    fun changePollsViewPosition(positionLevel: Int=1){
        mBinding.pollCountContainer.let {

        val  layoutParams= mBinding.pollCountContainer.layoutParams as ConstraintLayout.LayoutParams
        layoutParams.setMargins( 0, 0,  0,  dpFormat(if (positionLevel == 2) 196 else 136));
            mBinding.pollCountContainer.layoutParams = layoutParams;
//        mBinding.pollCountContainer.y = 300f
        }

    }

    fun resetPollsViewPosition(){
        mBinding.pollCountContainer?.let {
        val  layoutParams= mBinding.pollCountContainer.layoutParams as ConstraintLayout.LayoutParams
        layoutParams.setMargins( 0, 0,  0,  dpFormat(80));
            mBinding.pollCountContainer.layoutParams = layoutParams;
        }

    }

    fun dpFormat(dp: Int): Int {
        val displayMetrics = requireContext().resources.displayMetrics
        return Math.round(dp * (displayMetrics.xdpi / DisplayMetrics.DENSITY_DEFAULT))
    }

    fun onRoomEnded() {
        roomInfo?.let {
            it.status = RoomState.ENDED.value
            roomDetailsContainerViewModel.updateRoomData(it)
            if (it.isChatRoom().not()) {
                disconnectAudioChannel()
            }
            showRoomEndedBottomsheet(it)
        }
    }

    private fun showRoomEndedBottomsheet(roomInfo: RoomInfo) {
        if (AudioRoomCommonUtils.isOwner(roomInfo.role).not()) {
            RoomEndedBottomsheet.newInstance().show(childFragmentManager, tag)
        }
    }

    companion object {
        const val TAG = "RoomDetailsContainerFragment"
    }
}