package gg.turnip.android.ui.onBoarding.followrecommendation

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.bumptech.glide.Glide
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.rooms.ui.zap.adapter.OnItemClickListener
import com.rooms.util.Analytics
import gg.turnip.android.ContactSyncWorker
import gg.turnip.android.R
import gg.turnip.android.databinding.FragmentFollowUserRecommendationBinding
import gg.turnip.android.network.data.onboarding.RecommendedProfileResponse
import gg.turnip.android.ui.onBoarding.followrecommendation.adapter.FollowUserRecommendationAdapter
import gg.turnip.android.ui.onBoarding.followrecommendation.adapter.data.FollowUserData
import gg.turnip.android.ui.onBoarding.followrecommendation.adapter.data.RecommendedUserBaseData
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.auth.util.UserUtil.setShouldShowRecommendations
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Success
import kotlinx.coroutines.launch
import okhttp3.ResponseBody
import kotlin.math.min

class FollowUserRecommendationFragment : BaseNavFragment(R.layout.fragment_follow_user_recommendation) {

    val viewModel: FollowUserRecommendationViewModel by viewModels()
    private var binding: FragmentFollowUserRecommendationBinding? = null
    private var followUserRecommendationAdapter: FollowUserRecommendationAdapter? = null
    private var linearLayoutManager: LinearLayoutManager? = null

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
        setupViewBeforeFetchingData()
        setupAdapter()
        wireListeners()
        wireObserver()
        viewModel.getFollowUserRecommendation(requireContext())

    }

    private fun wireListeners() {
        binding?.startZappingButton?.setOnClickListener {
            viewModel.followSelectedUsersFromRecommendation(requireContext())
        }
    }

    private fun setupAdapter() {
        lifecycleScope.launch {
            linearLayoutManager = LinearLayoutManager(
                context, LinearLayoutManager.VERTICAL, false
            )
            binding?.recommendedProfilesList?.layoutManager = linearLayoutManager
        }
        followUserRecommendationAdapter = FollowUserRecommendationAdapter()
        binding?.recommendedProfilesList?.adapter = followUserRecommendationAdapter
        followUserRecommendationAdapter?.setShowMoreUserClickListener(showMoreUserClickListener)
        followUserRecommendationAdapter?.setFollowUserClickListener(followUserButtonClickListener)
    }

    private fun wireObserver() {
        val workManager = WorkManager.getInstance(requireContext())
        workManager.getWorkInfosByTagLiveData(ContactSyncWorker.CONTACT_SYNC_FOR_RECOMMENDATION)
            .observe(viewLifecycleOwner, contactListSyncObserver)
        viewModel.recommendedProfiles.observe(viewLifecycleOwner) {
            when (it) {
                is Success<RecommendedProfileResponse> -> {
                    FollowUserRecommendationViewModel.FOLLOW_PROFILE_SHOWN_COUNT = min(
                        it.data.profiles.size, it.data.expanded
                    )
                    if (it.data.profiles.size > it.data.expanded) {
                        FollowUserRecommendationViewModel.MAX_ITEM_SHOWN_IN_RECOMMENDATION =
                            it.data.expanded + 1
                    } else {
                        FollowUserRecommendationViewModel.MAX_ITEM_SHOWN_IN_RECOMMENDATION =
                            it.data.profiles.size
                    }
                    FollowUserRecommendationViewModel.PRESELECTED_PROFILE_COUNT = min(
                        it.data.profiles.size, it.data.selected
                    )
                    followUserRecommendationAdapter?.setContractedRecommendedUserList(
                        viewModel.getContractedRecommendedProfilesList(
                            it.data
                        )
                    )
                    setupViewAfterFeatchingData(it)
                }
                is Failed -> {
                }
                else -> {
                }
            }
        }

        viewModel.usersSelected.observe(viewLifecycleOwner) {
            if (it.allSelectedUsers.size > 1) {
                binding?.startZappingButton?.isEnabled = true
                binding?.recommendationFooterTitle?.text =
                    getString(
                        R.string.recommendation_footer_title_multiple_follow,
                        it.allSelectedUsers.size
                    )
            } else if (it.allSelectedUsers.size == 1) {
                binding?.startZappingButton?.isEnabled = true
                binding?.recommendationFooterTitle?.text =
                    getString(
                        R.string.recommendation_footer_title_single_follow,
                        it.allSelectedUsers.size
                    )
            } else {
                binding?.startZappingButton?.isEnabled = false
                binding?.recommendationFooterTitle?.text =
                    getString(R.string.atleast_1_friend_text)
            }

            it.selectedUser?.let { updatedUser ->
                followUserRecommendationAdapter?.updateFollowUserState(updatedUser)
            }
        }
        viewModel.followSelectedProfileResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<ResponseBody> -> {
                    // close this page and move ahead in life
                    (activity as? FollowUserRecommendationFragmentListener)?.let {
                        setShouldShowRecommendations(false,AuthPrefsUtil.getPrimaryClubId())
                        it.showAddBestiesPage()
                    }

                }
                else -> {}
            }
        }
    }

    private fun setupViewBeforeFetchingData() {
        binding?.loadingDialogbox?.visibility = View.VISIBLE
        binding?.loadingBackground?.visibility = View.VISIBLE
        binding?.recommendationFooter?.visibility = View.INVISIBLE
        binding?.recommendationSubTitle?.visibility = View.GONE
        Glide.with(requireContext()).load(R.drawable.loader)
            .into(binding!!.loader)
    }

    private fun setupViewAfterFeatchingData(recommendedProfileResponse: Success<RecommendedProfileResponse>) {
        binding?.loadingDialogbox?.visibility = View.GONE
        binding?.loadingBackground?.visibility = View.GONE
        binding?.recommendationFooter?.visibility = View.VISIBLE
        binding?.recommendationSubTitle?.visibility = View.VISIBLE



        binding?.recommendationTitle?.text =
            getString(R.string.recommendation_title, recommendedProfileResponse.data.count)
    }

    private val followUserButtonClickListener = object : OnItemClickListener<FollowUserData> {
        override fun onItemClick(view: View?, position: Int, data: FollowUserData) {
            if (data.isSelected) {
                viewModel.removeSelectedUserFromFollowingList(data)
            } else {
                viewModel.addSelectedUserToFollowingList(data)
            }
        }
    }

    private val showMoreUserClickListener = object : OnItemClickListener<RecommendedUserBaseData> {
        override fun onItemClick(view: View?, position: Int, data: RecommendedUserBaseData) {
            followUserRecommendationAdapter?.setExpandedRecommendedUserList(viewModel.getExpandedRecommendedProfilesList())
        }
    }

    private val contactListSyncObserver: Observer<List<WorkInfo>> =
        Observer<List<WorkInfo>> { workInfo ->
            if (workInfo.isNullOrEmpty()) {
//                viewModel.getFollowUserRecommendation(requireContext())
                return@Observer
            }
            val lastStartedWorker = workInfo.size - 1
            if (workInfo[lastStartedWorker].state == WorkInfo.State.SUCCEEDED) {
//                viewModel.getFollowUserRecommendation(requireContext())
            }

        }

    override fun onAttach(context: Context) {
        super.onAttach(context)

    }

    override fun onResume() {
        super.onResume()
        logPageViewEvent()
    }

    override fun onPause() {
        super.onPause()
        pageViewTimeStamp?.let {
            val followCount = followUserRecommendationAdapter?.getFollowedCount()
            ZapEventTrackerHelper(requireContext()).trackPageViewDurationWithCount(
                eventName = Analytics.TRACK_VIEW_ONBOARDING_FOLLOW_PAGE,
                startTime = pageViewTimeStamp,
                listOf(Pair("count_followed_profiles",followCount.toString()))
            )
        }
    }

    private fun logPageViewEvent() {
        pageViewTimeStamp = System.currentTimeMillis()
        ZapEventTrackerHelper(requireContext()).trackPageViewEvent(pageType = "onboarding_follow_profiles_page")
    }


    fun startContactSyncWorker() {
        val workManager = WorkManager.getInstance(requireContext())
        val workRequest =
            ContactSyncWorker.buildRequest(ContactSyncWorker.CONTACT_SYNC_FOR_RECOMMENDATION)
        workManager.enqueue(workRequest)
    }

    companion object {
        @JvmStatic
        fun newInstance() =
            FollowUserRecommendationFragment().apply {

            }
    }

    interface FollowUserRecommendationFragmentListener {
        fun showAddBestiesPage()
    }
}