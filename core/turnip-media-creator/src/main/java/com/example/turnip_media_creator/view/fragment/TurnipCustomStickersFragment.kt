package com.example.turnip_media_creator.view.fragment

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.core.net.toUri
import androidx.fragment.app.commit
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import androidx.work.*
import com.esafirm.imagepicker.features.*
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.*
import com.example.turnip_media_creator.network.Failed
import com.example.turnip_media_creator.network.LiveEvent
import com.example.turnip_media_creator.network.Loading
import com.example.turnip_media_creator.network.Success
import com.example.turnip_media_creator.network.data.ImageSearchResponse
import com.example.turnip_media_creator.network.data.ImageSearchResult
import com.example.turnip_media_creator.network.data.SearchImageItem
import com.example.turnip_media_creator.network.data.asMap
import com.example.turnip_media_creator.util.MediaUtil
import com.example.turnip_media_creator.view.AssetUtil
import com.example.turnip_media_creator.view.ItemClickListener
import com.example.turnip_media_creator.view.SmartStickerForLink
import com.example.turnip_media_creator.view.SmartStickerForTagging
import com.example.turnip_media_creator.view.activity.MediaCreatorActivity
import com.example.turnip_media_creator.view.adapter.CustomStickersAdapter
import com.example.turnip_media_creator.view.adapter.OnSearchedStickerSelected
import com.example.turnip_media_creator.view.adapter.OnStickerSelected
import com.example.turnip_media_creator.view.adapter.SearchedStickerAdapter
import com.example.turnip_media_creator.view.bottomsheet.AddCustomLinkBottomSheet
import com.example.turnip_media_creator.view.bottomsheet.SearchProfileForTagBottomSheet
import com.example.turnip_media_creator.view.imagesearch.ImageSearchAdapter
import com.example.turnip_media_creator.view.imagesearch.ImageSearchViewModel
import com.example.turnip_media_creator.view.worker.ImageDownloadWorker
import com.turnipstyle.adapter.StaggeredPaginationScrollListener
import com.turnipstyle.util.RandomUtils
import com.turnipstyle.util.TextUtil.textChanges
import kotlinx.android.synthetic.main.fragment_custom_stickers.*
import kotlinx.android.synthetic.main.fragment_custom_stickers.cancelSearch
import kotlinx.android.synthetic.main.fragment_custom_stickers.empty_results_container
import kotlinx.android.synthetic.main.fragment_custom_stickers.imagesRecyclerView
import kotlinx.android.synthetic.main.fragment_custom_stickers.images_source_title
import kotlinx.android.synthetic.main.fragment_custom_stickers.progress_bar
import kotlinx.android.synthetic.main.fragment_custom_stickers.searchTextView
import kotlinx.android.synthetic.main.panel_search_profile_for_tag.view.*
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import ly.img.android.pesdk.backend.decoder.ImageSource
import ly.img.android.pesdk.backend.model.config.ImageStickerAsset
import ly.img.android.pesdk.ui.sticker.custom.CustomStickersFragment
import ly.img.android.pesdk.utils.runOnMainThread
import kotlin.concurrent.thread

class TurnipCustomStickersFragment : CustomStickersFragment() {

    var adapter: CustomStickersAdapter? = null
    var searchedStickerAdapter: SearchedStickerAdapter? = null
    var imageSearchAdapter: ImageSearchAdapter? = null

    val customStickerViewModel: TurnipCustomStickerViewModel by viewModels()
    val imageSearchViewModel: ImageSearchViewModel by viewModels()
    var nextOffset = 1
    var downloadInProgress = false
    private var imagePickerLauncher: ImagePickerLauncher? = null
    var imageAsset: ImageSource? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initImagePicker()

    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_custom_stickers, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        //super.onViewCreated(view, savedInstanceState)
        activity?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING);
        sticker_container.visibility = View.GONE
        searched_sticker_container.visibility = View.GONE
        wireListener()
        wireObserver()
        initView()
    }

    var selectedImageUri: Uri? = null
    override fun onResume() {
        super.onResume()



    }

    private fun initImagePicker() {
        imagePickerLauncher = registerImagePicker {
            if (it.isNotEmpty()) {
                selectedImageUri = it[0].uri as Uri
                customStickerViewModel.setSelectedImageForSticker(selectedImageUri!!)
            }
        }
    }

    fun getBitmapFromUri(uri: Uri): Bitmap {
        val parcelFileDescriptor =
            requireActivity().getContentResolver().openFileDescriptor(uri, "r")
        val fileDescriptor = parcelFileDescriptor?.getFileDescriptor()
        val image = BitmapFactory.decodeFileDescriptor(fileDescriptor)
        parcelFileDescriptor?.close()
        return image
    }

    private fun wireObserver() {

        customStickerViewModel.selectedImageForSticker.observe(viewLifecycleOwner) { state ->
            selectedImageUri?.let {
                stickerSelectedListener.onStickerSelected(
                    ImageSource.create(it)
                )
            }

        }
        customStickerViewModel.searchedStickerList.observe(viewLifecycleOwner) { state ->
            when (state) {
                is Success<SearchedStickerResponse> -> {
                    if (state.data.data.stickers.size != 0) {
                        showSearchStickerView(state.data.data.stickers)
                    } else {
                        showNoSearchStickerFoundResultView()
                    }

                }
                is Loading -> {

                }
            }
        }
        imageSearchViewModel.searchImageList.observe(viewLifecycleOwner) { it ->
            when (it) {
                is Success<LiveEvent<ImageSearchResponse>> -> {
                    progress_bar.visibility = View.GONE
                    val searchedImages = it.data.peekContent().data
                    if (searchedImages.images.isNotEmpty()) {
                        showFreshSearchedResultsState(searchedImages)
                    } else {
                        //showNoResultsState()
                    }
                }
                is Loading -> {
                    progress_bar.visibility = View.VISIBLE
                }
                is Failed -> {
                    removeAllLoader()
                    progress_bar.visibility = View.GONE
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
                    progress_bar.visibility = View.VISIBLE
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

    private fun wireListener() {
        footer_subtitle.setOnClickListener {
            image_search_button.callOnClick()
        }
        searchTextView.textChanges().debounce(400)
            .onEach {
                if (it.isNullOrBlank().not()) {
                    if (image_search_button.isSelected) {
                        imageSearchViewModel.getImageListForSearchText(it.toString().trim(), 1)
                    } else {
                        customStickerViewModel.getStickerListForKeyword(it.toString().trim())
                    }
                    imagesRecyclerView.visibility = View.VISIBLE
                } else {
                    if (image_search_button.isSelected) {
                        resetImageSearchView()
                    } else {
                        resetSelectStickerView()
                    }
                }
            }
            .launchIn(lifecycleScope)

        removeSearchText.setOnClickListener {
            if (image_search_button.isSelected) {
                resetImageSearchView()
            } else {
                resetSelectStickerView()
            }
        }
        cancelSearch.setOnClickListener {
            dismissKeyboard()
        }

        image_search_button.setOnClickListener {
            stickers_button.isSelected = false
            image_search_button.isSelected = true
            image_search_container.visibility = View.VISIBLE
            searched_sticker_container.visibility = View.GONE
            sticker_container.visibility = View.GONE
            if (searchTextView.text.isNullOrEmpty()) {
                resetImageSearchView()
            }
            if (searchTextView.text.isNullOrEmpty().not()) {

                imageSearchViewModel.getImageListForSearchText(
                    searchTextView.text.toString().trim(), 1
                )
            }
        }

        stickers_button.setOnClickListener {
            stickers_button.isSelected = true
            image_search_button.isSelected = false
            if (searchTextView.text.isNullOrEmpty()) {
                sticker_container.visibility = View.VISIBLE
                searched_sticker_container.visibility = View.GONE
            } else {
                searched_sticker_container.visibility = View.VISIBLE
                sticker_container.visibility = View.GONE
            }
            image_search_container.visibility = View.GONE
            if (searchTextView.text.isNullOrEmpty()) {
                resetSelectStickerView()
            }
            if (searchTextView.text.isNullOrEmpty().not()) {
                customStickerViewModel.getStickerListForKeyword(
                    searchTextView.text.toString().trim()
                )
            }

        }
        mention_sticker.setOnClickListener {
            SearchProfileForTagBottomSheet(object :
                SearchProfileForTagBottomSheet.ProfileForTagClickListener {
                override fun onProfileIconClicked(data: Profile) {
                    val metadata = data.asMap()
                    val originalImageStickerAsset = ImageStickerAsset(
                        "imgly_smart_sticker_custom_text_0",
                        ImageSource.create(SmartStickerForTagging::class.java)
                    )
                    stickerSelectedListener.onStickerSelected(
                        ImageStickerAsset.createWithMetadata(
                            originalImageStickerAsset,
                            metadata
                        ).stickerSource
                    )
                }

            }).show(parentFragmentManager, SearchProfileForTagBottomSheet.TAG)

        }

        custom_link_sticker.setOnClickListener {
            AddCustomLinkBottomSheet(object :
                AddCustomLinkBottomSheet.OnCustomLinkAddedListener {
                override fun onCustomLinkAdded(data: CustomLinkStickerMetaData) {
                    val metadata = data.asMap()
                    val originalImageStickerAsset = ImageStickerAsset(
                        "imgly_smart_sticker_custom_text_0",
                        ImageSource.create(SmartStickerForLink::class.java)
                    )
                    stickerSelectedListener.onStickerSelected(
                        ImageStickerAsset.createWithMetadata(
                            originalImageStickerAsset,
                            metadata
                        ).stickerSource
                    )
                }

            }).show(parentFragmentManager, SearchProfileForTagBottomSheet.TAG)

        }

        sticker_from_gallery.setOnClickListener {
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
                    // done button text
                }
            )

        }
    }

    private fun dismissKeyboard() {
        RandomUtils.hideKeyboard(requireContext(), searchTextView)
    }


    private fun initView() {
        stickers_button.callOnClick()
        val layoutmanager =
            StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
        layoutmanager.gapStrategy = StaggeredGridLayoutManager.GAP_HANDLING_MOVE_ITEMS_BETWEEN_SPANS
        imagesRecyclerView.layoutManager = layoutmanager
        imagesRecyclerView.setHasFixedSize(true)

        imageSearchAdapter = ImageSearchAdapter(
            requireContext(),
            mutableListOf(),
            object : ItemClickListener<SearchImageItem> {

                override fun onItemClick(data: SearchImageItem, index: Int) {
                    RandomUtils.hideKeyboard(requireContext(), searchTextView)
                    stickerSelectedListener.onStickerSelected(
                        ImageSource.create(Uri.parse(data.contentUrl))
                    )
                }

                override fun removeItem(data: SearchImageItem, index: Int) {
                    imageSearchAdapter?.removeItemOnFollow(data)
                }
            })
        imagesRecyclerView.adapter = imageSearchAdapter

        imagesRecyclerView.addOnScrollListener(object :
            StaggeredPaginationScrollListener(layoutmanager) {

            override fun loadMoreItems() {
                imageSearchViewModel.getImageListForSearchText(
                    searchText = searchTextView.text.toString(),
                    offset = nextOffset
                )
            }

        })

        ImglyConfigManager.stickers?.let {
            adapter = CustomStickersAdapter(requireContext(), it, object : OnStickerSelected {
                override fun onStickerClicked(sticker: CustomZapAsset) {
                    stickerSelectedListener.onStickerSelected(
                        ImageSource.create(Uri.parse(sticker.url))
                    )
                }

                override fun addCustomSticker() {
                }
            })
            stickers_rv.layoutManager = GridLayoutManager(requireContext(), 4)
            stickers_rv.adapter = adapter
        }
        searchedStickerAdapter =
            SearchedStickerAdapter(requireContext(), object : OnSearchedStickerSelected {
                override fun onStickerClicked(sticker: SearchedStickerBody) {
                    stickerSelectedListener.onStickerSelected(
                        ImageSource.create(Uri.parse(sticker.url))
                    )
                }


            })

        searched_stickers_rv.layoutManager = GridLayoutManager(requireContext(), 4)
        searched_stickers_rv.adapter = searchedStickerAdapter


    }

    private fun showSearchStickerView(searchStickerList: List<SearchedStickerBody>) {
        searched_sticker_container.visibility = View.VISIBLE
        sticker_search_title.visibility = View.VISIBLE
        sticker_search_title.text = resources.getString(R.string.all_results)
        sticker_container.visibility = View.GONE
        cancelSearch.visibility = View.VISIBLE
        searchedStickerAdapter?.setSearchedStickerList(searchStickerList)
    }

    private fun showNoSearchStickerFoundResultView() {
        searched_sticker_container.visibility = View.VISIBLE
        sticker_search_title.text = resources.getString(R.string.no_results)
        sticker_search_title.visibility = View.VISIBLE
        sticker_container.visibility = View.GONE
        cancelSearch.visibility = View.VISIBLE
        searchedStickerAdapter?.setSearchedStickerList(emptyList())

    }

    private fun showNewImageList(searchedImages: ImageSearchResult) {
        empty_results_container.visibility = View.GONE
        images_source_title.visibility = View.VISIBLE
        progress_bar.visibility = View.GONE
        cancelSearch.visibility = View.VISIBLE
        nextOffset = searchedImages.nextOffset
        imageSearchAdapter?.addNewResults(searchedImages.images)
    }

    private fun removeAllLoader() {
        imageSearchAdapter?.notifyItemStartedDownload(-1)
    }

    private fun showFreshSearchedResultsState(searchedImages: ImageSearchResult) {
        empty_results_container.visibility = View.GONE
        images_source_title.visibility = View.VISIBLE
        nextOffset = searchedImages.nextOffset
        imageSearchAdapter?.setSearchedImagesList(searchedImages.images)
    }

    private fun resetSelectStickerView() {
        sticker_container.visibility = View.VISIBLE
        images_source_title.visibility = View.GONE
        searched_sticker_container.visibility = View.GONE
        searchTextView.text.clear()
        searchedStickerAdapter?.setSearchedStickerList(emptyList())
        cancelSearch.visibility = View.GONE
    }

    private fun resetImageSearchView() {
        empty_results_container.visibility = View.VISIBLE
        images_source_title.visibility = View.GONE
        searchTextView.text.clear()
        imageSearchAdapter?.clearSearchResults()
        cancelSearch.visibility = View.GONE

    }


}