package gg.turnip.android.ui.onBoarding

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.fragment.app.Fragment
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.rooms.util.Analytics
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.android.databinding.FragmentAddBestiesBinding
import gg.turnip.android.databinding.FragmentPnPermissionBinding
import gg.turnip.android.ui.dialogbox.ContactsPermissionDeniedDialogBox
import gg.turnip.android.ui.home.HomeActivity
import gg.turnip.android.ui.onBoarding.add_bestie.AddBestiesFragment
import gg.turnip.android.util.OnboardingUtils
import gg.turnip.auth.util.UserUtil
import gg.turnip.streamer.utils.PermissionHelper

class PNPermissionFragment : Fragment() {
    private var binding: FragmentPnPermissionBinding? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentPnPermissionBinding.inflate(inflater)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        activity?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING);

        binding?.continueButton?.setOnClickListener {
            OnboardingUtils.setHasShownPNPermissionPage(true)
            getPNPermission()
        }
    }

    private fun getPNPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (PermissionHelper.shouldAskPermission() && !PermissionHelper.hasPermissionsGranted(
                    requireContext(), listOf(Manifest.permission.POST_NOTIFICATIONS)
                )
            ) {
                binding?.permissionBackground?.visibility = View.VISIBLE
                PermissionHelper.requestPermissions(
                    this,
                    listOf(Manifest.permission.POST_NOTIFICATIONS),
                    PermissionHelper.REQUEST_CODE_PERMISSION_POST_NOTIFICATION
                )
            }

        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        when (requestCode) {
            PermissionHelper.REQUEST_CODE_PERMISSION_POST_NOTIFICATION -> {
                val zapEventTrackerHelper = ZapEventTrackerHelper(requireContext())

                if (PermissionHelper.hasPermissionsGranted(
                        requireContext(),
                        listOf(Manifest.permission.POST_NOTIFICATIONS)
                    )
                ) {
                    zapEventTrackerHelper.trackPNPermissionEvent( Analytics.ZAP_PERMISSION_PN_ALLOW)

                }else{
                    zapEventTrackerHelper.trackPNPermissionEvent( Analytics.ZAP_PERMISSION_PN_DENY)

                }
                binding?.permissionBackground?.visibility = View.GONE
                (activity as HomeActivity).finishAdditionalOnboardingFlow()
            }
            else -> {

            }
        }

    }

    companion object {
        val TAG = PNPermissionFragment::class.java.name

    }

    interface PNPermissionFragmentListener {
        fun finishAdditionalOnboardingFlow()
    }

}

