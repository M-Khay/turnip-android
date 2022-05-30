package com.rooms.ui.room.info

import androidx.fragment.app.Fragment

interface ContainerFragmentListener {
    fun onDoneClicked()
}

open class InfoContainerBaseFragment(containerFragmentListener: ContainerFragmentListener?) : Fragment() {
    val mContainerFragmentListener = containerFragmentListener
    constructor():this(null)
}