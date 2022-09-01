package com.rooms.ui.zap

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.work.Data
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager
import com.anggrayudi.storage.file.mimeType
import com.esafirm.imagepicker.features.*
import com.esafirm.imagepicker.model.Image
import com.example.rooms_ui.R
import com.example.tunrip_mqtt.TurnipMqttAPI
import com.example.turnip_media_creator.api.MediaCreatorAPI
import com.rooms.network.data.clubdetail.ClubDetails
import com.rooms.network.data.clubdetail.ClubDetailsResponse
import com.rooms.network.data.zap.ZapListForClubResponse
import com.rooms.network.data.zap2.ZapBackDetails
import com.rooms.network.data.zap2.ZapDetails
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.club.ClubDetailsFragment
import com.rooms.ui.club.ClubDetailsFragmentDirections
import com.rooms.ui.club.ClubDetailsViewModel
import com.rooms.ui.zap.UploadZapWorker.Companion.PARENT_ZAP_ID
import com.rooms.ui.zap.adapter.OnZapItemClickListener
import com.rooms.ui.zap.adapter.ZapListAdapter
import com.rooms.ui.zap.adapter.ZapType
import com.rooms.util.StorageUtils
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.screenCapture.PermissionConfirmationDialog
import gg.turnip.streamer.utils.LiveEvent
import gg.turnip.streamer.utils.PermissionHelper
import kotlinx.android.synthetic.main.fragment_zap.*
import okhttp3.ResponseBody

open class AllZapListFragment : BaseNavFragment() {

    val allZapListViewMode: AllZapListFragmentViewModel by viewModels({ requireParentFragment() })

    private val clubDetailsViewModel: ClubDetailsViewModel by viewModels(ownerProducer = { requireActivity() })

    private var clubDetails: ClubDetails? = null
    private var imagePickerLauncher: ImagePickerLauncher? = null
    private var selectedMedia: Image? = null
    private var selectedZapId: String? = null
    var firstVisibleInListview: Int = 0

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
            if (selectedZapId == null) {
                workManagerData.putString(UploadZapWorker.ARG_WORK_TYPE, "post_zap")
            } else {
                workManagerData.putString(UploadZapWorker.ARG_WORK_TYPE, "post_zap_back")
                workManagerData.putString(PARENT_ZAP_ID, selectedZapId)
                selectedZapId = null
            }
            workManagerData.putString("club_id", clubDetails?._id!!)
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
                            allZapListViewMode.getAllZapList(clubDetails?._id!!)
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
        return inflater.inflate(R.layout.fragment_zap, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        rvZaps.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        val adapter = ZapListAdapter()
        rvZaps.adapter = adapter
        adapter.setOnZapBackClickListener(zapBackClickListener)
        adapter.setViewOriginalZapListener(viewOriginalZapClickListener)
        adapter.setViewZapBackClickListener(viewOriginalZapClickListener)
        adapter.setViewZapBackClickListener(viewOriginalZapClickListener)
        adapter.setOnZapOptionsClickListener(viewZapOptionsClickListener)
        wireObserver()
        wireListener()
        rvZaps.recycledViewPool.setMaxRecycledViews(ZapType.ZAPBACK.value,0)
        rvZaps.recycledViewPool.setMaxRecycledViews(ZapType.ORIGINAL.value,0)

//        rvZaps.addOnScrollListener(zapListViewScrollListener)
        //get all zap list club Id -> 62b0469c77e3c90006d05b12
        // getAllZapBack Kush ->  62cf232829be5d0007d720ed
        //get all zap back with grand parent zap -> 62d15c6e3d4ecd00076cac44

//        findNavController().navigate(ClubDetailsFragmentDirections.actionClubDetailsFragmentToAllZapBackListFragment("62d15c6e3d4ecd00076cac44","62b0469c77e3c90006d05b12"))
    }

    override fun onResume() {
        super.onResume()
        (parentFragment as ClubDetailsFragment).hideClubHeaders()
//        rvZaps.smoothScrollBy(0,1)
    }

    override fun onStop() {
        super.onStop()

    }
    private fun wireListener() {
        createZapFAB.setOnClickListener {
            openImagePickerView()
        }
    }

    private val viewOriginalZapClickListener = object : OnZapItemClickListener<ZapDetails> {
        override fun onZapItemClick(view: View?, position: Int, data: ZapDetails) {
            findNavController().navigate(
                ClubDetailsFragmentDirections.actionClubDetailsFragmentToAllZapBackListFragment(
                    data._id,
                    clubDetails?._id!!
                )
            )
        }
    }

    private val viewZapOptionsClickListener = object : OnZapItemClickListener<ZapDetails> {
        override fun onZapItemClick(view: View?, position: Int, data: ZapDetails) {
            allZapListViewMode.deleteZap(data._id)
        }
    }

    private val zapBackClickListener = object : OnZapItemClickListener<ZapDetails> {
        override fun onZapItemClick(view: View?, position: Int, data: ZapDetails) {
            val userUpdatedZap = ZapBackDetails()
//            userUpdatedZap.parentZapId = data
//            userUpdatedZap.clubId = data.clubId
//            userUpdatedZap.type = ZapType.ZAPBACK.type
//            userUpdatedZap.userUsername = Prefs.getString(USER_NAME)
//            userUpdatedZap.userId = Prefs.getString(USER_ID)
//            (rvZaps.adapter as ZapListAdapter).addNewZap(userUpdatedZap)
//            rvZaps.scrollToPosition(0)

            selectedZapId = data._id
            openImagePickerView()

            // get upload Urls
            // after getting uploadUrls upload Images on them
            // after that create PostZapBackRequest and call method in view model.
        }
    }


    private fun wireObserver() {
        allZapListViewMode.allZapList.observe(viewLifecycleOwner) {
            when (it) {
                is Success<ZapListForClubResponse> -> {
                    val zaps = it.data.data.zaps
//                    .filter { it.type == "zapback" && it.contentType=="video" }
                    val zapsList = mutableListOf<ZapDetails>()
                    zapsList.addAll(zaps)

                    (rvZaps.adapter as ZapListAdapter).setZapList(zapsList)
                    rvZaps.setZapList(zapsList)
                    rvZaps.smoothScrollBy(0,1)
                }
            }
        }
        clubDetailsViewModel.clubDetails.observe(viewLifecycleOwner, clubDetailsObserver)
        allZapListViewMode.deleteZapResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<ResponseBody> -> {
                    clubDetails?._id?.let {
                        allZapListViewMode.getAllZapList(it)
                    }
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
    private val clubDetailsObserver =
        Observer<StatefulResult<LiveEvent<ClubDetailsResponse>>> { state ->
            when (state) {
                is Success<LiveEvent<ClubDetailsResponse>> -> {
                    clubDetails = state.data.peekContent().data
                    allZapListViewMode.getAllZapList(clubDetails?._id!!)
                }
                is Loading -> {

                }
                is Failed -> {

                }
            }


        }

    private fun openImagePickerView() {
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

//    var viewIsVisible = true
//    var scrolledDistance: Int = 0
//    private val HIDE_THRESHOLD = 500
//    val zapListViewScrollListener = object : RecyclerView.OnScrollListener() {
//        override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
//            super.onScrolled(recyclerView, dx, dy)
//            super.onScrolled(recyclerView, dx, dy);

//            if ((viewIsVisible && dy > 0) || (!viewIsVisible && dy < 0)) {
//                scrolledDistance += dy;
//            }


//            when {
//                dy < -50 && !viewIsVisible -> {
//                    viewIsVisible = true
//                    (parentFragment as ClubDetailsFragment).showClubHeaders()
//                    println("Scrolled Downwards")
//                }
//                dy > 50 && viewIsVisible-> {
//                    viewIsVisible = false
//                    (parentFragment as ClubDetailsFragment).hideClubHeaders()
//                    println("Scrolled Upwards")
//                }
//                else -> {
//                    println("No Vertical Scrolled")
//                }
//            val currentFirstVisible: Int =
//                (rvZaps.layoutManager as LinearLayoutManager).findFirstVisibleItemPosition()
//            if (currentFirstVisible > firstVisibleInListview) {
//                (parentFragment as ClubDetailsFragment).hideClubHeaders()
//            } else if(currentFirstVisible < firstVisibleInListview) {
//                (parentFragment as ClubDetailsFragment).showClubHeaders()
//            }
//            firstVisibleInListview = currentFirstVisible
//        }
//    }

//    override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
//        super.onScrollStateChanged(recyclerView!!, newState)
//            if(newState == RecyclerView.SCROLL_STATE_IDLE || newState == RecyclerView.SCROLL_STATE_SETTLING){
//                if (scrolledDistance > HIDE_THRESHOLD && viewIsVisible) {
//                    (parentFragment as ClubDetailsFragment).hideClubHeaders()
//                    viewIsVisible = false;
//                    scrolledDistance = 0;
//                } else if (scrolledDistance < -HIDE_THRESHOLD && !viewIsVisible) {
//                    (parentFragment as ClubDetailsFragment).showClubHeaders()
//                    viewIsVisible = true;
//                    scrolledDistance = 0;
//                }
//            }
//    }

//}

companion object {
    @JvmStatic
    fun newInstance() =
        AllZapListFragment().apply {
        }
}
}