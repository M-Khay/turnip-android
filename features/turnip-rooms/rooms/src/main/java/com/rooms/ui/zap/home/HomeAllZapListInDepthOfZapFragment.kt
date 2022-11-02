package com.rooms.ui.zap.home

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.work.Data
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager
import com.anggrayudi.storage.file.mimeType
import com.esafirm.imagepicker.features.*
import com.esafirm.imagepicker.model.Image
import com.example.rooms_ui.R
import com.rooms.network.data.zap.AllZapInDepthOfZapResponse
import com.rooms.network.data.zap.ParentZapDetails
import com.rooms.network.data.zap.ZapDetails
import com.rooms.network.data.zap.ZapHeaderDetails
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.zap.worker.UploadZapWorker
import com.rooms.ui.zap.worker.UploadZapWorker.Companion.PARENT_ZAP_ID
import com.rooms.ui.zap.adapter.OnItemClickListener
import com.rooms.ui.zap.adapter.PreCachingLayoutManager
import com.rooms.ui.zap.adapter.ZapListAdapter
import com.rooms.ui.zap.adapter.ZapType
import com.rooms.util.StorageUtils
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.screenCapture.PermissionConfirmationDialog
import gg.turnip.streamer.utils.PermissionHelper
import kotlinx.android.synthetic.main.fragment_home_all_zap_list_in_depth_of_zap.*
import kotlinx.android.synthetic.main.fragment_home_all_zap_list_in_depth_of_zap.rvZaps

class HomeAllZapListInDepthOfZapFragment : BaseNavFragment() {

    private var imagePickerLauncher: ImagePickerLauncher? = null
    private var selectedMedia: Image? = null
    private var selectedZap: ZapDetails? = null

    private val allZapListInDepthOfZapViewModel: HomeAllZapInDepthOfZapViewModel by viewModels({ requireParentFragment() })
    private val arguments: HomeAllZapListInDepthOfZapFragmentArgs by navArgs()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        imagePickerLauncher = registerImagePicker {
            val firstImage = it.firstOrNull() ?: return@registerImagePicker
            selectedMedia = firstImage

            val file = StorageUtils.copyFileIntoFilesDir(requireContext(), selectedMedia?.uri!!)
            val mimeTypes = listOf(
                "video/mp4",
                "video/quicktime",
                "video/x-msvideo",
                "video/x-ms-wmv"
            )

            val workManager = WorkManager.getInstance(requireContext())
            val workManagerData: Data.Builder = Data.Builder()
            if(mimeTypes.contains(file?.mimeType)){
                workManagerData.putString(UploadZapWorker.CONTENT_TYPE, "video")
                workManagerData.putString("image_uri", file?.path)

            }else{
                workManagerData.putString(UploadZapWorker.CONTENT_TYPE, "image")
                workManagerData.putString("image_uri", selectedMedia?.uri.toString())
            }
            workManagerData.putString("club_id", arguments.clubId)
            workManagerData.putString(PARENT_ZAP_ID, selectedZap?._id)
            workManagerData.putString(UploadZapWorker.ARG_WORK_TYPE, "post_zap_back")
            val workRequest = OneTimeWorkRequest.Builder(UploadZapWorker::class.java)
                .setInputData(workManagerData.build())
                .build()

            workManager.getWorkInfoByIdLiveData(workRequest.id)
                .observe(this.viewLifecycleOwner) { workInfo ->
                    if (workInfo != null) {
                        val progress = workInfo.progress
//                        progress.
                        val value = progress.getInt(UploadZapWorker.ARG_PROGRESS, 0)
                        if (value == 100) {
                            findNavController().navigate(
                                HomeAllZapListInDepthOfZapFragmentDirections.actionHomeAllZapListInDepthOfZapFragmentToHomeAllZapBackListFragment(
                                    selectedZap?._id!!
                                )
                            )
                        }
                    }
                }
            workManager.enqueue(workRequest)
            return@registerImagePicker
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(
            R.layout.fragment_home_all_zap_list_in_depth_of_zap,
            container,
            false
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        allZapListInDepthOfZapViewModel.getAllZapInDepthOf(arguments.zapId)
        rvZaps.layoutManager =
            PreCachingLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        val adapter = ZapListAdapter()
        rvZaps.adapter = adapter
        adapter.setOnZapBackClickListener(zapBackClickListener)
        adapter.setViewZapBackClickListener(viewOriginalZapClickListener)
        adapter.setOnZapOptionsClickListener(viewZapOptionsClickListener)
        adapter.setOnZapDepthClickListener(viewZapDepthClickListener)
        wireObserver()
        wireListener()
    }

    private fun wireListener() {
        exit.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun wireObserver() {
        allZapListInDepthOfZapViewModel.zapDepthResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<AllZapInDepthOfZapResponse> -> {
//                    clubDetails?._id?.let {
                    val allZapBackList = mutableListOf<ZapDetails>()
                    if (it.data.data.zaps.zap != null) {
                    val zapBackDetails = it.data.data.zaps.zap
                        val originalZapDetails =
                            ParentZapDetails()
                        originalZapDetails._id = zapBackDetails?._id
                        originalZapDetails.deleted = zapBackDetails?.deleted
                        originalZapDetails.contentType = zapBackDetails?.contentType
                        originalZapDetails.profileId = zapBackDetails?.profileId
                        originalZapDetails.fileUrl = zapBackDetails?.fileUrl
                        originalZapDetails.fileThumbnailUrl = zapBackDetails?.fileThumbnailUrl
                        originalZapDetails.type = ZapType.ORIGINAL.type
                        originalZapDetails.userProfilePic = zapBackDetails?.userProfilePic
                        originalZapDetails.userUsername = zapBackDetails?.userUsername
                        originalZapDetails.userId = zapBackDetails?.userId
                        originalZapDetails.timestamp = zapBackDetails?.timestamp
                        allZapBackList.add(originalZapDetails)
                    }

                    val zapHeaderDetails = ZapHeaderDetails()
                    zapHeaderDetails.headerTitle =  "showing zap tree"
                    zapHeaderDetails.type = ZapType.HEADER.type
                    allZapBackList.add(zapHeaderDetails)

                    if (it.data.data.zaps.parents.isNullOrEmpty().not()) {
                        it.data.data.zaps.parents?.forEach {
                            val originalZapDetails =
                                ParentZapDetails()
                            originalZapDetails._id = it._id
                            originalZapDetails.deleted = it.deleted
                            originalZapDetails.contentType = it.contentType
                            originalZapDetails.profileId = it.profileId
                            originalZapDetails.fileUrl = it.fileUrl
                            originalZapDetails.fileThumbnailUrl = it.fileThumbnailUrl
                            originalZapDetails.type = ZapType.ORIGINAL.type
                            originalZapDetails.userProfilePic = it.userProfilePic
                            originalZapDetails.userUsername = it.userUsername
                            originalZapDetails.userId = it.userId
                            originalZapDetails.timestamp = it.timestamp
                            allZapBackList.add(originalZapDetails)
                        }
                    }
                    (rvZaps.adapter as ZapListAdapter).setFreshZapList(allZapBackList)
                    rvZaps.smoothScrollBy(0,1)
                }
            }
        }
    }



    override fun onPause() {
        super.onPause()
        rvZaps.resetVideoPlayer()
        rvZaps.pauseAllVideoPlayer()
    }


    override fun onDestroy() {
        super.onDestroy()
        rvZaps?.releasePlayer()
    }
    val zapBackClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
            // get upload Urls
            // after getting uploadUrls upload Images on them
            // after that create PostZapBackRequest and call method in view model.

//            val userUpdatedZap = ZapBackDetails()
//            userUpdatedZap.parentZapId = data
//            userUpdatedZap.clubId = data.clubId
//            userUpdatedZap.type = ZapType.ZAPBACK.type
//            userUpdatedZap.userUsername = Prefs.getString(USER_NAME)
//            userUpdatedZap.userId = Prefs.getString(USER_ID)
//            (rvZaps.adapter as ZapListAdapter).addNewZap(userUpdatedZap)
//            rvZaps.scrollToPosition(0)

//            selectedZapId = data._id
            selectedZap = data
            openImagePicerView()
        }

    }


    private val viewZapDepthClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
            findNavController().navigate(
                HomeAllZapListInDepthOfZapFragmentDirections.actionHomeAllZapListInDepthOfZapFragmentSelf(
                    data._id,
                    AuthPrefsUtil.getPrimaryClubId()
                )
            )
        }
    }


    private fun openImagePicerView() {
        if (PermissionHelper.shouldAskPermission() && !PermissionHelper.hasPermissionsGranted(
                requireContext(),
                listOf(
                    Manifest.permission.READ_EXTERNAL_STORAGE,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                )
            )
        ) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                PermissionHelper.requestPermissions(
                    requireParentFragment().requireParentFragment(),
                    listOf(Manifest.permission.WRITE_EXTERNAL_STORAGE),
                    PermissionHelper.REQUEST_CODE_PERMISSION_READ_EXTERNAL_STORAGE
                ) {
                    PermissionConfirmationDialog.getInstance(
                        "Require Read External Storage permission to let you select thumbnail image from your phone",
                        it
                    ).show(
                        requireParentFragment().requireParentFragment().childFragmentManager,
                        "Permission Dialog"
                    )
                }
            }
        } else {
            imagePickerLauncher?.launch(
                ImagePickerConfig {
                    theme = R.style.ImageSelectorTheme
                    mode = ImagePickerMode.SINGLE
                    returnMode =
                        ReturnMode.NONE // set whether pick action or camera action should return immediate result or not. Only works in single mode for image picker
                    isFolderMode = true // set folder mode (false by default)
                    folderTitle = "Folder" // folder selection title
                    imageTitle = "Tap to select" // image selection title
                    doneButtonText = "DONE"
                    isShowCamera = false
                    isIncludeVideo = true
                    isIncludeAnimation = true

                    // done button text
                }
            )
        }
    }


    val viewOriginalZapClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
            findNavController().navigate(
                HomeAllZapListInDepthOfZapFragmentDirections.actionHomeAllZapListInDepthOfZapFragmentToHomeAllZapBackListFragment(
                    data._id
                )
            )

        }

    }
    private val viewZapOptionsClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
//            allZapBackListViewModel.deleteZap(data._id)
        }
    }


    companion object {
        @JvmStatic
        fun newInstance() =
            HomeAllZapListInDepthOfZapFragment()
    }
}