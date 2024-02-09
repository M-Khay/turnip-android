package com.example.turnip_media_creator.view.imagesearch

import android.app.Activity
import android.content.Context
import android.content.DialogInterface
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import androidx.core.net.toUri
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import androidx.work.Data
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.databinding.BottomsheetImageSearchBinding
import com.example.turnip_media_creator.network.Failed
import com.example.turnip_media_creator.network.LiveEvent
import com.example.turnip_media_creator.network.Loading
import com.example.turnip_media_creator.network.Success
import com.example.turnip_media_creator.network.data.ImageSearchResponse
import com.example.turnip_media_creator.network.data.ImageSearchResult
import com.example.turnip_media_creator.network.data.SearchImageItem
import com.example.turnip_media_creator.view.AssetUtil.getImagePathForDownload
import com.example.turnip_media_creator.view.ItemClickListener
import com.example.turnip_media_creator.view.activity.MediaCreatorActivity
import com.example.turnip_media_creator.view.worker.ImageDownloadWorker
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.turnipstyle.adapter.StaggeredPaginationScrollListener
import com.turnipstyle.util.RandomUtils.hideKeyboard
import com.turnipstyle.util.TextUtil.textChanges
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach


@Suppress("OPT_IN_IS_NOT_ENABLED")
class ImageSearchBottomsheetFragment : BottomSheetDialogFragment() {

    val imageSearchViewModel : ImageSearchViewModel by viewModels()
    var imageSearchAdapter : ImageSearchAdapter? = null

    val mBinding : BottomsheetImageSearchBinding by viewBinding(BottomsheetImageSearchBinding::bind)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialogAdjustNothing)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupUI()
        wireListener()
        wireObservers()

        val imm = requireActivity().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager?
        imm?.toggleSoftInput(InputMethodManager.SHOW_FORCED, InputMethodManager.HIDE_IMPLICIT_ONLY)
    }

    override fun onStart() {
        super.onStart()
        downloadInProgress = false
    }

    private fun wireObservers() {
        imageSearchViewModel.searchImageList.observe(viewLifecycleOwner) { it ->
            when (it) {
                is Success<LiveEvent<ImageSearchResponse>> -> {
                    mBinding.progressBar.visibility = View.GONE
                    val searchedImages = it.data.peekContent().data
                    if (searchedImages.images.isNotEmpty()) {
                        showFreshSearchedResultsState(searchedImages)
                    } else {
                        //showNoResultsState()
                    }
                }
                is Loading -> {
                    mBinding.progressBar.visibility = View.VISIBLE
                }
                is Failed -> {
                    removeAllLoader()
                    mBinding.progressBar.visibility = View.GONE
                }
                else -> {

                }
            }
        }

        imageSearchViewModel.paginatedImageList.observe(viewLifecycleOwner) { it ->
            when (it) {
                is Success<LiveEvent<ImageSearchResponse>> -> {
                    val searchedImages = it.data.peekContent().data
                    if (searchedImages.images.isNotEmpty()) {
                        showNewImageList(searchedImages)
                    } else {
                        //showNoResultsState()
                    }
                }
                is Loading -> {
                    //searchProgressBar.visibility = View.VISIBLE
                }
                is Failed -> {
                    removeAllLoader()
                    //searchProgressBar.visibility = View.GONE
                }
                else -> {

                }
            }
        }

    }

    private fun showNewImageList(searchedImages: ImageSearchResult) {
        nextOffset = searchedImages.nextOffset
        imageSearchAdapter?.addNewResults(searchedImages.images)
    }

    private fun removeAllLoader() {
        imageSearchAdapter?.notifyItemStartedDownload(-1)
    }

    var nextOffset = 1

    private fun showFreshSearchedResultsState(searchedImages: ImageSearchResult) {
        nextOffset = searchedImages.nextOffset
        imageSearchAdapter?.setSearchedImagesList(searchedImages.images)
    }

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    private fun wireListener() {
        mBinding.searchTextView.textChanges().debounce(400)
            .onEach {
                if (it.isNullOrBlank().not()) {
                    mBinding.emptyResultsContainer.visibility = View.GONE
                    mBinding.searchCancel.visibility = View.VISIBLE
                    mBinding.imagesRecyclerView.visibility = View.VISIBLE
                    mBinding.imagesSourceTitle.visibility = View.VISIBLE
                    imageSearchViewModel.getImageListForSearchText(it.toString().trim(), 1)
                } else {
                    resetSearchListView()
                }
            }
            .launchIn(lifecycleScope)

        mBinding.searchCancel.setOnClickListener {
            resetSearchListView()
        }

        mBinding.cancelSearch.setOnClickListener {
            closeSearchListView()
        }
    }

    private fun closeSearchListView() {
        val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as
                InputMethodManager
        imm.hideSoftInputFromWindow(view?.windowToken, 0)
        dismiss()
    }

    private fun resetSearchListView() {
        mBinding.searchTextView.text.clear()
        imageSearchAdapter?.clearSearchResults()
        mBinding.imagesRecyclerView.visibility = View.VISIBLE
        mBinding.imagesRecyclerView.visibility = View.INVISIBLE
        mBinding.imagesSourceTitle.visibility = View.INVISIBLE
        mBinding.searchCancel.visibility = View.GONE
    }

    private fun setupUI() {
        mBinding.searchTextView.requestFocus()
        val inputMethodManager =
            context?.getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager
        inputMethodManager.showSoftInput(mBinding.searchTextView, InputMethodManager.SHOW_IMPLICIT)

        val layoutmanager =
             StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
        layoutmanager.gapStrategy = StaggeredGridLayoutManager.GAP_HANDLING_MOVE_ITEMS_BETWEEN_SPANS
        mBinding.imagesRecyclerView.layoutManager = layoutmanager
        mBinding.imagesRecyclerView.setHasFixedSize(true)

        imageSearchAdapter = ImageSearchAdapter(requireContext(), mutableListOf(), object : ItemClickListener<SearchImageItem> {

            override fun onItemClick(data: SearchImageItem, index: Int) {
                Log.d(TAG, "onItemClick: type : ${data.encodingFormat} url : ${data.contentUrl}  \n thumnail ${data.thumbnailUrl}")
                //Toast.makeText(context, "type : ${data.encodingFormat} width : ${data.width} height : ${data.height}", Toast.LENGTH_LONG).show()
                hideKeyboard(requireContext(),mBinding.searchTextView)
                downloadImage(data, index)
            }

            override fun removeItem(data: SearchImageItem, index: Int) {
                imageSearchAdapter?.removeItemOnFollow(data)
            }
        })

        mBinding.imagesRecyclerView.adapter = imageSearchAdapter
        mBinding.imagesRecyclerView.addOnScrollListener(object : StaggeredPaginationScrollListener(layoutmanager) {

            override fun loadMoreItems() {
                imageSearchViewModel.getImageListForSearchText(searchText = mBinding.searchTextView.text.toString(), offset = nextOffset)
            }

        })
    }

    override fun onDismiss(dialog: DialogInterface) {
        hideKeyboard(requireContext(),mBinding.searchTextView)
        super.onDismiss(dialog)
    }

    var downloadInProgress = false

    private fun downloadImage(data: SearchImageItem, index: Int) {
        if (downloadInProgress) {
            return
        }
        imageSearchAdapter?.notifyItemStartedDownload(index)
        downloadInProgress = true
        val workManager = WorkManager.getInstance(requireContext())
        val workManagerData: Data.Builder = Data.Builder()
        workManagerData.putString("url", data.contentUrl)
        workManagerData.putString("tag", data.imageId)
        val workRequest = OneTimeWorkRequest.Builder(ImageDownloadWorker::class.java)
            .setInputData(workManagerData.build())
            .build()
        workManager.enqueue(workRequest)

        workManager.getWorkInfoByIdLiveData(workRequest.id)
            .observe(this.viewLifecycleOwner) { workInfo: WorkInfo? ->
                Log.d(TAG, "downloadImage: $workInfo")
                if (workInfo?.state ==WorkInfo.State.SUCCEEDED ) {
                    if (requireActivity() is MediaCreatorActivity) {
                        getImagePathForDownload(data.imageId, requireContext())?.toUri().let {
                            imageSearchAdapter?.notifyItemStartedDownload(-1)
                            downloadInProgress = false
                            (requireActivity() as MediaCreatorActivity).onImageSelected(
                                it,
                                "",
                                "image_web_search",
                                null
                            )
                            //dismiss()
                        }
                    }
                } else if (workInfo?.state == WorkInfo.State.FAILED) {
                    downloadInProgress = false
                }
            }
    }

    companion object {
        fun newInstance(): ImageSearchBottomsheetFragment {
            return ImageSearchBottomsheetFragment()
        }
        const val TAG = "ImageSearchBottomsheet"
    }
}