package com.rooms.ui.club

import android.content.Intent
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.viewpager2.widget.ViewPager2
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.example.rooms_ui.R
import com.example.rooms_ui.R.id.clubDetailsFragment
import com.rooms.network.data.clubdetail.*
import com.rooms.network.data.clubsettings.NotificationType
import com.rooms.network.data.pusher.RoomPusherEvent
import com.rooms.network.data.roomList.Room
import com.rooms.network.data.roomdetails.RoomType
import com.rooms.network.data.zap.invite.ShareLinkBottomSheetData
import com.rooms.network.data.zap.invite.ShareType
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.Dialog.AllInterestListDialogFragment
import com.rooms.ui.bottomSheetDialog.DateTimeUtil
import com.rooms.ui.bottomSheetDialog.LeaveClubDialogFragment
import com.rooms.ui.bottomSheetDialog.RoomSwitchConfirmationDialogFragment
import com.rooms.ui.bottomSheetDialog.RoomSwitchConfirmationListener
import com.rooms.ui.bottomSheetDialog.createRoom.CreateNewRoomDialogFragment
import com.rooms.ui.club.bottomsheet.ClubNotificationsBottomSheet
import com.rooms.ui.club.bottomsheet.ClubSelectBottomsheet
import com.rooms.ui.club.dialog.ClubOptionsDialog
import com.rooms.ui.club.setting.ClubAdminDialogFragment
import com.rooms.ui.coachmark.ClubNotificationOnboardingCoachMark
import com.rooms.ui.inAppNotification.SuccessFloatingNotificationView
import com.rooms.ui.main.RoomSelected
import com.rooms.ui.main.RoomSharedViewModel
import com.rooms.ui.navcontainer.ZapContainerFragment.Companion.ZapFeedType
import com.rooms.ui.room.bottomsheet.OnUnfollowConfirmationListener
import com.rooms.ui.room.bottomsheet.UnFollowConfirmationBottomSheet
import com.rooms.ui.room.container.ContainerFragmentPagerAdapter
import com.rooms.ui.room.report.ReportClubOrRoomFragment
import com.rooms.ui.room.report.ReportRoomOrClubBottomSheet
import com.rooms.ui.settings.DeleteConfirmBottomSheet
import com.rooms.ui.settings.RoomSettingsFragment
import com.rooms.ui.widget.bannerView.TurnipBannerView
import com.rooms.ui.zap.AllZapListFragment
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.rooms.ui.zap.adapter.UserSelectedInterestListAdapter
import com.rooms.ui.zap.adapter.ZapType
import com.rooms.ui.zap.home.HomeZapSharedViewModel
import com.rooms.ui.zap.share.ShareLinkBottomSheet
import com.rooms.util.Analytics
import com.rooms.util.AudioRoomCommonUtils
import com.rooms.util.AudioRoomCommonUtils.getCurrentJoinedRoomInfo
import com.rooms.util.Coachmark
import com.rooms.util.RoomCommonUtil
import com.rooms.util.RoomCommonUtil.getScopeURLYoutube
import com.skydoves.balloon.balloon
import com.turnipstyle.UiUtil.setBoldTextToTextView
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.auth.helper.YoutubeBrandSignInHelper
import gg.turnip.auth.network.data.MyClubInfo
import gg.turnip.auth.network.data.UserInterestObject
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.auth.util.Constants.FEATURE_ROOMS
import gg.turnip.auth.util.Constants.FEATURE_ZAPS
import gg.turnip.auth.util.Prefs
import gg.turnip.auth.util.UserUtil
import gg.turnip.in_app_notification.InAppNotificationApi
import gg.turnip.platform.App
import gg.turnip.realtime.EventType
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.LiveEvent
import kotlinx.android.synthetic.main.empty_club_view_with_button.*
import kotlinx.android.synthetic.main.fragment_club_details.*

val TAG = ClubDetailsFragment::class.java.name

class ClubDetailsFragment : BaseNavFragment(), CreateNewRoomDialogFragment.CreateNewRoomListener {

    private val args: ClubDetailsFragmentArgs by navArgs()
    private val viewModel: ClubDetailsViewModel by viewModels(ownerProducer = { requireActivity() })
    private val sharedViewModel: RoomSharedViewModel by viewModels(ownerProducer = { requireActivity() })
    val homeZapSharedViewModel: HomeZapSharedViewModel by activityViewModels()
    val adapter = UserSelectedInterestListAdapter(emptyList<UserInterestObject>().toMutableList())

    private var clubDetails: ClubDetails? = null
    private var delayedFetch: Boolean = false
    private var leaveClub: Boolean = false
    private var deletedClub = false

    private val clubDetailsFragmentList = mutableListOf<Fragment>()
    private val headerList = mutableListOf<TextView>()

    private var updatedRoomList: MutableList<Room>? = null

    private val youtubeBrandSignInHelper = YoutubeBrandSignInHelper.instance

    private var selectedClubId: String? = null

    val clubList = AuthPrefsUtil.getClubsList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_club_details, container, false)
    }


    private fun trackOpebClubEvent() {
        clubDetails?.let {
            val properties = listOf<Property>(
                Property("club_id", it._id),
                Property("user_id", AuthPrefsUtil.getUserId())
            )
            AnalyticsApiImpl.trackOnFirebase(requireContext(), Analytics.TA_OPEN_CLUB, properties)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        wireObservers()
        initListeners()
        iv_club_cover.initialize(this)
        scheduleFetchClubDetails()
        setupFragments()
        activity?.actionBar?.setBackgroundDrawable(ColorDrawable(resources.getColor(R.color.turnipGreyDarkest)))
    }

    override fun onStart() {
        super.onStart()
        if (linkYoutubeInitiated) {
            linkingProgressBar.visibility = View.VISIBLE
            Handler(Looper.getMainLooper()).postDelayed({
                checkYoutubeLinking()
            }, 6000)
        }
    }

    private fun initListeners() {
        greduation_info_tv.setOnClickListener {
            gotoTagFeedPage()
        }
        greduation_info_iv.setOnClickListener {
            gotoTagFeedPage()

        }
        addInterestContainer.setOnClickListener {
            val openTime = System.currentTimeMillis()
            val allInterestDialog = AllInterestListDialogFragment.newInstance(
                homeZapSharedViewModel.allInterestList?.data?.topics,
                null,
                false,
                false,
                object : AllInterestListDialogFragment.AllInterestDialogInterface {
                    override fun onCompletedSelectingInterest(
                        allInterestSelectedByUserList: List<UserInterestObject>?,
                        newSelectedInterest: List<UserInterestObject>
                    ) {
                        allInterestSelectedByUserList?.let {
                            homeZapSharedViewModel.setUserInterest(it)
                            adapter.setUserSelectedInterestList(allInterestSelectedByUserList)
                            myInterestContainer.visibility = View.VISIBLE
                            addInterestContainer.visibility = View.GONE
                            // locally show the result of selected interest items and wait if the response is successfule good,
                            // else revert it back to add interest thing showing some toast message.
                        }
                        ZapEventTrackerHelper(context).trackInterestDetails(
                            allInterestSelectedByUserList?.toMutableList(),
                            newSelectedInterest,
                            0,
                            "profile_setting",
                            ZapType.USER_INTEREST_WIDGET.type,
                        )
                        logInterestWidgetDismissEvent(
                            0,
                            Analytics.CLICK_DONE_BUTTON,
                            allInterestSelectedByUserList?.toMutableList(),
                            openTime
                        )

                    }

                    override fun onCancelSelectingInterest(allInterestSelectedByUserList: List<UserInterestObject>?) {
                        logInterestWidgetDismissEvent(
                            0,
                            Analytics.CLICK_CROSS_BUTTON,
                            allInterestSelectedByUserList?.toMutableList(),
                            openTime
                        )

                    }

                }
            ).apply {
                this.isCancelable = false
            }
            allInterestDialog.show(childFragmentManager, tag)

        }
        back_icon.setOnClickListener {
            onBackPressed()
        }

        addNewRoomToClub.setOnClickListener {
            if (create_fab_option.visibility == View.VISIBLE) {
                dismissFab()
            } else {
                showFab()
            }
        }

        createZapFAB.setOnClickListener {
            clubDetailsFragmentList.forEach { fragment ->
                if (fragment is AllZapListFragment) {
                    fragment.launchZapCreation()
                }
            }
        }
        fab_overlay.setOnClickListener {
            dismissFab()
        }

        create_fab_option.findViewById<ConstraintLayout>(R.id.audio_room).setOnClickListener {
            dismissFab()
            CreateNewRoomDialogFragment.newInstance(
                true,
                getSelectedClubId(),
                emptyList(),
                this,
                RoomType.AUDIO
            ).show(
                childFragmentManager, tag
            )
        }

        create_fab_option.findViewById<ConstraintLayout>(R.id.chat_room).setOnClickListener {
            dismissFab()
            CreateNewRoomDialogFragment.newInstance(
                true,
                getSelectedClubId(),
                emptyList(),
                this,
                RoomType.CHAT
            ).show(
                childFragmentManager, tag
            )
        }

        empty_ghost_view_cta.setOnClickListener {
            CreateNewRoomDialogFragment.newInstance(
                true,
                getSelectedClubId(),
                emptyList(),
                this,
                RoomType.AUDIO

            ).show(
                childFragmentManager, tag
            )
        }

        setting.setOnClickListener {
            clubDetails?.let {
                ClubOptionsDialog.newInstance(
                    it,
                    it.memberCount,
                    it._id == AuthPrefsUtil.getPrimaryClubId() && clubList.size > 1
                )
                    .show(childFragmentManager, tag)
            }
        }

        share_room.setOnClickListener {
            shareClubLink()
        }

        notification_iv.setOnClickListener {
            openNotificationsBottomSheet()
        }

        bestie_iv.setOnClickListener {
            //clubDetails?.let { details -> AddBestieDialog.newInstance(details).show(parentFragmentManager,AddBestieDialog.TAG) }
        }

        edit_details_btn.setOnClickListener {
            navigateToSettings()
        }

        follow_state_button.setOnClickListener {
            if (clubDetails!!.myFollowState == FollowState.FOLLOWING.state && clubDetails!!.private) {
                UnFollowConfirmationBottomSheet.newInstance(clubDetails!!._id,
                    clubDetails!!.thumbnailUrl,
                    object : OnUnfollowConfirmationListener {
                        override fun onUnFollowConfirmed(profileId: String, thumbnail: String) {
                            unfollowClub(profileId)
                        }

                    }).show(childFragmentManager, "UnFollowConfirmationBottomSheet")
            } else {
                onFollowConfirmed()
            }
        }

        clubImage.setOnClickListener {
            findNavController().navigate(R.id.profilePictureFragment)
        }

    }

    private fun gotoTagFeedPage() {
        if (findNavController().currentDestination?.id == clubDetailsFragment && clubDetails?.institute?.feedTagId?.isEmpty()?.not() == true)
                findNavController().navigate(
                    R.id.collegePageFragment,
                    bundleOf("feedTagId" to clubDetails?.institute?.feedTagId)
                )

    }

    private fun onFollowConfirmed() {
        clubDetails?.let {
            var follow = false


            ZapEventTrackerHelper(context).trackClickFollow(
                page_type = ZapFeedType.PROFILE.feedType,
                referrer_page_type = args.referrerPageType,
                referrer_zap_id = args.referrerZapId,
                viewing_profile_id = it._id,
                viewing_profile_name = it.name,
                viewing_profile_follow_state = it.profileFollowState,
                my_profile_follow_state = it.myFollowState,
                isFollow = it.myFollowState == FollowState.NOT_FOLLOWING.state
            )

            if (it.private) {
                if (it.myFollowState == FollowState.FOLLOWING.state || it.myFollowState == FollowState.REQUESTED.state) {
                    clubDetails!!.myFollowState = FollowState.NOT_FOLLOWING.state
                } else {
                    follow = true
                    clubDetails!!.myFollowState = FollowState.REQUESTED.state
                }
            } else if (it.myFollowState == FollowState.FOLLOWING.state) {
                clubDetails!!.myFollowState = FollowState.NOT_FOLLOWING.state
            } else if (it.myFollowState == FollowState.NOT_FOLLOWING.state) {
                clubDetails!!.myFollowState = FollowState.FOLLOWING.state
                follow = true
            }

            updateNotificationIconVisibility(it)
            sharedViewModel.followClub(
                getSelectedClubId(),
                follow,
                requireContext()
            )
        }
    }

    fun openClubSelect() {
        ClubSelectBottomsheet(clubDetails?._id).show(
            childFragmentManager,
            ClubSelectBottomsheet::class.simpleName
        )
    }

    private fun showOnboardingCoachmark() {
        if (clubDetails?.owner == false && Coachmark.showCoachmark(Coachmark.COACHMARK_CLUB_NOTIFICATIONS) && isVisible) {
            val clubNotificationCM by balloon(ClubNotificationOnboardingCoachMark::class)
            view?.findViewById<View>(R.id.notification_iv)?.let {
                clubNotificationCM?.showAlignBottom(it)
            }
        }
    }

    private fun logInterestWidgetDismissEvent(
        currentPosition: Int,
        dismissAction: String,
        allInterestSelectedByUserList: MutableList<UserInterestObject>?,
        time: Long?
    ) {
        ZapEventTrackerHelper(context).trackDismissWidget(
            ZapType.USER_INTEREST_WIDGET.type,
            currentPosition,
            "profile_setting",
            dismissAction,
            allInterestSelectedByUserList,
            time
        )
    }


    private fun checkYoutubeLinking() {
        if (isAdded && isResumed) {
            Log.d(TAG, "checkYoutubeLinking: ")
            if (clubDetails?.youtubeTierIntegration == true && AudioRoomCommonUtils.isYoutubeLinked()
                    .not()
            ) {
                link_button.setOnClickListener {
                    linkYoutubeInitiated = true
                    linkYoutube()
                }
                link_youtube_action.visibility = View.VISIBLE
            } else if (linkYoutubeInitiated && youtubeLinkNotificationShown.not()) {
                showNotification(getString(R.string.youtube_linked))
                linkingProgressBar.visibility = View.GONE
                link_youtube_action.visibility = View.GONE
            } else {
                linkingProgressBar.visibility = View.GONE
                link_youtube_action.visibility = View.GONE
            }
        }

    }

    private var linkYoutubeInitiated = false
    var youtubeLinkNotificationShown = false

    private fun showNotification(text: String) {
        val floatingNotificationView =
            SuccessFloatingNotificationView(requireContext(), text)
        val view = floatingNotificationView.getView()
        App.getAPI(InAppNotificationApi::class.java)?.setupInAppFloatingNotification(view)
        App.getAPI(InAppNotificationApi::class.java)?.showInAppFloatingNotification(5000)
        youtubeLinkNotificationShown = true
    }

    private fun linkYoutube() {
        youtubeBrandSignInHelper.initialize(
            requireParentFragment().requireParentFragment(),
            getScopeURLYoutube()
        )
    }

    private fun logCreateRoom() {
        AnalyticsApiImpl.trackOnFirebase(requireContext(), Analytics.FA_START_ROOM, null)
        AnalyticsApiImpl.trackOnFacebook(requireContext(), Analytics.FA_START_ROOM)
    }

    fun leaveClubCTA() {
        val dialog = LeaveClubDialogFragment.newInstance()
        dialog.show(childFragmentManager, "leave_club_bottom_sheet")
    }


    fun reportClub() {
        ReportRoomOrClubBottomSheet.newInstance(object :
            ReportRoomOrClubBottomSheet.ReportRoomOrClubBottomsheetListener {
            override fun reportRoomOrClub() {
                ReportClubOrRoomFragment.newInstance().show(childFragmentManager, tag)
            }
        }).show(childFragmentManager, tag)

    }

    fun navigateToSettings() {
        delayedFetch = true
        findNavController().navigate(R.id.clubSettingsFragment)
    }

    fun navigateToClubMembers(showFollowing: Boolean) {
        clubDetails?.let {
            if (it.myFollowState == FollowState.FOLLOWING.state || it.private.not()) {
                findNavController().navigate(
                    R.id.clubMembersFragment,
                    bundleOf(
                        "memberId" to it.userId,
                        "clubId" to it._id,
                        "isOwner" to it.owner,
                        "showFollowing" to showFollowing
                    )
                )
            }
        }
    }

    private fun wireObservers() {
        viewModel.clubDetails.observe(viewLifecycleOwner, clubDetailsObserver)

        sharedViewModel.pusherRoomEvent.observe(viewLifecycleOwner) {
            onPusherRoomEvent(it.getContentIfNotHandled())
        }

        viewModel.leaveClubResponse.observe(viewLifecycleOwner, Observer { state ->
            when (state) {
                is Success<Any> -> {
                    if (leaveClub) {
                        findNavController().popBackStack()
                    }
                }
                is Error -> {
                    Log.d(TAG, "leaveClubResponse: error")
                }
                else -> {
                }
            }
        })


        viewModel.clubDeleteResponse.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<Any>> { state ->
                when (state) {
                    is Success<Any> -> {
                        if (deletedClub) {
                            onDeleteClubSuccess()
                        }

                    }
                    is Loading -> {

                        Log.d(RoomSettingsFragment.TAG, "club delete Loading ")
                    }
                    is Failed -> {
                        Log.d(RoomSettingsFragment.TAG, "club delete api failed")
                    }
                }
            })

        viewModel.updateClubResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<Any> -> {
                    clubDetails?.let { club ->
                        val messageId = when (club.notificationSubscriptionType) {
                            NotificationType.always -> R.string.notification_changed_to_always
                            NotificationType.sometimes -> R.string.notification_changed_to_sometimes
                            else -> R.string.notification_changed_to_never
                        }
                        updateNotificationIcon(club.notificationSubscriptionType)
                        Toast.makeText(requireContext(), getString(messageId), Toast.LENGTH_SHORT)
                            .show()
                    }
                }
                else -> {

                }
            }
        }

        sharedViewModel.followClubResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<LiveEvent<FollowProfileResponse>> -> {
                    it.data.getContentIfNotHandled()?.data?.let {
                        ZapEventTrackerHelper(context).trackFollowAPI(
                            page_type = ZapFeedType.PROFILE.feedType,
                            referrer_page_type = args.referrerPageType,
                            referrer_zap_id = args.referrerZapId,
                            viewing_profile_id = clubDetails?._id ?: "",
                            viewing_profile_name = clubDetails?.name ?: "",
                            viewing_profile_follow_state = clubDetails?.profileFollowState ?: "",
                            my_profile_follow_state = it.state,
                            isFollow = it.state == "following" || it.state == "requested",
                            analytics = it.analytics
                        )
                    }
                    updateFollowButtonState()
                }
            }
        }

        sharedViewModel.followActionResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<LiveEvent<FollowProfileActionResponse>> -> {


                    it.data.getContentIfNotHandled()?.data?.let {


                        it.analytics?.asJsonObject?.entrySet()?.iterator()?.next()
                            ?.let { keyValue ->
                                clubDetails?.let { profileInfo ->
                                    ZapEventTrackerHelper(context).trackClickFollowAction(
                                        page_type = ZapFeedType.NOTIFICATIONS.feedType,
                                        referrer_page_type = "",
                                        referrer_zap_id = "",
                                        viewing_profile_id = profileInfo._id,
                                        viewing_profile_name = profileInfo.name,
                                        viewing_profile_follow_state = "requested",
                                        my_profile_follow_state = profileInfo.myFollowState,
                                        isConfirm = profileInfo.profileFollowState == "following" || profileInfo.profileFollowState == "requested",
                                        analytics = it.analytics
                                    )
                                }
                            }
                    }
                }
            }
        }
    }

    private fun updateNotificationIconVisibility(clubDetails: ClubDetails) {
//        notification_iv.visibility =
//            if (clubDetails.myFollowState == FollowState.FOLLOWING.state && clubDetails.owner.not()) View.VISIBLE else View.GONE
    }

    private fun onDeleteClubSuccess() {
        if (clubDetails?._id == AuthPrefsUtil.getPrimaryClubId()) {
            AuthPrefsUtil.removePrimaryClub()
        }
        findNavController().popBackStack()
    }

    fun onDeleteClicked() {
        val dialog = DeleteConfirmBottomSheet.newInstance(false)
        dialog.show(childFragmentManager, "delete_room_bottom_sheet")
    }

    fun inviteUsingLink() {
        shareClubLink()
    }

    fun gotoProfile() {
        findNavController().navigate(R.id.profileFragment)
    }


    private fun onPusherRoomEvent(event: RoomPusherEvent?) {
        event?.payload?.let { eventMetadata ->
            if (event.eventType == EventType.CLUB_ROLE_CHANGE.eventName) {
                if (eventMetadata._id == clubDetails?._id) {
                    if (eventMetadata.role == "admin") {
                        showClubAdminSheet()
                    } else {
                        Log.d(TAG, "removed from admin")
                    }
                    scheduleFetchClubDetails()
                } else {
                    //do nothing , as changed role for other club
                }
            }
        }

    }

    private fun showClubAdminSheet() {
        ClubAdminDialogFragment.newInstance().show(childFragmentManager, tag)
    }

    private fun scheduleFetchClubDetails() {
        clubDetails = null
        if (delayedFetch) {
            delayedFetch = false
            //delay for data to reflect on recent changes
            Handler().postDelayed({
                if (isAdded) {
                    viewModel.getClubDetails(getSelectedClubId())
                }
            }, 500)
        } else {
            viewModel.getClubDetails(getSelectedClubId())
        }
    }

    private val clubDetailsObserver =
        Observer<StatefulResult<LiveEvent<ClubDetailsResponse>>> { state ->
            when (state) {
                is Success<LiveEvent<ClubDetailsResponse>> -> {
                    clubDetails = state.data.getContentIfNotHandled()?.data
                    clubDetails?.let {
                        initClubDetailsView()
                        updatedRoomList = clubDetails?.rooms as MutableList<Room>?
                        trackOpebClubEvent()
                        checkYoutubeLinking()
                        updateNotificationIconVisibility(it)
                        if (it._id == AuthPrefsUtil.getPrimaryClubId()) {
                            AuthPrefsUtil.updateClubInfo(it.name, it.thumbnailUrl, it.clubToken)
                        }
                    }
                    stopLoadingEffectWithShimmer()
                }
                is Loading -> {
                    showLoadingEffectWithShimmer()
                }
                is Failed -> {
                    empty_room_list_ghost_view.visibility = View.VISIBLE
                }
            }
        }

    private fun initClubDetailsView() {
        clubDetails?.let {
            showClubHeaders()
            showSelectedFragmentView(0)
            Glide.with(requireContext()).load(it.thumbnailUrl)
                .transform(CircleCrop())
                .into(clubImage as ImageView)
            clubName.text = it.name
            clubHandle.text = "@${it.username}"
            val birthdate = DateTimeUtil.getDateAndMonth(it?.birthDate)

            it.following?.let { following ->
                followingCount.text = RoomCommonUtil.getFormattedCount(following.toLong())
            }
            it?.institute?.shortForm?.let {
                greduation_info_iv.visibility = View.VISIBLE
                greduation_info_tv.text = it
            }
            if (birthdate != null) {
                birthday_info_iv.visibility = View.VISIBLE
                birthday_info_tv.text = "" + birthdate?.first + " " + birthdate?.second
            }


            it.followers?.let { followers ->
                followerCount.text =
                    RoomCommonUtil.getFormattedCount(followers.toLong())
            }

            if (it.details?.coverImageUrl != null) {
                clubCoverIv.visibility = View.VISIBLE
                Glide.with(requireContext()).load(it.details.coverImageUrl)
                    .transform(CenterCrop())
                    .into(clubCoverIv as ImageView)
            } else {
                clubCoverIv.visibility = View.GONE
            }

            if (it.details?.description.isNullOrEmpty().not()) {
                clubDescriptionTv.visibility = View.VISIBLE
                clubDescriptionTv.text = it.details?.description
            } else {
                clubDescriptionTv.visibility = View.GONE
            }

            iv_club_cover.visibility =
                if (AudioRoomCommonUtils.hasEditClubPermissions(it.permissions)) View.VISIBLE else View.GONE
            iv_club_cover.setDataAndListener(
                TurnipBannerView.BannerViewData(clubDetails?.details?.coverImageUrl),
                TurnipBannerView.UploadBannerRequestData(
                    "image/jpeg",
                    5000,
                    "roomCover",
                    null,
                    clubDetails?._id
                ), turnipBannerViewCallback
            )

            updateNotificationIcon(it.notificationSubscriptionType)
            updateFollowButtonState()
            followers_container.visibility = View.VISIBLE
            following_container.visibility = View.VISIBLE
            follow_container.visibility = View.VISIBLE

            following_container.setOnClickListener {
                navigateToClubMembers(true)
            }

            followers_container.setOnClickListener {
                navigateToClubMembers(false)
            }

            if (it.private && it.myFollowState != FollowState.FOLLOWING.state) {
                view_pager_header.visibility = View.GONE
            } else {
                view_pager_header.visibility = View.VISIBLE
            }

            if (it.profileFollowState == FollowState.REQUESTED.state) {
                follow_request_container.visibility = View.VISIBLE

                setBoldTextToTextView(it.name, getString(R.string.wants_to_follow_you), text_title)

                delete_icon.setOnClickListener { view ->
                    sharedViewModel.followAction(it._id, false)
                    clubDetails!!.profileFollowState = FollowState.NOT_FOLLOWING.state
                    follow_request_container.visibility = View.GONE
                    updateFollowButtonState()
                }

                confirm_button.setOnClickListener { view ->
                    sharedViewModel.followAction(it._id, true)
                    clubDetails!!.profileFollowState = FollowState.FOLLOWING.state
                    follow_request_container.visibility = View.GONE
                    updateFollowButtonState()
                }
            }
            myInterestRV.adapter = adapter
            myInterestRV.layoutManager =
                LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            if (UserUtil.hasZapFeatureFlagEnabled()) {
                myInterestContainer.visibility = View.VISIBLE
                if (clubDetails?.userId == AuthPrefsUtil.getUserId()) {
                    val userSelectedInterestList =
                        homeZapSharedViewModel.getUserSelectedInterestList()
                    if (userSelectedInterestList.isNullOrEmpty().not()) {
                        adapter.setUserSelectedInterestList(userSelectedInterestList ?: emptyList())
                        myInterestContainer.visibility = View.VISIBLE
                        addInterestContainer.visibility = View.GONE
                    } else {
                        addInterestContainer.visibility = View.VISIBLE
                        myInterestContainer.visibility = View.GONE
                    }
                } else {
                    val userSelectedInterestList =
                        homeZapSharedViewModel.getSelectedInterestList(it.topics ?: emptyList())
                    if (userSelectedInterestList.isNullOrEmpty().not()) {
                        adapter.setUserSelectedInterestList(userSelectedInterestList)
                        myInterestContainer.visibility = View.VISIBLE
                        addInterestContainer.visibility = View.GONE
                    } else {
                        myInterestContainer.visibility = View.GONE
                        addInterestContainer.visibility = View.GONE
                    }
                }
            } else {
                myInterestContainer.visibility = View.GONE
            }
            updateBestieView(it)
        }
    }

    private fun updateBestieView(details: ClubDetails) {
        if (details.owner.not() && (details.hasBestiedMe == true || details.isBestie == true)) {
            bestie_iv?.let { imageVIew ->
                Glide.with(requireContext()).asGif()
                    .load(if (details.isBestie == true) R.drawable.ic_doggie_for_bestie else R.drawable.bestie_disabled)
                    .into(imageVIew)
            }
            bestie_iv.visibility = View.VISIBLE
        }
    }

    private fun updateFollowButtonState() {
        if (clubDetails?.owner == true) {
            edit_details_btn.visibility = View.VISIBLE
            follow_state_button.visibility = View.GONE
        } else {
            follow_state_button.visibility = View.VISIBLE
            edit_details_btn.visibility = View.GONE
            if (clubDetails?.myFollowState != FollowState.NOT_FOLLOWING.state) {
                follow_state_button.setTextColor(resources.getColor(R.color.turnipWhite))
                follow_state_button.text =
                    getText(if (clubDetails?.myFollowState == FollowState.FOLLOWING.state) R.string.following else R.string.requested)
                follow_state_button.background =
                    resources.getDrawable(R.drawable.background_rounded_corner_gray_black_14dp)
            } else {
                follow_state_button.setTextColor(resources.getColor(R.color.turnipGreyDarkest))
                follow_state_button.text =
                    getText(if (clubDetails?.profileFollowState == FollowState.FOLLOWING.state) R.string.follow_back else R.string.follow)
                follow_state_button.background =
                    resources.getDrawable(R.drawable.background_rounded_corner_white_14dp)
            }
        }
    }

    private fun updateNotificationIcon(notificationSubscriptionType: NotificationType?) {
        when (notificationSubscriptionType) {
            NotificationType.always -> {
                notification_iv.setImageResource(R.drawable.ic_notifications_all)
            }
            NotificationType.never -> {
                notification_iv.setImageResource(R.drawable.ic_notifications_off)
            }
            else -> {
                notification_iv.setImageResource(R.drawable.ic_notifications_some)
            }
        }
    }

    private fun setupFragments() {
        clubDetailsFragmentList.clear()
        if (Prefs.getBoolean(FEATURE_ZAPS)) {
            clubDetailsFragmentList.add(AllZapListFragment.newInstance(args.clubId))
            zapsListTitle.visibility = View.VISIBLE
        }

        if (Prefs.getBoolean(FEATURE_ROOMS)) {
            clubDetailsFragmentList.add(ClubRoomsListFragment.newInstance())
            roomsListTitle.visibility = View.VISIBLE
        }

//        if (clubDetails?.about?.banners?.isNotEmpty() == true) {
//            clubDetailsFragmentList.add(SneakPeakFragment.newInstance())
//            sneakPeakTitle.text = clubDetails?.about?.title
//            sneakPeakTitle.visibility = View.VISIBLE
//        } else {
        sneakPeakTitle.visibility = View.GONE
//        }
//
//        if (clubDetails?.leaderBoard?.boards?.isNotEmpty() == true) {
//            clubDetailsFragmentList.add(LeaderboardFragment.newInstance())
//            leaderboardTitle.visibility = View.VISIBLE
//            leaderboardTitle.text = clubDetails?.leaderBoard?.title
//        } else {
        leaderboardTitle.visibility = View.GONE
//        }
        val adapter = ContainerFragmentPagerAdapter(this, clubDetailsFragmentList)
        clubViewPager.adapter = adapter
        clubViewPager.isUserInputEnabled = false
        clubViewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {

            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                when (position) {
                    0 -> {
                        highlightSelectedPageHeader(0)
                        showSelectedFragmentView(0)
                    }
                    1 -> {
                        highlightSelectedPageHeader(1)
                        showSelectedFragmentView(1)
                    }
                    2 -> {
                        highlightSelectedPageHeader(2)
                        showSelectedFragmentView(2)
                    }
                    3 -> {
                        highlightSelectedPageHeader(3)
                        showSelectedFragmentView(3)
                    }
                }
            }
        })
        setupNavigatonHeaderWithViewPager()
    }

    private fun showSelectedFragmentView(page: Int) {
        if (AudioRoomCommonUtils.hasCreateRoomPermissions(clubDetails?.permissions ?: emptyList()))
        //TODO
        // make this tab visible based on the page is
        // zaps or rooms not by hardcoding position.
            if (page == 1) {
                addNewRoomToClub.visibility = View.VISIBLE
            } else {
                addNewRoomToClub.visibility = View.GONE
            }

        if (page == 0 && clubDetails?.userId == AuthPrefsUtil.getUserId() && UserUtil.hasZapFeatureFlagEnabled()) {
            createZapFAB.visibility = View.VISIBLE
        } else {
            createZapFAB.visibility = View.GONE
        }
    }


    fun highlightSelectedPageHeader(selectedPage: Int) {
        headerList.forEachIndexed { index, view ->
            headerList[index].isSelected = index == selectedPage
        }
    }

    private fun setupNavigatonHeaderWithViewPager() {
        zapsListTitle.setOnClickListener {
            clubViewPager.currentItem = 0
        }
        roomsListTitle.setOnClickListener {
            clubViewPager.currentItem = 1
        }
        sneakPeakTitle.setOnClickListener {
            clubViewPager.currentItem = 2
        }
        leaderboardTitle.setOnClickListener {
            clubViewPager.currentItem = 3
        }
        headerList.add(zapsListTitle)
        headerList.add(roomsListTitle)
        headerList.add(sneakPeakTitle)
        headerList.add(leaderboardTitle)
    }

    private fun shareClubLink() {
        if (clubDetails?._id == AuthPrefsUtil.getPrimaryClubId()&& UserUtil.hasZapFeatureFlagEnabled()) {
            val shareLinkBottomSheet = ShareLinkBottomSheetData(
                clubDetails?.shareHeader,
                clubDetails?.shareSubHeader,
                clubDetails?.shareText,
                clubDetails?.profileShareLink,
                null,
                null,
                ShareType.PROFILE,
            )
            ShareLinkBottomSheet.newInstance(
                clubDetails?.socialCardImageUrl, shareLinkBottomSheet,
                null, ZapFeedType.PROFILE, null
            ).show(childFragmentManager, tag)
        } else {
            if (!TextUtils.isEmpty(AuthPrefsUtil.getPrimaryClubInviteLink())) {
                launchShareClub()
            }
        }
    }

    private fun launchShareClub() {
        val clubLink =
            if (clubDetails?.userId == AuthPrefsUtil.getUserId()) AuthPrefsUtil.getPrimaryClubInviteLink() else clubDetails?.profileShareLink
        val shareClubInviteLink = Intent(Intent.ACTION_SEND)
        shareClubInviteLink.type = "text/plain"
        val text = "Follow ${clubDetails?.name} @ $clubLink"
        shareClubInviteLink.putExtra(Intent.EXTRA_TEXT, text)
        shareClubInviteLink.putExtra(Intent.EXTRA_HTML_TEXT, text)
        val intent =
            Intent.createChooser(shareClubInviteLink, "Invite friends to your club")
        startActivity(intent)
    }

    override fun onResume() {
        super.onResume()
        updateRoomJoinedNotification()
        logFeedViewEvent()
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
            isNewleCreatedRoom = true
        )
    }

    fun onRoomSelected(roomSelected: RoomSelected?, isNewleCreatedRoom: Boolean) {
        roomSelected?.let {
            if (AudioRoomCommonUtils.isInAnotherRoom(roomSelected.agoraChannel)) {
                showSwitchChannelDialog(roomSelected, isNewleCreatedRoom)
            } else
                launchRoomDetails(roomSelected, isNewleCreatedRoom)
        }
    }


    private fun showSwitchChannelDialog(roomSelected: RoomSelected, isNewleyCreatedRoom: Boolean) {
        val dialog = RoomSwitchConfirmationDialogFragment.newInstance(roomSelected,
            object : RoomSwitchConfirmationListener {
                override fun onConfirmed(roomSelected: RoomSelected) {
                    launchRoomDetails(roomSelected, isNewleyCreatedRoom)
                }
            })
        dialog.show(childFragmentManager, "room_switch_confirmation")
    }


    fun launchRoomDetails(roomSelected: RoomSelected, isNewleyCreatedRoom: Boolean) {
        try {
            val action =
                ClubDetailsFragmentDirections.actionClubDetailsFragmentToRoomDetailsContainerFragment(
                    roomSelected._id,
                    roomSelected.name,
                    roomSelected.agoraChannel,
                    roomSelected.thumbnail_url,
                    isNewleyCreatedRoom,
                    roomSelected.clubId ?: ""
                )
            findNavController().navigate(action)
        } catch (e: Exception) {
            findNavController().navigate(
                R.id.roomDetailsContainerFragment, bundleOf(
                    "roomID" to roomSelected._id,
                    "channelName" to roomSelected.name,
                    "channelKey" to roomSelected.agoraChannel,
                    "thumbnail" to roomSelected.thumbnail_url,
                    "isNewelyCreatedRoom" to isNewleyCreatedRoom,
                    "clubId" to roomSelected.clubId
                )
            )
        }
    }

    private fun updateRoomJoinedNotification() {
        val currentlyJoinedRoomInfo = getCurrentJoinedRoomInfo()

        if (currentlyJoinedRoomInfo?.isJoined == true) {
            App.getAPI(InAppNotificationApi::class.java)?.showInAppHeaderNotification()
        } else {
            App.getAPI(InAppNotificationApi::class.java)?.hideInAppHeaderNotification()
        }
    }

    override fun startClubCreationFlow() {
        // Not required.
    }

    fun deleteClub() {
        clubDetails?.let {
            deletedClub = true
            viewModel.deleteClub(it._id, requireActivity())
        }
    }

    fun onConfirmedLeaveClub() {
        clubDetails?.let {
            leaveClub = true
            viewModel.leaveClub(it._id, requireContext())
        }
    }

    fun hideClubHeaders() {
        clubImage.visibility = View.GONE
        clubName.visibility = View.GONE
        clubDescriptionTv.visibility = View.GONE
        followers_container.visibility = View.GONE
        following_container.visibility = View.GONE
    }

    fun showClubHeaders() {
        clubImage.visibility = View.VISIBLE
        clubName.visibility = View.VISIBLE
        clubDescriptionTv.visibility = View.VISIBLE
        following_container.visibility = View.VISIBLE
        followers_container.visibility = View.VISIBLE
    }

    private fun dismissFab() {
        ivAddNewRoom.setImageResource(R.drawable.ic_fab_open)
        tvAddNewRoom.visibility = View.VISIBLE
        addNewRoomToClub.setBackgroundResource(R.drawable.background_round_corner_accent_18dp)
        fab_overlay.visibility = View.GONE
        create_fab_option.visibility = View.GONE

    }

    private fun showFab() {
        addNewRoomToClub.setBackgroundResource(R.drawable.background_rounded_corner_gray_black_14dp)
        ivAddNewRoom.setImageResource(R.drawable.ic_fab_close)
        tvAddNewRoom.visibility = View.GONE
        create_fab_option.visibility = View.VISIBLE
        fab_overlay.visibility = View.VISIBLE
    }

    fun showAuditLogs() {
        clubDetails?._id?.let {
            findNavController().navigate(
                R.id.auditLogFragment,
                bundleOf("id" to it, "isClub" to true)
            )
        }
    }

    private fun openNotificationsBottomSheet() {
        ClubNotificationsBottomSheet.newInstance(
            clubDetails?.notificationSubscriptionType ?: NotificationType.sometimes
        ).show(childFragmentManager, tag)
    }

    fun updateNotificationsSetting(currentSelection: NotificationType) {
        clubDetails?.let {
            if (currentSelection != it.notificationSubscriptionType) {
                viewModel.updateClubNotificationSetting(it._id, currentSelection)
                it.notificationSubscriptionType = currentSelection
            }
        }
    }

    fun onClubSelected(club: MyClubInfo?) {
        club?.let {
            selectedClubId = it._id
            viewModel.getClubDetails(it._id)
            saveDefaultClub(it)
            showNotification(getString(R.string.club_switched_notification, it.name))
        }
    }

    private fun saveDefaultClub(primary: MyClubInfo) {
        AuthPrefsUtil.savePrimaryClub(primary)
    }


    private val turnipBannerViewCallback = object : TurnipBannerView.TurnipBannerViewCallback {
        override fun onUploadSuccessful() {
            loading_view_2.visibility = View.GONE
            viewModel.getClubDetails(getSelectedClubId())
        }

        override fun onRemoveSuccessful() {
            loading_view_2.visibility = View.GONE
        }

        override fun onUploadFailed() {
            loading_view_2.visibility = View.GONE
        }

        override fun onUploadingStarted() {
            loading_view_2.visibility = View.VISIBLE

        }
    }

    fun getSelectedClubId(): String {
        return selectedClubId ?: args.clubId
    }

    private fun logFeedViewEvent() {
        pageViewTimeStamp = System.currentTimeMillis()
        ZapEventTrackerHelper(requireContext()).trackPageViewEvent(pageType = ZapFeedType.PROFILE.feedType)
    }

    override fun onPause() {
        super.onPause()
        pageViewTimeStamp?.let {
            ZapEventTrackerHelper(requireContext()).trackProfileViewDuration(
                eventName = Analytics.TRACK_VIEW_PROFILE_FEED,
                startTime = pageViewTimeStamp,
                referrer_zap_id = args.referrerZapId,
                referrer_page_type = args.referrerPageType,
                analytics = clubDetails?.analytics,
                whose_profile = args.clubId
            )
        }
    }


    private fun showLoadingEffectWithShimmer() {
        shimmerLayout.visibility = View.VISIBLE
        back_icon.visibility = View.GONE
        share_room.visibility = View.GONE
        setting.visibility = View.GONE
        shimmerLayout.startShimmer()
    }

    private fun stopLoadingEffectWithShimmer() {
//        Handler().postDelayed({
        shimmerLayout?.stopShimmer()
        shimmerLayout?.visibility = View.GONE
        back_icon.visibility = View.VISIBLE
        share_room.visibility = View.VISIBLE
        setting.visibility = View.VISIBLE
//        },200)

    }

    fun unfollowClub(id: String) {
        onFollowConfirmed()
    }

    fun onBestieConfirmed(bestie: Boolean) {
        TODO("Not yet implemented")
    }
}