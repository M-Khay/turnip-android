package com.rooms.ui.profile.search

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.FragmentProfileSearchBinding
import com.rooms.database.TurnipRoomDatabaseClient
import com.rooms.network.data.clubdetail.FollowProfileResponse
import com.rooms.network.data.profile.Profile
import com.rooms.network.data.profile.SearchProfileResponse
import com.rooms.network.data.search.FollowRecommendationProfile
import com.rooms.network.data.search.FollowRecommendationResponse
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.main.RoomSharedViewModel
import com.rooms.ui.profile.search.adapter.ProfileSearchListAdapter
import com.rooms.ui.profile.search.adapter.RecommendedProfileActionListener
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.rooms.ui.zap.adapter.OnItemClickListener
import com.rooms.util.Analytics
import com.turnipstyle.util.TextUtil.textChanges
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.auth.util.UserUtil
import gg.turnip.platform.TurnipActivity
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.LiveEvent
import gg.turnip.streamer.utils.PermissionHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.invoke
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

class ProfileSearchFragment : BaseNavFragment() {

    var adapter: ProfileSearchListAdapter? = null
    val profileSearchViewModel: ProfileSearchViewModel by viewModels()
    private val sharedViewModel: RoomSharedViewModel by viewModels()

    var recommendedProfiles: List<FollowRecommendationProfile>? = null

    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    val mBinding : FragmentProfileSearchBinding by viewBinding(
        FragmentProfileSearchBinding::bind)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mBinding.rvProfileList.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        adapter = ProfileSearchListAdapter(requireContext())
        adapter?.setOnProfileClickListener(onProfileIconClickListener)
        adapter?.setOnRemoveProfileClickListener(onRemoveProfileClickListener)
        adapter?.setRecommendedProfileActionListener(profileActionListener)
        mBinding.rvProfileList.adapter = adapter
        wireObserver()
        wireListener()
        profileSearchViewModel.getRecommendedFriends()
        showLastSearchedResultsState()
    }

    override fun onResume() {
        super.onResume()
        logFeedViewEvent()
        setupUI()

    }

    private fun setupUI() {
        mBinding.searchTextView.requestFocus()
        val inputMethodManager =
            context?.getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager
        inputMethodManager.showSoftInput(mBinding.searchTextView, InputMethodManager.SHOW_IMPLICIT)
        if (UserUtil.hasUserSyncedContactList().not()) {
            if (PermissionHelper.hasPermissionsGranted(
                    requireContext(), listOf(Manifest.permission.READ_CONTACTS)
                )
            ) {
                startContactSyncWorker()
            } else if (PermissionHelper.isPermissionPermanentlyDenied(
                    this,
                    Manifest.permission.READ_CONTACTS
                )
            ) {
                // check if its mandatory for this user, then show sync contacts from settings page.
                showContactPermissionFromSettings()
            } else {
                showContactPermissionHeader()
            }

        } else {
            hideContactPermissionHeader()
        }

        if (UserUtil.hasPnPermissionGranted(requireContext())) {
            hidePnPermissionHeader()
        } else if (UserUtil.hasPnPermissionPermanentlyDenied(this) ||
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
        ) {
            showEnablePnPermissionFromSettingsHeader()
        } else {
            showRequestPnPermissionHeader()
        }

    }


    private fun wireListener() {
        mBinding.searchTextView.textChanges().debounce(400)
            .onEach {
                if (it.isNullOrBlank().not()) {
                    profileSearchViewModel.getProfileListForSearchText(it.toString().trim())
                } else {
                    resetSearchListView()
                }
            }
            .launchIn(lifecycleScope)

        mBinding.searchCancel.setOnClickListener {
            resetSearchListView()
        }

        mBinding.cancelSearch.setOnClickListener {
            closeSearchListView()
        }

        mBinding.syncContactHearder.addFriends.setOnClickListener {
            PermissionHelper.requestPermissions(
                this,
                listOf(Manifest.permission.READ_CONTACTS),
                PermissionHelper.REQUEST_CODE_PERMISSION_READ_CONTACTS
            )
        }

        mBinding.syncContactHearder.goToSettings.setOnClickListener {
            val i = Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:" + requireContext().packageName)
            )
            startActivity(i)
        }
        mBinding.pnPermissionHeader.pnGoToSettings.setOnClickListener {
            val i = Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:" + requireContext().packageName)
            )
            startActivity(i)
        }

        mBinding.pnPermissionHeader.turnOnPnNotification.setOnClickListener {
            getPNPermission()
        }


    }

    private fun wireObserver() {
        profileSearchViewModel.profileList.observe(viewLifecycleOwner) { it ->
            when (it) {
                is Success<LiveEvent<SearchProfileResponse>> -> {
                    val searchedProfiles = it.data.peekContent().profiles
                    if (searchedProfiles.isNotEmpty()) {
                        showFreshSearchedResultsState(searchedProfiles)
                    } else {
                        showNoResultsState()
                    }
                }
                is Loading -> {
                    mBinding.searchProgressBar.visibility = View.VISIBLE
                }
                is Failed -> {
                    mBinding.searchProgressBar.visibility = View.GONE
                }
                else -> {

                }
            }
        }

        profileSearchViewModel.recommendationList.observe(viewLifecycleOwner) {
            when (it) {
                is Success<FollowRecommendationResponse> -> {
                    recommendedProfiles = it.data.profiles
                    if (recommendedProfiles.isNullOrEmpty().not()) {
                        showRecommendedProfiles()
                    }
                }
                is Loading -> {
                    //loader to add
                }
                else -> {
                    //do nothing
                }
            }
        }

        sharedViewModel.followClubResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<LiveEvent<FollowProfileResponse>> -> {
                    it.data.getContentIfNotHandled()?.data?.let {response ->
                        adapter?.findProfilesForId(response.followedProfileIds)?.forEach { profile ->
                            ZapEventTrackerHelper(context).trackFollowAPI(
                                page_type = "search_page",
                                referrer_page_type = "",
                                referrer_zap_id = "",
                                viewing_profile_id = profile.profileId,
                                viewing_profile_name = profile.name,
                                viewing_profile_follow_state = "",
                                my_profile_follow_state = response.state,
                                isFollow = response.state == "following" || response.state == "requested",
                                analytics = response.analytics
                            )
                        }

                    }
                }

                else -> {}
            }
        }
    }

    private fun showNoResultsState() {
        mBinding.searchProgressBar?.visibility = View.GONE
        mBinding.noResultsTV?.visibility = View.VISIBLE
        adapter?.clearSearchResults()
        mBinding.noResultsTV?.text = "No results found for \"${mBinding.searchTextView.text.trim()}\""
    }

    private fun resetSearchListView() {
        mBinding.searchTextView.text.clear()
        adapter?.clearSearchResults()
        if (recommendedProfiles.isNullOrEmpty().not()) {
            showRecommendedProfiles()
        }
    }

    private fun showRecommendedProfiles() {
//        if (adapter?.getIsFreshResultShowing() == false) {
////            clearRecentSearch.visibility = View.VISIBLE
//            emptySearchView?.visibility = View.GONE
//            searchProgressBar?.visibility = View.GONE
//            noResultsTV?.visibility = View.GONE
//            noResultsTV?.text = "No results found"
//        }
        adapter?.showRecommendedProfiles(recommendedProfiles)

    }

    private fun closeSearchListView() {
        val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as
                InputMethodManager
        imm.hideSoftInputFromWindow(view?.windowToken, 0)
        findNavController().popBackStack()
    }


    private fun showFreshSearchedResultsState(searchedProfiles: List<Profile>) {
        adapter?.setSearchedProfileList(searchedProfiles)
        setupSearchResultView()
    }

    private fun showLastSearchedResultsState() {
        scope.launch {
            val recentlySearchedProfile = TurnipRoomDatabaseClient.instance.searchedProfileDao()
                .getRecentlySearedProfileList().reversed()

            Dispatchers.Main {
                when (recentlySearchedProfile.size) {
                    0 -> {
                        setupEmptySearchView()
                        adapter?.setLastSearchedProfileList(recentlySearchedProfile)
                    }
                    else -> {
                        setupSavedSearchResultView()
                        adapter?.setLastSearchedProfileList(recentlySearchedProfile)
                    }
                }
            }
        }
    }

    private fun setupEmptySearchView() {
//        clearRecentSearch.visibility = View.GONE
        mBinding.searchProgressBar?.visibility = View.GONE
        mBinding.noResultsTV?.visibility = View.GONE
        mBinding.noResultsTV?.text = "No results found"
        mBinding.emptySearchView?.visibility = View.VISIBLE
    }

    private fun setupSearchResultView() {
//        clearRecentSearch.visibility = View.GONE
        mBinding.emptySearchView?.visibility = View.GONE
        mBinding.searchProgressBar?.visibility = View.GONE
        mBinding.noResultsTV?.visibility = View.GONE
        mBinding.noResultsTV?.text = "No results found"
    }

    private fun setupSavedSearchResultView() {
        if (adapter?.getIsFreshResultShowing() == false) {
//            clearRecentSearch.visibility = View.VISIBLE
            mBinding.emptySearchView?.visibility = View.GONE
            mBinding.searchProgressBar?.visibility = View.GONE
            mBinding.noResultsTV?.visibility = View.GONE
            mBinding.noResultsTV?.text = "No results found"
        }
    }

    private val onProfileIconClickListener = object : OnItemClickListener<Profile> {
        override fun onItemClick(view: View?, position: Int, data: Profile) {
            scope.launch {
                TurnipRoomDatabaseClient.instance.searchedProfileDao().insertSearchedProfile(data)
            }
            findNavController().navigate(
                R.id.clubDetailsFragment,
                bundleOf("clubId" to data.profileId,  "referrerPageType" to "search_page","referrerZapId" to "")
            )
        }
    }

    private val onRemoveProfileClickListener = object : OnItemClickListener<Profile> {
        override fun onItemClick(view: View?, position: Int, data: Profile) {
            scope.launch {
                TurnipRoomDatabaseClient.instance.searchedProfileDao()
                    .deleteSearchedProfiles(data.profileId)
                showLastSearchedResultsState()
            }
        }
    }

    private val profileActionListener = object : RecommendedProfileActionListener {
        override fun followProfile(profile: String, follow: Boolean) {
            sharedViewModel.followClub(profile, follow, requireContext())
        }

        override fun openViewAllSearches() {
            findNavController().navigate(R.id.viewAllProfileSearchFragment)
        }
    }

    private fun logFeedViewEvent() {
        pageViewTimeStamp = System.currentTimeMillis()
        ZapEventTrackerHelper(requireContext()).trackPageViewEvent(pageType = Analytics.TRACK_SEARCH_PAGE)
    }


    override fun onPause() {
        super.onPause()

        pageViewTimeStamp?.let {
            ZapEventTrackerHelper(requireContext()).trackPageViewDuration(
                eventName = Analytics.TRACK_VIEW_SEARCH_PAGE,
                startTime = pageViewTimeStamp,
                null,
                null
            )
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        when (requestCode) {
            PermissionHelper.REQUEST_CODE_PERMISSION_READ_CONTACTS -> {
                var allPermissionGranted: Boolean = true
                for (result in grantResults) {
                    if (result != PackageManager.PERMISSION_GRANTED) {
                        allPermissionGranted = false
                        break
                    }
                }
                if (allPermissionGranted) {
                    startContactSyncWorker()
                } else {
                    if (PermissionHelper.isPermissionPermanentlyDenied(
                            this,
                            Manifest.permission.READ_CONTACTS
                        )
                    ) {
                        // check if its mandatory for this user, then show sync contacts from settings page.
                        showContactPermissionFromSettings()
                    }

                }
            }
            PermissionHelper.REQUEST_CODE_PERMISSION_POST_NOTIFICATION -> {
                val zapEventTrackerHelper = ZapEventTrackerHelper(requireContext())

                if (PermissionHelper.hasPermissionsGranted(
                        requireContext(),
                        listOf(Manifest.permission.POST_NOTIFICATIONS)
                    )
                ) {
                    hidePnPermissionHeader()
                } else {
                    if (UserUtil.hasPnPermissionPermanentlyDenied(this)) {
                        showEnablePnPermissionFromSettingsHeader()
                    } else {
                        showRequestPnPermissionHeader()
                    }
                }
            }
            else -> {
                super.onRequestPermissionsResult(requestCode, permissions, grantResults)
            }
        }

    }


    private fun showContactPermissionFromSettings() {
        mBinding.syncContactHearder.root.visibility = View.VISIBLE
        mBinding.syncContactHearder.addFriends?.visibility = View.GONE
        mBinding.syncContactHearder.syncContactImage?.visibility = View.GONE
        mBinding.syncContactHearder.syncContactFailedImage?.visibility = View.VISIBLE
        mBinding.syncContactHearder.goToSettings?.visibility = View.VISIBLE
        mBinding.syncContactHearder.syncContactImage?.setImageResource(R.drawable.ic_sync_contact_failed_header)
        mBinding.syncContactHearder.syncContactSubHeader?.text =
            requireContext().getText(R.string.enable_contact_from_setting)
        mBinding.syncContactHearder.syncContactHeader?.text = getString(R.string.see_who_you_know)
    }

    private fun showContactPermissionHeader() {
        mBinding.syncContactHearder.root.visibility = View.VISIBLE
        mBinding.syncContactHearder.addFriends?.visibility = View.VISIBLE
        mBinding.syncContactHearder.syncContactImage?.visibility = View.VISIBLE
        mBinding.syncContactHearder.syncContactFailedImage.visibility = View.GONE
        mBinding.syncContactHearder.goToSettings?.visibility = View.GONE
        mBinding.syncContactHearder.syncContactImage?.setImageResource(R.drawable.ic_sync_contct_header)
        mBinding.syncContactHearder.syncContactSubHeader?.text = requireContext().getText(R.string.take_a_peek_text)
        mBinding.syncContactHearder.syncContactHeader?.text = getString(R.string.who_else_zapping_text)
    }


    private fun hideContactPermissionHeader() {
        mBinding.syncContactHearder.root.visibility = View.GONE
    }

    private fun showRequestPnPermissionHeader() {
        mBinding.pnPermissionHeader.root.visibility = View.VISIBLE
        mBinding.pnPermissionHeader.turnOnPnNotification.visibility = View.VISIBLE
        mBinding.pnPermissionHeader.pnGoToSettings.visibility = View.GONE
    }

    private fun showEnablePnPermissionFromSettingsHeader() {
        mBinding.pnPermissionHeader.root.visibility = View.VISIBLE
        mBinding.pnPermissionHeader.turnOnPnNotification.visibility = View.GONE
        mBinding.pnPermissionHeader.pnGoToSettings.visibility = View.VISIBLE
    }

    private fun hidePnPermissionHeader() {
        mBinding.pnPermissionHeader.root.visibility = View.GONE
    }

    private fun startContactSyncWorker() {
        hideContactPermissionHeader()
        (requireActivity() as TurnipActivity).startContactSyncWorker()
    }

    private fun getPNPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (PermissionHelper.shouldAskPermission() && !PermissionHelper.hasPermissionsGranted(
                    requireContext(), listOf(Manifest.permission.POST_NOTIFICATIONS)
                )
            ) {
                PermissionHelper.requestPermissions(
                    this,
                    listOf(Manifest.permission.POST_NOTIFICATIONS),
                    PermissionHelper.REQUEST_CODE_PERMISSION_POST_NOTIFICATION
                )
            }

        }
    }

//    override fun onRequestPermissionsResult(
//        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
//    ) {
//        when (requestCode) {
//            PermissionHelper.REQUEST_CODE_PERMISSION_POST_NOTIFICATION -> {
//                val zapEventTrackerHelper = ZapEventTrackerHelper(requireContext())
//
//                if (PermissionHelper.hasPermissionsGranted(
//                        requireContext(),
//                        listOf(Manifest.permission.POST_NOTIFICATIONS)
//                    )
//                ) {
//                    zapEventTrackerHelper.trackPNPermissionEvent( Analytics.ZAP_PERMISSION_PN_ALLOW)
//
//                }else{
//                    zapEventTrackerHelper.trackPNPermissionEvent( Analytics.ZAP_PERMISSION_PN_DENY)
//
//                }
//                binding?.permissionBackground?.visibility = View.GONE
//                (activity as HomeActivity).finishAdditionalOnboardingFlow()
//            }
//            else -> {
//
//            }
//        }
//
//    }


    companion object {
        @JvmStatic
        fun newInstance() =
            ProfileSearchFragment().apply {
            }

        const val TAG = "ProfileSearchFragment"
    }
}