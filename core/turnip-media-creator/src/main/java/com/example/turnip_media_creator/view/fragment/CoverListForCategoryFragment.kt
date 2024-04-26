package com.example.turnip_media_creator.view.fragment

import android.content.DialogInterface
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.ColorInt
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DecodeFormat
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.CategoryCoverDetails
import com.example.turnip_media_creator.data.CoverListForCategoryBody
import com.example.turnip_media_creator.data.CoverListForCategoryResponse
import com.example.turnip_media_creator.databinding.FragmentCoverListForCategoryBinding
import com.example.turnip_media_creator.network.Loading
import com.example.turnip_media_creator.network.Success
import com.example.turnip_media_creator.util.MediaCreatorEventLogger
import com.example.turnip_media_creator.view.activity.MediaCreatorActivity
import com.example.turnip_media_creator.view.adapter.CoverListAdapter
import com.example.turnip_media_creator.view.adapter.CoverListViewType
import com.example.turnip_media_creator.view.adapter.PaginationScrollListener
import com.example.turnip_media_creator.view.fragment.CategoryListForCoverClassFragment.Companion.COVER_CLASS_ID
import com.example.turnip_media_creator.view.fragment.CategoryListForCoverClassFragment.Companion.COVER_CLASS_NAME
import gg.turnip.analytics.AnalyticsConstants
import gg.turnip.analytics.ScreenViewEventsLogger
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.streamer.utils.Log

class CoverListForCategoryFragment : DialogFragment() {
    
    lateinit var binding: FragmentCoverListForCategoryBinding
    val coverSelectionContainerViewModel: CoverSelectionContainerViewModel by viewModels()
    var isLoadingMoreZaps: Boolean = false
    val adapter = CoverListAdapter()
    var pageViewTimeStamp: Long? = null
    var coverListForCategoryFragmentListener: CoverListForCategoryFragmentListener? = null
    var gridLayoutManager : GridLayoutManager? = null
    var categoryId: String = ""
    var categoryName: String? = null
    var coverClassId: String? = null
    var coverClassName: String? = null
    var maxScrolledPosition : Int = 0
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }
    
    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        dialog?.window?.setBackgroundDrawable(ColorDrawable(resources.getColor(R.color.turnipGreyDarkest)))
    }
    
    override fun onPause() {
        super.onPause()
        val currentScrollPosition =
            (binding.coverListRV.layoutManager as GridLayoutManager).findLastVisibleItemPosition()
        ScreenViewEventsLogger(requireContext()).trackCoverPageViewDuration(
            AnalyticsConstants.VIEW_COVER_CATEGORY_PAGE,
            pageViewTimeStamp,
            coverClassName?:"",
            coverClassId ?: "",
            categoryName ?: "",
            categoryId ?: "",
            maxScrolledPosition,
            AuthPrefsUtil.getPrimaryClubId(), AuthPrefsUtil.getUserId()
        )
    }
    
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DataBindingUtil.inflate(
            inflater,
            R.layout.fragment_cover_list_for_category,
            container,
            false
        )
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        categoryId = arguments?.getString(CATEGORY_ID,"")?:""
        wireObserver()
        wireListener()
        coverSelectionContainerViewModel.selectedCoverCategoryId = categoryId
        coverSelectionContainerViewModel.getCoverListForCoverCategory(
            coverSelectionContainerViewModel.selectedCoverCategoryId
        )
        coverListForCategoryFragmentListener?.onCoverListForCategoryDialogFragmentOpened()
    }
    
    private fun wireListener() {
        binding.backIcon.setOnClickListener {
            dismiss()
        }
    }
    
    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        coverListForCategoryFragmentListener?.onCoverListForCategoryDialogFragmentClosed()
        
    }
    
    private fun wireObserver() {
        coverSelectionContainerViewModel.coverListForCategoryResponse.observe(viewLifecycleOwner) { state ->
            when (state) {
                is Success<CoverListForCategoryResponse> -> {
                    stopLoadingEffectWithShimmer()
                    isLoadingMoreZaps = false
                    Log.d(
                        CategoryListForCoverClassFragment.TAG,
                        state.data.data.coverList.toString()
                    )
                    categoryName  = state.data.data.displayName
                    coverSelectionContainerViewModel.setNextTokenForCoverList(state.data.data.nextToken)
                    gridLayoutManager = GridLayoutManager(requireContext(), 2)
                    binding.coverListRV.layoutManager = gridLayoutManager
                    adapter.setCoverList(state.data.data.coverList)
                    adapter.setCoverWidth(state.data.data.width)
                    adapter.setCoverViewType(CoverListViewType.GRID_UI)
                    adapter.setOnCoverSelectedClickListener(onCoverSelectedClickListener)
                    binding.coverListRV.adapter = adapter
                    binding.title.text = state.data.data.displayName
                    setupHeaderBackground(state.data.data)
                    coverSelectionContainerViewModel.getCoverClassInfoFor(state.data.data.classId)
                    
                }
                
                is Loading -> {
                    showLoadingEffectWithShimmer()
                }
                
                else -> {}
            }
        }
        coverSelectionContainerViewModel.coverListForCategoryResponseNextPage.observe(
            viewLifecycleOwner
        ) { state ->
            when (state) {
                is Success<CoverListForCategoryResponse> -> {
                    isLoadingMoreZaps = false
                    Log.d(
                        CategoryListForCoverClassFragment.TAG,
                        state.data.data.coverList.toString()
                    )
                    coverSelectionContainerViewModel.setNextTokenForCoverList(state.data.data.nextToken)
                    adapter.setCoverListNextPage(state.data.data.coverList)
                }
                
                else -> {}
            }
        }
        coverSelectionContainerViewModel._coverClassInfo.observe(
            viewLifecycleOwner
        ) { state ->
            if (state != null) {
                coverClassId = state.id
                coverClassName = state.displayName
                setupUI()
                
            }
        }
        
    }
    
    private fun setupHeaderBackground(data: CoverListForCategoryBody) {
        
        Glide.with(requireContext())
            .load(data.backgroundUrl)
            .format(DecodeFormat.PREFER_ARGB_8888)
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .into(object : CustomTarget<Drawable>() {
                override fun onLoadFailed(errorDrawable: Drawable?) {
                }
                
                override fun onResourceReady(
                    resource: Drawable,
                    transition: Transition<in Drawable>?
                ) {
                    binding.categoryHeaderBackground.background = resource
                }
                
                override fun onLoadCleared(placeholder: Drawable?) {
                }
            })
    }
    
    
    val coverViewEventSet: MutableSet<Pair<CategoryCoverDetails, Int>> = mutableSetOf()
    
    private fun setupUI() {
        if (arguments?.getString(
                GRADIENT_COLOR
            ).isNullOrEmpty().not()
        ) {
            binding.categoryHeaderBackground.background = setGradientTop(
                Color.parseColor(
                    arguments?.getString(
                        GRADIENT_COLOR
                    )
                ), resources.getColor(R.color.turnipDarthVaderDark)
            )
        } else {
            binding.categoryHeaderBackground.visibility = View.GONE
        }
        
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            binding.coverListRV.addOnScrollListener(object :
                PaginationScrollListener(gridLayoutManager!!) {
                
                override fun loadMoreItems() {
                    isLoadingMoreZaps = true
                    coverSelectionContainerViewModel.getCoverListForCoverCategoryNextPage(
                        coverSelectionContainerViewModel.selectedCoverCategoryId)
                }
                
                override fun isLastPage(): Boolean {
                    return coverSelectionContainerViewModel.getNextTokenForCoverList()
                        .isNullOrEmpty()
                }
                
                override fun isLoading(): Boolean {
                    return isLoadingMoreZaps
                }
                
                override fun onListScrolled(
                    firstVisibleItemPosition: Int,
                    visibleItemCount: Int,
                    totalItemCount: Int
                ) {
                    if (!isLoading() && !isLastPage()) {
                        if (visibleItemCount + firstVisibleItemPosition >= totalItemCount - 3
                            && firstVisibleItemPosition >= 0
                        ) {
                            loadMoreItems()
                        }
                    }
                    val lastMaxScrolledPosition = gridLayoutManager!!.findLastVisibleItemPosition()+1
                    
                    if( maxScrolledPosition < lastMaxScrolledPosition){
                        maxScrolledPosition = lastMaxScrolledPosition
                    }
                    
                    val firstVisibleIndex =
                        gridLayoutManager?.findFirstCompletelyVisibleItemPosition()?:0
                    val lastVisibleIndex = gridLayoutManager?.findLastVisibleItemPosition()?:0
                    for (i in firstVisibleIndex..lastVisibleIndex) {
                        adapter.getCoverInFocus(i)?.let {
                            Log.d("mukesh", "onListScrolled: ${it.name}")
                            coverViewEventSet.add(Pair(it, i))
                            if (coverViewEventSet.size > 10) {
                                logAllViewEvents()
                            }
                        }
                    }
                }
            })
        }
        pageViewTimeStamp = System.currentTimeMillis()
        ScreenViewEventsLogger(requireContext()).trackCoverPageViewEvent(
            pageType = AnalyticsConstants.COVER_CATEGORY_PAGE,
            coverClassName?:"",
            coverClassId?: "",
            categoryName ?: "",
            categoryId ?: "",
            AuthPrefsUtil.getPrimaryClubId(), AuthPrefsUtil.getUserId()
        )
    }
    
    private fun logAllViewEvents() {
        val coverClassName = coverClassName?:""
        val coverCategoryName = categoryName
        coverViewEventSet.forEach {
            
            MediaCreatorEventLogger(requireContext()).logViewCoverEvent(
                cover_id = it.first.coverId,
                cover_class_id = coverClassId?: "",
                page_type = getPageType(),
                max_face_count = it.first.aiProperties.faceList.size.toString(),
                min_face_count = it.first.aiProperties.minimumCount,
                cover_category_feed_rank = 0,
                cover_index = it.second,
                pro = it.first.pro,
                cover_category_name = coverCategoryName,
                cover_class_name = coverClassName
            )
        }
        coverViewEventSet.clear()
    }
    
    fun getPageType() = "cover_category_page"
    
    val onCoverSelectedClickListener =
        object : com.example.turnip_media_creator.view.OnItemClickListener<CategoryCoverDetails> {
            override fun onItemClick(view: View?, position: Int, data: CategoryCoverDetails) {
                
                ScreenViewEventsLogger(requireContext()).trackClickCoverEvent(
                    data.coverId,
                    coverClassName?:"",
                    coverClassId ?: "",
                    categoryName ?: "",
                    categoryId ?: "",
                    AnalyticsConstants.COVER_CATEGORY_PAGE,
                    position.toString(),
                    arguments?.getString(CATEGORY_RANK) ?: "",
                    data.aiProperties.faceList.size,
                    data.aiProperties.minimumCount,
                    AuthPrefsUtil.getPrimaryClubId(), AuthPrefsUtil.getUserId()
                
                )
                if (data.aiCover) {
                    (requireActivity() as MediaCreatorActivity).onoverlayForAiZapCreated(
                        data.aiProperties,
                        categoryId,
                        data.coverId,
                        data.coverType,
                        data.url,
                        data.thumbnailUrl
                    )
                } else {
                    (requireActivity() as MediaCreatorActivity).onOverlayForZapSelected(
                        data,
                        categoryId,
                        coverProperty = "image_based_cover",
                        imageInput = "",
                        adapter.getCoversListShown(),
                        data.anonymous
                    )
                    if (data.imageRequired) {
                        dismiss()
                    }
                }
            }
        }
    
    private fun showLoadingEffectWithShimmer() {
        binding.coverPageShimmer.visibility = View.VISIBLE
        binding.coverPageShimmer.startShimmer()
    }
    
    private fun stopLoadingEffectWithShimmer() {
        binding.coverPageShimmer.stopShimmer()
        binding.coverPageShimmer.visibility = View.GONE
    }
    
    fun setGradientTop(
        @ColorInt startColor: Int,
        @ColorInt endColor: Int
    ): GradientDrawable {
        val shapeDrawable = GradientDrawable()
        shapeDrawable.shape = GradientDrawable.RECTANGLE
        shapeDrawable.gradientType = GradientDrawable.LINEAR_GRADIENT;
        shapeDrawable.colors = intArrayOf(startColor, endColor)
        return shapeDrawable
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        logAllViewEvents()
    }
    
    interface CoverListForCategoryFragmentListener {
        fun onCoverListForCategoryDialogFragmentClosed()
        fun onCoverListForCategoryDialogFragmentOpened()
    }
    
    companion object {
        val CATEGORY_ID = "category_id"
        val CATEGORY_RANK = "category_rank"
        val GRADIENT_COLOR = "gradient_cover"
        
        
        @JvmStatic
        fun newInstance(
            categoryId: String,
            categoryRank: String,
            gradientColor: String,
            coverListForCategoryFragmentListener: CoverListForCategoryFragmentListener
        
        ) =
            CoverListForCategoryFragment().apply {
                this.coverListForCategoryFragmentListener = coverListForCategoryFragmentListener
                arguments = Bundle().apply {
                    putString(CATEGORY_ID, categoryId)
                    putString(CATEGORY_RANK, categoryRank)
                    putString(GRADIENT_COLOR, gradientColor)
                }
            }
    }
}