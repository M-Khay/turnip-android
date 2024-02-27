package com.example.turnip_media_creator.view.fragment

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.esafirm.imagepicker.features.ImagePickerConfig
import com.esafirm.imagepicker.features.ImagePickerLauncher
import com.esafirm.imagepicker.features.ImagePickerMode
import com.esafirm.imagepicker.features.ReturnMode
import com.esafirm.imagepicker.features.registerImagePicker
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.CustomLinkStickerMetaData
import com.example.turnip_media_creator.data.CustomZapAsset
import com.example.turnip_media_creator.data.ImglyConfigManager
import com.example.turnip_media_creator.data.Profile
import com.example.turnip_media_creator.data.SearchedStickerBody
import com.example.turnip_media_creator.data.SearchedStickerResponse
import com.example.turnip_media_creator.data.asMap
import com.example.turnip_media_creator.databinding.FragmentCustomStickersBinding
import com.example.turnip_media_creator.network.Failed
import com.example.turnip_media_creator.network.LiveEvent
import com.example.turnip_media_creator.network.Loading
import com.example.turnip_media_creator.network.Success
import com.example.turnip_media_creator.network.data.ImageSearchResponse
import com.example.turnip_media_creator.network.data.ImageSearchResult
import com.example.turnip_media_creator.network.data.SearchImageItem
import com.example.turnip_media_creator.network.data.asMap
import com.example.turnip_media_creator.view.ItemClickListener
import com.example.turnip_media_creator.view.SmartStickerForLink
import com.example.turnip_media_creator.view.SmartStickerForTagging
import com.example.turnip_media_creator.view.adapter.CustomStickersAdapter
import com.example.turnip_media_creator.view.adapter.OnSearchedStickerSelected
import com.example.turnip_media_creator.view.adapter.OnStickerSelected
import com.example.turnip_media_creator.view.adapter.SearchedStickerAdapter
import com.example.turnip_media_creator.view.bottomsheet.AddCustomLinkBottomSheet
import com.example.turnip_media_creator.view.bottomsheet.SearchProfileForTagBottomSheet
import com.example.turnip_media_creator.view.imagesearch.ImageSearchAdapter
import com.example.turnip_media_creator.view.imagesearch.ImageSearchViewModel
import com.turnipstyle.adapter.StaggeredPaginationScrollListener
import com.turnipstyle.util.RandomUtils
import com.turnipstyle.util.TextUtil.textChanges
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import ly.img.android.pesdk.backend.decoder.ImageSource
import ly.img.android.pesdk.backend.model.config.ImageStickerAsset
import ly.img.android.pesdk.ui.sticker.custom.CustomStickersFragment

class TurnipCustomStickersFragment : CustomStickersFragment() {

    var adapter: CustomStickersAdapter? = null
    var searchedStickerAdapter: SearchedStickerAdapter? = null
    var imageSearchAdapter: ImageSearchAdapter? = null

    val customStickerViewModel: TurnipCustomStickerViewModel by viewModels()
    val imageSearchViewModel: ImageSearchViewModel by viewModels()
    var nextOffset = 1
    private var imagePickerLauncher: ImagePickerLauncher? = null

    lateinit var mBinding : FragmentCustomStickersBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initImagePicker()

    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        mBinding = DataBindingUtil.inflate(inflater,R.layout.fragment_custom_stickers,container,false)
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        //super.onViewCreated(view, savedInstanceState)
        activity?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING);
        mBinding.stickerContainer.visibility = View.GONE
        mBinding.searchedStickerContainer.visibility = View.GONE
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

                else -> {}
            }
        }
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
                    mBinding.progressBar.visibility = View.VISIBLE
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
        mBinding.footerSubtitle.setOnClickListener {
            mBinding.imageSearchButton.callOnClick()
        }
        mBinding.searchTextView.textChanges().debounce(400)
            .onEach {
                if (it.isNullOrBlank().not()) {
                    if (mBinding.imageSearchButton.isSelected) {
                        imageSearchViewModel.getImageListForSearchText(it.toString().trim(), 1)
                    } else {
                        customStickerViewModel.getStickerListForKeyword(it.toString().trim())
                    }
                    mBinding.imagesRecyclerView.visibility = View.VISIBLE
                } else {
                    if (mBinding.imageSearchButton.isSelected) {
                        resetImageSearchView()
                    } else {
                        resetSelectStickerView()
                    }
                }
            }
            .launchIn(lifecycleScope)

        mBinding.removeSearchText.setOnClickListener {
            if (mBinding.imageSearchButton.isSelected) {
                resetImageSearchView()
            } else {
                resetSelectStickerView()
            }
        }
        mBinding.cancelSearch.setOnClickListener {
            dismissKeyboard()
        }

        mBinding.imageSearchButton.setOnClickListener {
            mBinding.stickersButton.isSelected = false
            mBinding.imageSearchButton.isSelected = true
            mBinding.imageSearchContainer.visibility = View.VISIBLE
            mBinding.searchedStickerContainer.visibility = View.GONE
            mBinding.stickerContainer.visibility = View.GONE
            if (mBinding.searchTextView.text.isNullOrEmpty()) {
                resetImageSearchView()
            }
            if (mBinding.searchTextView.text.isNullOrEmpty().not()) {

                imageSearchViewModel.getImageListForSearchText(
                    mBinding.searchTextView.text.toString().trim(), 1
                )
            }
        }

        mBinding.stickersButton.setOnClickListener {
            mBinding.stickersButton.isSelected = true
            mBinding.imageSearchButton.isSelected = false
            if (mBinding.searchTextView.text.isNullOrEmpty()) {
                mBinding.stickerContainer.visibility = View.VISIBLE
                mBinding.searchedStickerContainer.visibility = View.GONE
            } else {
                mBinding.searchedStickerContainer.visibility = View.VISIBLE
                mBinding.stickerContainer.visibility = View.GONE
            }
            mBinding.imageSearchContainer.visibility = View.GONE
            if (mBinding.searchTextView.text.isNullOrEmpty()) {
                resetSelectStickerView()
            }
            if (mBinding.searchTextView.text.isNullOrEmpty().not()) {
                customStickerViewModel.getStickerListForKeyword(
                    mBinding.searchTextView.text.toString().trim()
                )
            }

        }
        mBinding.mentionSticker.setOnClickListener {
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

        mBinding.customLinkSticker.setOnClickListener {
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

        mBinding.stickerFromGallery.setOnClickListener {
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
        RandomUtils.hideKeyboard(requireContext(), mBinding.searchTextView)
    }


    private fun initView() {
        mBinding.stickersButton.callOnClick()
        val layoutmanager =
            StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
        layoutmanager.gapStrategy = StaggeredGridLayoutManager.GAP_HANDLING_MOVE_ITEMS_BETWEEN_SPANS
        mBinding.imagesRecyclerView.layoutManager = layoutmanager
        mBinding.imagesRecyclerView.setHasFixedSize(true)

        imageSearchAdapter = ImageSearchAdapter(
            requireContext(),
            mutableListOf(),
            object : ItemClickListener<SearchImageItem> {

                override fun onItemClick(data: SearchImageItem, index: Int) {
                    RandomUtils.hideKeyboard(requireContext(), mBinding.searchTextView)
                    stickerSelectedListener.onStickerSelected(
                        ImageSource.create(Uri.parse(data.contentUrl))
                    )
                }

                override fun removeItem(data: SearchImageItem, index: Int) {
                    imageSearchAdapter?.removeItemOnFollow(data)
                }
            })
        mBinding.imagesRecyclerView.adapter = imageSearchAdapter

        mBinding.imagesRecyclerView.addOnScrollListener(object :
            StaggeredPaginationScrollListener(layoutmanager) {

            override fun loadMoreItems() {
                imageSearchViewModel.getImageListForSearchText(
                    searchText = mBinding.searchTextView.text.toString(),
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
            mBinding.stickersRv.layoutManager = GridLayoutManager(requireContext(), 4)
            mBinding.stickersRv.adapter = adapter
        }
        searchedStickerAdapter =
            SearchedStickerAdapter(requireContext(), object : OnSearchedStickerSelected {
                override fun onStickerClicked(sticker: SearchedStickerBody) {
                    stickerSelectedListener.onStickerSelected(
                        ImageSource.create(Uri.parse(sticker.url))
                    )
                }


            })

        mBinding.searchedStickersRv.layoutManager = GridLayoutManager(requireContext(), 4)
        mBinding.searchedStickersRv.adapter = searchedStickerAdapter


    }

    private fun showSearchStickerView(searchStickerList: List<SearchedStickerBody>) {
        mBinding.searchedStickerContainer.visibility = View.VISIBLE
        mBinding.stickerSearchTitle.visibility = View.VISIBLE
        mBinding.stickerSearchTitle.text = resources.getString(R.string.all_results)
        mBinding.stickerContainer.visibility = View.GONE
        mBinding.cancelSearch.visibility = View.VISIBLE
        searchedStickerAdapter?.setSearchedStickerList(searchStickerList)
    }

    private fun showNoSearchStickerFoundResultView() {
        mBinding.searchedStickerContainer.visibility = View.VISIBLE
        mBinding.stickerSearchTitle.text = resources.getString(R.string.no_results)
        mBinding.stickerSearchTitle.visibility = View.VISIBLE
        mBinding.stickerContainer.visibility = View.GONE
        mBinding.cancelSearch.visibility = View.VISIBLE
        searchedStickerAdapter?.setSearchedStickerList(emptyList())

    }

    private fun showNewImageList(searchedImages: ImageSearchResult) {
        mBinding.emptyResultsContainer.visibility = View.GONE
        mBinding.imagesSourceTitle.visibility = View.VISIBLE
        mBinding.progressBar.visibility = View.GONE
        mBinding.cancelSearch.visibility = View.VISIBLE
        nextOffset = searchedImages.nextOffset
        imageSearchAdapter?.addNewResults(searchedImages.images)
    }

    private fun removeAllLoader() {
        imageSearchAdapter?.notifyItemStartedDownload(-1)
    }

    private fun showFreshSearchedResultsState(searchedImages: ImageSearchResult) {
        mBinding.emptyResultsContainer.visibility = View.GONE
        mBinding.imagesSourceTitle.visibility = View.VISIBLE
        nextOffset = searchedImages.nextOffset
        imageSearchAdapter?.setSearchedImagesList(searchedImages.images)
    }

    private fun resetSelectStickerView() {
        mBinding.stickerContainer.visibility = View.VISIBLE
        mBinding.imagesSourceTitle.visibility = View.GONE
        mBinding.searchedStickerContainer.visibility = View.GONE
        mBinding.searchTextView.text.clear()
        searchedStickerAdapter?.setSearchedStickerList(emptyList())
        mBinding.cancelSearch.visibility = View.GONE
    }

    private fun resetImageSearchView() {
        mBinding.emptyResultsContainer.visibility = View.VISIBLE
        mBinding.imagesSourceTitle.visibility = View.GONE
        mBinding.searchTextView.text.clear()
        imageSearchAdapter?.clearSearchResults()
        mBinding.cancelSearch.visibility = View.GONE

    }


}