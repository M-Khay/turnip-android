package gg.turnip.android.ui.onBoarding.dialogbox

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.work.WorkManager
import com.rooms.ui.zap.BaseZapFragment
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.rooms.util.Analytics
import gg.turnip.android.AppApi
import gg.turnip.android.ContactSyncWorker
import gg.turnip.android.R
import gg.turnip.android.databinding.FragmentMandatorySyncContactsBinding
import gg.turnip.android.ui.onBoarding.SyncContactListFragment
import gg.turnip.android.ui.onBoarding.UserOnboardingViewModel
import gg.turnip.platform.App
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.PermissionHelper
import gg.turnip.streamer.utils.Prefs
import okhttp3.ResponseBody

class MandatorySyncContactsFragment : BaseZapFragment() {
    private var binding: FragmentMandatorySyncContactsBinding? = null
    private val sharedViewModel: StreamerSharedViewModel by activityViewModels()
    val userOnboardingViewModel: UserOnboardingViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentMandatorySyncContactsBinding.inflate(inflater)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        wireListener()
        wireObserver()
    }

    override fun onResume() {
        super.onResume()
        if (PermissionHelper.hasPermissionsGranted(
                requireContext(), listOf(Manifest.permission.READ_CONTACTS)
            )
        ) {
            startContactSyncWorker()
            if(activity is SyncContactListFragment.SyncContactFragmentListListener){
                (activity as SyncContactListFragment.SyncContactFragmentListListener).showRecommendationsPage()
            }
        }
        logPageViewEvent()
    }

    override fun onPause() {
        super.onPause()
        pageViewTimeStamp?.let {
            ZapEventTrackerHelper(requireContext()).trackPageViewDuration(
                eventName = Analytics.TRACK_VIEW_CONTACT_PERMISSION_DENIED_PAGE,
                startTime = pageViewTimeStamp,
                null,null)
        }
    }

    private fun wireObserver() {
        userOnboardingViewModel.logoutResponse.observe(
            viewLifecycleOwner,
            androidx.lifecycle.Observer {
                when (it) {
                    is Success<ResponseBody> -> {
                        binding?.onboardingProgressBar?.visibility = View.GONE
                        // clear everything from prefs except. IS_FIRST_TIME_USER
                        Prefs.clear()
                        gg.turnip.auth.util.Prefs.clear()
                        Prefs.putBoolean(Constants.NEW_FEATURE_NUMBER, false)
                        // sharedViewModel.clearSelectedStreamAccount()
                        sharedViewModel.clearStreamerDatabase()
                        sharedViewModel.clearStreamingAccounts()
                        sharedViewModel.fbAuthResponse.postValue(null)
                        sharedViewModel.googleAuthResponse.postValue(null)
                        App.getAPI(AppApi::class.java)?.onLoginStateChanged(requireActivity())
//                    findNavController().popBackStack()
                    }
                    is Loading -> {
                        binding?.onboardingProgressBar?.visibility = View.VISIBLE

                    }
                    is Failed -> {
                        binding?.onboardingProgressBar?.visibility = View.GONE
                        Toast.makeText(
                            requireContext(),
                            "Something went wrong, please try again",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            })
    }

    private fun wireListener() {
        binding?.loginAsDifferentUser?.setOnClickListener {
            userOnboardingViewModel.logoutUser(requireContext())

        }
        binding?.gotoSettings?.setOnClickListener {
            val i = Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:" + requireContext().packageName)
            )
            startActivity(i)
        }
    }

    fun startContactSyncWorker() {
        val workManager = WorkManager.getInstance(requireContext())
        val workRequest = ContactSyncWorker.buildRequest(ContactSyncWorker.CONTACT_SYNC_FOR_RECOMMENDATION)
        workManager.enqueue(workRequest)
    }



    private fun logPageViewEvent() {
        pageViewTimeStamp = System.currentTimeMillis()
        ZapEventTrackerHelper(requireContext()).trackPageViewEvent(pageType = "onboarding_contact_permission_denied_page")
    }


    companion object {
        val TAG = MandatorySyncContactsFragment::class.java.name

        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            MandatorySyncContactsFragment().apply {
                arguments = Bundle().apply {

                }
            }
    }
}