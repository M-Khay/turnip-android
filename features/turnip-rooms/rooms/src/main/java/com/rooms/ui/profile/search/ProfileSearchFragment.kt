package com.rooms.ui.profile.search

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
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
import com.rooms.database.TurnipRoomDatabaseClient
import com.rooms.network.data.profile.Profile
import com.rooms.network.data.profile.SearchProfileResponse
import com.rooms.network.data.search.FollowRecommendationResponse
import com.rooms.network.data.search.FollowRecommendationProfile
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.main.RoomSharedViewModel
import com.rooms.ui.profile.search.adapter.ProfileSearchListAdapter
import com.rooms.ui.profile.search.adapter.RecommendedProfileActionListener
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.rooms.ui.zap.adapter.OnItemClickListener
import com.rooms.util.Analytics
import gg.turnip.auth.util.UserUtil
import gg.turnip.platform.TurnipActivity
import com.turnipstyle.util.TextUtil.textChanges
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.LiveEvent
import gg.turnip.streamer.utils.PermissionHelper
import kotlinx.android.synthetic.main.fragment_profile_search.*
import kotlinx.android.synthetic.main.sync_contact_header_view.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlin.coroutines.CoroutineContext

class ProfileSearchFragment : BaseNavFragment() {

    var adapter: ProfileSearchListAdapter? = null
    val profileSearchViewModel: ProfileSearchViewModel by viewModels()
    private val sharedViewModel: RoomSharedViewModel by viewModels()

    var recommendedProfiles : List<FollowRecommendationProfile>? = null

    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_profile_search, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        rvProfileList.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        adapter = ProfileSearchListAdapter()
        adapter?.setOnProfileClickListener(onProfileIconClickListener)
        adapter?.setOnRemoveProfileClickListener(onRemoveProfileClickListener)
        adapter?.setRecommendedProfileActionListener(profileActionListener)
        rvProfileList.adapter = adapter
        setupUI()
        wireObserver()
        wireListener()
        profileSearchViewModel.getRecommendedFriends()
    }

    private fun setupUI() {
        searchTextView.requestFocus()
        val inputMethodManager =
            context?.getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager
        inputMethodManager.showSoftInput(searchTextView, InputMethodManager.SHOW_IMPLICIT)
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
    }



    private fun wireListener() {
        searchTextView.textChanges().debounce(400)
            .onEach {
                if (it.isNullOrBlank().not()) {
                    profileSearchViewModel.getProfileListForSearchText(it.toString().trim())
                } else {
                    resetSearchListView()
                }
            }
            .launchIn(lifecycleScope)

        searchCancel.setOnClickListener {
            resetSearchListView()
        }

        cancelSearch.setOnClickListener {
            closeSearchListView()
        }

        addFriends.setOnClickListener {
            PermissionHelper.requestPermissions(
                this,
                listOf(Manifest.permission.READ_CONTACTS),
                PermissionHelper.REQUEST_CODE_PERMISSION_READ_CONTACTS
            )
        }

        goToSettings.setOnClickListener {
            val i = Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:" + requireContext().packageName)
            )
            startActivity(i)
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
                    searchProgressBar.visibility = View.VISIBLE
                }
                is Failed -> {
                    searchProgressBar.visibility = View.GONE
                }
                else -> {

                }
            }
        }

        profileSearchViewModel.recommendationList.observe(viewLifecycleOwner) {
            when(it) {
                is Success<FollowRecommendationResponse> -> {
                    recommendedProfiles = it.data.profiles
                    resetSearchListView()
                }
                is Loading -> {
                    //loader to add
                }
                else -> {
                    //do nothing
                }
            }
        }
    }

    private fun showNoResultsState() {
        searchHeader?.visibility = View.VISIBLE
        searchProgressBar?.visibility = View.GONE
        noResultsTV?.visibility = View.VISIBLE
        adapter?.clearSearchResults()
        noResultsTV?.text = "No results found for \"${searchTextView.text.trim()}\""
    }

    private fun resetSearchListView() {
        searchTextView.text.clear()
        adapter?.clearSearchResults()
        if (recommendedProfiles.isNullOrEmpty()) {
            showLastSearchedResultsState()
        } else {
            showRecommendedProfiles()
        }
    }

    private fun showRecommendedProfiles() {
        if (adapter?.getIsFreshResultShowing() == false) {
            searchHeader.visibility = View.VISIBLE
//            clearRecentSearch.visibility = View.VISIBLE
            searchHeader?.text = getString(R.string.profiles_you_may_know)
            emptySearchView?.visibility = View.GONE
            searchProgressBar?.visibility = View.GONE
            noResultsTV?.visibility = View.GONE
            noResultsTV?.text = "No results found"
            adapter?.showRecommendedProfiles(recommendedProfiles)
        }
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
        searchHeader?.visibility = View.GONE
//        clearRecentSearch.visibility = View.GONE
        searchProgressBar?.visibility = View.GONE
        noResultsTV?.visibility = View.GONE
        noResultsTV?.text = "No results found"
        emptySearchView?.visibility = View.VISIBLE
    }

    private fun setupSearchResultView() {
        searchHeader?.visibility = View.VISIBLE
//        clearRecentSearch.visibility = View.GONE
        searchHeader?.text = "Top Results"
        emptySearchView?.visibility = View.GONE
        searchProgressBar?.visibility = View.GONE
        noResultsTV?.visibility = View.GONE
        noResultsTV?.text = "No results found"
    }

    private fun setupSavedSearchResultView() {
        if (adapter?.getIsFreshResultShowing() == false) {
            searchHeader.visibility = View.VISIBLE
//            clearRecentSearch.visibility = View.VISIBLE
            searchHeader?.text = "Recent Searches"
            emptySearchView?.visibility = View.GONE
            searchProgressBar?.visibility = View.GONE
            noResultsTV?.visibility = View.GONE
            noResultsTV?.text = "No results found"
        }
    }

    private val onProfileIconClickListener = object : OnItemClickListener<Profile> {
        override fun onItemClick(view: View?, position: Int, data: Profile) {
            scope.launch {
                TurnipRoomDatabaseClient.instance.searchedProfileDao().insertSearchedProfile(data)
            }
            findNavController().navigate(
                R.id.clubDetailsFragment,
                bundleOf("clubId" to data.profileId)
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

    private val profileActionListener  = object  : RecommendedProfileActionListener {
        override fun followProfile(profile: String, follow: Boolean) {
            sharedViewModel.followClub(profile,follow,requireContext())
        }
    }

    private fun logFeedViewEvent() {
        pageViewTimeStamp = System.currentTimeMillis()
        ZapEventTrackerHelper(requireContext()).trackPageViewEvent(pageType = Analytics.TRACK_SEARCH_PAGE)
    }

    override fun onResume() {
        super.onResume()
        logFeedViewEvent()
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
            else -> {
                super.onRequestPermissionsResult(requestCode, permissions, grantResults)
            }
        }

    }

    private fun showContactPermissionFromSettings() {
        syncContactHearder.visibility = View.VISIBLE
        addFriends?.visibility = View.GONE
        sync_contact_image?.visibility = View.GONE
        sync_contact_failed_image?.visibility = View.VISIBLE
        goToSettings?.visibility = View.VISIBLE
        sync_contact_image?.setImageResource(R.drawable.ic_sync_contact_failed_header)
        sync_contact_sub_header?.text = requireContext().getText(R.string.enable_contact_from_setting)
        sync_contact_header?.text = getString(R.string.see_who_you_know)
    }
    private fun showContactPermissionHeader() {
        syncContactHearder?.visibility = View.VISIBLE
        addFriends?.visibility = View.VISIBLE
        sync_contact_image?.visibility = View.VISIBLE
        sync_contact_failed_image?.visibility = View.GONE
        goToSettings?.visibility = View.GONE
        sync_contact_image?.setImageResource(R.drawable.ic_sync_contct_header)
        sync_contact_sub_header?.text = requireContext().getText(R.string.take_a_peek_text)
        sync_contact_header?.text = getString(R.string.who_else_zapping_text)
    }

    private fun hideContactPermissionHeader() {
        syncContactHearder?.visibility = View.GONE
    }

    private fun startContactSyncWorker() {
        hideContactPermissionHeader()
        (requireActivity() as TurnipActivity).startContactSyncWorker()
    }
    companion object {
        @JvmStatic
        fun newInstance() =
            ProfileSearchFragment().apply {
            }

        const val TAG = "ProfileSearchFragment"
    }
}