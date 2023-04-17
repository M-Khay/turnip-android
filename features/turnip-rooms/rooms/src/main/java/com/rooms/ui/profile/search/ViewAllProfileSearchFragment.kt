package com.rooms.ui.profile.search

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rooms_ui.R
import com.rooms.database.TurnipRoomDatabaseClient
import com.rooms.network.data.profile.Profile
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.profile.search.adapter.AllProfileSearchAdapter
import kotlinx.android.synthetic.main.fragment_view_all_profile_search.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope.coroutineContext
import kotlinx.coroutines.invoke
import kotlinx.coroutines.launch

class ViewAllProfileSearchFragment : BaseNavFragment() {

    var adapter : AllProfileSearchAdapter? = null
    private val scope = CoroutineScope(coroutineContext)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_view_all_profile_search,container,false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        showLastSearchedResultsState()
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
        adapter = AllProfileSearchAdapter(requireContext(),recentlySearchedProfile)
        profileSearchRV.layoutManager = LinearLayoutManager(requireContext())
        profileSearchRV.adapter = adapter
    }
}