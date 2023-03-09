package gg.turnip.android.ui.onBoarding

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.Observer
import androidx.work.WorkInfo
import androidx.work.WorkManager
import gg.turnip.android.ContactSyncWorker
import gg.turnip.android.R
import gg.turnip.streamer.utils.Log

class FollowUserRecommendationFragment : Fragment() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_follow_user_recommendation, container, false)

    }
    private val contactListSyncObserver : Observer<List<WorkInfo>> = Observer<List<WorkInfo>> { workInfo->
        Log.d(SyncContactListFragment.TAG,"Contact Sync progress 1 ${workInfo}")
    }
    override fun onResume() {
        super.onResume()
        val workManager = WorkManager.getInstance(requireContext())
        workManager.getWorkInfosByTagLiveData(ContactSyncWorker.CONTACT_SYNC_FOR_RECOMMENDATION).observeForever(contactListSyncObserver)
    }

    companion object {
        @JvmStatic
        fun newInstance() =
            FollowUserRecommendationFragment().apply {

            }
    }
}