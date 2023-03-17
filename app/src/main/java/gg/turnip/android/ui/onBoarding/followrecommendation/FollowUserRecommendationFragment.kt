package gg.turnip.android.ui.onBoarding.followrecommendation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.ViewDataBinding
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.work.WorkInfo
import androidx.work.WorkManager
import gg.turnip.android.ContactSyncWorker
import gg.turnip.android.R
import gg.turnip.android.databinding.FragmentFollowUserRecommendationBinding
import gg.turnip.android.network.data.onboarding.RecommendedProfileResponse
import gg.turnip.android.ui.onBoarding.SyncContactListFragment
import gg.turnip.android.ui.onBoarding.followrecommendation.adapter.FollowUserRecommendationAdapter
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.Log
import kotlinx.coroutines.launch

class FollowUserRecommendationFragment : Fragment() {

    val viewModel: FollowUserRecommendationViewModel by viewModels()
    private var binding: FragmentFollowUserRecommendationBinding?= null
    private var followUserRecommendationAdapter : FollowUserRecommendationAdapter? =null
    private  var linearLayoutManager: LinearLayoutManager? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentFollowUserRecommendationBinding.inflate(inflater)
        return binding?.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupAdapter()
        wireObserver()
    }

    private fun setupAdapter() {
        lifecycleScope.launch {
            linearLayoutManager = LinearLayoutManager(
                context, LinearLayoutManager.VERTICAL, false
            )
            binding?.recommendedProfilesList?.layoutManager = linearLayoutManager

        }
    }

    private fun wireObserver() {
        viewModel.recommendedProfiles.observe(viewLifecycleOwner){
            when(it){
                is Success<RecommendedProfileResponse>->{
                    binding?.recommendedProfilesList?.adapter = FollowUserRecommendationAdapter(it.data)
                }

                is Failed->{

                }
            }
        }
    }

    private val contactListSyncObserver: Observer<List<WorkInfo>> =
        Observer<List<WorkInfo>> { workInfo ->
            Log.d(SyncContactListFragment.TAG, "Contact Sync progress 1 ${workInfo}")
            if(workInfo.isNullOrEmpty()){
                viewModel.getFollowUserRecommendation(requireContext())
                return@Observer
            }
            val lastStartedWorker = workInfo.size-1
            if(workInfo[lastStartedWorker].state == WorkInfo.State.SUCCEEDED){
                viewModel.getFollowUserRecommendation(requireContext())
            }else if (workInfo[lastStartedWorker].state == WorkInfo.State.FAILED){
                startContactSyncWorker()
            }
        }

    override fun onResume() {
        super.onResume()
        val workManager = WorkManager.getInstance(requireContext())
        workManager.getWorkInfosByTagLiveData(ContactSyncWorker.CONTACT_SYNC_FOR_RECOMMENDATION)
            .observeForever(contactListSyncObserver)
    }


    fun startContactSyncWorker() {
        val workManager = WorkManager.getInstance(requireContext())
        val workRequest = ContactSyncWorker.buildRequest(ContactSyncWorker.CONTACT_SYNC_FOR_RECOMMENDATION)
        workManager.enqueue(workRequest)
    }
    companion object {
        @JvmStatic
        fun newInstance() =
            FollowUserRecommendationFragment().apply {

            }
    }
}