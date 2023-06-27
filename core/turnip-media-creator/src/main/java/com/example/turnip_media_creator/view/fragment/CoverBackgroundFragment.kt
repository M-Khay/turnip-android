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
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.CustomZapAsset
import com.example.turnip_media_creator.data.ImglyConfigManager
import com.example.turnip_media_creator.databinding.FragmentCoverBackgroundBinding
import com.example.turnip_media_creator.view.AssetUtil
import com.example.turnip_media_creator.view.OnItemClickListener
import com.example.turnip_media_creator.view.activity.MediaCreatorActivity
import com.google.android.material.tabs.TabLayout
import com.turnipstyle.util.RandomUtils.clickWithDebounce
import java.io.File

class CoverBackgroundFragment : Fragment() {

    lateinit var mBinding : FragmentCoverBackgroundBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_cover_background,container,false)
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mBinding.closeButton.setOnClickListener {
            requireActivity().finish()
        }
        initOverlaySelection()
    }

    private fun initOverlaySelection() {

        if (ImglyConfigManager.overlayCategories.isNullOrEmpty()) {
            mBinding.categoryTabs.visibility = View.GONE
        } else {
            mBinding.categoryTabs.addTab(getCustomTab("All"));
            ImglyConfigManager.overlayCategories?.forEach {
                mBinding.categoryTabs.addTab(getCustomTab(it.name))
            }
        }

        val files = AssetUtil.getAllOverlaysDownloaded(requireContext())
        val validOverlays = mutableListOf<Pair<CustomZapAsset, File>>()

        ImglyConfigManager.overlays?.forEach { asset ->
                files?.let { allFiles ->
                    allFiles.firstOrNull { it.name.split(".")[0] == asset.tag }?.let { file ->
                        validOverlays.add(Pair(asset,file))
                    }
                }
        }
        if (validOverlays.isEmpty()) {
            Toast.makeText(requireContext(), "Not Available", Toast.LENGTH_SHORT).show()
        } else {
            populateOverlays(validOverlays)
        }
    }

    private fun getCustomTab(text: String): TabLayout.Tab {
        val view =  layoutInflater.inflate(R.layout.item_categoty_tab,null)
        view.findViewById<TextView>(R.id.category).text = text
        return mBinding.categoryTabs.newTab().setCustomView(view)
    }

    private fun populateOverlays(validOverlays: MutableList<Pair<CustomZapAsset, File>>) {

        val layoutmanager =
            StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)

        mBinding.textBgSelectionRv.layoutManager = layoutmanager
        mBinding.textBgSelectionRv.adapter = CoverSelectionAdapter(requireContext(),validOverlays,
            object : OnItemClickListener<Pair<CustomZapAsset, File>> {
                override fun onItemClick(
                    view: View?,
                    position: Int,
                    data: Pair<CustomZapAsset, File>
                ) {
                    onCoverBackgroundSelected(data)
                }
            })
    }

    private fun onCoverBackgroundSelected(data: Pair<CustomZapAsset, File>) {
        (requireActivity() as MediaCreatorActivity).onOverlayForTextSelected(data,null)
    }
}

class CoverSelectionAdapter(
    val context: Context,
    val validOverlays: MutableList<Pair<CustomZapAsset, File>>,
    val onItemClickListener: OnItemClickListener<Pair<CustomZapAsset, File>>
) : RecyclerView.Adapter<CoverViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CoverViewHolder {
        return CoverViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_cover_selection,parent,false))
    }

    override fun getItemCount(): Int {
        return validOverlays.size
    }

    override fun onBindViewHolder(holder: CoverViewHolder, position: Int) {
        holder.onBind(context,validOverlays[position],onItemClickListener,position)
    }

}

class CoverViewHolder(val view : View) : RecyclerView.ViewHolder(view) {

    fun onBind(
        context: Context,
        asset: Pair<CustomZapAsset, File>,
        onItemClickListener: OnItemClickListener<Pair<CustomZapAsset, File>>,
        position: Int
    ) {
        val iv = view.findViewById<ImageView>(R.id.asset_image)
        Glide.with(context)
            .load(asset.second)
            .transform(CenterCrop(), RoundedCorners(16))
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