package gg.turnip.android.ui.onBoarding.contact_sync

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.fragment.app.viewModels
import androidx.work.WorkManager
import com.appsflyer.AppsFlyerLib
import com.bumptech.glide.Glide
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.rooms.util.Analytics
import gg.turnip.android.ContactSyncWorker
import gg.turnip.android.ContactSyncWorker.Companion.CONTACT_SYNC_FOR_RECOMMENDATION
import gg.turnip.android.R
import gg.turnip.android.databinding.FragmentSyncContactListBinding
import gg.turnip.android.network.data.GetOnboardedUsersForUniversityResponse
import gg.turnip.android.network.data.GetOnboardedUsersForUniversityResponseBody
import gg.turnip.android.ui.dialogbox.ContactsPermissionDeniedDialogBox
import gg.turnip.android.ui.dialogbox.ContactsPermissionDeniedDialogBox.ContactPermissionDialogBoxListener
import gg.turnip.android.util.OnboardingUtils
import gg.turnip.android.util.OnboardingUtils.OnboardingStage.SYNC_CONTACTS
import gg.turnip.auth.util.UserUtil
import gg.turnip.auth.util.UserUtil.ContactListSharingPreference.MANDATORY
import gg.turnip.auth.util.UserUtil.ContactListSharingPreference.OPTIONAL
import gg.turnip.auth.util.UserUtil.ContactListSharingPreference.SYNCED
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.PermissionHelper
import gg.turnip.streamer.utils.PermissionHelper.REQUEST_CODE_PERMISSION
import gg.turnip.streamer.utils.PermissionHelper.REQUEST_CODE_PERMISSION_READ_CONTACTS

class SyncContactListFragment : BaseNavFragment(R.layout.fragment_sync_contact_list) {

    var contactList: UserUtil.ContactListSharingPreference? = null
    val syncContactListViewModel: SyncContactListViewModel by viewModels()


    private var binding: FragmentSyncContactListBinding? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentSyncContactListBinding.inflate(inflater)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupVieW()
        wireListener()
        wireObserver()
        OnboardingUtils.saveUserOnboardingStage(SYNC_CONTACTS)
        syncContactListViewModel.getOnboardedUsersForInstitute(requireContext())

    }

    private fun wireObserver() {
        syncContactListViewModel.onboardedUsersForUniversity.observe(viewLifecycleOwner) {
            when (it) {
                is Success<GetOnboardedUsersForUniversityResponse> -> {
                    showOnboardedUsersForUniversityView(it.data.data)
                }
                is Failed -> {

                }

                else -> {}
            }
        }

    }

    private fun showOnboardedUsersForUniversityView(data: GetOnboardedUsersForUniversityResponseBody) {
        binding?.instituteMembersContainer?.visibility = View.VISIBLE
        val profileIvList = listOf<ImageView?>(binding?.firstProfileIvMain, binding?.secondProfileIvMain, binding?.thirdProfileIvMain, binding?.fourthProfileIvMain,binding?.fifthProfileIvMain)

        data.profiles.forEachIndexed { index, onboardedUserProfiles ->
            profileIvList[index]?.let {
                Glide.with(requireContext()).load(onboardedUserProfiles.thumbnailUrl).into(it)
            }
        }

        binding?.collegeContactsTitle?.text = data.profileText
        binding?.collegeContactsSubTitle?.text = data.instituteText
    }

    private fun setupVieW() {
        when (contactList) {
            MANDATORY -> {
                binding?.maybeLaterTv?.visibility = View.GONE
                if (PermissionHelper.isPermissionPermanentlyDenied(
                        this, Manifest.permission.READ_CONTACTS
                    )
                ) {
                    showSyncContactBlockerPage()
                }
            }
            SYNCED -> {
                binding?.maybeLaterTv?.visibility = View.GONE
            }
            else -> {
                binding?.maybeLaterTv?.visibility = View.VISIBLE
            }
        }
    }

    private fun wireListener() {
        binding?.syncContactButton?.setOnClickListener {
            OnboardingUtils.setHasShownContactSyncPage(true)
            getContactReadPermissionAndSync()
        }

        binding?.maybeLaterTv?.setOnClickListener {
            OnboardingUtils.setHasShownContactSyncPage(true)
            dontSyncContactAndShowRecommendation()
        }

        binding?.onboardingProgressBar?.setOnClickListener {
            // do nothing
        }
    }

    private fun getContactReadPermissionAndSync() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && isAdded) {
            if (PermissionHelper.shouldAskPermission() && !PermissionHelper.hasPermissionsGranted(
                    requireActivity(), listOf(Manifest.permission.READ_CONTACTS)
                )
            ) {
                PermissionHelper.requestPermissions(
                    this,
                    listOf(Manifest.permission.READ_CONTACTS),
                    PermissionHelper.REQUEST_CODE_PERMISSION_READ_CONTACTS
                )
            }
        }
    }


    private fun syncContactsAndShowRecommendation() {
        startContactSyncWorker()
        if (activity is SyncContactFragmentListListener) {
            (activity as SyncContactFragmentListListener).showRecommendationsPage()
        }
    }

    private fun dontSyncContactAndShowRecommendation() {
        // since we don't show "Maybe later" option for mandatory user.
        if (contactList != MANDATORY && activity is SyncContactFragmentListListener) {
            (activity as SyncContactFragmentListListener).showRecommendationsPage()
        }

    }

    private fun showSyncContactBlockerPage() {
        if (activity is SyncContactFragmentListListener) {
            (activity as SyncContactFragmentListListener).showSyncContactBlockerPage()
        }

    }


    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        when (requestCode) {
            REQUEST_CODE_PERMISSION_READ_CONTACTS, REQUEST_CODE_PERMISSION -> {
                var allPermissionGranted: Boolean = true
                for (result in grantResults) {
                    if (result != PackageManager.PERMISSION_GRANTED) {
                        allPermissionGranted = false
                        break
                    }
                }
                if (allPermissionGranted) {
                    AppsFlyerLib.getInstance().logEvent(requireContext(), "af_contacts_permission_given", null);
                    syncContactsAndShowRecommendation()
                } else {
                    when (contactList) {
                        MANDATORY -> {
                            // show contact required rationale dialog box from app.
                            if (PermissionHelper.isPermissionPermanentlyDenied(
                                    this,
                                    Manifest.permission.READ_CONTACTS
                                )
                            ) {
                                // check if its mandatory for this user, then show sync contacts from settings page.
                                showSyncContactBlockerPage()
                            } else {
                                ContactsPermissionDeniedDialogBox(requireContext()).showDialog(
                                    object :
                                        ContactPermissionDialogBoxListener {
                                        override fun onPositiveButtonClicked() {
                                            getContactReadPermissionAndSync()
                                        }

                                        override fun onNegativeButtonClicked() {

                                        }

                                    })
                            }
                        }
                        OPTIONAL -> {
                            dontSyncContactAndShowRecommendation()
                        }
                        else -> {

                        }
                    }

                }
            }
            else -> {
                super.onRequestPermissionsResult(requestCode, permissions, grantResults)
            }
        }

    }

    fun startContactSyncWorker() {
        val workManager = WorkManager.getInstance(requireContext())
        val workRequest = ContactSyncWorker.buildRequest(CONTACT_SYNC_FOR_RECOMMENDATION)
        workManager.enqueue(workRequest)
    }

    override fun onDestroy() {
        super.onDestroy()
        binding = null
    }

    override fun onResume() {
        super.onResume()
        logPageViewEvent()
    }

    override fun onPause() {
        super.onPause()
        pageViewTimeStamp?.let {
            ZapEventTrackerHelper(requireContext()).trackPageViewDurationWithCount(
                eventName = Analytics.TRACK_VIEW_CONTACT_SYNC_PAGE,
                startTime = pageViewTimeStamp,
                null
            )
        }
    }

    private fun logPageViewEvent() {
        pageViewTimeStamp = System.currentTimeMillis()
        ZapEventTrackerHelper(requireContext()).trackPageViewEvent(pageType = "onboarding_contact_sync_page")
    }


    companion object {
        val TAG = SyncContactListFragment::class.java.name

        @JvmStatic
        fun newInstance(
            contactList: UserUtil.ContactListSharingPreference
        ) = SyncContactListFragment().apply {
            this.contactList = contactList
        }

    }

    interface SyncContactFragmentListListener {
        fun showRecommendationsPage()
        fun showAddBestiesPage()
        fun showSyncContactBlockerPage()

    }
}