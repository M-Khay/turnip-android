package com.rooms.ui.home

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.util.Log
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
import com.rooms.network.data.zap.AllReactionsOnZapResponse
import com.rooms.network.data.zap.AllZapBackListResponse
import com.rooms.network.data.zap.UsersZapReaction
import com.rooms.network.data.zap2.reaction.ZapReactionResponse
import com.rooms.network.data.zap2.ParentZapDetails
import com.rooms.network.data.zap2.ZapBackDetails
import com.rooms.network.data.zap2.ZapDetails
import com.rooms.network.data.zap2.ZapHeaderDetails
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.zap.worker.UploadZapWorker
import com.rooms.ui.zap.worker.UploadZapWorker.Companion.PARENT_ZAP_ID
import com.rooms.ui.zap.adapter.OnItemClickListener
import com.rooms.ui.zap.adapter.OnZapReactionClickListener
import com.rooms.ui.zap.adapter.ZapListAdapter
import com.rooms.ui.zap.reactions.ViewAllZapReactionAdapter
import com.rooms.ui.zap.reactions.ViewAllZapReactionsBottomsheet
import com.rooms.ui.zap.viewHolder.ZapType
import com.rooms.ui.zap.zapBack.AllZapBackListViewModel
import com.rooms.util.StorageUtils
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.screenCapture.PermissionConfirmationDialog
import gg.turnip.streamer.utils.PermissionHelper
import kotlinx.android.synthetic.main.fragment_all_zap_back_list.*
import kotlinx.android.synthetic.main.fragment_all_zap_back_list.rvZaps
import okhttp3.ResponseBody

class HomeAllZapBackListFragment : BaseNavFragment() {

    private var selectedZapId: String? = null
    val allZapBackListViewModel: AllZapBackListViewModel by viewModels()
    val homeZapSharedViewModel: HomeZapSharedViewModel by viewModels()

    val arguments: HomeAllZapBackListFragmentArgs by navArgs()

    private var imagePickerLauncher: ImagePickerLauncher? = null
    private var selectedMedia: Image? = null
    private var selectedZap: ZapDetails? = null

    private var forceRefresh : Boolean = false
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
            if (mimeTypes.contains(file?.mimeType)) {
                workManagerData.putString(UploadZapWorker.CONTENT_TYPE, "video")
                workManagerData.putString("image_uri", file?.path)

            } else {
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
                                HomeAllZapBackListFragmentDirections.actionHomeAllZapBackListFragmentSelf3(
                                    selectedZap?._id!!, selectedZap?.clubId!!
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
        return inflater.inflate(R.layout.fragment_home_all_zap_back_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        rvZaps.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        val adapter = ZapListAdapter()
        rvZaps.adapter = adapter
        adapter.setOnZapBackClickListener(zapBackClickListener)
        adapter.setViewZapBackClickListener(viewOriginalZapClickListener)
        adapter.setOnZapOptionsClickListener(viewZapOptionsClickListener)
        adapter.setOnZapDepthClickListener(viewZapDepthClickListener)
        adapter.setOnZapReactionClickListener(zapReactionClickListener)
        adapter?.setOnZapReactionCountzClickListener(zapReactionCountClickListener)

        wireObserver()
        wireClickListener()
        val zapBackId = arguments.zapId
        allZapBackListViewModel.getAllZapBackForZap(zapBackId)
    }

    private fun wireClickListener() {
        exit.setOnClickListener {
            while (findNavController().currentDestination?.id != R.id.homeAllZapListFragment)
                findNavController().popBackStack()
        }
    }

    private fun wireObserver() {
        allZapBackListViewModel.allZapBackList.observe(viewLifecycleOwner) {
            when (it) {
                is Success<AllZapBackListResponse> -> {
                    val allZapBackList = mutableListOf<ZapDetails>()
                    Log.d("Zapss", it.data.data.toString())
                    if (it.data.data.zaps.parentZap is ParentZapDetails) {
                        allZapBackList.add(it.data.data.zaps.parentZap)
                    } else {
                        val zapBackDetails = it.data.data.zaps.parentZap as ZapBackDetails
                        val grandParentZap = zapBackDetails.parentZapDetails
                        grandParentZap.type = ZapType.GRAND_PARENT.type
                        allZapBackList.add(grandParentZap)
                        val originalZapDetails =
                            ParentZapDetails()
                        originalZapDetails._id = zapBackDetails._id
                        originalZapDetails.deleted = zapBackDetails.deleted
                        originalZapDetails.contentType = zapBackDetails.contentType
                        originalZapDetails.clubId = zapBackDetails.clubId
                        originalZapDetails.fileUrl = zapBackDetails.fileUrl
                        originalZapDetails.fileThumbnailUrl = zapBackDetails.fileThumbnailUrl
                        originalZapDetails.type = ZapType.ORIGINAL.type
                        originalZapDetails.userProfilePic = zapBackDetails.userProfilePic
                        originalZapDetails.userUsername = zapBackDetails.userUsername
                        originalZapDetails.userId = zapBackDetails.userId
                        originalZapDetails.timestamp = zapBackDetails.timestamp
                        originalZapDetails.reactions = zapBackDetails.reactions
                        allZapBackList.add(originalZapDetails)
                    }
                    val zapHeaderDetails = ZapHeaderDetails()
                    zapHeaderDetails.headerTitle = "Showing All ${it.data.data.zaps.zaps.size} Zaps"
                    zapHeaderDetails.type = ZapType.HEADER.type
                    allZapBackList.add(zapHeaderDetails)
                    it.data.data.zaps.zaps.forEach {
                        val originalZapDetails =
                            ParentZapDetails()
                        originalZapDetails._id = it._id
                        originalZapDetails.deleted = it.deleted
                        originalZapDetails.contentType = it.contentType
                        originalZapDetails.clubId = it.clubId
                        originalZapDetails.fileUrl = it.fileUrl
                        originalZapDetails.fileThumbnailUrl = it.fileThumbnailUrl
                        originalZapDetails.type = ZapType.ORIGINAL.type
                        originalZapDetails.userProfilePic = it.userProfilePic
                        originalZapDetails.userUsername = it.userUsername
                        originalZapDetails.userId = it.userId
                        originalZapDetails.timestamp = it.timestamp
                        originalZapDetails.reactions = it.reactions
                        allZapBackList.add(originalZapDetails)
                    }
                    (rvZaps.adapter as ZapListAdapter).setZapList(allZapBackList,forceRefresh)
                    forceRefresh = false
                    rvZaps.smoothScrollBy(0, 5)
                }
            }
        }
        allZapBackListViewModel.deleteZapResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<ResponseBody> -> {
                    forceRefresh = true
                    allZapBackListViewModel.getAllZapBackForZap(arguments.zapId)
                }
            }
        }
        homeZapSharedViewModel.zapReactionResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<ZapReactionResponse> -> {
                    (rvZaps.adapter as ZapListAdapter).updateZap(it.data.data)
                }
            }
        }

        homeZapSharedViewModel.allReactionsOnZapResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<AllReactionsOnZapResponse> -> {
                    gg.turnip.streamer.utils.Log.d("AlReactionsResponse",it.data.data.toString())
                    val allUserReactions = ArrayList(it.data.data)
                    ViewAllZapReactionsBottomsheet.newInstance(selectedZapId,allUserReactions, object :
                        ViewAllZapReactionAdapter.ItemClickListener {
                        override fun removeReactionClicked(
                            zapId:String?,
                            usersZapReaction: UsersZapReaction
                        ) {
                            zapId?.let {
                                homeZapSharedViewModel.deleteZapReaction(zapId)
                            }
                        }
                    }).show(childFragmentManager, tag)
                }
            }
        }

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
                    isIncludeVideo = false
                    isIncludeAnimation = true
                    // done button text
                }
            )
        }
    }


    val viewOriginalZapClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
            // only navigate when user is clicking on some zap other then current zap whose zap back list is already showing.
            if (arguments.zapId != data._id)
                findNavController().navigate(
                    HomeAllZapBackListFragmentDirections.actionHomeAllZapBackListFragmentSelf3(
                        data._id, data.clubId
                    )
                )

        }
    }

    private val viewZapDepthClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
            findNavController().navigate(
                HomeAllZapBackListFragmentDirections.actionHomeAllZapBackListFragmentToHomeAllZapListInDepthOfZapFragment(
                    data._id,
                    data.clubId
                )
            )
        }
    }

    private val zapReactionClickListener = object : OnZapReactionClickListener<ZapDetails> {
        override fun onZapReactionClick(view: View?, position: Int, data: ZapDetails, reactionKey:String) {
            gg.turnip.streamer.utils.Log.d(
                "ReactionClicked",
                "Zap info : $data , reaction info : $reactionKey reaction Position $position"
            )
            if (data?.reactions?.userReaction?.reactionId != reactionKey) {
                homeZapSharedViewModel.postZapReaction(data._id, reactionKey)
            } else {
                homeZapSharedViewModel.deleteZapReaction(data._id)

            }
        }
    }

    private val zapReactionCountClickListener = object : OnZapReactionClickListener<ZapDetails> {
        override fun onZapReactionClick(
            view: View?,
            position: Int,
            data: ZapDetails,
            reactionKey: String
        ) {
            gg.turnip.streamer.utils.Log.d(
                "ReactionClicked",
                "Zap info : $data , reaction info : $reactionKey reaction Position $position"
            )
            // TODO,
            // remove this selectedZapId and rather get this in the api response
            selectedZapId = data._id
            homeZapSharedViewModel.getAllReactionsOnZap(data._id)

        }
    }

    private val viewZapOptionsClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
            allZapBackListViewModel.deleteZap(data._id)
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

    companion object {

        @JvmStatic
        fun newInstance() =
            HomeAllZapBackListFragment()
    }
}