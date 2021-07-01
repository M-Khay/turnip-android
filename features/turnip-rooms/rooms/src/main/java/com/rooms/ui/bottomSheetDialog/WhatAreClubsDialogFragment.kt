package com.rooms.ui.bottomSheetDialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.ui.bottomSheetDialog.adapter.Testimonail
import com.rooms.ui.bottomSheetDialog.adapter.TestimonialAdapter
import kotlinx.android.synthetic.main.bottomsheet_what_are_clubs.*

class WhatAreClubsDialogFragment : BottomSheetDialogFragment() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_what_are_clubs, container, false)
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        testimonial_rv.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)

        val adapter = TestimonialAdapter(
            listOf<Testimonail>(
                Testimonail("Kush", "Helo world of testimony", 1),
                Testimonail("Kush", "Helo world of testimony", 1),
                Testimonail("Kush", "Helo world of testimony", 1),
                Testimonail("Kush", "Helo world of testimony", 1),
                Testimonail("Kush", "Helo world of testimony", 1)
            )
        )
        got_it_tv.setOnClickListener {
            dismiss()
        }

        testimonial_rv.adapter = adapter
//        testimonial_rv.scrollBy(300,300)
        testimonial_rv.smoothScrollBy(300,0)

    }
}