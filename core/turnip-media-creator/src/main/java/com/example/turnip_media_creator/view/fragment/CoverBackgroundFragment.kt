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
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayout.OnTabSelectedListener
import com.turnipstyle.util.RandomUtils.clickWithDebounce
import java.io.File

private const val CATEGORY_ALL = "All"

class CoverBackgroundFragment : Fragment() {

    lateinit var mBinding: FragmentCoverBackgroundBinding

    var mAdapter: CoverSelectionAdapter? = null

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
        initOverlaySelection()
    }

    override fun onResume() {
        super.onResume()
        MediaCreatorEventLogger(requireContext()).trackPageViewEvent(page_type)
    }

    companion object {
        const val page_type = "covers_creation_page"
    }

    private fun initOverlaySelection() {

        if (ImglyConfigManager.overlayCategories.isNullOrEmpty()) {
            mBinding.categoryTabs.visibility = View.GONE
        } else {
            mBinding.categoryTabs.addTab(getCustomTab(CATEGORY_ALL));
            ImglyConfigManager.overlayCategories?.forEach {
                mBinding.categoryTabs.addTab(getCustomTab(it.name))
            }
        }

        mBinding.categoryTabs.addOnTabSelectedListener(object : OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                tab?.view?.findViewById<TextView>(R.id.category)?.let {
                    mAdapter?.showCoversForFilter(it.text.toString())
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {
            }

            override fun onTabReselected(tab: TabLayout.Tab?) {
            }

        })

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
        if (validOverlays.isEmpty()) {
            Toast.makeText(requireContext(), "Not Available", Toast.LENGTH_SHORT).show()
        } else {
            populateOverlays(validOverlays)
        }
        categoryPreSelected?.let { setCategorySelected(it) }

    }

    private fun getCustomTab(text: String): TabLayout.Tab {
        val view = layoutInflater.inflate(R.layout.item_categoty_tab, null)
        view.findViewById<TextView>(R.id.category).text = text
        return mBinding.categoryTabs.newTab().setCustomView(view)
    }

    private fun populateOverlays(validOverlays: MutableList<Pair<CustomZapAsset, File>>) {

        val layoutManager =
            StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)

        mBinding.textBgSelectionRv.layoutManager = layoutManager
        mAdapter = CoverSelectionAdapter(requireContext(), validOverlays,
            object : OnItemClickListener<Pair<CustomZapAsset, File>> {
                override fun onItemClick(
                    view: View?,
                    position: Int,
                    data: Pair<CustomZapAsset, File>
                ) {
                    onCoverBackgroundSelected(data)
                }
            })
        mBinding.textBgSelectionRv.adapter = mAdapter

    }

    private fun onCoverBackgroundSelected(data: Pair<CustomZapAsset, File>) {

        (requireActivity() as MediaCreatorActivity).onOverlayForZapSelected(
            data,
            coverProperty = "image_based_cover",
            imageInput = "",
            null,
            data.first.attributes?.get("anonymous").toString() == "true"
        )
    }

    private var categoryPreSelected : String? = null
    fun setCategorySelected(categroy: String) {
        if (this::mBinding.isInitialized) {
            ImglyConfigManager.overlayCategories?.indexOfFirst { it.name == categroy }?.let {
                mBinding.categoryTabs.selectTab(mBinding.categoryTabs.getTabAt(it+1))
            }
            categoryPreSelected = null
        } else
            categoryPreSelected = categroy
    }

}

class CoverSelectionAdapter(
    val context: Context,
    val validOverlays: MutableList<Pair<CustomZapAsset, File>>,
    val onItemClickListener: OnItemClickListener<Pair<CustomZapAsset, File>>
) : RecyclerView.Adapter<CoverViewHolder>() {

    var overlaysToShow: MutableList<Pair<CustomZapAsset, File>> = mutableListOf()

    init {
        overlaysToShow.addAll(validOverlays)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CoverViewHolder {
        return CoverViewHolder(
            LayoutInflater.from(parent.context)
                .inflate(R.layout.item_cover_selection, parent, false)
        )
    }

    override fun getItemCount(): Int {
        return overlaysToShow.size
    }

    override fun onBindViewHolder(holder: CoverViewHolder, position: Int) {
        holder.onBind(context, overlaysToShow[position], onItemClickListener, position)
    }

    fun showCoversForFilter(category: String) {
        val newOverlays: MutableList<Pair<CustomZapAsset, File>> = mutableListOf()

        validOverlays.forEach {
            it.first.categories?.forEach { overlayCategory ->
                if (overlayCategory == category) {
                    newOverlays.add(it)
                }
            }
        }

        overlaysToShow = if (newOverlays.isEmpty() && category == CATEGORY_ALL) {
           validOverlays
        } else if (newOverlays.isEmpty()) {
            mutableListOf()
        } else {
            newOverlays
        }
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
            .transform(RoundedCorners(16))
            .into(iv)

        view.clickWithDebounce(200) {
            onItemClickListener.onItemClick(
                view.rootView,
                position,
                asset
            )
        }
    }

}