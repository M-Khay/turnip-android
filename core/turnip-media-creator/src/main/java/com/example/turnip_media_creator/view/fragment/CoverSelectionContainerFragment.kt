package com.example.turnip_media_creator.view.fragment

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.annotation.ColorInt
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import by.kirich1409.viewbindingdelegate.viewBinding
import com.bumptech.glide.Glide
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.CoverClassListBody
import com.example.turnip_media_creator.databinding.FragmentCoverSelectionContainerBinding
import com.example.turnip_media_creator.network.Success
import com.example.turnip_media_creator.view.adapter.CoverSelectionContainerAdapter
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator


class CoverSelectionContainerFragment : Fragment(R.layout.fragment_cover_selection_container) {
    
    val coverSelectionContainerViewModel: CoverSelectionContainerViewModel by viewModels()
    val binding by viewBinding(FragmentCoverSelectionContainerBinding::bind)
    lateinit var coverClassList: List<CoverClassListBody>
    
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val callback: OnBackPressedCallback =
            object : OnBackPressedCallback(true /* enabled by default */) {
                override fun handleOnBackPressed() {
                    callOnThisCoverPagerUnselected()
                }
            }
        requireActivity().onBackPressedDispatcher.addCallback(this.viewLifecycleOwner, callback)
        wireListener()
        wireObserver()
        coverSelectionContainerViewModel.getAllAvailableCoverClassList()
    }

    private fun callOnThisCoverPagerUnselected() {
        binding.viewpager.adapter?.let {adapter->
            (adapter as CoverSelectionContainerAdapter)
                .getFragmentAtPosition(binding.viewpager.currentItem)?.let {fragment->
                (fragment as CategoryListForCoverClassFragment)
                    .onThisCoverPagerUnselected()
            }
        }
    }

    private fun wireObserver() {
        coverSelectionContainerViewModel.coverClassListBody.observe(viewLifecycleOwner) {
            when (it) {
                is Success<List<CoverClassListBody>> -> {
                    setupView(it.data)
                }
                
                else -> {
                
                }
            }
        }
    }
    
    private fun wireListener() {
        binding.backIcon.setOnClickListener {
            callOnThisCoverPagerUnselected()
            requireActivity().finish()
        }
    }
    
    private fun setupView(coverClassList: List<CoverClassListBody>) {
        this.coverClassList = coverClassList
        // only load page if no cover category is pre selected,
        val adapter = CoverSelectionContainerAdapter(this, coverClassList, coverClassIdPreSelected)
        binding.viewpager.adapter = adapter
        binding.viewpager.offscreenPageLimit = 1
        binding.viewpager.isUserInputEnabled = false
        binding.tabs.addOnTabSelectedListener(onTabSelectedListener)
        TabLayoutMediator(binding.tabs, binding.viewpager) { tab, position ->
            tab.view.gravity = Gravity.BOTTOM
            tab.tag = coverClassList.get(position).id
            val view =
                layoutInflater.inflate(R.layout.cover_selection_tab_view, binding.tabs, false)
            view.findViewById<TextView>(R.id.tab_text).text =
                coverClassList.get(position).displayName
            Glide.with(requireContext()).load(coverClassList[position].inActiveIconUrl).into(
                view.findViewById<ImageView>(R.id.tab_icon)
            )
            tab.view.findViewById<TextView>(R.id.tab_text)
                ?.setTextColor(resources.getColor(R.color.turnip_white_opactiy_50))
            tab.customView = view
        }.attach()
        binding.tabs.selectTab(binding.tabs.getTabAt(0))
//        categoryIdPreSelected?.let { openCoverListForCategoryId(it) }
        Handler(Looper.getMainLooper()).postDelayed({
            coverClassIdPreSelected?.let { openCoverClassForId(it) }
        }, 100)
    }
    
    
    private val onTabSelectedListener = object : TabLayout.OnTabSelectedListener {
        override fun onTabSelected(tab: TabLayout.Tab?) {


            binding.tabs.background =setGradientTop(  Color.parseColor(coverClassList[tab?.position ?: 0].gradient),resources.getColor(R.color.turnipDarthVaderDark));

            tab?.view?.findViewById<TextView>(R.id.tab_text)
                ?.setTextColor(resources.getColor(R.color.white))
            when (tab?.position) {
                0 -> {
                    Glide.with(requireContext()).load(coverClassList[0].activeIconUrl).into(
                        tab.view.findViewById<ImageView>(R.id.tab_icon)
                    )
                }
                
                1 -> {
                    
                    Glide.with(requireContext()).load(coverClassList[1].activeIconUrl).into(
                        tab.view.findViewById<ImageView>(R.id.tab_icon)
                    )
                }
                
                2 -> {
                    
                    Glide.with(requireContext()).load(coverClassList[2].activeIconUrl).into(
                        tab.view.findViewById<ImageView>(R.id.tab_icon)
                    )
                }
            }
        }
        
        override fun onTabUnselected(tab: TabLayout.Tab?) {
            tab?.view?.findViewById<TextView>(R.id.tab_text)
                ?.setTextColor(resources.getColor(R.color.turnip_white_opactiy_50))
            when (tab?.position) {
                0 -> {
                   
                    ((binding.viewpager.adapter) as CoverSelectionContainerAdapter).getFragmentAtPosition(0)?.let {
                        (it as CategoryListForCoverClassFragment).onThisCoverPagerUnselected()
                    }
                    
                    Glide.with(requireContext()).load(coverClassList[0].inActiveIconUrl)
                        .into(
                            tab.view.findViewById<ImageView>(R.id.tab_icon)
                        )
                    
                }
                
                1 -> {
                    ((binding.viewpager.adapter) as CoverSelectionContainerAdapter).getFragmentAtPosition(1)?.let {
                        (it as CategoryListForCoverClassFragment).onThisCoverPagerUnselected()
                    }
                    
                    Glide.with(requireContext()).load(coverClassList[1].inActiveIconUrl)
                        .into(
                            tab.view.findViewById<ImageView>(R.id.tab_icon)
                        )
                }
                
                2 -> {
                    ((binding.viewpager.adapter) as CoverSelectionContainerAdapter).getFragmentAtPosition(2)?.let {
                        (it as CategoryListForCoverClassFragment).onThisCoverPagerUnselected()
                    }
                    
                    Glide.with(requireContext()).load(coverClassList[2].inActiveIconUrl)
                        .into(
                            tab.view.findViewById<ImageView>(R.id.tab_icon)
                        )
                }
            }
        }
        
        override fun onTabReselected(tab: TabLayout.Tab?) {
        }
        
    }


    fun setGradientTop(@ColorInt startColor: Int,
                       @ColorInt endColor: Int): GradientDrawable {
        val shapeDrawable = GradientDrawable()
        shapeDrawable.shape = GradientDrawable.RECTANGLE
        shapeDrawable.gradientType = GradientDrawable.LINEAR_GRADIENT;
        shapeDrawable.colors = intArrayOf(startColor, endColor)
        return shapeDrawable
    }
    
    fun openCoverClassForId(coverClassId: String) {
        coverClassIdPreSelected = if (isAdded) {
            binding.tabs.tabsItems.find {
                it.tag == coverClassId
            }?.select()
            null
        } else
            coverClassId
    }

    fun TabLayout.tabsIterator(): MutableIterator<TabLayout.Tab> =
        object : MutableIterator<TabLayout.Tab> {
            private var index = 0
            override fun hasNext() = index < tabCount
            override fun next() = getTabAt(index++) ?: throw IndexOutOfBoundsException()
            override fun remove() = removeTabAt(--index)
        }
    
    val TabLayout.tabsItems: Sequence<TabLayout.Tab>
        get() = object : Sequence<TabLayout.Tab> {
            override fun iterator() = tabsIterator()
        }
    
    companion object {
        private var coverClassIdPreSelected: String? = null
        
        @JvmStatic
        fun newInstance(preSelectedCoverClassId: String?) =
            CoverSelectionContainerFragment().apply {
                coverClassIdPreSelected = preSelectedCoverClassId
            }
    }
}