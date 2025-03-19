package gg.turnip.streamer

import android.app.Activity
import android.app.AlertDialog
import android.content.DialogInterface
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.Observer
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.app.update.AppUpdateApi
import gg.turnip.app.update.DownloadState
import gg.turnip.app.update.UpdateType
import gg.turnip.auth.helper.TwitchBrandSignInHelper
import gg.turnip.auth.helper.YoutubeBrandSignInHelper
import gg.turnip.auth.util.Prefs
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipActivity
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.screenCapture.ScreenCaptureBroadcastReceiver
import gg.turnip.streamer.screenCapture.ScreenCaptureManager
import gg.turnip.streamer.service.StreamService
import gg.turnip.streamer.service.isStreaming
import gg.turnip.streamer.ui.overlay.OverlayManager
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamerError.ErrorParam
import gg.turnip.streamer.ui.streamSetup.gameStreamDescription.StreamerGoogleAuthParam
import gg.turnip.streamer.ui.streamSetup.gameStreamDescription.StreamerSetupGameDescriptionViewModel
import gg.turnip.streamer.ui.streamSetup.gameStreamDescription.StreamerTwitchAuthParam
import gg.turnip.streamer.utils.Config
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.ImageUtil
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.PermissionHelper
import gg.turnip.streamer.utils.ServiceTools

class StreamerNavHostFragment : Fragment(), ActivityCompat.OnRequestPermissionsResultCallback {


    //    private val viewModel: StreamerSharedViewModel by navGraphViewModels(R.id.nav_graph)
    private val viewModel: StreamerSharedViewModel by activityViewModels()
    private val recorderSharedViewModel: RecorderSharedViewModel by activityViewModels()

    private var isCapturing = false
    private val APP_UPDATE_REQUEST_CODE = 3
    private var appUpdateType: UpdateType = UpdateType.APP_STORE

    private val inAppUpdateCallback = fun(state: DownloadState, updateType: UpdateType) {
        appUpdateType = updateType

        if (appUpdateType == UpdateType.NON_BLOCKING && state == DownloadState.DOWNLOADED) {

            AlertDialog.Builder(requireContext(), R.style.AlertDialogTheme)
//                .setTitle(this.getString(R.string.stop_streaming))
                .setMessage("Turnip just downloaded an update.")
                .setPositiveButton("Reload",
                    DialogInterface.OnClickListener { _, _ ->
                        TurnipPlatformApiImpl.getApp()
                            .getAPI<AppUpdateApi>(AppUpdateApi::class.java)?.run {
                                restartApp()
                                unRegisterFlexibleUpdateListener()
                            }
                    }) // A null listener allows the button to dismiss the dialog and take no further action.
                .setNegativeButton(android.R.string.no, null)
                .create()
                .show()
        }
    }
    private val handler = object : Handler(Looper.getMainLooper()) {
        override fun handleMessage(msg: Message) {
            super.handleMessage(msg)
            when (msg.what) {
                ScreenCaptureBroadcastReceiver.UPDATES.STREAM_STARTED.value -> {
                    viewModel.isStreaming(true)
                }

                ScreenCaptureBroadcastReceiver.UPDATES.STREAM_STOPPED.value -> {
                    isCapturing = false
                }
            }
        }
    }
    private var updateChecked = false
    private val broadcastReceiver = ScreenCaptureBroadcastReceiver(handler)


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //        val navHostFragment = requireActivity().supportFragmentManager.findFragmentById(R.id.nav_graph) as NavHostFragment
//        val navController = navHostFragment.navController
        fun isStreaming() = if (ServiceTools.isServiceRunning(
                requireContext(),
                StreamService::class.java
            )
        )
            StreamService.streamState.isStreaming()
        else false
        TurnipPlatformApiImpl.getApp()
            .getAPI<TurnipCrashReportingApi>(TurnipCrashReportingApi::class.java)?.setCustomKey(
                Pair(Constants.STREAM_LIVE, isStreaming().toString())
            )
    }

//    override fun getLayoutRes(): Int = R.layout.fragment_streamer_navhost

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_streamer_navhost, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val navHostFragment =
            childFragmentManager.findFragmentById(R.id.streamer_nav_host_fragment) as NavHostFragment?
                ?: return

        val navController = navHostFragment.navController

        viewModel.speedCheck()
        wireObserver()
        wireNavControllerListener(navController)
    }

    private fun wireNavControllerListener(navController: NavController) {
        navController.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                R.id.StreamGameStartFragment, R.id.StreamOngoingFragment-> {
                    (requireActivity() as TurnipActivity).toggleBottomNavigationViewVisibility(
                        true
                    )

                }
                else -> {
                    (requireActivity() as TurnipActivity).toggleBottomNavigationViewVisibility(
                        false
                    )

                }
            }
        }
    }

    private fun wireObserver() {
        viewModel.stopStreamService.observe(viewLifecycleOwner, Observer {
            it?.apply {
                if (this) {
                    if (StreamService.streamState.isStreaming()) ScreenCaptureManager.stopService(requireContext()) else ScreenCaptureManager.stopServiceBeforeLive(
                        requireContext(),
                        requireActivity().javaClass
                    )
                }
            }
        })

        viewModel.showLoader.observe(viewLifecycleOwner, Observer {

            if (this.lifecycle
                    .currentState == Lifecycle.State.RESUMED
            ) {
                if (!it) if (viewModel.rtmpUrl != null) {
                    val intent = viewModel.dataIntentForStreamingScreenCapture
                    intent?.apply {
                        putExtra(
                            RTMP_URL,
                            viewModel.rtmpUrl
                        )
                        putExtra(CHANNEL_ID, viewModel.channelId)
                        putExtra(
                            STREAM_QUALITY,
                            viewModel.getQuality()?.quality ?: "1080"
                        )
                        putExtra(STREAM_ID, viewModel.getStreamId())
                        putExtra(STREAM_KEY, viewModel.streamKey)
                        putExtra(STREAM_CAMERA, viewModel.streamCamera)
                        putExtra(STREAM_AUDIO, viewModel.streamAudio)
                        putExtra(STREAM_OVERLAY, viewModel.streamOverlay)
                        putExtra(CLIENT_STREAM, viewModel.clientStream)
                        putExtra(STREAM_LANDSCAPE, viewModel.landScapeMode)
                        putExtra(STARTING_ACTIVITY, requireActivity().javaClass)
                        putExtra(SCREEN_CAPTURE_TYPE, StreamService.ScreenCaptureType.STREAMING)

                    }


                    ScreenCaptureManager.startService(requireContext(), Activity.RESULT_OK, intent)
                    //adding selected game package nam in shared pref
                    Prefs.putString(
                        Constants.SELECTED_PACKAGE_NAME,
                        viewModel.selectedGamePackageName.value.toString()
                    )
                    if (requireContext().packageManager.getLaunchIntentForPackage(viewModel.selectedGamePackageName.value.toString()) != null) startActivity(
                        requireContext().packageManager.getLaunchIntentForPackage(viewModel.selectedGamePackageName.value.toString())!!
                    )
                    requireActivity().finishAndRemoveTask()
                }

            }
        })

        recorderSharedViewModel.startRecording.observe(viewLifecycleOwner, Observer {
            if(it){
                val intent = recorderSharedViewModel.dataIntentForRecordingScreenCapture
                intent?.apply {
                    putExtra(STARTING_ACTIVITY, requireActivity().javaClass)
                    putExtra(SCREEN_CAPTURE_TYPE, StreamService.ScreenCaptureType.RECORDING)
                    // put other things here.
                    putExtra(
                        RECORDING_RESOLUTION,
                        recorderSharedViewModel.getSelectedQuality()?.quality ?: "1080p"
                    )
                    putExtra(RECORD_BITRATE, recorderSharedViewModel.getSelectedBitrate()?.bitrateValue)
                    putExtra(RECORD_FRAME_RATE, recorderSharedViewModel.getSelectedFrameRate()?.frameRateValue?:30)
                    putExtra(RECORD_AUDIO, recorderSharedViewModel.recordAudio)
                    putExtra(RECORD_MIC_AUDIO, recorderSharedViewModel.recordMicAudio)
                    putExtra(RECORD_INTERNAL_AUDIO, recorderSharedViewModel.recordInternalAudio)
                    putExtra(INTERNAL_AUDIO_FACTOR, recorderSharedViewModel.internalAudioFactor)

                    putExtra(STREAM_ID, viewModel.getStreamId())
                    putExtra(STREAM_CAMERA, viewModel.streamCamera)
                    ScreenCaptureManager.startService(requireContext(), Activity.RESULT_OK, intent)
                    requireActivity().finishAndRemoveTask()


                }
            }
        })
    }

    override fun onResume() {
        super.onResume()
        checkForUpdate()
        ContextCompat.registerReceiver(requireContext(), broadcastReceiver, IntentFilter().apply {
            addAction(ScreenCaptureManager.ScreenCaptureStatusBroadcast.ACTION_CAPTURE_STARTED.action)
            addAction(ScreenCaptureManager.ScreenCaptureStatusBroadcast.ACTION_CAPTURE_STOPPED.action)
        }, ContextCompat.RECEIVER_NOT_EXPORTED)
    }


    override fun onPause() {
        super.onPause()
        requireContext().unregisterReceiver(broadcastReceiver)
    }

    override fun onDestroy() {
        super.onDestroy()
        TurnipPlatformApiImpl.getApp()
            .getAPI<AppUpdateApi>(AppUpdateApi::class.java)?.unRegisterFlexibleUpdateListener()
    }

    private fun checkForUpdate() {
        if (!BuildConfig.DEBUG && (!updateChecked || appUpdateType == UpdateType.BLOCKING)) {
            TurnipPlatformApiImpl.getApp()
                .getAPI<AppUpdateApi>(AppUpdateApi::class.java)
                ?.checkForUpdate(
                    requireActivity(),
                    APP_UPDATE_REQUEST_CODE,
                    Prefs.getInt(Constants.UPDATE_VERSION_CODE),
                    inAppUpdateCallback
                )
        }
    }

    fun onNewIntent(intent: Intent?) {
        val code = intent?.data?.getQueryParameter("code")
        when (intent?.data?.path) {
            Constants.TWITCH_URI_PATH -> {
                if (code != null) {
                    Log.e("Code", code)
                    viewModel.twitchAuth(StreamerTwitchAuthParam(code), requireActivity())
                    viewModel.twitchAuthToken.postValue(code)
                    viewModel.selectedStreamingPlatform.add(StreamerSharedViewModel.StreamingPlatform.TWITCH)
                    viewModel.isChromeCustomTabClosed.postValue(
                        Pair(
                            StreamerSharedViewModel.StreamingPlatform.TWITCH,
                            true
                        )
                    )
                } else {
                    val error = intent.data?.getQueryParameter("error")
                    viewModel.isChromeCustomTabClosed.postValue(
                        Pair(
                            StreamerSharedViewModel.StreamingPlatform.TWITCH,
                            false
                        )
                    )
                    if (error != null) Config.showErrorBottomSheet(
                        ErrorParam(
                            "Twitch Error",
                            error,
                            "OK",
                            null
                        ), requireActivity()
                    )
                }
            }
            Constants.YT_URI_PATH -> {
                if (code != null) {
                    Log.e("Code", code)
                    viewModel.googleAuth(StreamerGoogleAuthParam(code), requireActivity())
                    viewModel.googleAuthToken.postValue(code)
                    viewModel.selectedStreamingPlatform.add(StreamerSharedViewModel.StreamingPlatform.YOUTUBE)
                    viewModel.isChromeCustomTabClosed.postValue(Pair(StreamerSharedViewModel.StreamingPlatform.YOUTUBE,true))
                    AnalyticsApiImpl.trackOnFirebase(requireContext(),"Login",null)
                    //AnalyticsApiImpl.trackOnFacebook(requireContext(), AppEventsConstants.EVENT_NAME_COMPLETED_REGISTRATION)
                } else {
                    val error = intent.data?.getQueryParameter("error")
                    viewModel.isChromeCustomTabClosed.postValue(
                        Pair(
                            StreamerSharedViewModel.StreamingPlatform.YOUTUBE,
                            false
                        )
                    )
                    if (error != null) Config.showErrorBottomSheet(
                        ErrorParam(
                            "Youtube Error",
                            error,
                            "OK",
                            null
                        ), requireActivity()
                    )
                }
            }
        }

    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            PermissionHelper.REQUEST_CODE_SCREEN_CAPTURE_FOR_STREAMING -> {
                when (resultCode) {
                    Activity.RESULT_OK -> {
                        viewModel.fetchStreamDetails(requireActivity())
                        viewModel.dataIntentForStreamingScreenCapture = data!!
                    }
                    else -> Config.showErrorBottomSheet(
                        ErrorParam("Error", "Capture permission denied", "OK", null),
                        requireActivity()
                    ) /*Toast.makeText(
                        this,
                       ,
                        Toast.LENGTH_LONG
                    ).show()*/
                }
            }
            PermissionHelper.REQUEST_CODE_SCREEN_CAPTURE_FOR_RECORDING -> {
                when (resultCode) {
                    Activity.RESULT_OK -> {
                        data?.let {
                            recorderSharedViewModel.dataIntentForRecordingScreenCapture = it
                            recorderSharedViewModel._startRecording.postValue(  true)
                        }


                    }
                    else -> Config.showErrorBottomSheet(
                        ErrorParam("Error", "Capture permission denied", "OK", null),
                        requireActivity()
                    )

                }
            }
            OverlayManager.CODE_DRAW_OVER_OTHER_APP_PERMISSION -> {
                viewModel.overlayPermission(true)
            }

            YoutubeBrandSignInHelper.CHROME_CUSTOM_TAB_YOUTUBE_REQUEST_CODE -> {//check if chrome custom tab is closed without selecting any acc
                viewModel.isChromeCustomTabClosed.postValue(
                    Pair(
                        StreamerSharedViewModel.StreamingPlatform.YOUTUBE,
                        false
                    )
                )
            }
            TwitchBrandSignInHelper.CHROME_CUSTOM_TAB_TWITCH_REQUEST_CODE -> {//check if chrome custom tab is closed without selecting any acc
                viewModel.isChromeCustomTabClosed.postValue(
                    Pair(
                        StreamerSharedViewModel.StreamingPlatform.TWITCH,
                        false
                    )
                )
            }


            APP_UPDATE_REQUEST_CODE -> TurnipPlatformApiImpl.getApp()
                .getAPI<AppUpdateApi>(AppUpdateApi::class.java)
                ?.handleUpdateResponse(
                    requireActivity(),
                    APP_UPDATE_REQUEST_CODE,
                    resultCode,
                    inAppUpdateCallback
                ) { versionCode ->
                    updateChecked = true
                    Prefs.putInt(Constants.UPDATE_VERSION_CODE, versionCode)
                }
            PermissionHelper.REQUEST_CODE_SELECT_THUMBNAIL_IMAGE -> {
                val selectedImage: Uri? = data?.data
                val gameDescriptionViewModel: StreamerSetupGameDescriptionViewModel by viewModels()
                gameDescriptionViewModel._selectedImageURI.value = selectedImage
            }
            PermissionHelper.REQUEST_CODE_SELECT_OVERLAY_IMAGE -> {
                val selectedImage: Uri? = data?.data
                onOverlayImageSelected(selectedImage)
            }
        }
    }


    private fun onOverlayImageSelected(selectedImage: Uri?) {
        selectedImage?.let { uri ->
            requireContext().contentResolver.takePersistableUriPermission(
                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )
            ImageUtil.getRequestBodyForUpload(requireContext(),selectedImage,"overlay")?.let {
                viewModel.fetchOverlayInfoForDetails(it,uri)
            }
        }



    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        var allPermissionsGranted = true

        when (requestCode) {
            PermissionHelper.REQUEST_CODE_PERMISSION -> {
                if (grantResults.size == viewModel.permissionRequested.size) {
                    for (result in grantResults) {
                        if (result != PackageManager.PERMISSION_GRANTED) {
                            allPermissionsGranted = false
                            break
                        }
                    }

                    viewModel.allPermissionsGranted(allPermissionsGranted)
                } /*else {
                    AlertDialog.Builder(this)
                        .setTitle("Error")
                        .setMessage("All Permissions are not requested. Please restart.")
                        .setNeutralButton(android.R.string.ok, null)
                        .show()
                }*/
            }
            PermissionHelper.REQUEST_CODE_PERMISSION_READ_EXTERNAL_STORAGE -> {
                val gameDescriptionViewModel: StreamerSetupGameDescriptionViewModel by viewModels()
                gameDescriptionViewModel._readInternalStorageGranted.value = true
            }
            else -> super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        }
    }

    companion object {
        const val RTMP_URL = "rtmp_url"
        const val CHANNEL_ID = "channel_id"
        const val STREAM_ID = "stream_id"
        const val STREAM_KEY = "stream_key"
        const val STREAM_QUALITY = "stream_quality"
        const val STREAM_CAMERA = "stream_camera"
        const val STREAM_TIMER = "stream_timer"
        const val STREAM_INTERNAL_AUDIO_PERCENTAGE = "internal_audio_percentage"
        const val STREAM_BITRATE = "stream_bitrate"
        const val STREAM_ACTIVE = "stream_active"
        const val STREAM_AUDIO = "stream_audio"
        const val RECORDING_RESOLUTION = "record_resolution"
        const val RECORD_BITRATE = "recording_bitrate"
        const val RECORD_FRAME_RATE = "record_frame_rate"
        const val RECORD_AUDIO = "record_audio"
        const val RECORD_INTERNAL_AUDIO = "record_internal_audio"
        const val RECORD_MIC_AUDIO = "record_mic_audio"
        const val INTERNAL_AUDIO_FACTOR = "internal_audio_factor"

        const val STREAM_OVERLAY = "stream_overlay"
        const val STREAM_LANDSCAPE = "stream_landscape"
        const val CLIENT_STREAM = "client_stream"
        const val STARTING_ACTIVITY = "starting_activity"

        const val SCREEN_CAPTURE_TYPE = "screen_capture_type"
    }

}