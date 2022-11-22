package com.rooms.ui.zap

import android.app.Activity
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import androidx.work.*
import com.anggrayudi.storage.file.mimeType
import com.esafirm.imagepicker.model.Image
import com.example.turnip_media_creator.api.MediaCreatorAPI
import com.example.turnip_media_creator.data.CustomZapAsset
import com.example.turnip_media_creator.data.CustomZapAssetsResponse
import com.example.turnip_media_creator.view.AssetUtil.getAllOverlaysDownloaded
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.zap.home.HomeZapSharedViewModel
import com.rooms.ui.zap.worker.UploadZapWorker
import com.rooms.util.StorageUtils
import com.rooms.worker.ImageAssetDownloadWorker
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.Log

open class BaseZapFragment : BaseNavFragment() {

    val homeZapSharedViewModel: HomeZapSharedViewModel by viewModels(ownerProducer = {requireActivity()})
    var selectedMedia: Image? = null
    var selectedZapId: String? = null
    var forceRefresh: Boolean = false
    var isLoadingMoreZaps: Boolean = false
    var stickers: List<CustomZapAsset>? = null
    var overlays: List<CustomZapAsset>? = null
    var fetchedCustomAssets = false

    val intentLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val uri = result.data?.getStringExtra("uri")
                Log.d(TAG, "uri: $uri")
                uri?.let {
                    selectedMedia = Image(StorageUtils.getImageIdForPath(it), "zaps_file", it)
                    onImageSelected()
                }
            }
        }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (fetchedCustomAssets.not()) {
            homeZapSharedViewModel.getCustomStickers()
            homeZapSharedViewModel.getCustomOverlays()
            fetchedCustomAssets = true
        }
        wireObservers()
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
    }

    private fun downloadOverlaysIfNotAlready(overlayList: List<CustomZapAsset>) {
        val list = getAllOverlaysDownloaded()
        val fileNames: MutableList<String> = mutableListOf()
        list?.forEach {
            fileNames.add(it.name)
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
        TurnipPlatformApiImpl.getApp().getAPI(MediaCreatorAPI::class.java)
            ?.launchZapMediaCreator(
                intentLauncher,
                stickers ?: emptyList(),
                overlays ?: emptyList(),
                requireActivity()
            )
    }

    fun onImageSelected() {
        val file = StorageUtils.copyFileIntoFilesDir(requireContext(), selectedMedia?.uri!!)
        val mimeTypes = listOf(
            "video/mp4",
            "video/quicktime",
            "video/x-msvideo",
            "video/x-ms-wmv"
        )
        val workManager = WorkManager.getInstance(requireContext())

        val workManagerData: Data.Builder = Data.Builder()
        if (mimeTypes.contains(file?.mimeType)) {
            workManagerData.putString(UploadZapWorker.CONTENT_TYPE, "video")
            workManagerData.putString("image_uri", file?.path)

        } else {
            workManagerData.putString(UploadZapWorker.CONTENT_TYPE, "image")
            workManagerData.putString("image_uri", selectedMedia?.uri.toString())
        }
        workManagerData.putString("club_id", AuthPrefsUtil.getPrimaryClubId())
        if (selectedZapId == null) {
            workManagerData.putString(UploadZapWorker.ARG_WORK_TYPE, "post_zap")
        } else {
            workManagerData.putString(UploadZapWorker.ARG_WORK_TYPE, "post_zap_back")
            workManagerData.putString(UploadZapWorker.PARENT_ZAP_ID, selectedZapId)
            selectedZapId = null
        }

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED).build()

        val workRequest = OneTimeWorkRequest.Builder(UploadZapWorker::class.java)
            .setInputData(workManagerData.build())
            .setConstraints(constraints)
            .build()

        workManager.getWorkInfoByIdLiveData(workRequest.id)
            .observe(this.viewLifecycleOwner) { workInfo ->
                Log.d(TAG, "uploadZap $workInfo ")
                if (workInfo != null) {
                    val progress = workInfo.progress
                    val value = progress.getInt(UploadZapWorker.ARG_PROGRESS, 0)
                    val postedZapID = progress.getString(UploadZapWorker.POSTED_ZAP_ID)
                    Log.d("PostedZapDetails", "$value $postedZapID")
                    if (value == 100) {
                        homeZapSharedViewModel.saveLastPostedZapId(postedZapID)
                        onZapUploaded()
                    }
                }
            }
        workManager.enqueue(workRequest)
    }

    open fun onZapUploaded() {
        //define in the respective class
    }

    companion object {
        const val TAG = "BaseZapFragment"
    }

}