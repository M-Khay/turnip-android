package com.rooms.ui.room.info

import androidx.fragment.app.Fragment

interface ContainerFragmentListener {
    fun onDoneClicked()
}

open class InfoContainerBaseFragment(containerFragmentListener: ContainerFragmentListener?, layout : Int) : Fragment(layout) {
    val mContainerFragmentListener = containerFragmentListener
    constructor():this(null, 0)
}