package com.rooms.ui.club.zap

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.rooms_ui.R
import com.rooms.ui.BaseNavFragment

class ZapFragment : BaseNavFragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_zap, container, false)

    }

    companion object {
        @JvmStatic
        fun newInstance() =
            ZapFragment().apply {
            }
    }
}