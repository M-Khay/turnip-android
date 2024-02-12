package com.rooms.ui.profile.search

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.FragmentViewAllProfileSearchBinding
import com.rooms.database.TurnipRoomDatabaseClient
import com.rooms.network.data.profile.Profile
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.profile.search.adapter.AllProfileSearchAdapter
import com.rooms.ui.zap.adapter.OnItemClickListener
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope.coroutineContext
import kotlinx.coroutines.invoke
import kotlinx.coroutines.launch

class ViewAllProfileSearchFragment : BaseNavFragment() {

    var adapter : AllProfileSearchAdapter? = null
    private val scope = CoroutineScope(coroutineContext)

    val mBinding : FragmentViewAllProfileSearchBinding by viewBinding(
        FragmentViewAllProfileSearchBinding::bind)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        showLastSearchedResultsState()
    }

    private fun initView() {
        mBinding.backIcon.setOnClickListener {
            findNavController().popBackStack()
        }
        mBinding.clearAllSearches.setOnClickListener {
            scope.launch {
                TurnipRoomDatabaseClient.instance.searchedProfileDao()
                    .deleteAllSearchedProfiles()
                showLastSearchedResultsState()
            }
        }
    }

    private fun showLastSearchedResultsState() {
        scope.launch {
            val recentlySearchedProfile = TurnipRoomDatabaseClient.instance.searchedProfileDao()
                .getRecentlySearedProfileList().reversed()

            Dispatchers.Main {
                populateResults(recentlySearchedProfile)
            }
        }
    }

    private fun populateResults(recentlySearchedProfile: List<Profile>) {
        if (recentlySearchedProfile.isEmpty()) {
            mBinding.noRequestView.visibility = View.VISIBLE
            mBinding.profileSearchRV.visibility = View.GONE
            mBinding.clearAllSearches.visibility = View.GONE
        } else {
            adapter = AllProfileSearchAdapter(requireContext(),recentlySearchedProfile,onProfileIconClickListener,onRemoveProfileClickListener)
            mBinding.profileSearchRV.layoutManager = LinearLayoutManager(requireContext())
            mBinding.profileSearchRV.adapter = adapter
            mBinding.noRequestView.visibility = View.GONE
            mBinding.profileSearchRV.visibility = View.VISIBLE
            mBinding.clearAllSearches.visibility = View.VISIBLE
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

}