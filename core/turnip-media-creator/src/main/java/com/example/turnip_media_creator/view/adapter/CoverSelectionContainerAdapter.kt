package com.example.turnip_media_creator.view.adapter

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.turnip_media_creator.data.CoverClassListBody
import com.example.turnip_media_creator.view.fragment.CategoryListForCoverClassFragment

class CoverSelectionContainerAdapter(
    val fragment: Fragment,
    private val coverClassList: List<CoverClassListBody>,
    val coverClassIdPreSelected: String?,
) : FragmentStateAdapter(fragment) {
    val listOfAttachedFragments = mutableListOf<Fragment>()
    override fun getItemCount(): Int {
        return coverClassList.size
    }
    
    fun getFragmentAtPosition(position: Int): Fragment? {
        return if (listOfAttachedFragments.size > position)
            listOfAttachedFragments[position]
        else null
    }
    
    override fun createFragment(position: Int): Fragment {
        val categoryListForCoverClassFragment = CategoryListForCoverClassFragment.newInstance(
            coverClassList[position].id,
            coverClassList[position].displayName,
            coverClassList[position].gradient,
            coverClassIdPreSelected
        )
        listOfAttachedFragments.add(position, categoryListForCoverClassFragment)
        return categoryListForCoverClassFragment
//        return CoverListForCategoryFragment.newInstance(coverClassList[0].id?:"")
    }
}