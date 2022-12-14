package com.rooms.ui.zap

import android.Manifest
import android.app.Activity
import android.os.Build
import android.os.Bundle
import android.view.View
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import androidx.work.*
import com.example.turnip_media_creator.api.MediaCreatorAPI
import com.example.turnip_media_creator.data.CustomZapAsset
import com.example.turnip_media_creator.data.CustomZapAssetsResponse
import com.example.turnip_media_creator.view.AssetUtil.getAllOverlaysDownloaded
import com.rooms.network.data.zap.ZapDetails
import com.rooms.network.data.zap.upload.ZapUploadStateResponse
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.zap.home.HomeZapSharedViewModel
import com.rooms.ui.zap.home.UploadStatus
import com.rooms.ui.zap.worker.UploadZapWorker
import com.rooms.ui.zap.worker.UploadZapWorker.Companion.POST_ZAP_BACK
import com.rooms.worker.ImageAssetDownloadWorker
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.screenCapture.PermissionConfirmationDialog
import gg.turnip.streamer.utils.LiveEvent
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.PermissionHelper

open class BaseZapFragment : BaseNavFragment() {

    val homeZapSharedViewModel: HomeZapSharedViewModel by viewModels(ownerProducer = {requireActivity()})
//  var selectedMedia: Image? = null
    var selectedZapId: String? = null
    var forceRefresh: Boolean = false
    var isLoadingMoreZaps: Boolean = false
    var stickers: List<CustomZapAsset>? = null
    var overlays: List<CustomZapAsset>? = null

    val intentLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            when(result.resultCode) {
               Activity.RESULT_OK-> {
                   val uri = result.data?.getParcelableExtra<Uri>("uri")
                   Log.d(TAG, "uri: $uri")
                   uri?.let {
                       onImageSelected(uri)
                   }
                }
                Activity.RESULT_CANCELED->{
                    selectedZapId = null
                }
            }
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        wireObservers()
        Log.d(TAG, "onViewCreated: ")
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart: ")
        fetchStickersOverlays()
    }

     fun fetchStickersOverlays() {
         Log.d(TAG, "fetchStickersOverlays: 1 ")
        if (homeZapSharedViewModel.fetchedCustomAssets.not() && AuthPrefsUtil.isUserTokenPresent()) {
            Log.d(TAG, "fetchStickersOverlays: 2 ")
            homeZapSharedViewModel.getCustomStickers()
            homeZapSharedViewModel.getCustomOverlays()
            homeZapSharedViewModel.fetchedCustomAssets = true
        }
    }

    private fun wireObservers() {
        homeZapSharedViewModel.customStickers.observe(viewLifecycleOwner) {
            when (it) {
                is Success<CustomZapAssetsResponse> -> {
                    stickers = it.data.data.stickers
                }
                else -> {
                    //do nothing
                }
            }
        }

        homeZapSharedViewModel.customOverlays.observe(viewLifecycleOwner) {
            when (it) {
                is Success<CustomZapAssetsResponse> -> {
                    overlays = it.data.data.overlays
                    overlays?.let {
                        downloadOverlaysIfNotAlready(it)
                    }
                }
                else -> {
                    //do nothing
                }
            }
        }

        homeZapSharedViewModel.uploadStateResponse.observe(viewLifecycleOwner) {
            if (it is Success<LiveEvent<ZapUploadStateResponse>>) {
                it.data.getContentIfNotHandled()?.data?.let { data ->
                    val state = data.state
                    if (state == "processed") {
                        homeZapSharedViewModel.updateUploadState(null)
                        onZapUploaded(data)
                    } else if (state == "processing" || state == "uploading") {
                        Handler(Looper.getMainLooper()).postDelayed({
                            if (isAdded && isResumed) {
                                homeZapSharedViewModel.getZapStatusForId(data._id)
                            }
                        },500)
                    }
                }

            }
        }
    }

    private fun downloadOverlaysIfNotAlready(overlayList: List<CustomZapAsset>) {
        val list = getAllOverlaysDownloaded()
        val fileNames: MutableList<String> = mutableListOf()
        list?.forEach {
            fileNames.add(it.name.split(".")[0])
        }
        overlayList.forEach {
            if (fileNames.contains(it.tag).not()) {
                val workManager = WorkManager.getInstance(requireContext())
                val workManagerData: Data.Builder = Data.Builder()
                workManagerData.putString("url", it.url)
                workManagerData.putString("tag", it.tag)
                val workRequest = OneTimeWorkRequest.Builder(ImageAssetDownloadWorker::class.java)
                    .setInputData(workManagerData.build())
                    .build()
                workManager.enqueue(workRequest)
            }
        }
    }

    fun launchZapMediaCreator() {
        if (isMediaPermissionGranted()) {
            TurnipPlatformApiImpl.getApp().getAPI(MediaCreatorAPI::class.java)
                ?.launchZapMediaCreator(
                    intentLauncher,
                    stickers ?: emptyList(),
                    overlays ?: emptyList(),
                    requireActivity()
                )
        }
    }

    private fun isMediaPermissionGranted(): Boolean {
        if (PermissionHelper.hasPermissionsGranted(requireContext(), listOf(Manifest.permission.WRITE_EXTERNAL_STORAGE))) {
            return true
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PermissionHelper.requestPermissions(
                requireParentFragment().requireParentFragment(),
                listOf(Manifest.permission.WRITE_EXTERNAL_STORAGE),
                PermissionHelper.REQUEST_CODE_PERMISSION_READ_EXTERNAL_STORAGE
            ) {
                PermissionConfirmationDialog.getInstance(
                    "Require Read External Storage permission to let you select  image from your phone",
                    it
                ).show(
                    requireParentFragment().requireParentFragment().childFragmentManager,
                    "Permission Dialog"
                )
            }
        }
        return false
    }

    fun onImageSelected(selectedMediaUri : Uri) {

//        val file = StorageUtils.copyFileIntoFilesDir(requireContext(), selectedMedia?.uri!!)
//        val file = selectedMedia?.uri?.toFile()
        val mimeTypes = listOf(
            "video/mp4",
            "video/quicktime",
            "video/x-msvideo",
            "video/x-ms-wmv"
        )
        val workManager = WorkManager.getInstance(requireContext())
//      RoomMediaUtil.getFileMimeType(selectedMedia?.uri,requireContext())

        val workManagerData: Data.Builder = Data.Builder()
//        if (mimeTypes.contains(selectedMedia?.mimeType)) {
//            workManagerData.putString(UploadZapWorker.CONTENT_TYPE, "video")
//            workManagerData.putString("image_uri", selectedMedia?.path)
//        } else {
            workManagerData.putString(UploadZapWorker.CONTENT_TYPE, "image")
            workManagerData.putString("image_uri", selectedMediaUri.toString())
//        }
        workManagerData.putString("club_id", AuthPrefsUtil.getPrimaryClubId())
        if (selectedZapId == null) {
            workManagerData.putString(UploadZapWorker.ARG_WORK_TYPE, "post_zap")
        } else {
            workManagerData.putString(UploadZapWorker.ARG_WORK_TYPE, POST_ZAP_BACK)
            workManagerData.putString(UploadZapWorker.PARENT_ZAP_ID, selectedZapId)
            selectedZapId = null
        }
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED).build()

        val workRequest = OneTimeWorkRequest.Builder(UploadZapWorker::class.java)
            .setInputData(workManagerData.build())
            .setConstraints(constraints)
            .addTag(WORKER_TAG)
            .build()

        workManager.getWorkInfoByIdLiveData(workRequest.id)
            .observe(this.viewLifecycleOwner) { workInfo ->
                Log.d(TAG, "uploadZap $workInfo ")
                if (workInfo?.state == WorkInfo.State.SUCCEEDED) {
                    val progress = workInfo.outputData
                    val value = progress.getInt(UploadZapWorker.ARG_PROGRESS, 0)
                    val postedZapID = progress.getString(UploadZapWorker.POSTED_ZAP_ID)
                    homeZapSharedViewModel.updateUploadState(UploadStatus(workInfo.state,value,postedZapID))
                    homeZapSharedViewModel.saveLastPostedZapId(postedZapID)
                    postedZapID?.let {
                        pollZapStatus(it)
                    }
                } else if (workInfo != null) {
                    val progress = workInfo.progress
                    val value = progress.getInt(UploadZapWorker.ARG_PROGRESS, 0)
                    val postedZapID = progress.getString(UploadZapWorker.POSTED_ZAP_ID)
                    val uri = progress.getString(UploadZapWorker.FILE_URI) ?: workInfo.outputData.getString(UploadZapWorker.FILE_URI)
                    homeZapSharedViewModel.updateUploadState(UploadStatus(workInfo.state,value,postedZapID,fileUri = uri))
                }
            }
        workManager.enqueue(workRequest)
    }

    private fun pollZapStatus(zapId: String) {
        homeZapSharedViewModel.getZapStatusForId(zapId)
    }

    open fun onZapUploaded(postedZap : ZapDetails) {
        //define in the respective class
    }

    companion object {
        const val TAG = "BaseZapFragment"
        const val WORKER_TAG = "UPLOAD_ZAP"
    }

}