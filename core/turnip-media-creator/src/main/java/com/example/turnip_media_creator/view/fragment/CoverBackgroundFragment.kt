package com.example.turnip_media_creator.view.fragment

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.CustomZapAsset
import com.example.turnip_media_creator.data.ImglyConfigManager
import com.example.turnip_media_creator.databinding.FragmentCoverBackgroundBinding
import com.example.turnip_media_creator.util.MediaCreatorEventLogger
import com.example.turnip_media_creator.view.AssetUtil
import com.example.turnip_media_creator.view.OnItemClickListener
import com.example.turnip_media_creator.view.activity.MediaCreatorActivity
import com.example.turnip_media_creator.view.payments.GetProDialogFragment
import com.example.turnip_media_creator.view.payments.PaymentStatusDialogFragment
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayout.OnTabSelectedListener
import com.turnipstyle.UiUtil.dpToPx
import com.turnipstyle.UiUtil.getTimestampOfLocal
import com.turnipstyle.UiUtil.getUnlocksInText
import com.turnipstyle.util.RandomUtils.clickWithDebounce
import gg.turnip.auth.helper.BaseEventTrackerHelper
import gg.turnip.auth.util.AuthPrefsUtil
import java.io.File

private const val CATEGORY_ALL = "All"

class CoverBackgroundFragment : Fragment() {

    lateinit var mBinding: FragmentCoverBackgroundBinding

    private var mAdapter: CoverSelectionAdapter? = null
    private var mLayoutManager : StaggeredGridLayoutManager? = null

    private val mCategoriesMap : MutableMap<String,MutableList<Pair<CustomZapAsset, File>>> = mutableMapOf()

    var categorySelected : Pair<String,Long>? = Pair("All",System.currentTimeMillis())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        createCoversCategories()
    }


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        mBinding =
            DataBindingUtil.inflate(inflater, R.layout.fragment_cover_background, container, false)
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mBinding.closeButton.setOnClickListener {
            requireActivity().finish()
        }

        if (mBinding.textBgSelectionRv.layoutManager == null) {
            mLayoutManager = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
            mBinding.textBgSelectionRv.layoutManager = mLayoutManager
            mBinding.textBgSelectionRv.setHasFixedSize(true)
        }

        initOverlaySelection()
    }

    override fun onResume() {
        super.onResume()
        MediaCreatorEventLogger(requireContext()).trackPageViewEvent(page_type)
    }

    companion object {
        const val page_type = "covers_creation_page"
    }

    private fun createCoversCategories() {
        mCategoriesMap.clear()
        val files = AssetUtil.getAllOverlaysDownloaded(requireContext())
        val validOverlays = mutableListOf<Pair<CustomZapAsset, File>>()

        ImglyConfigManager.overlays?.forEach { asset ->
            if (asset.textCover != true) {
                files?.let { allFiles ->
                    allFiles.firstOrNull { it.name.split(".")[0] == asset.tag }?.let { file ->
                        validOverlays.add(Pair(asset, file))
                    }
                }
            }
        }
        mCategoriesMap[CATEGORY_ALL] = validOverlays

        validOverlays.forEach { pair ->
            pair.first.categories?.forEach { key ->
                var currentValues = mCategoriesMap[key]
                if (currentValues == null) {
                    currentValues = mutableListOf()
                }
                currentValues.add(pair)
                mCategoriesMap[key] = currentValues
            }
        }
    }

    private fun initOverlaySelection() {

        if (mCategoriesMap.keys.isEmpty()) {
            mBinding.categoryTabs.visibility = View.GONE
        } else {
            getPrioritySortedKeys(mCategoriesMap.keys).forEach {
                mBinding.categoryTabs.addTab(getCustomTab(it))
            }
        }

        mBinding.categoryTabs.addOnTabSelectedListener(object : OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                tab?.view?.findViewById<TextView>(R.id.category)?.let {
                    logViewCoverCategory()
                    categorySelected = Pair(it.text.toString(), System.currentTimeMillis())
                    mAdapter?.showCoversForFilter(categorySelected!!.first)
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {
            }

            override fun onTabReselected(tab: TabLayout.Tab?) {
            }

        })

        if (mCategoriesMap.isEmpty()) {
            Toast.makeText(requireContext(), "No Covers Available", Toast.LENGTH_SHORT).show()
        } else {
            populateOverlays(mCategoriesMap)
        }
        categoryPreSelected?.let { setCategorySelected(it) }

    }

    private fun logViewCoverCategory() {
        categorySelected?.let {
            BaseEventTrackerHelper(requireContext()).trackViewCoverCategory(categoryTab = it.first, startTime = it.second)
            categorySelected = null
        }

    }

    private fun getPrioritySortedKeys(keys: MutableSet<String>): MutableList<String> {
        val categoryTabs: MutableList<String> = mutableListOf()
        categoryTabs.add(CATEGORY_ALL)
        ImglyConfigManager.overlayCategories?.sortedBy { it.priority }?.forEach {
            if (keys.contains(it.name)) {
                categoryTabs.add(it.name)
            }
        }
        return categoryTabs
    }

    private fun getCustomTab(text: String): TabLayout.Tab {
        val view = layoutInflater.inflate(R.layout.item_categoty_tab, null)
        view.findViewById<TextView>(R.id.category).text = text
        return mBinding.categoryTabs.newTab().setCustomView(view)
    }

    private fun populateOverlays(validOverlays: MutableMap<String, MutableList<Pair<CustomZapAsset, File>>>) {
        mAdapter = CoverSelectionAdapter(requireContext(), validOverlays,
            object : OnItemClickListener<Pair<CustomZapAsset, File>> {
                override fun onItemClick(
                    view: View?,
                    position: Int,
                    data: Pair<CustomZapAsset, File>
                ) {
                    BaseEventTrackerHelper(requireContext()).trackClickCover(coverId = data.first._id, coverCategoryTab = categorySelected?.first ?: "",
                        coverCategory = data.first.categories,coverIndex = position.plus(1).toString())
                    onCoverBackgroundSelected(data)
                }
            })
        mBinding.textBgSelectionRv.layoutManager = mLayoutManager
        mBinding.textBgSelectionRv.adapter = mAdapter

    }

    private fun onCoverBackgroundSelected(data: Pair<CustomZapAsset, File>) {
        if (data.first.locked == true ) {
            return
        } else if (AuthPrefsUtil.isPrimaryClubAiSubscribed().not()) {
            GetProDialogFragment(data).show(requireActivity().supportFragmentManager,"GetProDialogFragment")
            return
        }
        onCoverSelected(data)
    }

    fun onCoverSelected(data: Pair<CustomZapAsset, File>) {
        (requireActivity() as MediaCreatorActivity).onOverlayForZapSelected(
            data,
            coverProperty = "image_based_cover",
            imageInput = "",
            null,
            data.first.attributes?.get("anonymous").toString() == "true"
        )
    }


    private var categoryPreSelected : String? = null
    fun setCategorySelected(category: String) {
        categoryPreSelected = if (this::mBinding.isInitialized) {
            ImglyConfigManager.overlayCategories?.indexOfFirst { it.name == category }?.let {
                mBinding.categoryTabs.selectTab(mBinding.categoryTabs.getTabAt(it+1))
            }
            null
        } else
            category
    }

    override fun onDestroyView() {
        super.onDestroyView()
        logViewCoverCategory()
    }

    fun showProPurchaseStatus(data: Pair<CustomZapAsset, File>, isCancelled : Boolean) {
        PaymentStatusDialogFragment(data,isCancelled).show(requireActivity().supportFragmentManager,"PaymentStatusDialogFragment")
    }

}

class CoverSelectionAdapter(
    val context: Context,
    private val validOverlays: MutableMap<String, MutableList<Pair<CustomZapAsset, File>>>,
    private val onItemClickListener: OnItemClickListener<Pair<CustomZapAsset, File>>
) : RecyclerView.Adapter<CoverViewHolder>() {

    private var overlaysToShow: MutableList<Pair<CustomZapAsset, File>> = validOverlays.values.firstOrNull() ?: mutableListOf()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CoverViewHolder {
        return CoverViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_cover_selection, parent, false))
    }

    override fun getItemCount(): Int {
        return overlaysToShow.size
    }

    override fun onBindViewHolder(holder: CoverViewHolder, position: Int) {
        holder.onBind(context, overlaysToShow[position], onItemClickListener, position)
    }

    fun showCoversForFilter(category: String) {
        overlaysToShow = validOverlays[category] ?: mutableListOf()
        notifyDataSetChanged()
    }
}

class CoverViewHolder(val view: View) : RecyclerView.ViewHolder(view) {

    fun onBind(
        context: Context,
        asset: Pair<CustomZapAsset, File>,
        onItemClickListener: OnItemClickListener<Pair<CustomZapAsset, File>>,
        position: Int
    ) {
        val iv = view.findViewById<ImageView>(R.id.asset_image)
        Glide.with(context)
            .load(asset.first.thumbnailUrl ?: asset.second)
            .transform(RoundedCorners(dpToPx(16f,context)))
            .into(iv)

        if (asset.first.locked == true) {
            view.findViewById<View>(R.id.locked_container).visibility = View.VISIBLE
            asset.first.unlocksAt?.let {
                view.findViewById<TextView>(R.id.unlock_hint).text = getUnlocksInText(getTimestampOfLocal(it), context)
            }
            view.findViewById<TextView>(R.id.locked_text).text = asset.first.lockText
        } else {
            view.findViewById<View>(R.id.locked_container).visibility = View.GONE
        }

        view.clickWithDebounce(200) {
            if (asset.first.locked != true) {
                onItemClickListener.onItemClick(
                    view.rootView,
                    position,
                    asset
                )
            }
        }


    }

}