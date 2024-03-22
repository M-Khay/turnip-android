package com.example.turnip_media_creator.view.fragment

import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.core.graphics.drawable.toBitmap
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import by.kirich1409.viewbindingdelegate.viewBinding
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DecodeFormat
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.CategoryCoverDetails
import com.example.turnip_media_creator.data.CategoryListForCoverClassResponse
import com.example.turnip_media_creator.data.CoverListForCategoryBody
import com.example.turnip_media_creator.data.CustomZapAsset
import com.example.turnip_media_creator.databinding.FragmentCategoryListForCoverClassBinding
import com.example.turnip_media_creator.network.Loading
import com.example.turnip_media_creator.network.Success
import com.example.turnip_media_creator.util.MediaUtil
import com.example.turnip_media_creator.view.OnItemClickListenerWithMultipleData
import com.example.turnip_media_creator.view.activity.MediaCreatorActivity
import com.example.turnip_media_creator.view.adapter.CategoryListForCoverAdapter
import com.example.turnip_media_creator.view.adapter.PaginationScrollListener
import gg.turnip.analytics.AnalyticsConstants.COVER_CLASS_PAGE
import gg.turnip.analytics.AnalyticsConstants.VIEW_COVER_CLASS_PAGE
import gg.turnip.analytics.ScreenViewEventsLogger
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.streamer.utils.Log
import kotlinx.coroutines.launch

class CategoryListForCoverClassFragment : Fragment(R.layout.fragment_category_list_for_cover_class) {

    private var categoryListAdapter: CategoryListForCoverAdapter? = null
    val coverSelectionContainerViewModel: CoverSelectionContainerViewModel by viewModels()
    var isLoadingMoreZaps: Boolean = false
    var pageViewTimeStamp: Long? = null

    var selectedCoverDetails: CategoryCoverDetails? = null

    val binding  by viewBinding(  FragmentCategoryListForCoverClassBinding::bind )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            coverSelectionContainerViewModel.selectedCoverClassId = it.getString(COVER_CLASS_ID, "")
        }
        childFragmentManager.registerFragmentLifecycleCallbacks(ChildFragmentCallbacks(), false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        coverSelectionContainerViewModel.getCoverCategoryListForCoverClass(
            coverSelectionContainerViewModel.selectedCoverClassId ?: ""
        )
        setupUI()
        wireObserver()
    }

    override fun onResume() {
        super.onResume()
        logCoverPageViewEvent()
    }


    private fun setupUI() {
        lifecycleScope.launch {
            val linearLayoutManager =
                LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
            if (categoryListAdapter == null) {
                binding.categoryListRV.layoutManager = linearLayoutManager

            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                binding.categoryListRV.addOnScrollListener(object :
                    PaginationScrollListener(linearLayoutManager) {

                    override fun loadMoreItems() {
                        isLoadingMoreZaps = true
                        coverSelectionContainerViewModel.getCoverCategoryListForCoverClassNextPage(
                            coverSelectionContainerViewModel.selectedCoverClassId ?: ""
                        )

                    }

                    override fun isLastPage(): Boolean {
                        if (coverSelectionContainerViewModel.getNextTokenForCategoryList()
                                .isNullOrEmpty()
                        ) {
                            return true
                        }
                        return false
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

//                        categoryListAdapter.getCoverInFocus(linearLayoutManager.findFirstCompletelyVisibleItemPosition())?.let {
//                            Log.d("mukesh", "onListScrolled: ${it.name}")
//                        }
                    }
                })
            }
        }
    }

    override fun onPause() {
        super.onPause()
        val currentScrollPosition =
            (binding.categoryListRV.layoutManager as LinearLayoutManager).findLastVisibleItemPosition()
        ScreenViewEventsLogger(requireContext()).trackCoverPageViewDuration(
            VIEW_COVER_CLASS_PAGE,
            pageViewTimeStamp,
            arguments?.getString(COVER_CLASS_NAME) ?: "",
            arguments?.getString(COVER_CLASS_ID) ?: "",
            null,
            null,
            currentScrollPosition,
            AuthPrefsUtil.getPrimaryClubId(), AuthPrefsUtil.getUserId()
        )
    }

    private fun showLoadingEffectWithShimmer() {
        binding.categoryPageShimmer.visibility = View.VISIBLE
        binding.categoryPageShimmer.startShimmer()
    }

    private fun stopLoadingEffectWithShimmer() {
        binding.categoryPageShimmer?.stopShimmer()
        binding.categoryPageShimmer?.visibility = View.GONE
    }

    private fun wireObserver() {
        coverSelectionContainerViewModel.categoryListForCoverClassResponse.observe(
            viewLifecycleOwner
        ) { state ->
            when (state) {
                is Success<CategoryListForCoverClassResponse> -> {
                    stopLoadingEffectWithShimmer()
                    Log.d(TAG, state.data.data.categoryList.toString())
                    isLoadingMoreZaps = false
                    coverSelectionContainerViewModel.setNextTokenForCategoryList(state.data.data.nextToken)
                    categoryListAdapter = CategoryListForCoverAdapter(state.data.data)
                    categoryListAdapter?.setOnSeeAllCoversForCategoryClickListener(
                        seeAllCoversForCategoryClickListener
                    )
                    categoryListAdapter?.setOnCoverSelectedClickListener(
                        onCoverSelectedClickListener
                    )
                    binding.categoryListRV.adapter = categoryListAdapter
                }
                is Loading -> {
                    isLoadingMoreZaps = true

                    showLoadingEffectWithShimmer()
                }
                else -> {

                }
            }
        }

        coverSelectionContainerViewModel.categoryListForCoverClassResponseNextPage.observe(
            viewLifecycleOwner
        ) { state ->
            when (state) {
                is Success<CategoryListForCoverClassResponse> -> {
                    Log.d(TAG, state.data.data.categoryList.toString())
                    isLoadingMoreZaps = false
                    coverSelectionContainerViewModel.setNextTokenForCategoryList(state.data.data.nextToken)
                    categoryListAdapter?.setCategoryListNextPage(state.data.data)
                }
                is Loading -> {
                    isLoadingMoreZaps = true

                }
                else -> {
                    isLoadingMoreZaps = false
                }
            }
        }

        coverSelectionContainerViewModel._downloadedCoverFile.observe(viewLifecycleOwner) {
            /*  if (it != null) {
  //                val tempFile = MediaUtil.bitmapToFileInInternalStorage(resource, requireContext())
                  selectedCoverDetails?.let { selectedCoverDetails ->
                      val customZapAsset = CustomZapAsset(
                          selectedCoverDetails.coverId,
                          selectedCoverDetails.url,
                          "",
                          null,
                          selectedCoverDetails.coverType,
                          selectedCoverDetails.minimumTagCount.toInt(),
                          selectedCoverDetails.textCover,
                          selectedCoverDetails.imageRequired,
                          selectedCoverDetails.minimumImageCount.toInt(),
                          null,
                          selectedCoverDetails.pastVerb,
                          selectedCoverDetails.presentVerb,
                          selectedCoverDetails.thumbnailUrl,
                          selectedCoverDetails.aiCover,
                          selectedCoverDetails.aiProperties,
                          null,
                          null,
                          null
                      )
                      (requireActivity() as MediaCreatorActivity).onOverlayForZapSelected(
                          Pair(customZapAsset, it),
                          coverProperty = "image_based_cover",
                          imageInput = "",
                          null,
                          selectedCoverDetails.anonymous
                      )
                  }
              }*/
        }

    }

    private val seeAllCoversForCategoryClickListener =
        object :
            com.example.turnip_media_creator.view.OnItemClickListener<CoverListForCategoryBody> {
            override fun onItemClick(view: View?, position: Int, data: CoverListForCategoryBody) {
                CoverListForCategoryFragment.newInstance(
                    data.categoryId, data.displayName,
                    arguments?.getString(COVER_CLASS_ID) ?: "",
                    arguments?.getString(COVER_CLASS_NAME) ?: "", data.score.toString(),
                    arguments?.getString(GRADIENT_COLOR)?:""

                )
                    .show(childFragmentManager, "CoverListForCategoryFragment")

                ScreenViewEventsLogger(requireContext()).trackSeeAllCoverEvent(
                    arguments?.getString(COVER_CLASS_NAME) ?: "",
                    arguments?.getString(COVER_CLASS_ID) ?: "",
                    data.displayName,
                    data.categoryId,
                    position.toString()
                )
            }
        }

    private val onCoverSelectedClickListener =
        object :
            OnItemClickListenerWithMultipleData<CategoryCoverDetails, CoverListForCategoryBody?> {
            override fun onItemClick(
                view: View?,
                position: Int,
                data: CategoryCoverDetails,
                additionalData: CoverListForCategoryBody?,
                additionalDataPosition: Int

            ) {

                ScreenViewEventsLogger(requireContext()).trackClickCoverEvent(
                    data.coverId,
                    arguments?.getString(COVER_CLASS_NAME) ?: "",
                    arguments?.getString(COVER_CLASS_ID) ?: "",
                    additionalData?.displayName,
                    additionalData?.categoryId,
                    COVER_CLASS_PAGE,
                    position.toString(),
                    additionalDataPosition.toString(),
                    max_face_count = data.aiProperties.faceList.size,
                    min_face_count = data.aiProperties.minimumCount,
                )

                selectedCoverDetails = data
                if(data.aiCover){
                    (requireActivity() as MediaCreatorActivity).onoverlayForAiZapCreated(
                        data.aiProperties,
                        additionalData?.categoryId,
                       data.coverId,
                    data.coverType,
                    data.url,
                    data.thumbnailUrl,)
                }else {
//                coverSelectionContainerViewModel.downloadSelectedOverlay(data.url, requireContext())
                    Glide.with(requireContext())
                        .load(data.url)
                        .format(DecodeFormat.PREFER_ARGB_8888)
                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                        .into(object : CustomTarget<Drawable>() {
                            override fun onLoadFailed(errorDrawable: Drawable?) {
                            }

                            override fun onResourceReady(
                                resource: Drawable,
                                transition: Transition<in Drawable>?
                            ) {
                                val tempFile = MediaUtil.bitmapToFileInInternalStorage(
                                    resource.toBitmap(),
                                    requireContext()
                                )
                                val customZapAsset = CustomZapAsset(
                                    data.coverId,
                                    data.url,
                                    "",
                                    null,
                                    data.coverType,
                                    data.minimumTagCount.toInt(),
                                    data.textCover,
                                    data.imageRequired,
                                    data.minimumImageCount.toInt(),
                                    null,
                                    data.pastVerb,
                                    data.presentVerb,
                                    data.thumbnailUrl,
                                    data.aiCover,
                                    data.aiProperties,
                                    null,
                                    null,
                                    null
                                )
                                (requireActivity() as MediaCreatorActivity).onOverlayForZapSelected(
                                    Pair(customZapAsset, tempFile!!),
                                    additionalData?.categoryId,
                                    coverProperty = "image_based_cover",
                                    imageInput = "",
                                    null,
                                    data.anonymous
                                )

                            }

                            override fun onLoadCleared(placeholder: Drawable?) {
                            }
                        })
                }
            }
        }

    private fun logCoverPageViewEvent() {
        pageViewTimeStamp = System.currentTimeMillis()
        ScreenViewEventsLogger(requireContext()).trackCoverPageViewEvent(
            pageType = COVER_CLASS_PAGE,
            arguments?.getString(COVER_CLASS_NAME) ?: "",
            arguments?.getString(COVER_CLASS_ID) ?: "",
            null,
            null,
            AuthPrefsUtil.getPrimaryClubId(), AuthPrefsUtil.getUserId()
        )
    }


    inner class ChildFragmentCallbacks : FragmentManager.FragmentLifecycleCallbacks() {
        override fun onFragmentResumed(fm: FragmentManager, f: Fragment) {
            super.onFragmentResumed(fm, f)
            // dialogFragments/bottomsheetfragments oppend
        }

        override fun onFragmentPaused(fm: FragmentManager, f: Fragment) {
            super.onFragmentPaused(fm, f)
            logCoverPageViewEvent()
            // dialogFragments/bottomsheetfragments closed
        }
    }

    companion object {
        val COVER_CLASS_ID = "cover_class_id"
        val COVER_CLASS_NAME = "cover_class_name"
        val GRADIENT_COLOR = "gradient_cover"
        val TAG = CategoryListForCoverClassFragment::class.simpleName

        @JvmStatic
        fun newInstance(coverClassId: String, coverClassName: String, gradientColor: String) =
            CategoryListForCoverClassFragment().apply {
                arguments = Bundle().apply {
                    putString(COVER_CLASS_ID, coverClassId)
                    putString(COVER_CLASS_NAME, coverClassName)
                    putString(GRADIENT_COLOR, gradientColor)
                }
            }
    }
}