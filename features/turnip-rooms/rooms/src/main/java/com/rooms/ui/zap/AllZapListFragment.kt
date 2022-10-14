package com.rooms.ui.zap

import android.app.Activity
import android.graphics.Canvas
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.work.Data
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager
import com.anggrayudi.storage.file.mimeType
import com.esafirm.imagepicker.features.*
import com.esafirm.imagepicker.model.Image
import com.example.rooms_ui.R
import com.example.turnip_media_creator.api.MediaCreatorAPI
import com.rooms.network.data.clubdetail.ClubDetails
import com.rooms.network.data.clubdetail.ClubDetailsResponse
import com.rooms.network.data.zap.*
import com.rooms.network.data.zap.reaction.ZapReactionResponse
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.club.ClubDetailsFragment
import com.rooms.ui.club.ClubDetailsViewModel
import com.rooms.ui.home.HomeZapSharedViewModel
import com.rooms.ui.navcontainer.ZapContainerFragment
import com.rooms.ui.navcontainer.ZapContainerFragment.Companion.ZapFeedType.PROFILE
import com.rooms.ui.zap.adapter.OnItemClickListener
import com.rooms.ui.zap.adapter.OnZapReactionClickListener
import com.rooms.ui.zap.adapter.ZapListAdapter
import com.rooms.ui.zap.reactions.ViewAllZapReactionAdapter
import com.rooms.ui.zap.reactions.ViewAllZapReactionsBottomsheet
import com.rooms.ui.zap.viewHolder.ZapType
import com.rooms.ui.zap.worker.UploadZapWorker
import com.rooms.ui.zap.worker.UploadZapWorker.Companion.PARENT_ZAP_ID
import com.rooms.util.StorageUtils
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.LiveEvent
import gg.turnip.streamer.utils.Log
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.rooms.ui.zap.viewHolder.ZapBackViewHolder
import kotlinx.android.synthetic.main.fragment_home_all_zap_list.*
import kotlinx.android.synthetic.main.fragment_zap.*
import kotlinx.android.synthetic.main.fragment_zap.createZapFAB
import kotlinx.android.synthetic.main.fragment_zap.rvZaps
import okhttp3.ResponseBody

open class AllZapListFragment : BaseNavFragment() {

    val allZapListViewMode: AllZapListFragmentViewModel by viewModels({ requireParentFragment() })
    val homeZapSharedViewModel: HomeZapSharedViewModel by viewModels()
    private var zapEventTrackerHelper: ZapEventTrackerHelper? = null
    var itemTouchHelper: ItemTouchHelper? = null

    private val clubDetailsViewModel: ClubDetailsViewModel by viewModels(ownerProducer = { requireActivity() })

    private var clubDetails: ClubDetails? = null
    private var imagePickerLauncher: ImagePickerLauncher? = null
    private var selectedMedia: Image? = null
    private var selectedZapId: String? = null
    var firstVisibleInListview: Int = 0


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_zap, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        zapEventTrackerHelper = ZapEventTrackerHelper(requireContext())
        rvZaps.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        val adapter = ZapListAdapter()
        rvZaps.adapter = adapter
        adapter.setOnZapBackClickListener(zapBackClickListener)
        adapter.setViewOriginalZapListener(viewOriginalZapClickListener)
        adapter.setViewZapBackClickListener(viewOriginalZapClickListener)
        adapter.setOnZapOptionsClickListener(viewZapOptionsClickListener)
        adapter?.setOnZapReactionClickListener(zapReactionClickListener)
        adapter?.setOnZapReactionCountzClickListener(zapReactionCountClickListener)
        adapter?.setOpenProfileClickListener(openProfileClickListener)
        wireObserver()
        wireListener()
        rvZaps.recycledViewPool.setMaxRecycledViews(ZapType.ZAPBACK.value, 0)
        rvZaps.recycledViewPool.setMaxRecycledViews(ZapType.ORIGINAL.value, 0)
        itemTouchHelper = ItemTouchHelper(touchHelperCallback)
        itemTouchHelper?.attachToRecyclerView(rvZaps)
//        rvZaps.addOnScrollListener(zapListViewScrollListener)
        //get all zap list club Id -> 62b0469c77e3c90006d05b12
        // getAllZapBack Kush ->  62cf232829be5d0007d720ed
        //get all zap back with grand parent zap -> 62d15c6e3d4ecd00076cac44

//        findNavController().navigate(ClubDetailsFragmentDirections.actionClubDetailsFragmentToAllZapBackListFragment("62d15c6e3d4ecd00076cac44","62b0469c77e3c90006d05b12"))
    }

    override fun onResume() {
        super.onResume()
        //(parentFragment as ClubDetailsFragment).hideClubHeaders()
//        rvZaps.smoothScrollBy(0,1)
    }


    private val intentLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val uri = result.data?.getStringExtra("uri")
                Log.d(TAG, "uri: $uri")
                uri?.let {
                    selectedMedia = Image(StorageUtils.getImageIdForPath(it), "zaps_file2", it)
                    onImageSelected()
                }
            }
        }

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
        if (selectedZapId == null) {
            workManagerData.putString(UploadZapWorker.ARG_WORK_TYPE, "post_zap")
        } else {
            workManagerData.putString(UploadZapWorker.ARG_WORK_TYPE, "post_zap_back")
            workManagerData.putString(PARENT_ZAP_ID, selectedZapId)
            selectedZapId = null
        }
        workManagerData.putString("club_id", clubDetails?._id ?: "")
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
                        allZapListViewMode.getAllZapList(clubDetails?._id ?: "")
                    }
                }
            }
        workManager.enqueue(workRequest)
    }

    fun launchZapMediaCreator() {
        TurnipPlatformApiImpl.getApp().getAPI(MediaCreatorAPI::class.java)
            ?.launchZapMediaCreator(intentLauncher, requireActivity())
    }

    private fun wireListener() {
        createZapFAB.setOnClickListener {
            zapEventTrackerHelper?.trackCreateNewZap()
            launchZapMediaCreator()
        }
    }

    private val viewOriginalZapClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
            zapEventTrackerHelper?.trackClickZap(data, getFeedType().toString(), position)

            findNavController().navigate(R.id.allZapBackListFragment, bundleOf("zapId" to data._id))
        }
    }

    private val viewZapOptionsClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
            allZapListViewMode.deleteZap(data._id)
        }
    }

    private val zapReactionClickListener = object : OnZapReactionClickListener<ZapDetails> {
        override fun onZapReactionClick(
            view: View?,
            position: Int,
            data: ZapDetails,
            reactionKey: String
        ) {
            if (data?.reactions?.userReaction?.reactionId != reactionKey) {

                zapEventTrackerHelper?.trackAddZapReaction(
                    data,
                    getFeedType().toString(),
                    position,
                    reactionKey
                )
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
            selectedZapId = data._id
            homeZapSharedViewModel.getAllReactionsOnZap(data._id)
            zapEventTrackerHelper?.trackClickViewZapReaction(
                data,
                getFeedType().toString(),
                position,
            )
        }
    }

    private val openProfileClickListener = object : OnItemClickListener<String> {
        override fun onItemClick(view: View?, position: Int, data: String) {
            findNavController().navigate(R.id.clubDetailsFragment, bundleOf("clubId" to data))
        }
    }

    private val zapBackClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
            val userUpdatedZap = ZapBackDetails()
//            userUpdatedZap.parentZapId = data
//            userUpdatedZap.clubId = data.clubId
//            userUpdatedZap.type = ZapType.ZAPBACK.type
//            userUpdatedZap.userUsername = Prefs.getString(USER_NAME)
//            userUpdatedZap.userId = Prefs.getString(USER_ID)
//            (rvZaps.adapter as ZapListAdapter).addNewZap(userUpdatedZap)
//            rvZaps.scrollToPosition(0)
            zapEventTrackerHelper?.trackAddZapBack(data, getFeedType().toString(), position)

            selectedZapId = data._id
            launchZapMediaCreator()


            // get upload Urls
            // after getting uploadUrls upload Images on them
            // after that create PostZapBackRequest and call method in view model.
        }
    }


    private fun wireObserver() {
        allZapListViewMode.allZapList.observe(viewLifecycleOwner) {
            when (it) {
                is Success<ZapListForProfileResponse> -> {
                    val zaps = it.data.data.zaps
//                    .filter { it.type == "zapback" && it.contentType=="video" }
                    val zapsList = mutableListOf<ZapDetails>()
                    zapsList.addAll(zaps)
                    zapEventTrackerHelper?.trackOpenProfileFeed()
                    (rvZaps.adapter as ZapListAdapter).setFreshZapList(zapsList)
                    rvZaps.setZapList(zapsList)
                    rvZaps.smoothScrollBy(0, 1)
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
                    Log.d("AlReactionsResponse", it.data.data.toString())
                    val allUserReactions = ArrayList(it.data.data)
                    ViewAllZapReactionsBottomsheet.newInstance(
                        selectedZapId,
                        allUserReactions,
                        object :
                            ViewAllZapReactionAdapter.ItemClickListener {
                            override fun removeReactionClicked(
                                zapId: String?,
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
                    homeZapSharedViewModel._allReactionsOnZapResponse.value = null
                }
            }
        }
    }

    private fun openProfile(profileId: String) {
        findNavController().navigate(R.id.clubDetailsFragment, bundleOf("clubId" to profileId))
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
                allZapListViewMode.getAllZapList(clubDetails?._id ?: "")
            }
            is Loading -> {

            }
            is Failed -> {

            }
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

    var touchHelperCallback: ItemTouchHelper.SimpleCallback =
        object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {


            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                return false
            }

            override fun getSwipeThreshold(viewHolder: RecyclerView.ViewHolder): Float {
                return .1f
            }


            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.layoutPosition
                itemTouchHelper?.attachToRecyclerView(null)
                itemTouchHelper?.attachToRecyclerView(rvZaps)
                val vh = rvZaps.findViewHolderForAdapterPosition(position)
                when (direction) {
                    ItemTouchHelper.LEFT -> {
                        if (vh is ZapBackViewHolder) {
                            vh.swipeLeft()
                        }
                    }
                    ItemTouchHelper.RIGHT -> {
                        if (vh is ZapBackViewHolder) {
                            vh.swipeRight()
                        }
                    }
                }
            }

            override fun onChildDraw(
                c: Canvas,
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                dX: Float,
                dY: Float,
                actionState: Int,
                isCurrentlyActive: Boolean
            ) {
                super.onChildDraw(
                    c,
                    recyclerView,
                    viewHolder,
                    0f,
                    dY,
                    actionState,
                    true
                )
            }


        }

    private fun getFeedType() : ZapContainerFragment.Companion.ZapFeedType? {
        return PROFILE
    }



    companion object {
    @JvmStatic
    fun newInstance() =
        AllZapListFragment().apply {
        }

    const val TAG = "AllZapListFragment"
}
}