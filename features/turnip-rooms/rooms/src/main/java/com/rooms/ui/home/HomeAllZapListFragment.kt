package com.rooms.ui.home

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.work.Data
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager
import com.esafirm.imagepicker.features.*
import com.esafirm.imagepicker.model.Image
import com.example.rooms_ui.R
import com.rooms.network.data.clubdetail.ClubDetailsResponse
import com.rooms.network.data.zap.AllZapInDepthOfZapResponse
import com.rooms.network.data.zap.ZapListForClubResponse
import com.rooms.network.data.zap2.ZapBackDetails
import com.rooms.network.data.zap2.ZapDetails
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.bottomSheetDialog.USER_NAME
import com.rooms.ui.club.ClubDetailsFragmentDirections
import com.rooms.ui.room.report.USER_ID
import com.rooms.ui.zap.AllZapListFragment
import com.rooms.ui.zap.AllZapListFragmentViewModel
import com.rooms.ui.zap.UploadZapWorker
import com.rooms.ui.zap.adapter.OnZapItemClickListener
import com.rooms.ui.zap.adapter.ZapListAdapter
import com.rooms.ui.zap.adapter.ZapType
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.screenCapture.PermissionConfirmationDialog
import gg.turnip.streamer.utils.LiveEvent
import gg.turnip.streamer.utils.PermissionHelper
import gg.turnip.streamer.utils.Prefs
import kotlinx.android.synthetic.main.fragment_home_all_zap_list.*
import kotlinx.android.synthetic.main.fragment_rooms_list.*
import kotlinx.android.synthetic.main.fragment_zap.*
import kotlinx.android.synthetic.main.fragment_zap.createZapFAB
import kotlinx.android.synthetic.main.fragment_zap.rvZaps
import okhttp3.ResponseBody

class HomeAllZapListFragment : BaseNavFragment() {
    val allZapListViewMode: HomeAllZapListViewModel by viewModels()

    private var imagePickerLauncher: ImagePickerLauncher? = null
    private var selectedMedia: Image? = null
    private var selectedZapId: String? = null

    var firstVisibleInListview: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        imagePickerLauncher = registerImagePicker {
            val firstImage = it.firstOrNull() ?: return@registerImagePicker
            selectedMedia = firstImage

            val workManager = WorkManager.getInstance(requireContext())
            val workManagerData: Data.Builder = Data.Builder()
            if (selectedZapId == null) {
                workManagerData.putString(UploadZapWorker.ARG_WORK_TYPE, "post_zap")
            } else {
                workManagerData.putString(UploadZapWorker.ARG_WORK_TYPE, "post_zap_back")
                workManagerData.putString("parent_zap_id", selectedZapId)
                selectedZapId = null
            }
            workManagerData.putString("image_uri", selectedMedia?.uri.toString())
            workManagerData.putString("club_id", "60a6485b5464c1001a577e99")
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
                            allZapListViewMode.getAllZapList("60a6485b5464c1001a577e99")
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
        return inflater.inflate(R.layout.fragment_home_all_zap_list, container, false)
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
        adapter.setOnZapDepthClickListener(viewZapDepthClickListener)
        wireObserver()
        wireListener()
        rvZaps.recycledViewPool.setMaxRecycledViews(ZapType.ZAPBACK.value,0)
        rvZaps.recycledViewPool.setMaxRecycledViews(ZapType.ORIGINAL.value,0)


        allZapListViewMode.getAllZapList("60a6485b5464c1001a577e99")

//        rvZaps.addOnScrollListener(zapListViewScrollListener)
        //get all zap list club Id -> 62b0469c77e3c90006d05b12
        // getAllZapBack Kush ->  62cf232829be5d0007d720ed
        //get all zap back with grand parent zap -> 62d15c6e3d4ecd00076cac44

//        findNavController().navigate(ClubDetailsFragmentDirections.actionClubDetailsFragmentToAllZapBackListFragment("62d15c6e3d4ecd00076cac44","62b0469c77e3c90006d05b12"))
    }


    private fun wireListener() {
        createZapFAB.setOnClickListener {
            openImagePickerView()
        }

        zap_list_swipe_container.setOnRefreshListener {
            allZapListViewMode.getAllZapList("60a6485b5464c1001a577e99")
        }
    }

    private fun wireObserver() {
        allZapListViewMode.allZapList.observe(viewLifecycleOwner) {
            when (it) {
                is Success<ZapListForClubResponse> -> {
                    zap_list_swipe_container.isRefreshing = false
                    (rvZaps.adapter as ZapListAdapter).setZapList(it.data.data.zaps)
                }
                else ->{
                    zap_list_swipe_container.isRefreshing = true

                }
            }
        }
        allZapListViewMode.deleteZapResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<ResponseBody> -> {
//                    clubDetails?._id?.let {
                        allZapListViewMode.getAllZapList("60a6485b5464c1001a577e99")
//                    }
                }
            }
        }

    }


    private val viewOriginalZapClickListener = object : OnZapItemClickListener<ZapDetails> {
        override fun onZapItemClick(view: View?, position: Int, data: ZapDetails) {
            findNavController().navigate(
                HomeAllZapListFragmentDirections.actionHomeAllZapListFragmentToHomeAllZapBackListFragment(
                    data._id,
                    "60a6485b5464c1001a577e99"
                )
            )
        }
    }

    private val viewZapOptionsClickListener = object : OnZapItemClickListener<ZapDetails> {
        override fun onZapItemClick(view: View?, position: Int, data: ZapDetails) {
            allZapListViewMode.deleteZap(data._id)
        }
    }

    private val viewZapDepthClickListener = object : OnZapItemClickListener<ZapDetails> {
        override fun onZapItemClick(view: View?, position: Int, data: ZapDetails) {
            findNavController().navigate(HomeAllZapListFragmentDirections.actionHomeAllZapListFragmentToHomeAllZapListInDepthOfZapFragment(data._id,data.clubId))
        }
    }

    private val zapBackClickListener = object : OnZapItemClickListener<ZapDetails> {
        override fun onZapItemClick(view: View?, position: Int, data: ZapDetails) {
//            val userUpdatedZap = ZapBackDetails()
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
                    isIncludeVideo = false
                    isIncludeAnimation = true
                    // done button text
                }
            )
        }
    }

    companion object {
        @JvmStatic
        fun newInstance() = HomeAllZapListFragment()
    }
}