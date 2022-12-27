package com.rooms.ui.navcontainer

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.example.rooms_ui.R
import com.rooms.network.data.zap.ZapDetails
import com.rooms.network.data.zap.upload.ZapUploadStateResponse
import com.rooms.ui.zap.BaseZapFragment
import com.rooms.ui.zap.BaseZapFragment.Companion.WORKER_TAG
import com.rooms.ui.zap.home.HomeZapSharedViewModel
import com.rooms.ui.zap.home.UploadStatus
import gg.turnip.platform.TurnipActivity
import gg.turnip.streamer.data.InAppAction
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.Constants
import kotlinx.android.synthetic.main.fragment_zap_container.*

class ZapContainerFragment(val feedType: ZapFeedType, val startDestination: StartDestination) :
    Fragment() {

    private var navController: NavController? = null
    var navHostFragment: NavHostFragment? = null
    val homeZapSharedViewModel: HomeZapSharedViewModel by viewModels(ownerProducer = {requireActivity()})

    constructor() : this(ZapFeedType.HOME, StartDestination.DEFAULT)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_zap_container, container, false)
        navHostFragment =
            childFragmentManager.findFragmentById(R.id.zap_nav_host_container) as NavHostFragment
        val navInflater = navHostFragment?.navController?.navInflater
        val navGraph = navInflater?.inflate(R.navigation.zap_container_nav_graph).also {
            it?.setStartDestination(R.id.homeAllZapListFragment)
        }
        when (startDestination) {
            StartDestination.DEFAULT -> {
                navGraph?.setStartDestination(R.id.homeAllZapListFragment)
            }
            StartDestination.NOTIFICATION -> {
                navGraph?.setStartDestination(R.id.inAppNotifications)

            }
        }
        navController = navHostFragment?.navController
        navController?.setGraph(navGraph!!, null)
        wireNavControllerListener(navController)
        return view
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        onNewIntent(requireActivity().intent)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initObserver()
        cancel_button.setOnClickListener {
            WorkManager.getInstance(requireContext()).cancelAllWorkByTag(WORKER_TAG)
        }

        retry_button.setOnClickListener {
            homeZapSharedViewModel.fileUri?.let {
                restartUpload(Uri.parse(it))
            }
        }
    }

    private fun initObserver() {
        homeZapSharedViewModel.uploadStatusData.observe(viewLifecycleOwner) { uploadStatus ->
            updateUploadStatusView(uploadStatus)
        }

        //TODO : remove handled

        homeZapSharedViewModel.uploadStateResponse.observe(viewLifecycleOwner) { data ->
            if (data is Success<ZapUploadStateResponse>) {
                val state = data.data.data.state
                if (state == "processed") {
                    if (feedType == ZapFeedType.HOME) {
                        updateZapUploaded(data.data.data)
                    }
                    showZapSuccessToast()
                } else if (state == "processing" || state == "uploading" && feedType == ZapFeedType.HOME) {
                    scheduleStatusUpdate(data.data.data._id)
                }
            } else if (data is Failed) {
                //hiding the state
                homeZapSharedViewModel.updateUploadState(null)
            }
        }
    }

    private fun scheduleStatusUpdate(id: String) {
        Handler(Looper.getMainLooper()).postDelayed({
            if (isAdded) {
                homeZapSharedViewModel.getZapStatusForId(id)
            }
        }, 300)
    }

    private fun updateZapUploaded(data: ZapDetails) {
            val homeFragment = navHostFragment?.childFragmentManager?.fragments?.get(0)
            (homeFragment as? BaseZapFragment?)?.onZapUploaded(data)
    }

    private fun restartUpload(fileUri: Uri) {
        (navHostFragment?.childFragmentManager?.fragments?.get(0) as? BaseZapFragment?)?.onImageSelected(fileUri)
    }

    private fun updateUploadStatusView(uploadStatus: UploadStatus?) {
        Log.d(TAG, "updateUploadStatusView: $uploadStatus ")
        upload_success_view.visibility = View.GONE
        upload_progress_view.visibility = View.GONE
        upload_failed_view.visibility = View.GONE
        if (uploadStatus == null || uploadStatus.state == WorkInfo.State.CANCELLED ) {
            upload_seekbar.progress = 0
            zap_container_view.visibility = View.GONE
        } else if (uploadStatus.state == WorkInfo.State.RUNNING|| uploadStatus.state == WorkInfo.State.ENQUEUED) {
            zap_container_view.visibility = View.VISIBLE
            upload_progress_view.visibility = View.VISIBLE
            upload_seekbar.isEnabled = false
            if (uploadStatus.state == WorkInfo.State.ENQUEUED) {
                upload_seekbar.progress = 0
            } else if (upload_seekbar.progress < uploadStatus.progressPercentage) {
                upload_seekbar.progress = uploadStatus.progressPercentage
            }
        } else if (uploadStatus.state == WorkInfo.State.FAILED) {
            homeZapSharedViewModel.fileUri = uploadStatus.fileUri
            upload_failed_view.visibility = View.VISIBLE
            upload_seekbar.progress = 0
        } else if (uploadStatus.state == WorkInfo.State.SUCCEEDED) {
            upload_progress_view.visibility = View.VISIBLE
            scheduleStatusUpdate(uploadStatus.zapId!!)
            //do nothing
        }
    }

    fun onNewIntent(intent: Intent?) {
        // only consume push notification newIntent() call from HomeActivity when its the first tab here when FeedType == Home.
        // since both explore and home use the same ZapContainerFragment, push notification newIntent is consumed at two places otherwise.
        if (feedType == ZapFeedType.HOME) {
            if (intent?.getStringExtra(Constants.ACTION) == InAppAction.OPEN_PROFILE.action) {
                intent.dataString?.let {
                    Handler(Looper.getMainLooper()).postDelayed(
                        {
                            navController?.navigate(
                                R.id.clubDetailsFragment,
                                bundleOf("clubId" to it)
                            )
                        },
                        1000
                    )
                }
            } else if (intent?.getStringExtra(Constants.ACTION) == InAppAction.OPEN_ZAP.action) {
                intent.dataString?.let {
                    Handler(Looper.getMainLooper()).postDelayed(
                        {
                            navController?.navigate(
                                R.id.homeAllZapBackListFragment,
                                bundleOf("zapId" to it)
                            )
                        }, 1000
                    )
                }
            }
        }
    }

    private fun wireNavControllerListener(navController: NavController?) {
        navController?.addOnDestinationChangedListener { controller, destination, arguments ->
            when (destination.id) {
                R.id.homeAllZapListFragment, R.id.inAppNotifications -> {
                    if (navHostFragment?.childFragmentManager?.fragments?.isNotEmpty() == true) {
                        if (navHostFragment?.childFragmentManager?.fragments?.get(0)?.isVisible == true)
                            (requireActivity() as TurnipActivity).toggleBottomNavigationViewVisibility(
                                true
                            )
                    }
                }
                else -> {
                    (requireActivity() as TurnipActivity).toggleBottomNavigationViewVisibility(
                        false
                    )
                }
            }
        }
    }


    fun showZapSuccessToast() {
        Log.d(TAG, "showZapSuccessToast: ")
        zap_container_view.visibility = View.VISIBLE
        upload_success_view.visibility = View.VISIBLE
        upload_progress_view.visibility = View.GONE

        Handler(Looper.getMainLooper()).postDelayed({
            if (isAdded) {
                zap_container_view.visibility = View.GONE
                upload_success_view.visibility = View.GONE
            }
        }, 3000)
    }

    companion object {
        const val FEED_TYPE = "feed_type"

        enum class ZapFeedType {
            EXPLORE,
            HOME,
            PROFILE
        }

        enum class StartDestination {
            DEFAULT,
            NOTIFICATION,
        }

        fun getInstance(feedType: ZapFeedType, startDestination: StartDestination) =
            ZapContainerFragment(feedType, startDestination)

        const val TAG = "ZapContainerFragment"
    }
}