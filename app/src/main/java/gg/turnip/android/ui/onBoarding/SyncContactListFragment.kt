package gg.turnip.android.ui.onBoarding

import android.Manifest
import android.content.ContentResolver
import android.content.pm.PackageManager
import android.database.Cursor
import android.os.Build
import android.os.Bundle
import android.provider.ContactsContract
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager
import com.rooms.worker.ImageAssetDownloadWorker
import gg.turnip.android.ContactSyncWorker
import gg.turnip.android.R
import gg.turnip.android.databinding.FragmentSyncContactListBinding
import gg.turnip.android.network.data.onboarding.ContactListSharingPreference
import gg.turnip.android.network.data.onboarding.ContactListSharingPreference.*
import gg.turnip.android.network.data.onboarding.OnboardUserResponse
import gg.turnip.android.ui.home.HomeActivity
import gg.turnip.android.util.OnboardingUtils
import gg.turnip.auth.util.AuthUtils
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.screenCapture.PermissionConfirmationDialog
import gg.turnip.streamer.utils.PermissionHelper
import gg.turnip.streamer.utils.PermissionHelper.REQUEST_CODE_PERMISSION_READ_CONTACTS
import kotlinx.android.synthetic.main.fragment_sync_contact_list.*

class SyncContactListFragment : Fragment() {
    val userOnboardingViewModel: UserOnboardingViewModel by viewModels({ requireActivity() })

    private var binding: FragmentSyncContactListBinding? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentSyncContactListBinding.inflate(inflater)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupVieW()
        wireObservers()
        wireListener()
    }

    override fun onResume() {
        super.onResume()

    }

    private fun setupVieW() {
        when (OnboardingUtils.getUserContactListSharingPreference()) {
            MANDATORY -> {
                binding?.maybeLaterTv?.visibility = View.GONE
            }
            else -> {
                binding?.maybeLaterTv?.visibility = View.VISIBLE
            }
        }

    }

    private fun wireListener() {
        binding?.syncContactButton?.setOnClickListener {
            retriveContacts()
        }

        binding?.maybeLaterTv?.setOnClickListener {
            continueOnboardingUser()
        }

        binding?.onboardingProgressBar?.setOnClickListener {
            // do nothing
        }
    }

    private fun continueOnboardingUser() {
        userOnboardingViewModel.onboardUser(requireContext())
    }

    private fun wireObservers() {
        userOnboardingViewModel.onboardUserResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<OnboardUserResponse> -> {
                    AuthUtils.saveAccessToken(it.data.data.accessToken)
                    OnboardingUtils.saveUserOnboardedState(it.data.data.onboarded)
                    startActivity(HomeActivity.getIntent(requireActivity()))
                    requireActivity().finish()
                    onboardingProgressBar.visibility = View.GONE
                }
                is Loading -> {
                    onboardingProgressBar.visibility = View.VISIBLE
                }
                is Failed -> {
                    onboardingProgressBar.visibility = View.GONE
                }
            }
        }
    }

    private fun retriveContacts() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (PermissionHelper.shouldAskPermission() && !PermissionHelper.hasPermissionsGranted(
                    requireContext(),
                    listOf(Manifest.permission.READ_CONTACTS)
                )
            ) {
                PermissionHelper.requestPermissions(
                    this,
                    listOf(Manifest.permission.READ_CONTACTS),
                    PermissionHelper.REQUEST_CODE_PERMISSION_READ_CONTACTS
                ) {
                    PermissionConfirmationDialog.getInstance(
                        "Require Read Contacts permission to show you your friends that are already using this app ",
                        it
                    ).show(
                        childFragmentManager,
                        "Permission Dialog"
                    )
                }
            } else {
                // start ContactSyncWorker
                startContactSyncWorker()
            }
        } else {
            startContactSyncWorker()
        }
    }

    private fun startContactSyncWorker() {
        val workManager = WorkManager.getInstance(requireContext())
        val workRequest = OneTimeWorkRequest.Builder(ContactSyncWorker::class.java)
            .build()
        workManager.enqueue(workRequest)
    }


    override fun onDestroy() {
        super.onDestroy()
        binding = null
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        when (requestCode) {
            REQUEST_CODE_PERMISSION_READ_CONTACTS -> {
                var allPermissionGranted: Boolean = true
                for (result in grantResults) {
                    if (result != PackageManager.PERMISSION_GRANTED) {
                        allPermissionGranted = false
                        break
                    }
                }
                if (allPermissionGranted) {
                    startContactSyncWorker()
                }else{
                    // show contact required  rationale dialog box from app.
                    
                }
            }
            else -> {
                super.onRequestPermissionsResult(requestCode, permissions, grantResults)
            }
        }

    }

    companion object {
        @JvmStatic
        fun newInstance() =
            SyncContactListFragment().apply {
                arguments = Bundle().apply {

                }
            }

        val SYNC_CONTACT_PERMISSION_REQUEST_CODE = 23
    }
}