package gg.turnip.streamer.ui.streamSetup.streamView

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.OrientationEventListener
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.core.os.bundleOf
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.Observer
import androidx.lifecycle.observe
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.skydoves.balloon.balloon
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.auth.util.Prefs
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.in_app_notification.InAppNotificationApi
import gg.turnip.platform.App
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.BaseNavFragment
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.camera.TurnipCameraManager
import gg.turnip.streamer.databinding.FragmentStreamerOverlayWidgetBinding
import gg.turnip.streamer.db.CustomBanner
import gg.turnip.streamer.infobar.InfoBarModel
import gg.turnip.streamer.screenCapture.PermissionConfirmationDialog
import gg.turnip.streamer.screenCapture.ScreenCaptureManager
import gg.turnip.streamer.ui.overlay.AdditionalPermissionOverlay
import gg.turnip.streamer.ui.coachmark.CustomOverlayCoachmark
import gg.turnip.streamer.ui.overlay.OverlayManager
import gg.turnip.streamer.ui.streamSetup.bottomSheet.AdditionalPermissionRationalBottomSheet
import gg.turnip.streamer.ui.streamSetup.bottomSheet.PermissionDescriptionBottomSheet
import gg.turnip.streamer.utils.*
import gg.turnip.streamer.utils.PermissionHelper.REQUEST_CODE_SCREEN_CAPTURE_FOR_STREAMING
import gg.turnip.streamer.utils.ui.CustomBannerTooltipHelper
import gg.turnip.streamer.utils.ui.InfoBarTooltipHelper
import gg.turnip.streamer.utils.ui.InfoTooltip
import java.util.*


class StreamerOverlayWidgetFragment : BaseNavFragment() {

    companion object {
        val TAG = StreamerOverlayWidgetFragment::class.java.name
    }

    private val viewModel: StreamerOverlayWidgetViewModel by viewModels(ownerProducer = { requireParentFragment().requireParentFragment() })
    private val sharedViewModel: StreamerSharedViewModel by activityViewModels()
    private var cameraManager: TurnipCameraManager? = null
    private var rootView: View? = null
    var additionalPermissionView : AdditionalPermissionOverlay? = null

    val mBinding : FragmentStreamerOverlayWidgetBinding by viewBinding(FragmentStreamerOverlayWidgetBinding::bind)


    @SuppressLint("SourceLockedOrientationActivity")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!BalloonUtils.isLandscapeMode(activity)) {
            requireActivity().requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        }
    }

    @SuppressLint("SourceLockedOrientationActivity")
    override fun onDestroyView() {
        super.onDestroyView()
        //show status bar
        val decorView = requireActivity().window.decorView
        val uiOptions = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        decorView.systemUiVisibility = uiOptions
        requireActivity().requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        viewModel.overlayUpdated = false

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val flags = (View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)

        requireActivity().window.decorView.systemUiVisibility = flags
        val decorView = requireActivity().window.decorView
        decorView.setOnSystemUiVisibilityChangeListener { visibility ->
            if (visibility and View.SYSTEM_UI_FLAG_FULLSCREEN == 0) {
                decorView.systemUiVisibility = flags
            }
        }
        logAnalytics()
        return mBinding.root
    }

    private fun logAnalytics() {
        AnalyticsApiImpl.setScreen(
            requireContext(),
            Constants.STREAM_SETUP,
            Constants.PROP_STREAM_PREVIEW
        )
        AnalyticsApiImpl.trackOnFirebase(requireContext(),Constants.FA_STREAM_PREVIEW,null)
        AnalyticsApiImpl.trackOnFacebook(requireContext(),Constants.FA_STREAM_PREVIEW)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        rootView = view
        // viewModel.shouldCreateStream(true)
        try {
            sharedViewModel.selectedGame.value?.gameplayImageUrl.let {
                Glide.with(this).load(it).fitCenter().diskCacheStrategy(DiskCacheStrategy.NONE)
                    .skipMemoryCache(true)
                    .placeholder(R.drawable.game_preview_placeholder).into(mBinding.gameImage)
            }
        } catch (ome: OutOfMemoryError) {
            // do nothing.
        }

        if (sharedViewModel.infobarModel.overlayDownloadState.value == InfoBarModel.Companion.DownloadState.DOWNLOADING) mBinding.loadingView.visibility =
                View.VISIBLE
        wireListener()
        wireObserver()
            // setting up previously selected options for streaming like infoBar,micEnabled,cam
            setUpPreviousSelections()

        showAnimatedOverlayOnboarding()

        viewModel.getOverlayInfo()


        //viewModel.getOverlayInfo()
    }

    private fun showAnimatedOverlayOnboarding() {
        if (Coachmark.shouldShowCoachmark("COACHMARK_GIF_OVERLAY")) {
                val coachmarkGifOverlay by balloon(CustomOverlayCoachmark::class)
                coachmarkGifOverlay?.showAlignBottom(mBinding.widget,480,160)

        }

    }

    private fun setUpPreviousSelections() {
        viewModel.initPreset()
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)

        viewModel.isAudioPermissionGranted(
            if (PermissionHelper.shouldAskPermission()) {
                PermissionHelper.hasPermissionsGranted(
                    requireContext(),
                    listOf<String>(Manifest.permission.RECORD_AUDIO)
                )
            } else true
        )

        cameraManager = TurnipCameraManager(requireContext(), mBinding.cameraPreview, object: TurnipCameraManager.TurnipCameraManagerStateListener{
            override fun onCameraAccessSuccessful() {
            }

            override fun onCameraAccessFailed(exception: Exception) {
            }

        })
        //Called here in case ViewModel is created before View is created
        enableMic(true)
    }

    override fun onResume() {
        super.onResume()
        App.getAPI(InAppNotificationApi::class.java)?.hideInAppHeaderNotification()
        cameraManager?.startCamera()
    }

    override fun onStop() {
        super.onStop()
        viewModel.shouldCreateStream(false)
        enableStartStreamingButton(true)
        cameraManager?.stopCamera()
    }

    private fun setupOrientationListener() {
        val mOrientationListener: OrientationEventListener = object : OrientationEventListener(
            requireContext()
        ) {
            override fun onOrientationChanged(orientation: Int) {
                cameraManager?.configurationChange()
            }
        }

        if (mOrientationListener.canDetectOrientation()) {
            mOrientationListener.enable()
        }
    }

    /*   override fun onConfigurationChanged(newConfig: Configuration) {
           super.onConfigurationChanged(newConfig)
           Log.e("--", "---" + newConfig)
           val newOrientation = newConfig.orientation
           if (newOrientation == Configuration.ORIENTATION_LANDSCAPE) {

           }
       }*/

    private fun wireListener() {
        val infoBarTooltipHelper by balloon(InfoBarTooltipHelper::class)
        val customBannerTooltipHelper by balloon(CustomBannerTooltipHelper::class)

        mBinding.widget.setOnClickListener {
            AnalyticsApiImpl.track(
                requireContext(),
                Constants.TRACK_CLICK_INFOBAR_BUTTON + Constants.TRACK_STREAM_PREVIEW
            )
            if (findNavController().currentDestination?.id == R.id.StreamOverlayWidgetFragment)
                findNavController().navigate(R.id.action_StreamerOverlayWidgetFragment_to_StreamOverlayWidgetBottomSheetFragment)
//            StreamOverlayWidgetBottomSheetFragment.newInstance().show(childFragmentManager, "Wigets")
        }

        mBinding.camera.setOnClickListener {
            when (viewModel.showCamera.value) {
                true -> viewModel.toggleCamera(requireContext())
                else -> {
                    //checkPermission
                    if (PermissionHelper.shouldAskPermission() && !PermissionHelper.hasPermissionsGranted(
                            requireContext(),
                            listOf(Manifest.permission.CAMERA)
                        )
                    ) {
                        PermissionHelper.requestPermissions(
                            requireParentFragment().requireParentFragment(),
                            listOf(Manifest.permission.CAMERA),
                            PermissionHelper.REQUEST_CODE_PERMISSION
                        ) {
                            PermissionConfirmationDialog.getInstance("Require Camera permission to show you while streaming", it).show(
                                requireParentFragment().requireParentFragment().childFragmentManager,
                                "Permission Dialog"
                            )
                        }
                    } else {
                        viewModel.toggleCamera(requireContext())
                    }
                }
            }
        }

        mBinding.mic.setOnClickListener {
            when (viewModel.showMic.value) {
                true -> viewModel.toggleMic(requireContext())
                else -> {
                    //checkPermission
                    if (PermissionHelper.shouldAskPermission() && !PermissionHelper.hasPermissionsGranted(
                            requireContext(),
                            listOf(Manifest.permission.RECORD_AUDIO)
                        )
                    ) {
                        PermissionHelper.requestPermissions(
                            requireParentFragment().requireParentFragment(),
                            listOf(Manifest.permission.RECORD_AUDIO),
                            PermissionHelper.REQUEST_CODE_PERMISSION
                        ) {
                            PermissionConfirmationDialog.getInstance("Require Audio permission to stream your game audio while streaming",it).show(
                                requireParentFragment().requireParentFragment().childFragmentManager,
                                "Permission Dialog"
                            )
                        }
                    } else {
                        viewModel.toggleMic(requireContext())
                    }
                }
            }
        }

        mBinding.btnBack.setOnClickListener {
            AnalyticsApiImpl.track(
                requireContext(),
                Constants.TRACK_CLICK_BACK + Constants.TRACK_STREAM_PREVIEW
            )
            requireActivity().onBackPressed()
        }

        mBinding.rlStartStream.setOnClickListener {
            if (!PermissionHelper.hasPermissionsGranted(requireContext(), listOf(Manifest.permission.RECORD_AUDIO))) {
                val dialog = PermissionDescriptionBottomSheet.newInstance()
                dialog.show(childFragmentManager, "request_audio_bottom_sheet")
            } else {
                onStartStreamClicked()
            }
        }

        mBinding.infoBar.setOnClickListener {

            AnalyticsApiImpl.track(
                requireContext(),
                Constants.TRACK_STREAM_PREVIEW,
                Property("Info Bar", "Click Infobar In Bottom")
            )
            val displayMetrics = requireContext().resources.displayMetrics
            when (mBinding.infoBar.tag) {
                OverlayBannerType.CUSTOM_BANNER -> customBannerTooltipHelper?.show(
                    it,
                    (displayMetrics.widthPixels - 100),
                    0
                )
                OverlayBannerType.INFO_BAR_BANNER -> infoBarTooltipHelper?.show(
                    it,
                    (displayMetrics.widthPixels - 100),
                    0
                )
            }
        }


        val infoBarSettings: TextView =
            infoBarTooltipHelper?.getContentView()!!.findViewById(R.id.tvSettings)
        val infoBarRemove: TextView =
            infoBarTooltipHelper?.getContentView()!!.findViewById(R.id.tvRemove)
        val infoBarChange: TextView =
            infoBarTooltipHelper?.getContentView()!!.findViewById(R.id.tvChange)

        val customBannerRemove: TextView =
            customBannerTooltipHelper?.getContentView()!!.findViewById(R.id.tvRemove)
        val customBannerChange: TextView =
            customBannerTooltipHelper?.getContentView()!!.findViewById(R.id.tvChange)

        infoBarSettings.setOnClickListener {//remove info bar here
            AnalyticsApiImpl.track(
                requireContext(),
                Constants.TRACK_STREAM_PREVIEW,
                Property("Info Bar", "Click Edit Details Infobar")
            )
            infoBarTooltipHelper?.dismiss()
            val bundle = bundleOf(Constants.SHOULD_OPEN_INFOBAR_SETTINGS to true)
            findNavController().navigate(
                R.id.action_StreamerOverlayWidgetFragment_to_StreamOverlayWidgetBottomSheetFragment,
                bundle
            )
        }

        infoBarRemove.setOnClickListener {
            AnalyticsApiImpl.track(
                requireContext(),
                Constants.TRACK_STREAM_PREVIEW,
                Property("Info Bar", "Click Remove Infobar")
            )
            infoBarTooltipHelper?.dismiss()
            removeInfoBar()
        }


        customBannerRemove.setOnClickListener {
            AnalyticsApiImpl.track(
                requireContext(),
                Constants.TRACK_STREAM_PREVIEW,
                Property("Custom Banner", "Click Remove CustomBanner")
            )
            customBannerTooltipHelper?.dismiss()
            removeInfoBar()
        }

        infoBarChange.setOnClickListener {
            AnalyticsApiImpl.track(
                requireContext(),
                Constants.TRACK_STREAM_PREVIEW,
                Property("Info Bar", "Click Change Infobar")
            )
            infoBarTooltipHelper?.dismiss()
            findNavController().navigate(R.id.action_StreamerOverlayWidgetFragment_to_StreamOverlayWidgetBottomSheetFragment)
        }
        customBannerChange.setOnClickListener {
            AnalyticsApiImpl.track(
                requireContext(),
                Constants.TRACK_STREAM_PREVIEW,
                Property("Info Bar", "Click Change Infobar")
            )
            customBannerTooltipHelper?.dismiss()
            findNavController().navigate(R.id.action_StreamerOverlayWidgetFragment_to_StreamOverlayWidgetBottomSheetFragment)
        }

        showWidgetToolTip(requireContext(), mBinding.widget)

        setupOrientationListener()

    }

    fun onStartStreamClicked() {
        viewModel.shouldCreateStream(true)
    }

    private fun showWidgetToolTip(context: Context, view: View) {
        if (TextUtils.isEmpty(Prefs.getString(Constants.TOOLTIP_TEXT))) Handler().postDelayed({
            val infoTooltip =
                InfoTooltip(context.getString(R.string.add_overlay_tooltip_text)).create(
                    context,
                    this
                )
            Prefs.putString(
                Constants.TOOLTIP_TEXT,
                context.getString(R.string.add_overlay_tooltip_text)
            )
            infoTooltip.showAlignRight(view)
        }, 200)
    }

    private fun startScreenCapture() {
        AnalyticsApiImpl.track(
            requireContext(),
            Constants.TRACK_CLICK_START
        )
        //saving preview options
        viewModel.saveSelections()

        ScreenCaptureManager.requestPermission(
            requireParentFragment().requireParentFragment(),
            REQUEST_CODE_SCREEN_CAPTURE_FOR_STREAMING
        )
    }

    private fun removeInfoBar() {
        mBinding.infoBar.visibility = View.GONE
        sharedViewModel.infoBarSet = false
        viewModel.overlayUpdated = false
        InfoBarBitmapPool.bitmap = null
        sharedViewModel.infobarModel.overlayUrl?.let { viewModel.deleteOverlay(it) }
    }

    private fun wireObserver() {
        viewModel.drawOverlayBannerBitmap.observe(viewLifecycleOwner, Observer {
            if (sharedViewModel.infobarModel.overlayUrl != null || viewModel.overlayUpdated) {
                when (it) {
                    OverlayBannerType.CUSTOM_BANNER -> {
                        rootView?.let {
                            val generatedBitmap = setBitmapToViewFromCustomURI(
                                requireContext(),
                                mBinding.infoBar, viewModel.customBanner?.imageUri!!
                            )

                            // if downloaded Overlay is shown then don't upload
                            if (viewModel.overlayUpdated) {
                                generatedBitmap?.let { bitmap -> viewModel.uploadOverlay(bitmap) }
                            }
                            sharedViewModel.infoBarSet = true

                            mBinding.infoBar.visibility = View.VISIBLE
                            mBinding.infoBar.tag = OverlayBannerType.CUSTOM_BANNER
                            InfoBarBitmapPool.bitmap = generatedBitmap
                            InfoBarBitmapPool.overlayType = OverlayBannerType.CUSTOM_BANNER
                            sharedViewModel.infobarModel.isCustomOverlay = true // set this if user has not streamed yet after setting overlay
                        }
                    }
                    OverlayBannerType.INFO_BAR_BANNER -> {
                        rootView?.let { root ->
                            var generatedBitmap: Bitmap? = null
                            if (viewModel.infoBar?.imageUri != null) {
                                generatedBitmap = setBitmapToViewFromURI(
                                    requireContext(),
                                    mBinding.infoBar, viewModel.infoBar?.imageUri!!
                                )
                                if (generatedBitmap == null) {
                                    TurnipPlatformApiImpl.getApp()
                                        .getAPI(TurnipCrashReportingApi::class.java)?.logException(
                                            Exception("Default InfoBar bitmap generation from image is null")
                                        )
                                }
                            } else {
                                setBitmapToView(
                                    requireContext(),
                                    mBinding.infoBar, viewModel.infoBar
                                )
                            }
                            mBinding.infoBar.visibility = View.VISIBLE
                            mBinding.infoBar.tag = OverlayBannerType.INFO_BAR_BANNER
                            InfoBarBitmapPool.bitmap =
                                try {
                                    generatedBitmap ?: viewToBitmap(requireContext(), mBinding.infoBar)
                                } catch (e: Exception) {
                                    TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)?.logException(e)
                                    null
                                }
                            InfoBarBitmapPool.overlayType = OverlayBannerType.INFO_BAR_BANNER
                            InfoBarBitmapPool.bitmap?.let { bitmap ->
                                if (viewModel.overlayUpdated) {
                                    viewModel.uploadOverlay(bitmap)
                                }
                            }
                            sharedViewModel.infoBarSet = true
                            sharedViewModel.infobarModel.isCustomOverlay =
                                false // set this if user has not streamed yet after setting default overlay
                        }

                    }

                    else -> {}
                }
            }
        })

        viewModel.showCamera.observe(viewLifecycleOwner, Observer {
            showCameraPreview(it)
        })

        viewModel.createStream.observe(viewLifecycleOwner, Observer {
            if (viewLifecycleOwner.lifecycle
                    .currentState == Lifecycle.State.RESUMED
            ) it?.run {
                if (this) if (OverlayManager.requireDrawOverlaysPermission(
                        requireContext()
                    )
                ) {
                    OverlayManager.requestOverlayPermission(requireParentFragment().requireParentFragment())
                } else {
                    if (requireAdditionalPermission()) {
                        showRationalForAddtionalPermission()
                    } else {
                        startScreenCapture()
                    }
                }
                //sharedViewModel.fetchStreamDetails()
            }
        })

        viewModel.showMic.observe(viewLifecycleOwner, Observer {
            enableMic(it)
        })

        sharedViewModel.showLoader.observe(viewLifecycleOwner, Observer {

            if (viewLifecycleOwner.lifecycle
                    .currentState == Lifecycle.State.RESUMED
            ) {
                if (sharedViewModel.rtmpUrl == null) enableStartStreamingButton(!it)
            }
        })

        sharedViewModel.permissionGranted.observe(viewLifecycleOwner, Observer {
            // As this screen can only request a permission at a time
            if (it && sharedViewModel.permissionRequested.size == 1) {
                when {
                    sharedViewModel.permissionRequested.contains(Manifest.permission.CAMERA) -> {
                        viewModel.toggleCamera()
                    }
                    sharedViewModel.permissionRequested.contains(Manifest.permission.RECORD_AUDIO) -> {
                    }
                }
            }
        })

//        sharedViewModel.overlayPermissionGranted.observe(viewLifecycleOwner, Observer {
//            if (it && !OverlayManager.requireDrawOverlaysPermission(requireContext())) {
//                startScreenCapture()
//            }
//        })

        sharedViewModel.infobarModel.overlayDownloadState.observe(viewLifecycleOwner, Observer {
            mBinding.loadingView.visibility =
                if (it == InfoBarModel.Companion.DownloadState.DOWNLOADING || viewModel.showLoader.value == true)
                    View.VISIBLE
                else {
                    sharedViewModel.infobarModel.getOverlayURI()
                        ?.let { uri ->
                            if (sharedViewModel.infobarModel.isCustomOverlay) viewModel.drawCustomBanner(
                                CustomBanner(uri.toString())
                            ) else viewModel.getDefaultInfoBar()?.let { infoBar ->
                                viewModel.drawInfoBarBanner(
                                    InfoBar(
                                        infoBar.backgroundUrl,
                                        infoBar.width,
                                        infoBar.height,
                                        infoBar.userInfoList,
                                        infoBar.type,
                                        uri.toString()
                                    )
                                )
                            }
                        }
                    View.GONE
                }
        })

        sharedViewModel.overlayUploadLoader.observe(viewLifecycleOwner) {
            if (it) mBinding.loadingView.visibility = View.VISIBLE
            else mBinding.loadingView.visibility = View.GONE
        }

        viewModel.showLoader.observe(viewLifecycleOwner, Observer {
            if (it) mBinding.loadingView.visibility =
                View.VISIBLE
            else if (sharedViewModel.infobarModel.overlayDownloadState.value != InfoBarModel.Companion.DownloadState.DOWNLOADING) mBinding.loadingView.visibility =
                View.GONE
        })

        viewModel.actionEvent.observe(viewLifecycleOwner, Observer {
            when(it) {
                StreamerOverlayWidgetActionEvent.FetchOverlayInfo -> viewModel.fetchOverlayInfo()
                is StreamerOverlayWidgetActionEvent.UploadOverlay -> {
                Log.d(TAG, "Upload Overlay")
                    sharedViewModel.uploadOverlay(it.url, it.bitmap) }
            }
        })

        sharedViewModel.infobarModel.uploadInProgress.observe(viewLifecycleOwner, Observer {
            mBinding.loadingView.visibility = if (it) View.VISIBLE else View.GONE
        })

        viewModel.clearOverlay.observe(viewLifecycleOwner, Observer {
            //TODO: overlay got removed from server, update if required
        })
    }

    private fun showRationalForAddtionalPermission() {
        val dialog = AdditionalPermissionRationalBottomSheet()
        dialog.show(childFragmentManager, "request_dditional_permission")
    }

    private fun showCameraPreview(show: Boolean) {
        sharedViewModel.streamCamera = show
        if (show) {
            mBinding.cameraViewContainer.visibility = View.VISIBLE
            mBinding.camera.setImageResource(R.drawable.overlay_widget_screen_camera_on_icon)

        } else {
            mBinding.cameraViewContainer.visibility = View.INVISIBLE
            mBinding.camera.setImageResource(R.drawable.overlay_widget_screen_camera_off_icon)
        }
    }

    private fun enableMic(enable: Boolean) {
        sharedViewModel.streamAudio = enable
        if (enable) {
            mBinding.mic.setImageResource(R.drawable.overlay_widget_screen_mic_on_icon)
        } else {
            mBinding.mic.setImageResource(R.drawable.overlay_widget_screen_mic_off_icon)
        }
    }

    private fun enableStartStreamingButton(isEnable: Boolean) {
        if (isEnable) {
            //btn_start_stream.alpha = 1f
            mBinding.rlStartStream.isEnabled = true
            mBinding.tvStartStream.text = "Start Streaming"
            mBinding.pBar.visibility = View.GONE
        } else {
            //btn_start_stream.alpha = 0.5f
            mBinding.rlStartStream.isEnabled = false
            mBinding.tvStartStream.text = "Starting..."
            mBinding.pBar.visibility = View.VISIBLE
        }
    }

    @RequiresApi(Build.VERSION_CODES.M)
    fun requestAudioPermission() {
        PermissionHelper.requestPermissions(this, listOf(Manifest.permission.RECORD_AUDIO),PermissionHelper.REQUEST_CODE_AUDIO)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        // specific request code for audio permission when asked from dialog
        if (requestCode == PermissionHelper.REQUEST_CODE_AUDIO) {
            if (PermissionHelper.hasPermissionsGranted(
                    requireContext(),
                    listOf(Manifest.permission.RECORD_AUDIO)
                )
            ) {
                onStartStreamClicked()
            }
        }
    }

    fun requireAdditionalPermission(): Boolean {
        val hasShownPermission = Prefs.getBoolean(Constants.SHOW_ADDITIONAL_PERMISSION_FOR_MI, true)
        return hasShownPermission && ("xiaomi" == Build.MANUFACTURER.toLowerCase(Locale.ROOT))
    }

    fun destroyAdditionalPermissionView(){
        additionalPermissionView?.destroyAdditionalPermissionView()
    }
    fun requestAdditionalPermission(){
//         additionalPermissionView  = AdditionalPermissionOverlay(requireContext())
//        additionalPermissionView?.showAdditionalPermissionOverlayView()
        Prefs.putBoolean(Constants.SHOW_ADDITIONAL_PERMISSION_FOR_MI, false)
        try{
        OverlayManager.requestAdditionalOverlayPermission(this)
        }catch (exception :Exception){
            TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                ?.logExceptionWithMessage(
                    java.lang.Exception("Error While showing additional Permission page"),
                    "${exception.message}"
                )
        }
//        val intent = Intent(Settings.ACTION_SECURITY_SETTINGS)
//        startActivity(intent)
    }

}
