package com.rooms.ui.zap.home

import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.work.Data
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager
import com.anggrayudi.storage.file.mimeType
import com.esafirm.imagepicker.model.Image
import com.example.rooms_ui.R
import com.example.turnip_media_creator.api.MediaCreatorAPI
import com.rooms.network.data.zap.AllReactionsOnZapResponse
import com.rooms.network.data.zap.AllZapBackListResponse
import com.rooms.network.data.zap.UsersZapReaction
import com.rooms.network.data.zap.reaction.ZapReactionResponse
import com.rooms.network.data.zap.ParentZapDetails
import com.rooms.network.data.zap.ZapBackDetails
import com.rooms.network.data.zap.ZapDetails
import com.rooms.network.data.zap.ZapHeaderDetails
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.rooms.ui.zap.worker.UploadZapWorker
import com.rooms.ui.zap.worker.UploadZapWorker.Companion.PARENT_ZAP_ID
import com.rooms.ui.zap.adapter.OnItemClickListener
import com.rooms.ui.zap.adapter.OnZapReactionClickListener
import com.rooms.ui.zap.adapter.ZapListAdapter
import com.rooms.ui.zap.reactions.ViewAllZapReactionAdapter
import com.rooms.ui.zap.reactions.ViewAllZapReactionsBottomsheet
import com.rooms.ui.zap.adapter.ZapType
import com.rooms.ui.zap.zapBack.AllZapBackListViewModel
import com.rooms.util.StorageUtils
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.remote.Success
import kotlinx.android.synthetic.main.fragment_all_zap_back_list.*
import kotlinx.android.synthetic.main.fragment_all_zap_back_list.rvZaps
import okhttp3.ResponseBody

class HomeAllZapBackListFragment : BaseNavFragment() {

    private var selectedZapId: String? = null
    val allZapBackListViewModel: AllZapBackListViewModel by viewModels()
    val homeZapSharedViewModel: HomeZapSharedViewModel by viewModels()
    private var zapEventTrackerHelper: ZapEventTrackerHelper? = null

    val arguments: HomeAllZapBackListFragmentArgs by navArgs()

    private var selectedMedia: Image? = null
    private var selectedZap: ZapDetails? = null

    private var forceRefresh : Boolean = false

    private fun onImageSelected() {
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
                                selectedZap?._id!!
                            )
                        )
                    }
                }
            }
        workManager.enqueue(workRequest)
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
        zapEventTrackerHelper = ZapEventTrackerHelper(requireContext())


        rvZaps.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        val adapter = ZapListAdapter()
        rvZaps.adapter = adapter
        adapter.setOnZapBackClickListener(zapBackClickListener)
        adapter.setViewZapBackClickListener(viewOriginalZapClickListener)
        adapter.setOnZapOptionsClickListener(viewZapOptionsClickListener)
        adapter.setOnZapDepthClickListener(viewZapDepthClickListener)
        adapter.setOnZapReactionClickListener(zapReactionClickListener)
        adapter.setOnZapReactionCountzClickListener(zapReactionCountClickListener)
        adapter.setOpenProfileClickListener(openProfileClickListener)

        wireObserver()
        wireClickListener()
        val zapBackId = arguments.zapId
        allZapBackListViewModel.getAllZapBackForZap(zapBackId)
    }

    private fun wireClickListener() {
        exit.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                findNavController().popBackStack()

                //while (findNavController().currentDestination?.id != R.id.homeAllZapListFragment && findNavController().currentDestination?.id != R.id.inAppNotificationsFragment)
            }

        })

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
                        originalZapDetails.profileId = zapBackDetails.profileId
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
                        originalZapDetails.profileId = it.profileId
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
                    (rvZaps.adapter as ZapListAdapter).setFreshZapList(allZapBackList,forceRefresh)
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

                        override fun onProfileClick(profileId: String) {
                            openProfile(profileId)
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
            zapEventTrackerHelper?.trackAddZapBack(data, "zap_page", position)
            selectedZap = data
            launchZapMediaCreator()
        }

    }

    private val intentLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val uri = result.data?.getStringExtra("uri")
                Log.d(TAG, "uri: $uri")
                uri?.let {
                    selectedMedia = Image(StorageUtils.getImageIdForPath(it),"zaps_file2",it)
                    onImageSelected()
                }
            }
        }

    fun launchZapMediaCreator() {
        TurnipPlatformApiImpl.getApp().getAPI(MediaCreatorAPI::class.java)?.launchZapMediaCreator(intentLauncher,requireActivity())
    }

    val viewOriginalZapClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
            // only navigate when user is clicking on some zap other then current zap whose zap back list is already showing.

            if (arguments.zapId != data._id) {
                zapEventTrackerHelper?.trackClickZap(data, "zap_page", position)
                findNavController().navigate(
                    HomeAllZapBackListFragmentDirections.actionHomeAllZapBackListFragmentSelf3(
                        data._id
                    )
                )
            }

        }
    }

    private val viewZapDepthClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
            findNavController().navigate(
                HomeAllZapBackListFragmentDirections.actionHomeAllZapBackListFragmentToHomeAllZapListInDepthOfZapFragment(
                    data._id,
                    data.profileId
                )
            )
        }
    }

    private val zapReactionClickListener = object : OnZapReactionClickListener<ZapDetails> {
        override fun onZapReactionClick(view: View?, position: Int, data: ZapDetails, reactionKey:String) {

            if (data?.reactions?.userReaction?.reactionId != reactionKey) {
                zapEventTrackerHelper?.trackAddZapReaction(data, "zap_page", position, reactionKey)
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
            zapEventTrackerHelper?.trackClickViewZapReaction(
                data,
                "zap_page",
                position,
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

    private val openProfileClickListener = object : OnItemClickListener<String> {
        override fun onItemClick(view: View?, position: Int, data: String) {
            openProfile(data)
        }
    }

    private fun openProfile(data: String) {
        findNavController().navigate(R.id.clubDetailsFragment, bundleOf("clubId" to data))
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

        const val TAG = "HomeAllZapBackList"
    }


}