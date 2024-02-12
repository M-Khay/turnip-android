package com.rooms.ui.bottomSheetDialog

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.ui.bottomSheetDialog.adapter.Testimonail
import com.rooms.ui.bottomSheetDialog.adapter.TestimonialAdapter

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


    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState) as BottomSheetDialog
        dialog.setOnShowListener {
            val dialog = it as BottomSheetDialog
            dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)?.apply {
                val behavior = BottomSheetBehavior.from(this)
                behavior.isFitToContents = true
                BottomSheetBehavior.from(this).state = BottomSheetBehavior.STATE_EXPANDED
            }
        }
        return dialog
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val testimonial_rv = view.findViewById<RecyclerView>(R.id.testimonial_rv)
        testimonial_rv.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)

        val adapter = TestimonialAdapter(
            listOf<Testimonail>(
                Testimonail(
                    "WarriorZone",
                    "We host daily PubG scrims tournament on our Turnip Club.",
                    R.drawable.testimonia_1
                ),
                Testimonail(
                    "BT Gamer",
                    "Live Chill Among US session with friends is now easy with Turnip",
                    R.drawable.testimonia_2
                ),
                Testimonail(
                    "Kavita",
                    "Had an AMA session at 2am in the night. It was amazing 👩🎤 ",
                    R.drawable.testimonia_3
                ),
                Testimonail(
                    "Harris GMR",
                    "My fans control my stream using Turnip stickers, chats & more ",
                    R.drawable.testimonia_4
                ),
                Testimonail(
                    "Anukriti",
                    "Hosted a singing contest for my college club on Turnip",
                    R.drawable.testimonia_5
                ),
                Testimonail(
                    "MK Ayush",
                    "Live Customs with fans is so much more fun now. OPPPP!!!🔥🔥",
                    R.drawable.testimonia_6
                )
            )
        )
        view.findViewById<View>(R.id.got_it_tv).setOnClickListener {
            dismiss()
        }

        testimonial_rv.adapter = adapter
        testimonial_rv.smoothScrollBy(300, 0)
    }

}