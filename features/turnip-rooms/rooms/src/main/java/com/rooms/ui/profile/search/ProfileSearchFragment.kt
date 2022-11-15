package com.rooms.ui.profile.search

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import androidx.annotation.CheckResult
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rooms_ui.R
import com.rooms.database.TurnipRoomDatabaseClient
import com.rooms.network.data.profile.Profile
import com.rooms.network.data.profile.SearchProfileResponse
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.profile.search.adapter.ProfileSearchListAdapter
import com.rooms.ui.zap.adapter.OnItemClickListener
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.LiveEvent
import kotlinx.android.synthetic.main.fragment_profile_search.*
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.*
import kotlin.coroutines.CoroutineContext

class ProfileSearchFragment : BaseNavFragment() {
    var adapter: ProfileSearchListAdapter? = null
    val profileSearchViewModel: ProfileSearchViewModel by viewModels()

    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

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
        rvProfileList.adapter = adapter

        setupUI()
        wireObserver()
        wireListener()
    }

    private fun setupUI() {
        scope.launch {
            val recentlySearchedProfile = TurnipRoomDatabaseClient.instance.searchedProfileDao()
                .getRecentlySearedProfileList()
            Dispatchers.Main {
               showAllResultsState(recentlySearchedProfile)
            }
        }
        searchTextView.requestFocus()
        val inputMethodManager =
            context?.getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager
        inputMethodManager.showSoftInput(searchTextView, InputMethodManager.SHOW_IMPLICIT)
    }

    private fun wireListener() {
        searchTextView.textChanges().debounce(400)
            .onEach {
                if (it.isNullOrEmpty().not()) {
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
    }

    private fun wireObserver() {
        profileSearchViewModel.profileList.observe(viewLifecycleOwner) { it ->
            when (it) {
                is Success<LiveEvent<SearchProfileResponse>> -> {

                    val searchedProfiles = it.data.peekContent().profiles
                    if (searchedProfiles.isNotEmpty()) {
                        showAllResultsState(searchedProfiles)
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
    }

    private fun closeSearchListView() {
        searchTextView.text.clear()
        adapter?.clearSearchResults()
        emptySearchView.visibility = View.VISIBLE
        val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as
                InputMethodManager
        imm.hideSoftInputFromWindow(view?.windowToken, 0)
    }

    private fun resetSearchListView() {
        searchTextView.text.clear()
        adapter?.clearSearchResults()
        emptySearchView.visibility = View.VISIBLE
    }

    private fun showNoResultsState() {
        searchHeader.visibility = View.VISIBLE
        noResultsTV.visibility = View.VISIBLE
        adapter?.clearSearchResults()
        noResultsTV.text = "No results found for \"${searchTextView.text.trim()}\""
    }

    private fun showAllResultsState(searchedProfiles: List<Profile>) {
        adapter?.setSearchedProfileList(searchedProfiles)
        searchHeader.visibility = View.VISIBLE
        emptySearchView.visibility = View.GONE
        searchProgressBar.visibility = View.GONE
        noResultsTV.visibility = View.GONE
        noResultsTV.text = "No results found"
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

    @ExperimentalCoroutinesApi
    @CheckResult
    fun EditText.textChanges(): Flow<CharSequence?> {
        return callbackFlow<CharSequence?> {
            val listener = object : TextWatcher {
                override fun afterTextChanged(s: Editable?) = Unit
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) = Unit

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    trySend(s)
                }
            }
            addTextChangedListener(listener)
            awaitClose { removeTextChangedListener(listener) }
        }.onStart { }
    }

    companion object {
        @JvmStatic
        fun newInstance() =
            ProfileSearchFragment().apply {
            }

        const val TAG = "ProfileSearchFragment"
    }
}