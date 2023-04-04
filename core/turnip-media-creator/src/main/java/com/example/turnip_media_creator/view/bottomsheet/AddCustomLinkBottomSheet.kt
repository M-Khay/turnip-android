package com.example.turnip_media_creator.view.bottomsheet

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.CustomLinkStickerData
import com.example.turnip_media_creator.view.adapter.ProfileSearchListAdapter
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.android.synthetic.main.bottomsheet_add_custom_link.*
import kotlinx.android.synthetic.main.bottomsheet_search_profile_for_tag.*

class AddCustomLinkBottomSheet(val customLinkAddedListener: AddCustomLinkBottomSheet.OnCustomLinkAddedListener) :
    BottomSheetDialogFragment() {
    companion object {
        val TAG = this.javaClass.name
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.MyBottomSheetDialogTheme)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_add_custom_link, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        wireListeners()
    }

    private fun wireListeners() {
        add_link_button.setOnClickListener {
//            customLinkAddedListener.onCustomLinkAdded()
        }
    }

    interface OnCustomLinkAddedListener {
        fun onCustomLinkAdded(data: CustomLinkStickerData)
    }

}