package com.example.turnip_media_creator.view.fragment

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.CategoryCoverDetails
import com.example.turnip_media_creator.data.CoverListForCategoryBody
import com.example.turnip_media_creator.data.CoverListForCategoryResponse
import com.example.turnip_media_creator.data.ImglyConfigManager
import com.example.turnip_media_creator.databinding.FragmentTextBackgroundBinding
import com.example.turnip_media_creator.network.Loading
import com.example.turnip_media_creator.network.Success
import com.example.turnip_media_creator.util.MediaCreatorEventLogger
import com.example.turnip_media_creator.view.OnItemClickListener
import com.example.turnip_media_creator.view.activity.MediaCreatorActivity
import com.example.turnip_media_creator.view.activity.ZAPPING_USER_IMAGE
import com.example.turnip_media_creator.view.activity.ZAPPING_USER_NAME
import com.example.turnip_media_creator.view.adapter.PaginationScrollListener
import com.turnipstyle.UiUtil
import com.turnipstyle.util.RandomUtils.clickWithDebounce
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.auth.util.Constants
import gg.turnip.auth.util.Prefs
import gg.turnip.streamer.utils.Log

class TextBackgroundFragment : Fragment() {

    lateinit var mBinding: FragmentTextBackgroundBinding
    var selectedOverlay: CategoryCoverDetails? = null
    val coverSelectionContainerViewModel: CoverSelectionContainerViewModel by viewModels()
    var isLoadingMoreZaps: Boolean = false
    var adapter : TextBGSelectionAdapter? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        mBinding =
            DataBindingUtil.inflate(inflater, R.layout.fragment_text_background, container, false)
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mBinding.closeButton.setOnClickListener {
            requireActivity().finish()
        }
        initAdapter()
        wireObserver()
        coverSelectionContainerViewModel.getCoverListForCoverCategory(Prefs.getString(Constants.TEXT_COVER_CATEGORY_ID))

    }

    private fun initAdapter() {
        mBinding.textBgSelectionRv.addOnItemTouchListener(listener)
        val layoutManager = LinearLayoutManager(requireContext(), RecyclerView.HORIZONTAL, false)

        mBinding.textBgSelectionRv.layoutManager = layoutManager

        adapter = TextBGSelectionAdapter(
            requireContext(), mutableListOf(),
            object : OnItemClickListener<CategoryCoverDetails> {
                override fun onItemClick(
                    view: View?,
                    position: Int,
                    data: CategoryCoverDetails
                ) {
                    onTextBackgroundSelected(data)
                }
            }, 0
        )
        mBinding.textBgSelectionRv.adapter = adapter

        mBinding.textBgSelectionRv.addOnScrollListener(object :
            PaginationScrollListener(layoutManager) {
            override fun loadMoreItems() {
            }

            override fun isLastPage(): Boolean {
                return coverSelectionContainerViewModel.getNextTokenForCoverList() == null
            }

            override fun isLoading(): Boolean {
                return isLoadingMoreZaps
            }

            override fun onListScrolled(
                firstVisibleItemPosition: Int,
                visibleItemCount: Int,
                totalItemCount: Int
            ) {
                if (isLoadingMoreZaps.not() && firstVisibleItemPosition + visibleItemCount + 4 > totalItemCount) {
                    coverSelectionContainerViewModel.getCoverListForCoverCategoryNextPage(Prefs.getString(Constants.TEXT_COVER_CATEGORY_ID))
                }
            }

        })
    }

    private fun wireObserver() {

        coverSelectionContainerViewModel.coverListForCategoryResponse.observe(viewLifecycleOwner) { state ->
            when (state) {
                is Success<CoverListForCategoryResponse> -> {
                    //stopLoadingEffectWithShimmer()
                    isLoadingMoreZaps = false
                    coverSelectionContainerViewModel.setNextTokenForCoverList(state.data.data.nextToken)
                    populateOverlays(state.data.data)
                }

                is Loading -> {
                    isLoadingMoreZaps = true
                    //showLoadingEffectWithShimmer()
                }

                else -> {
                    isLoadingMoreZaps = false
                }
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
                    adapter?.setCoverListNextPage(state.data.data.coverList)
                }
                is Loading -> {
                    isLoadingMoreZaps = true

                }
                else -> {
                    isLoadingMoreZaps = false
                }
            }
        }


        mBinding.previewImageView.clickWithDebounce {
            ImglyConfigManager.launchTextByDefault = true
            (requireActivity() as MediaCreatorActivity).onOverlayForTextSelected(
                selectedOverlay,
                coverProperty = "text_based_cover",
                imageInput = "",
                overlaysToShow = adapter?.validOverlays
            )
        }
    }

    val listener = object : RecyclerView.OnItemTouchListener {
        var prevState = MotionEvent.ACTION_CANCEL
        override fun onInterceptTouchEvent(rv: RecyclerView, e: MotionEvent): Boolean {
            val action = e.action

            if (prevState == action) {
                return false
            }
            prevState = action
            when (action) {
                MotionEvent.ACTION_DOWN -> {
                    (activity as MediaCreatorActivity).mBinding.fragmentViewPager
                        .isUserInputEnabled = false
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    (activity as MediaCreatorActivity).mBinding.fragmentViewPager
                        .isUserInputEnabled = true
                }
                else -> {

                }
            }
            return false
        }

        override fun onTouchEvent(rv: RecyclerView, e: MotionEvent) {}
        override fun onRequestDisallowInterceptTouchEvent(disallowIntercept: Boolean) {}
    }


    fun setupYouAreZappingView() {
        val zappingUser = requireActivity().intent.getStringExtra(ZAPPING_USER_NAME)
        val zappingUserImage = requireActivity().intent.getStringExtra(ZAPPING_USER_IMAGE)

        Glide.with(requireContext()).load(AuthPrefsUtil.getPrimaryClubIcon())
            .transform(CircleCrop()).into(mBinding.zapperProfileMine)
        if (zappingUser.isNullOrEmpty()) {
            UiUtil.setBoldTextToTextView(
                "You",
                context?.resources?.getString(R.string.user_zapping_with_emoji) ?: "are zapping 💥",
                mBinding.zapActionVerb
            )
            mBinding.zapperProfileOthers.visibility = View.GONE
            mBinding.zapperProfileOthersName.visibility = View.GONE

        } else {
            UiUtil.setBoldTextToTextView(
                "You",
                context?.resources?.getString(R.string.user_zapping_without_emoji) ?: "are zapping",
                mBinding.zapActionVerb
            )
            mBinding.zapperProfileOthers.visibility = View.VISIBLE
            mBinding.zapperProfileOthersName.visibility = View.VISIBLE
            Glide.with(requireContext()).load(zappingUserImage).transform(CircleCrop())
                .into(mBinding.zapperProfileOthers)
            UiUtil.setBoldTextToTextView(
                zappingUser,
                "",
                mBinding.zapperProfileOthersName
            )

        }
    }


    override fun onResume() {
        super.onResume()
        setupYouAreZappingView()
        MediaCreatorEventLogger(requireContext()).trackPageViewEvent(page_type)
    }

    companion object {
        const val page_type = "text_creation_page"
    }


    private fun populateOverlays(data: CoverListForCategoryBody) {
        adapter?.setCoverList(data.coverList)
        adapter?.setCoverWidth(data.width)
//        if (validOverlays.size - selectedItem <= validOverlays.size - 4) {
//            mBinding.textBgSelectionRv.scrollToPosition(selectedItem - 2)
//        }
        onTextBackgroundSelected(data.coverList.first())
    }

    private fun onTextBackgroundSelected(data: CategoryCoverDetails) {
        selectedOverlay = data
        Glide.with(requireContext()).load(data.url)
            .transform(RoundedCorners(UiUtil.dpToPx(16f, requireContext())))
            .into(mBinding.previewImageView)
    }
}

class TextBGSelectionAdapter(
    val context: Context,
    val validOverlays: MutableList<CategoryCoverDetails>,
    val onItemClickListener: OnItemClickListener<CategoryCoverDetails>,
    var selectedItem: Int
) : RecyclerView.Adapter<TextButtonViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TextButtonViewHolder {
        return TextButtonViewHolder(
            LayoutInflater.from(parent.context)
                .inflate(R.layout.item_text_bg_selection, parent, false), ::markSelected
        )
    }

    override fun getItemCount(): Int {
        return validOverlays.size
    }

    fun markSelected(item: Int) {
        notifyItemChanged(selectedItem)
        selectedItem = item
        notifyItemChanged(selectedItem)
    }

    override fun onBindViewHolder(holder: TextButtonViewHolder, position: Int) {
        holder.onBind(
            context,
            validOverlays[position],
            onItemClickListener,
            position,
            selectedItem == position
        )
    }

    fun setCoverList(coverList: List<CategoryCoverDetails>) {
        validOverlays.clear()
        validOverlays.addAll(coverList)
        notifyDataSetChanged()
    }

    fun setCoverWidth(width: Double) {
    }

    fun setCoverListNextPage(coverList: List<CategoryCoverDetails>) {
        val currentSize = validOverlays.size
        validOverlays.addAll(coverList)
        notifyItemInserted(validOverlays.size-1)
    }

}

class TextButtonViewHolder(val view: View, val onSelected: (Int) -> Unit) :
    RecyclerView.ViewHolder(view) {

    fun onBind(
        context: Context,
        asset: CategoryCoverDetails,
        onItemClickListener: OnItemClickListener<CategoryCoverDetails>,
        position: Int,
        isSelected: Boolean
    ) {

        val iv = view.findViewById<ImageView>(R.id.image)
        Glide.with(context)
            .load(asset.url)
            .transform(CircleCrop())
            .into(iv)

        view.setOnClickListener {
            onSelected(position)
            onItemClickListener.onItemClick(it, position, asset)
        }

        view.findViewById<ImageView>(R.id.highlighter).visibility =
            if (isSelected) View.VISIBLE else View.GONE

    }

}