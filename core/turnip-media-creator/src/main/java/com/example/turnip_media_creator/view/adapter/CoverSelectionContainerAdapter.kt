package com.example.turnip_media_creator.view.adapter

import android.graphics.Color
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.turnip_media_creator.data.CoverClassListBody
import com.example.turnip_media_creator.view.fragment.CategoryListForCoverClassFragment
import com.example.turnip_media_creator.view.fragment.CoverListForCategoryFragment

class CoverSelectionContainerAdapter(fragment: Fragment, private val coverClassList:List<CoverClassListBody>) :
    FragmentStateAdapter(fragment) {

    override fun getItemCount(): Int {
        return coverClassList.size
    }

    override fun createFragment(position: Int): Fragment {
        return CategoryListForCoverClassFragment.newInstance(coverClassList[position].id,coverClassList[position].displayName, coverClassList[position].gradient)
//        return CoverListForCategoryFragment.newInstance(coverClassList[0].id?:"")
    }
}