package com.rooms.ui.home

import android.Manifest
import android.app.Activity
import android.graphics.Canvas
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.work.Data
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager
import com.anggrayudi.storage.file.mimeType
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.esafirm.imagepicker.features.*
import com.esafirm.imagepicker.model.Image
import com.example.rooms_ui.R
import com.example.turnip_media_creator.api.MediaCreatorAPI
import com.rooms.network.data.zap.AllReactionsOnZapResponse
import com.rooms.network.data.zap.UsersZapReaction
import com.rooms.network.data.zap.ZapListForHome
import com.rooms.network.data.zap2.ZapDetails
import com.rooms.network.data.zap2.reaction.ZapReactionResponse
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.navcontainer.ZapContainerFragment.Companion.FEED_TYPE
import com.rooms.ui.navcontainer.ZapContainerFragment.Companion.ZapFeedType
import com.rooms.ui.zap.adapter.OnItemClickListener
import com.rooms.ui.zap.adapter.OnZapReactionClickListener
import com.rooms.ui.zap.adapter.ZapListAdapter
import com.rooms.ui.zap.reactions.ViewAllZapReactionAdapter
import com.rooms.ui.zap.reactions.ViewAllZapReactionsBottomsheet
import com.rooms.ui.zap.viewHolder.ZapBackViewHolder
import com.rooms.ui.zap.viewHolder.ZapType
import com.rooms.ui.zap.worker.UploadZapWorker
import com.rooms.ui.zap.worker.UploadZapWorker.Companion.PARENT_ZAP_ID
import com.rooms.util.StorageUtils
import com.rooms.util.StorageUtils.getImageIdForPath
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.screenCapture.PermissionConfirmationDialog
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.PermissionHelper
import gg.turnip.streamer.utils.Prefs
import kotlinx.android.synthetic.main.fragment_home_all_zap_list.*
import okhttp3.ResponseBody


class HomeAllZapListFragment : BaseNavFragment() {
    val allZapListViewMode: HomeAllZapListViewModel by viewModels()
    val homeZapSharedViewModel: HomeZapSharedViewModel by viewModels()
    var itemTouchHelper: ItemTouchHelper? = null
    private var imagePickerLauncher: ImagePickerLauncher? = null
    private var selectedMedia: Image? = null
    private var selectedZapId: String? = null
    var adapter: ZapListAdapter? = null

    var forceRefresh: Boolean = false
    var isFetchingMoreZaps: Boolean = false
    var firstVisibleInListview: Int = 0

//    val arguments by navArgs<HomeAllZapListFragmentArgs>()


    private fun onImageSelected() {
        val file = StorageUtils.copyFileIntoFilesDir(requireContext(), selectedMedia?.uri!!)
        val mimeTypes = listOf(
            "video/mp4",
            "video/quicktime",
            "video/x-msvideo",
            "video/x-ms-wmv"
        )

//        <<<<<<< HEAD
//            } else {
//                workManagerData.putString(UploadZapWorker.CONTENT_TYPE, "image")
//                workManagerData.putString("image_uri", selectedMedia?.uri.toString())
//            }
//            if (selectedZapId == null) {
//                workManagerData.putString(UploadZapWorker.ARG_WORK_TYPE, "post_zap")
//            } else {
//                workManagerData.putString(UploadZapWorker.ARG_WORK_TYPE, "post_zap_back")
//                workManagerData.putString(PARENT_ZAP_ID, selectedZapId)
//                selectedZapId = null
//            }
//            workManagerData.putString("club_id", arguments?.getString("clubId") ?: "")
//            val workRequest = OneTimeWorkRequest.Builder(UploadZapWorker::class.java)
//                .setInputData(workManagerData.build())
//                .build()
//
//            workManager.getWorkInfoByIdLiveData(workRequest.id)
//                .observe(this.viewLifecycleOwner) { workInfo ->
//                    if (workInfo != null) {
//                        val progress = workInfo.progress
////                        progress.
//                        val value = progress.getInt(UploadZapWorker.ARG_PROGRESS, 0)
//                        if (value == 100) {
//                            forceRefresh = true
//                            allZapListViewMode.getAllZapList(
//                                arguments?.getSerializable(FEED_TYPE)?.let {
//                                    it as ZapFeedType
//                                } ?: ZapFeedType.HOME)
//                        }
//        ====== =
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
        workManagerData.putString("club_id", arguments?.getString("clubId") ?: "")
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
                        forceRefresh = true
                        allZapListViewMode.getFreshZapList(
                            arguments?.getSerializable(FEED_TYPE)?.let {
                                it as ZapFeedType
                            } ?: ZapFeedType.HOME)
                    }
                }
            }
        workManager.enqueue(workRequest)
    }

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

                Log.d("Zappppp", "swiped : $direction ")
//                Handler(Looper.getMainLooper()).postDelayed(
//                    {
//                rvZaps.stopScroll()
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
//                viewHolder?.itemView?.rootView?.performClick()

//            }, 5000
//                )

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
                val itemView: View = viewHolder.itemView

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
        if (adapter == null) {
            adapter = ZapListAdapter()
        }
        rvZaps.adapter = adapter
        adapter?.stateRestorationPolicy =
            RecyclerView.Adapter.StateRestorationPolicy.PREVENT_WHEN_EMPTY
        adapter?.setOnZapBackClickListener(zapBackClickListener)
        adapter?.setViewOriginalZapListener(viewOriginalZapClickListener)
        adapter?.setViewZapBackClickListener(viewOriginalZapClickListener)
        adapter?.setOnZapOptionsClickListener(viewZapOptionsClickListener)
        adapter?.setOnZapDepthClickListener(viewZapDepthClickListener)
        adapter?.setOnZapReactionClickListener(zapReactionClickListener)
        adapter?.setOnZapReactionCountzClickListener(zapReactionCountClickListener)

        wireObserver()
        wireListener()
        rvZaps.recycledViewPool.setMaxRecycledViews(ZapType.ZAPBACK.value, 0)
        rvZaps.recycledViewPool.setMaxRecycledViews(ZapType.ORIGINAL.value, 0)
        rvZaps.apply {
            fixSwipeToRefresh(zap_list_swipe_container)
        }
        itemTouchHelper = ItemTouchHelper(touchHelperCallback)
        itemTouchHelper?.attachToRecyclerView(rvZaps)
        allZapListViewMode.getFreshZapList(arguments?.getSerializable(FEED_TYPE)?.let {
            it as ZapFeedType
        } ?: ZapFeedType.HOME)
        setupViews()
    }

    private fun setupViews() {
        Glide.with(requireContext()).load(Prefs.getString(Constants.PROFILE_PIC))
            .fitCenter()
            .error(R.drawable.ic_profile_placeholder)
            .transform(CenterCrop(), RoundedCorners(40))
            .placeholder(gg.turnip.streamer.R.drawable.ic_profile_placeholder)
            .into(ivProfile as ImageView)
    }

    override fun onResume() {
        super.onResume()
        //allZapListViewMode.getAllZapList(arguments?.getString("clubId") ?: "")
        // rvZaps.smoothScrollBy(0, 2)
    }

    private val intentLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val uri = result.data?.getStringExtra("uri")
                Log.d(TAG, "uri: $uri")
                uri?.let {
                    selectedMedia = Image(getImageIdForPath(it), "zaps_file2", it)
                    onImageSelected()
                }
            }
        }

    private fun wireListener() {
        ivProfile.setOnClickListener {
            findNavController().navigate(R.id.action_homeAllZapListFragment_to_profileFragment)
        }
        createZapFAB.setOnClickListener {
            //openImagePickerView()
            launchZapMediaCreator()
        }

        zap_list_swipe_container.setOnRefreshListener {
            forceRefresh = true
            allZapListViewMode.getFreshZapList(arguments?.getSerializable(FEED_TYPE)?.let {
                it as ZapFeedType
            } ?: ZapFeedType.HOME)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            rvZaps.addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)
                    val visibleItemCount = rvZaps.layoutManager?.childCount
                    val pastVisibleItem = (rvZaps.layoutManager as LinearLayoutManager).findFirstCompletelyVisibleItemPosition()
                    val total = adapter?.itemCount!!
                    if (((rvZaps.layoutManager as LinearLayoutManager).findLastVisibleItemPosition() == total- 2) && isFetchingMoreZaps.not()) {
                        isFetchingMoreZaps = true
                        allZapListViewMode.getMoreZapsForExistingZapList(
                            arguments?.getSerializable(FEED_TYPE)?.let {
                                it as ZapFeedType
                            } ?: ZapFeedType.HOME)
                    }
                }
            })
        }
    }

    fun launchZapMediaCreator() {
        TurnipPlatformApiImpl.getApp().getAPI(MediaCreatorAPI::class.java)
            ?.launchZapMediaCreator(intentLauncher, requireActivity())
    }

    private fun wireObserver() {
        allZapListViewMode.allZapList.observe(viewLifecycleOwner) {
            when (it) {
                is Success<ZapListForHome> -> {
                    it.data.data.zaps.forEach {
                        Log.d("m", it._id)
                    }

                    zap_list_swipe_container.isRefreshing = false
                    rvZaps.pauseAllVideoPlayer()
                    rvZaps.resetVideoPlayer()
                    val zapListViewUpdated = (rvZaps.adapter as ZapListAdapter).setFreshZapList(
                        it.data.data.zaps,
                        forceRefresh
                    )
                    // only update these meta data if newly fetched zap list shown to user.
                    if (zapListViewUpdated) {
                        allZapListViewMode.setFetchedZapListMeta(
                            it.data.data.zaps.size,
                            it.data.data.nextToken,
                            it.data.data.feedId
                        )
                    }
                    forceRefresh = false
                    isFetchingMoreZaps = false
                    // this is done to make the first item start playing,
                    // since we listen to on scroll listener on recyclerview to play zap videos.
                    //  rvZaps.smoothScrollBy(0, 2)
                }
                else -> {
                    zap_list_swipe_container.isRefreshing = true
                }
            }
        }
        allZapListViewMode.nextPageZapList.observe(viewLifecycleOwner) {
            when (it) {
                is Success<ZapListForHome> -> {
                    rvZaps.pauseAllVideoPlayer()
                    rvZaps.resetVideoPlayer()
                    (rvZaps.adapter as ZapListAdapter).addNextPageZapList(it.data.data.zaps)
                    allZapListViewMode.updateFetchedZapListMeta(
                        it.data.data.zaps.size,
                        it.data.data.nextToken,
                        it.data.data.feedId
                    )
                    isFetchingMoreZaps = false
                }
            }
        }
        allZapListViewMode.deleteZapResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<ResponseBody> -> {
                    forceRefresh = true
                    allZapListViewMode.getFreshZapList(arguments?.getSerializable(FEED_TYPE)?.let {
                        it as ZapFeedType
                    } ?: ZapFeedType.HOME)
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
                        }).show(childFragmentManager, tag)
                    homeZapSharedViewModel._allReactionsOnZapResponse.value = null
                }

            }
        }

    }


    override fun onPause() {
        super.onPause()
        rvZaps.pauseAllVideoPlayer()
        rvZaps.resetVideoPlayer()
    }

    override fun onDestroy() {
        super.onDestroy()
        rvZaps?.releasePlayer()
    }

    private val viewOriginalZapClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {

            findNavController().navigate(
                HomeAllZapListFragmentDirections.actionHomeAllZapListFragmentToHomeAllZapBackListFragment(
                    data._id,
                    data.clubId
                )
            )
        }
    }

    private val viewZapOptionsClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
            allZapListViewMode.deleteZap(data._id)
        }
    }

    private val viewZapDepthClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
            findNavController().navigate(
                HomeAllZapListFragmentDirections.actionHomeAllZapListFragmentToHomeAllZapListInDepthOfZapFragment(
                    data._id,
                    data.clubId
                )
            )
        }
    }

    private val zapReactionClickListener = object : OnZapReactionClickListener<ZapDetails> {
        override fun onZapReactionClick(
            view: View?,
            position: Int,
            data: ZapDetails,
            reactionKey: String
        ) {
            Log.d(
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
            Log.d(
                "ReactionClicked",
                "Zap info : $data , reaction info : $reactionKey reaction Position $position"
            )
            // TODO,
            // remove this selectedZapId and rather get this in the api response
            selectedZapId = data._id
            homeZapSharedViewModel.getAllReactionsOnZap(data._id)

        }
    }


    private val zapBackClickListener = object : OnItemClickListener<ZapDetails> {
        override fun onItemClick(view: View?, position: Int, data: ZapDetails) {
//            val userUpdatedZap = ZapBackDetails()
//            userUpdatedZap.parentZapId = data
//            userUpdatedZap.clubId = data.clubId
//            userUpdatedZap.type = ZapType.ZAPBACK.type
//            userUpdatedZap.userUsername = Prefs.getString(USER_NAME)
//            userUpdatedZap.userId = Prefs.getString(USER_ID)
//            (rvZaps.adapter as ZapListAdapter).addNewZap(userUpdatedZap)
//            rvZaps.scrollToPosition(0)

            selectedZapId = data._id
            launchZapMediaCreator()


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
                    isIncludeVideo = true
                    isIncludeAnimation = true
                    // done button text
                }
            )
        }
    }

    companion object {
        @JvmStatic
        fun newInstance() = HomeAllZapListFragment()
        const val TAG = "HomeAllZapListFragment"
    }
}