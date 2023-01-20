package com.rooms.ui.zap

import android.Manifest
import android.app.Activity
import android.os.Build
import android.os.Bundle
import android.view.View
import android.net.Uri
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.work.*
import com.example.turnip_media_creator.api.MediaCreatorAPI
import com.example.turnip_media_creator.data.CustomZapAsset
import com.example.turnip_media_creator.data.CustomZapAssetsResponse
import com.example.turnip_media_creator.view.AssetUtil.getAllOverlaysDownloaded
import com.example.turnip_media_creator.view.AssetUtil.getAllReactsDownloaded
import com.rooms.database.TurnipRoomDatabaseClient
import com.rooms.database.zapReaction.ZapReactionItem
import com.rooms.network.data.zap.ZapDetails
import com.rooms.network.data.zap.reaction.CustomZapReactionsResponse
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.zap.home.HomeZapSharedViewModel
import com.rooms.worker.ImageAssetDownloadWorker
import com.rooms.worker.ZapReactionDownloadWorker
import gg.turnip.analytics.MixpanelLogger
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.screenCapture.PermissionConfirmationDialog
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.PermissionHelper
import kotlinx.coroutines.launch

open class BaseZapFragment : BaseNavFragment() {

    val homeZapSharedViewModel: HomeZapSharedViewModel by viewModels(ownerProducer = {requireActivity()})
//  var selectedMedia: Image? = null
    var forceRefresh: Boolean = false
    var isLoadingMoreZaps: Boolean = false
    var stickers: List<CustomZapAsset>? = null
    var overlays: List<CustomZapAsset>? = null
    var selectedZapId: String? = null

    val intentLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            when(result.resultCode) {
               Activity.RESULT_OK-> {
                   val uri = result.data?.getParcelableExtra<Uri>("uri")
                   Log.d(TAG, "uri: $uri")
                   uri?.let {
                       homeZapSharedViewModel.startZapUploadJob(uri,this.viewLifecycleOwner,selectedZapId)
                       logZapCreationCompleted()
                       selectedZapId = null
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
        fetchStickersOverlays()
        val reacts = getAllReactsDownloaded()
        Log.d(TAG, "onStart: $reacts")
    }

     fun fetchStickersOverlays() {
         Log.d(TAG, "fetchStickersOverlays: 1 ")
        if (homeZapSharedViewModel.fetchedCustomAssets.not() && AuthPrefsUtil.isUserTokenPresent()) {
            Log.d(TAG, "fetchStickersOverlays: 2 ")
            homeZapSharedViewModel.getCustomStickers()
            homeZapSharedViewModel.getCustomOverlays()
            homeZapSharedViewModel.getCustomReactions()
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

        homeZapSharedViewModel.customReactions.observe(viewLifecycleOwner) {
            when (it) {
                is Success<CustomZapReactionsResponse> -> {
                    val reactions = mutableListOf<ZapReactionItem>()
                    it.data.data.reactions.forEach { reactionData ->
                        reactions.add(reactionData.toZapReactionItem())
                    }
                    onZapReactionsFetched(reactions)
                }
            }
        }
    }

    private fun onZapReactionsFetched(reactions: MutableList<ZapReactionItem>) {

        lifecycleScope.launch {
            val savedReactions = TurnipRoomDatabaseClient.instance.zapReactionsDao().getAll()
            val toDownloadReactions : MutableList<ZapReactionItem> = mutableListOf()

            reactions.forEach { reaction ->
                val savedReactionData = savedReactions.firstOrNull { reaction.id == it.id}
                if (savedReactionData == null || !savedReactionData.downloaded) {
                    toDownloadReactions.add(reaction)
                }
            }
            TurnipRoomDatabaseClient.instance.zapReactionsDao().saveReactionsItems(toDownloadReactions)

            toDownloadReactions.forEach {
                val workManager = WorkManager.getInstance(requireContext())
                val workManagerData: Data.Builder = Data.Builder()
                workManagerData.putString("id", it.id)
                workManagerData.putString("url", it.url)
                workManagerData.putString("tag", it.tag)
                val workRequest = OneTimeWorkRequest.Builder(ZapReactionDownloadWorker::class.java)
                    .setInputData(workManagerData.build())
                    .build()
                workManager.enqueue(workRequest)
                Log.d("ZapReactionWorker", "enqueued: ${it.url}")
            }
            reloadFeedOnReaction(reactions)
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
            logAddZapClick()
            TurnipPlatformApiImpl.getApp().getAPI(MediaCreatorAPI::class.java)
                ?.launchZapMediaCreator(
                    intentLauncher,
                    stickers ?: emptyList(),
                    overlays ?: emptyList(),
                    requireActivity()
                )
        }
    }

    var zapCreationStartTime : Long?= null
    private fun logAddZapClick() {
        zapCreationStartTime = System.currentTimeMillis()
    }

    private fun logZapCreationCompleted() {
        selectedZapId?.let {
            ZapEventTrackerHelper(requireContext()).trackClickPostZap(it,zapCreationStartTime)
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

    open fun onZapUploaded(postedZap : ZapDetails) {
        //define in the respective class
    }

    open fun reloadFeedOnReaction(reactions: MutableList<ZapReactionItem>) {
        Log.d(TAG, "reloadFeedOnReaction: ")
    }

    companion object {
        const val TAG = "BaseZapFragment"
        const val WORKER_TAG = "UPLOAD_ZAP"
    }

}