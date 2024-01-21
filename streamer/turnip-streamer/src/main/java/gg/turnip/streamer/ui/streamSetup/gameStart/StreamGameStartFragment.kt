package gg.turnip.streamer.ui.streamSetup.gameStart

import android.content.Intent
import android.graphics.LinearGradient
import android.graphics.Shader
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.observe
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.turnipstyle.bottomsheet.AnnouncementBottomSheet
import com.turnipstyle.data.AnnouncementType
import com.turnipstyle.util.RandomUtils
import gg.turnip.analytics.AnalyticsApi
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.ScreenViewEventsLogger
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.auth.util.AuthUtils
import gg.turnip.auth.util.Prefs
import gg.turnip.auth.util.UserUtil
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.in_app_notification.InAppNotificationApi
import gg.turnip.platform.App
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.BaseNavFragment
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.network.data.stream.CarouselData
import gg.turnip.streamer.network.data.stream.StreamHomeData
import gg.turnip.streamer.network.data.stream.StreamHomeResponse
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.screenCapture.PermissionConfirmationDialog
import gg.turnip.streamer.service.StreamService
import gg.turnip.streamer.service.isStreaming
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Constants.STREAM_ANNOUNCEMENT
import gg.turnip.streamer.utils.Constants.TRACK_STREAM_PAGE_VIEW
import gg.turnip.streamer.utils.KEY_STREAM_ANNOUNCEMENT
import gg.turnip.streamer.utils.KEY_STREAM_ANNOUNCEMENT_TITLE
import gg.turnip.streamer.utils.KEY_STREAM_ANNOUNCEMENT_TYPE
import gg.turnip.streamer.utils.PermissionHelper
import gg.turnip.streamer.utils.SOFT_UPDATE_COOLDOWN
import gg.turnip.streamer.utils.ServiceTools
import gg.turnip.streamer.utils.StreamerRemoteConfig
import gg.turnip.tunrip_rooms_api.RoomsApi
import kotlinx.android.synthetic.main.fragment_game_start_stream.banner_card
import kotlinx.android.synthetic.main.fragment_game_start_stream.banner_image
import kotlinx.android.synthetic.main.fragment_game_start_stream.btnSetupStream
import kotlinx.android.synthetic.main.fragment_game_start_stream.ivBottom
import kotlinx.android.synthetic.main.fragment_game_start_stream.ivProfile
import kotlinx.android.synthetic.main.fragment_game_start_stream.myVideos
import kotlinx.android.synthetic.main.fragment_game_start_stream.promoCarousel
import kotlinx.android.synthetic.main.fragment_game_start_stream.promo_container
import kotlinx.android.synthetic.main.fragment_game_start_stream.rootScroll
import kotlinx.android.synthetic.main.fragment_game_start_stream.screenRecordContainer
import kotlinx.android.synthetic.main.fragment_game_start_stream.start_streaming_tv
import kotlinx.android.synthetic.main.fragment_game_start_stream.stream_announcement
import kotlinx.android.synthetic.main.fragment_game_start_stream.stream_desc
import kotlinx.android.synthetic.main.fragment_game_start_stream.tvFAQ

class StreamGameStartFragment() : BaseNavFragment() {


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        //Directly going to end stream Frag
        if (requireActivity().intent.getBooleanExtra(
                Constants.IS_STREAM_END,
                false
            )
        ) findNavController().navigate(R.id.action_StreamGameStartFragment_to_StreamGameEndFragment) else   //IF Stream Service is Already running show Stream is already running frag
            if (ServiceTools.isServiceRunning(
                    requireContext(),
                    StreamService::class.java
                )
            ) {
                if (StreamService.streamState.isStreaming()) findNavController().navigate(
                    R.id.action_StreamGameStartFragment_to_StreamOngoingFragment
                )
                if(StreamService.recordingRunning) findNavController().navigate(R.id.action_StreamGameStartFragment_to_recordingOngoingFragment)
            }


        AnalyticsApiImpl.setScreen(
            requireContext(), Constants.HOME, Constants.PROP_HOME_SCREEN
        )
        return inflater.inflate(R.layout.fragment_game_start_stream, container, false)
    }

    private val sharedViewModel: StreamerSharedViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        UserUtil.checkExactAlarmPermissionGranted(requireActivity())

        //changing status bar color
        requireActivity().window.statusBarColor =
            ContextCompat.getColor(requireContext(), R.color.color150)

/*        Glide.with(requireContext()).load(R.drawable.homepage_header)
            .into(ivBottom)*/

        val width = start_streaming_tv.paint.measureText("Start Streaming");
        start_streaming_tv.paint.shader = LinearGradient(
            0f, 0f, width, start_streaming_tv.textSize,
            intArrayOf(
                ContextCompat.getColor(requireContext(), R.color.title_gradient_start_lightyello),
                ContextCompat.getColor(requireContext(), R.color.title_gradient_center_yello),
                ContextCompat.getColor(requireContext(), R.color.title_gradient_end_lightgreen)
            ),
            null,
            Shader.TileMode.CLAMP
        )
        wireListerners()
        initCarousel()
        /**
         * request for medata and save it to shared viewmodel
         * */
        if (AuthUtils.isUserTokenPresent()) {
            sharedViewModel.meData(AuthUtils.getAccessToken())
        }
        checkForAnnouncements()
        sharedViewModel.getStreamHome()

    }

    private fun initCarousel() {
        promoCarousel.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)

        promoCarousel.adapter =  StreamHomeCarouselAdapter(requireContext(), listOf(), object : OnItemClickListener {
            override fun onItemClick(item: CarouselData) {
                launchCarouselUrl(item.carouselUrl)
            }
        })
    }

    private fun launchCarouselUrl(url: String) {
        if (url.contains("turnip.gg")) {
            val intent =
                Intent(context, requireActivity().javaClass).apply {
                    data = Uri.parse(url)
                }
            requireContext().startActivity(intent)

        } else {
            gg.turnip.streamer.utils.RandomUtils.launchURLinChrome(url,requireContext())
        }
    }

    private fun wireListerners() {
        btnSetupStream.setOnClickListener {
            if (findNavController().currentDestination?.id == R.id.StreamGameStartFragment)
                findNavController().navigate(R.id.action_StreamGameStartFragment_to_StreamGameSelectFragment)
            AnalyticsApiImpl.track(requireContext(), Constants.TRACK_START_STREAM_SETUP)

        }

        ivProfile.setOnClickListener {
            if (findNavController().currentDestination?.id == R.id.StreamGameStartFragment)
                findNavController().navigate(R.id.action_StreamGameStartFragment_to_ProfileFragment)
            AnalyticsApiImpl.track(requireContext(), Constants.PROFILE)
        }

        tvFAQ.setOnClickListener {
            if (findNavController().currentDestination?.id == R.id.StreamGameStartFragment)
                findNavController().navigate(R.id.action_StreamGameStartFragment_to_FAQFragment)
            AnalyticsApiImpl.track(requireContext(), Constants.Analytics.FAQ_HOME_SCREEN)
        }

        myVideos.setOnClickListener {
            openRecordingsFolder()
        }

        sharedViewModel.streamHome.observe(viewLifecycleOwner) { state ->
            when (state) {
                is Loading -> {

                }
                is Success<StreamHomeResponse> -> {
                    populateHomeView(state.data.data)
                }
                is Error -> {

                }
                else -> {
                    Log.d(TAG, "wireListerners: ")
                }
            }
        }
    }

    private fun openRecordingsFolder() {
        if (PermissionHelper.shouldAskPermission() && !PermissionHelper.hasPermissionsGranted(
                requireContext(),
                PermissionHelper.RECORDER_PERMISSIONS
            )
        ) {
            sharedViewModel.permissionRequested.clear()
            sharedViewModel.permissionRequested.addAll(PermissionHelper.RECORDER_PERMISSIONS)
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                PermissionHelper.requestPermissions(
                    requireParentFragment().requireParentFragment(),
                    PermissionHelper.RECORDER_PERMISSIONS, PermissionHelper.REQUEST_CODE_PERMISSION
                ) {
                    PermissionConfirmationDialog.getInstance(
                        "Require these permission to stream",
                        it
                    ).show(
                        requireParentFragment().requireParentFragment().childFragmentManager,
                        "Permission Dialog"
                    )
                }
            }
        } else {
            if (findNavController().currentDestination?.id == R.id.StreamGameStartFragment)
                findNavController().navigate(R.id.action_StreamGameStartFragment_to_recordingListFragment)
        }
    }

    private fun populateHomeView(data: StreamHomeData?) {
        if (data == null) {
            promo_container.visibility = View.GONE
            ivBottom.visibility = View.VISIBLE
        } else {
            promo_container.visibility = View.VISIBLE
            ivBottom.visibility = View.GONE

            if (data.bannerImage?.isEmpty() == false) {
                Glide.with(requireContext()).load(data.bannerImage).into(banner_image)
                banner_image.setOnClickListener {
                    launchCarouselUrl(data.bannerUrl)
                }
            } else {
                banner_card.visibility = View.GONE
            }

            val adapter = promoCarousel.adapter
            if (!data.carousels.isNullOrEmpty() && adapter is StreamHomeCarouselAdapter) {
                adapter.updateContent(data.carousels)
            }

            data.liveStreams?.let {
                start_streaming_tv.text = getString(R.string.like_a_pro)
                stream_desc.text = getString(R.string.join_x_streamers, it)
                stream_desc.setCompoundDrawablesRelativeWithIntrinsicBounds(
                    R.drawable.ic_steam_strike,
                    0,
                    0,
                    0
                )
            }

            screenRecordContainer.setOnClickListener {
                if (findNavController().currentDestination?.id == R.id.StreamGameStartFragment)
                    findNavController().navigate(R.id.action_StreamGameStartFragment_to_screenRecorderFragment)
            }
            rootScroll.scrollTo(0,400)

        }
    }


    override fun onResume() {
        super.onResume()
        try {

            if (App.getAPI(RoomsApi::class.java)?.isCurrentlyInAnyRooms() == true)
                App.getAPI(InAppNotificationApi::class.java)?.showInAppHeaderNotification()
            else
                App.getAPI(InAppNotificationApi::class.java)?.hideInAppHeaderNotification()

        }catch (ise: IllegalStateException){
            TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                ?.logExceptionWithMessage(ise, "StreamerGameStart OnResume()")
        }
        logFeedViewEvent()
    }

    private fun checkForAnnouncements() {
        val announcement = StreamerRemoteConfig.getString(KEY_STREAM_ANNOUNCEMENT)
        val announcementTitle = StreamerRemoteConfig.getString(KEY_STREAM_ANNOUNCEMENT_TITLE)
        val announcementType = StreamerRemoteConfig.getString(KEY_STREAM_ANNOUNCEMENT_TYPE)

        announcement?.let {
            if (announcementType == AnnouncementType.UPDATE_PLAYSTORE.name || announcementType == AnnouncementType.UPDATE_IN_APP.name ) {
                showAnnouncementBottomSheet(it, announcementTitle,announcementType)
            } else if (announcementType == AnnouncementType.UPDATE_PLAYSTORE_SOFT.name) {
                if (RandomUtils.showAppUpdateAnnouncement(Prefs.getLong(RandomUtils.APP_UPDATE_CHECK_TIMESTAMP,0),
                        StreamerRemoteConfig.getLong(SOFT_UPDATE_COOLDOWN)?.toInt() ?: 120)) {
                    Prefs.putLong(RandomUtils.APP_UPDATE_CHECK_TIMESTAMP,System.currentTimeMillis())
                    showAnnouncementBottomSheet(it, announcementTitle,announcementType)
                }
            } else if (it.isNotEmpty()) {
                stream_announcement.visibility = View.VISIBLE
                stream_announcement.findViewById<TextView>(R.id.announcement_text).text =
                    if (announcementTitle.isNullOrEmpty()) it else announcementTitle
                stream_announcement.setOnClickListener {
                    showAnnouncementBottomSheet(
                        announcement,
                        announcementTitle,
                        announcementType

                    )
                }

                TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)?.track(
                    requireContext(),
                    Constants.Analytics.DRAW_ANNOUNCEMENT
                )
                if (Prefs.getString(STREAM_ANNOUNCEMENT) != it) {
                    Prefs.putString(STREAM_ANNOUNCEMENT, it)
                    showAnnouncementBottomSheet(it, announcementTitle,announcementType)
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
            Constants.Analytics.OPEN_ANNOUNCEMENT
        )
        TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)?.track(
            requireContext(),
            Constants.Analytics.STREAM_NOW_OPEN_ANNOUNCEMENT
        )
        Handler(Looper.getMainLooper()).postDelayed({
            showAnnouncements(announcement, announcementTitle, announcementType)
        }, 500)    }

    private fun showAnnouncements(
        announcement: String,
        announcementTitle: String?,
        announcementType: String?
    ) {
        if (isResumed) {
            val dialog = AnnouncementBottomSheet.newInstance(announcement, announcementTitle, announcementType)
                if (announcementType == AnnouncementType.UPDATE_IN_APP.name || announcementType == AnnouncementType.UPDATE_PLAYSTORE.name) {
                dialog.isCancelable = false
                }
            dialog.show(childFragmentManager, "stream_announcement_bottom_sheet")
        }

    }
    var pageViewTimeStamp : Long? = null

    private fun logFeedViewEvent() {
        pageViewTimeStamp = System.currentTimeMillis()
        ScreenViewEventsLogger(requireContext()).trackPageViewEvent(pageType = TRACK_STREAM_PAGE_VIEW, AuthPrefsUtil.getPrimaryClubId(),AuthPrefsUtil.getUserId())
    }


    override fun onPause() {
        super.onPause()

        pageViewTimeStamp?.let {
            ScreenViewEventsLogger(requireContext()).trackPageViewDuration(
                eventName =  TRACK_STREAM_PAGE_VIEW,
                startTime = pageViewTimeStamp,
                AuthPrefsUtil.getPrimaryClubId(),
                AuthPrefsUtil.getUserId()
            )
        }
    }


    companion object {
        const val TAG = "StreamGameStartFragment"
    }
}