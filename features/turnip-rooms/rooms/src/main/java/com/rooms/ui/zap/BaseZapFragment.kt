package com.rooms.ui.zap

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.os.bundleOf
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.work.Data
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager
import com.example.rooms_ui.R
import com.example.turnip_media_creator.api.MediaCreatorAPI
import com.example.turnip_media_creator.data.AICoverZapInfo
import com.example.turnip_media_creator.data.CustomZapAsset
import com.example.turnip_media_creator.data.CustomZapAssetsResponse
import com.example.turnip_media_creator.data.OverlayCategory
import com.example.turnip_media_creator.data.ZapImageInfo
import com.example.turnip_media_creator.view.AssetUtil.getAllOverlaysDownloaded
import com.example.turnip_media_creator.view.activity.MediaCreatorActivity.Companion.AI_COVER_INFO
import com.example.turnip_media_creator.view.activity.MediaCreatorActivity.Companion.META_INFO
import com.example.turnip_media_creator.view.fragment.CategoryListForCoverClassFragment
import com.example.turnip_media_creator.view.fragment.CoverListForCategoryFragment
import com.example.turnip_media_creator.view.fragment.CreatingFantasyDialogFragment
import com.google.gson.Gson
import com.rooms.database.TurnipRoomDatabaseClient
import com.rooms.database.zapReaction.ZapReactionItem
import com.rooms.network.data.zap.BannerCard
import com.rooms.network.data.zap.BaseZapDetails
import com.rooms.network.data.zap.ZapDetails
import com.rooms.network.data.zap.invite.ShareLinkBottomSheetData
import com.rooms.network.data.zap.invite.SharedZapMetaData
import com.rooms.network.data.zap.reaction.CustomZapReactionsResponse
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.main.RoomSharedViewModel
import com.rooms.ui.navcontainer.ZapContainerFragment
import com.rooms.ui.zap.adapter.OnZapCTAActionClickListener
import com.rooms.ui.zap.data.AppDeepLinks
import com.rooms.ui.zap.home.HomeAllZapListFragmentDirections
import com.rooms.ui.zap.home.HomeZapSharedViewModel
import com.rooms.ui.zap.share.ShareLinkBottomSheet
import com.rooms.util.RoomRemoteConfigHelper
import com.rooms.util.ZAP_CREATION_DEFAULT_FLOW
import com.rooms.worker.ImageAssetDownloadWorker
import com.rooms.worker.ZapReactionDownloadWorker
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.platform.TurnipActivity
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.screenCapture.PermissionConfirmationDialog
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.PermissionHelper
import kotlinx.coroutines.launch
import java.io.File

open class BaseZapFragment(contentLayoutId: Int) : BaseNavFragment(contentLayoutId) {

    val homeZapSharedViewModel: HomeZapSharedViewModel by activityViewModels()

    val roomSharedViewModel: RoomSharedViewModel by viewModels(ownerProducer = { requireActivity() })

    //  var selectedMedia: Image? = null
    var forceRefresh: Boolean = false
    var isLoadingMoreZaps: Boolean = false
    var stickers: List<CustomZapAsset>? = null
    var overlays: List<CustomZapAsset>? = null
    var overlayCategories: List<OverlayCategory>? = null
    var selectedZapId: String? = null
    var selectedAiCoverId: String? = null


    private val intentLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            when (result.resultCode) {
                Activity.RESULT_OK -> {
                    val imageMetaInfo = result?.data?.getParcelableExtra(META_INFO) as ZapImageInfo?
                    imageMetaInfo?.let {
                        homeZapSharedViewModel.startZapUploadJob(selectedZapId, imageMetaInfo)
                        logZapCreationCompleted(
                            selectedZapId,
                            it.coverId,
                            it.coverType,
                            it.attributes,
                            imageMetaInfo.sourceCtaSubType
                        )
                        selectedZapId = null
                        return@registerForActivityResult
                    }
                    val imageAIInfo = result?.data?.getSerializableExtra(AI_COVER_INFO) as String?
                    val imageInfo = Gson().fromJson(imageAIInfo, AICoverZapInfo::class.java)
                    imageInfo?.let {
                        homeZapSharedViewModel.startAiCoverUpload(imageAIInfo!!, selectedZapId)
                        CreatingFantasyDialogFragment(it.selectedFacePairs, it.url).show(
                            requireActivity().supportFragmentManager,
                            "CreatingFantasyDialogFragment"
                        )
                    }
                }
                Activity.RESULT_CANCELED -> {
                    selectedZapId = null
                }
            }
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        wireObservers()
    }

    override fun onStart() {
        super.onStart()
        fetchStickersOverlays()
    }

    fun fetchStickersOverlays() {
        if (homeZapSharedViewModel.fetchedCustomAssets.not() && AuthPrefsUtil.isUserTokenPresent()) {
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
                    overlayCategories = it.data.data.categories
                    overlays?.let {
                        downloadOverlaysIfNotAlready(it, requireContext())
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

                else -> {}
            }
        }
    }

    private fun onZapReactionsFetched(reactions: MutableList<ZapReactionItem>) {

        lifecycleScope.launch {
            val savedReactions = TurnipRoomDatabaseClient.instance.zapReactionsDao().getAll()
            val toDownloadReactions: MutableList<ZapReactionItem> = mutableListOf()

            reactions.forEach { reaction ->
                val savedReactionData = savedReactions.firstOrNull { reaction.id == it.id }
                if (savedReactionData == null || !savedReactionData.downloaded) {
                    toDownloadReactions.add(reaction)
                }
            }
            TurnipRoomDatabaseClient.instance.zapReactionsDao()
                .saveReactionsItems(toDownloadReactions)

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
            if (toDownloadReactions.size > 0) {
                reloadFeedOnReaction(reactions)
            }
        }

    }

    private fun downloadOverlaysIfNotAlready(overlayList: List<CustomZapAsset>, context: Context) {
        val list = getAllOverlaysDownloaded(context)
        val fileNames: MutableList<String> = mutableListOf()
        list?.forEach {
            fileNames.add(it.name.split(".")[0])
        }
        overlayList.forEach {
            if (fileNames.contains(it.tag).not() && it.textCover==true) {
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

    data class ZappingBackUserInfo(val name: String?, val profilePic: String?)

    var launchMediaParams: Pair<ZappingBackUserInfo?, Array<String>?>? = null

    fun launchZapMediaCreator(
        userZapping: String?,
        zappingUserImage: String?,
        allowedZapBackCoverTypes: Array<String>? = null,
        subType: String? = null,
        sourceZapId: String? = null,
        allowedModules: Array<String>? = null,
        defaultTab: String? = null,
        additionalParams: String? = null
    ) {
        val zapBackUSerInfo = ZappingBackUserInfo(userZapping, zappingUserImage)
        launchMediaParams = Pair(zapBackUSerInfo, allowedZapBackCoverTypes)
        launchMediaParams = null
        if (isAdded) {
            logAddZapClick()
            TurnipPlatformApiImpl.getApp().getAPI(MediaCreatorAPI::class.java)
                ?.launchZapMediaCreator(
                    intentLauncher,
                    stickers ?: emptyList(),
                    overlays ?: emptyList(),
                    requireActivity(),
                    userZapping,
                    zappingUserImage,
                    allowedZapBackCoverTypes,
                    subType,
                    sourceZapId,
                    allowedModules,
                    overlayCategories,
                    defaultTab = defaultTab ?: RoomRemoteConfigHelper.getString(
                        ZAP_CREATION_DEFAULT_FLOW
                    ) ?: "covers",
                    additionalParams = additionalParams
                )
        }
    }

    private fun launchAICoverCreator(coverId: String) {
        if (isAdded) {
          /*  overlays?.firstOrNull { it._id == coverId }?.let { customAsset ->
                getAllOverlaysDownloaded(requireContext())?.firstOrNull {
                    it.path.contains(customAsset.tag)
                }?.let { file ->
                    val asset: Pair<CustomZapAsset, File> = Pair(customAsset, file)
                    TurnipPlatformApiImpl.getApp().getAPI(MediaCreatorAPI::class.java)
                        ?.launchAICoverCreator(
                            intentLauncher,
                            requireActivity(),
                            asset
                        )
                }
            }*/

            TurnipPlatformApiImpl.getApp().getAPI(MediaCreatorAPI::class.java)
                ?.launchAICoverCreator(
                    intentLauncher,
                    requireActivity(),
                    coverId,
                    null
                )
        }
    }

    var zapCreationStartTime: Long? = null
    private fun logAddZapClick() {
        zapCreationStartTime = System.currentTimeMillis()
    }

    private fun logZapCreationCompleted(
        selectedZapId: String?,
        coverId: String?,
        coverType: String?,
        attributes: String?,
        sourceCtaSubType: String?
    ) {
        ZapEventTrackerHelper(requireContext()).trackClickPostZap(
            zapCreationStartTime,
            selectedZapId,
            coverId,
            coverType,
            attributes,
            sourceCtaSubType
        )
    }

    private fun isMediaPermissionGranted(): Boolean {
        if (PermissionHelper.hasPermissionsGranted(
                requireContext(),
                getPermissionsNeededForCreate()
            )
        ) {
            return true
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PermissionHelper.requestPermissions(
                this,
                getPermissionsNeededForCreate(),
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

    private fun getPermissionsNeededForCreate() =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            listOf(Manifest.permission.CAMERA, Manifest.permission.READ_MEDIA_IMAGES) else listOf(
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.CAMERA
        )

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        var launchMediaCreator = true
        grantResults.forEach {
            if (it != 0) {
                launchMediaCreator = false
            }
        }
        if (launchMediaCreator && launchMediaParams != null) {
            launchZapMediaCreator(
                launchMediaParams!!.first?.name,
                launchMediaParams!!.first?.profilePic,
                launchMediaParams!!.second,
                null,
                null
            )
        }
    }

    open fun onZapUploaded(postedZap: ZapDetails) {
        //define in the respective class
    }

    open fun reloadFeedOnReaction(reactions: MutableList<ZapReactionItem>) {
        Log.d(TAG, "reloadFeedOnReaction: ")
    }


    val zapCTAActionClickListener = object : OnZapCTAActionClickListener {
        override fun openZapCreation(data: ZapDetails, pageType: String) {
            data.ctaDetails?.let {
                selectedZapId = it.zapBackParentId
                if (it.deepLink.isNullOrEmpty()) {
                    launchZapMediaCreator(
                        data.userUsername,
                        data.userProfilePic,
                        it.allowedZapBackCoverTypes,
                        it.subType,
                        it.sourceZapId,
                        it.allowedModules
                    )
                } else {
                    openAnyDeepLink(it.deepLink)
                }
                logZapCtaClick(data, pageType)
            }
        }

        override fun openDeeplink(data: ZapDetails, pageType: String) {
            if (data.ctaDetails?.deepLink.isNullOrEmpty()) {
                data.ctaDetails?.link?.let {
                    if (it.contains("turnipgg://profile/")) {
                        val profile = it.split("/")
                        findNavController().navigate(
                            R.id.clubDetailsFragment,
                            bundleOf(
                                "clubId" to profile.last(),
                                "referrerPageType" to pageType,
                                "referrerZapId" to data._id
                            )
                        )
                    } else if (it.contains("turnipgg://zaps/")) {
                        val zapId = it.split("/")
                        findNavController().navigate(
                            HomeAllZapListFragmentDirections
                                .actionHomeAllZapListFragmentToHomeAllZapBackListFragment(zapId.last())
                        )
                    } else if (it.contains("turnipgg://notifications")) {
                        (requireActivity() as TurnipActivity).switchBottomNaviationTab(2)
                    } else if (it.contains("turnipgg://search")) {
                        findNavController().navigate(R.id.profileSearchFragment)
                    }
                }
            } else {
                openAnyDeepLink(data.ctaDetails!!.deepLink!!, data, pageType)
            }


            logZapCtaClick(data, pageType)
        }

        override fun openOpenStaticLinks(
            data: BannerCard,
            feedType: String,
            feedPosition: Int,
            widgetPosition: Int,
            size: Int,
            widgetName: String
        ) {
            ZapEventTrackerHelper(requireContext()).trackZapFeedWidgetClick(
                "banner",
                feedType,
                feedPosition,
                widgetPosition,
                size,
                widgetName
            )
            openAnyDeepLink(data.deepLink)
        }

    }

    fun openAnyDeepLink(deeplink: String, data: ZapDetails? = null, pageType: String? = null) {
        if (deeplink == AppDeepLinks.OPEN_CREATE_ZAP.basePath) {
            launchZapMediaCreator(
                null,
                null,
                null,
                null,
                null,
                null
            )
        } else if (deeplink.contains(AppDeepLinks.OPEN_AI_ZAP.basePath)) {
            val coverId = deeplink.split("/").last()
            launchAICoverCreator(coverId)
            // download and send custom zap asset.

        } else if (deeplink.contains(AppDeepLinks.OPEN_CREATE_ZAP.basePath)) {
            val additionalParam = deeplink.split("?").last()

            if (additionalParam.contains("aiCover")) {
                additionalParam.split("&").forEach {
                    val keyValuePair = it.split("=")
                    keyValuePair.forEachIndexed {index, keyParam ->
                        if (keyParam.toString() == "coverId") {
                            selectedAiCoverId = keyValuePair[1].toString()
                            launchAICoverCreator(selectedAiCoverId?:"")
                            return
                        }
                    }
                }
            }

            if (additionalParam.contains("parentId")) {
                additionalParam.split("&").forEach {
                    it.split("=").forEach { keyParam ->
                        if (keyParam.first().toString() == "parentId") {
                            selectedZapId = keyParam.last().toString()
                        }
                    }
                }
            }
            launchZapMediaCreator(
                null,
                null,
                null,
                null,
                null,
                null,
                additionalParams = additionalParam
            )
        } else if (data?.ctaDetails?.deepLink?.contains(AppDeepLinks.OPEN_SHARED_ZAP_BOTTOMSHEET.basePath) == true) {
            val shareLinkBottomSheet = ShareLinkBottomSheetData(
                data.shareHeader,
                data.shareSubHeader,
                data.shareText,
                data.shareUrl,
                data.baseGradientColor,
                data.dominantDarkColor,
                BaseZapDetails.ZapCategory.getZapShareTypeValue(data.category),
                data.baseCaption,
                data.footerCaption,
                analytics = Gson().toJson(data.analytics)
            )
            val top2ReactionsList = mutableListOf<String?>()
            data.reactions?.topReactions?.forEachIndexed { index, reactionUrl ->
                if (index < 2) {
                    top2ReactionsList.add(reactionUrl.reactionUrl)
                }
            }
            val sharedZapMetaData = SharedZapMetaData(
                data.userUsername,
                data.userProfilePic,
                data.subText,
                data.zapBackCount,
                top2ReactionsList
            )
            ShareLinkBottomSheet.newInstance(
                data.fileUrl,
                shareLinkBottomSheet,
                sharedZapMetaData,
                ZapContainerFragment.Companion.ZapFeedType.getZapFeedTypeForString(pageType ?: ""),
                data._id
            ).show(childFragmentManager, tag)
        } else if (deeplink.contains(AppDeepLinks.OPEN_ZAP.basePath)) {
            val zapId = deeplink.split("/")
            findNavController().navigate(
                HomeAllZapListFragmentDirections.actionHomeAllZapListFragmentToHomeAllZapBackListFragment(
                    zapId.last()
                )
            )
            return
        } else if (deeplink.contains(AppDeepLinks.OPEN_PROFILE.basePath) && deeplink != AppDeepLinks.OPEN_EDIT_PROFILE_SCREEN.basePath) {
            val profile = deeplink.split("/")
            findNavController().navigate(
                R.id.clubDetailsFragment,
                bundleOf(
                    "clubId" to profile.last(),
                    "referrerPageType" to "null",
                    "referrerZapId" to "null"
                )
            )
            return
        } else if (deeplink.contains(AppDeepLinks.OPEN_ROOM.basePath)) {
            return
        } else if (deeplink.contains(AppDeepLinks.OPEN_SEARCH.basePath)) {
            val searchTerm = deeplink.split("=")
            if (searchTerm.isEmpty()) {
                findNavController().navigate(R.id.profileSearchFragment)
            } else {
                //todo add args for search term
                findNavController().navigate(R.id.profileSearchFragment)
            }
            return
        } else if (deeplink.contains(AppDeepLinks.OPEN_TAG_FEED.basePath)) {
            val feedTagId = deeplink.split("/")
            findNavController().navigate(
                R.id.collegePageFragment,
                bundleOf("feedTagId" to feedTagId.last())
            )
        } else if (deeplink.contains(AppDeepLinks.OPEN_SHARED_ZAP_DETAILS.basePath)) {
            val zapId = deeplink.split("/")
            findNavController().navigate(
                R.id.homeAllZapBackListFragment,
                bundleOf("zapId" to zapId.last())
            )
        }

        when (deeplink) {
            AppDeepLinks.OPEN_IN_APP.basePath -> {
                fireIntentForDeeplink(AppDeepLinks.OPEN_IN_APP.basePath)
            }
            AppDeepLinks.OPEN_FOLLOWING.basePath, AppDeepLinks.OPEN_FOLLOWERS_LIST.basePath -> {

            }
            AppDeepLinks.OPEN_EDIT_PROFILE_SCREEN.basePath -> {
                findNavController().navigate(R.id.clubSettingsFragment)
            }
            AppDeepLinks.OPEN_EXPLORE_FEED.basePath -> {
                fireIntentForDeeplink(AppDeepLinks.OPEN_EXPLORE_FEED.basePath)
            }
            AppDeepLinks.OPEN_FOLLOW_RECOMMENDATIONS.basePath -> {
                findNavController().navigate(
                    R.id.allRecommendedProfileFragment,
                    bundleOf("widget_feed_rank" to "0")
                )
            }
            AppDeepLinks.OPEN_FRIENDS_FEED.basePath -> {
                fireIntentForDeeplink(AppDeepLinks.OPEN_FRIENDS_FEED.basePath)
            }
            AppDeepLinks.OPEN_INVITE_PAGE.basePath -> {
                findNavController().navigate(R.id.inviteContactsFragment)
            }
            AppDeepLinks.OPEN_REQUEST_PAGE.basePath -> {
                findNavController().navigate(R.id.followRequestFragment)
            }

        }

    }

    private fun fireIntentForDeeplink(deepLink: String) {
        val intent =
            Intent(requireContext(), Class.forName("gg.turnip.android.ui.home.HomeActivity"))
        intent.putExtra(Constants.ACTION, deepLink)
        startActivity(intent)
    }


    private fun logZapCtaClick(details: ZapDetails, pageType: String) {
        ZapEventTrackerHelper(requireContext()).trackZapCTAClick(details, pageType)
    }

    companion object {
        const val TAG = "BaseZapFragment"
        const val WORKER_TAG = "UPLOAD_ZAP"
        const val WORKER_TAG_AI_COVER = "UPLOAD_AI_COVER"
    }
}

