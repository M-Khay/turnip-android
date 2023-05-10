package com.example.turnip_media_creator.view.customTool

import android.animation.Animator
import android.view.View
import com.example.turnip_media_creator.R
import ly.img.android.pesdk.ui.panels.AbstractToolPanel

class MentionToolPanel(stateHandler: ly.img.android.pesdk.backend.model.state.manager.StateHandler) : AbstractToolPanel(stateHandler) {

    public companion object {
         const  val TOOL_ID = "mention_tool"
    }

    override fun getLayoutResource(): Int {
        return R.layout.fragment_custom_stickers
    }

    override fun createShowAnimator(p0: View): Animator {
        TODO("Not yet implemented")
    }

    override fun createExitAnimator(p0: View): Animator {
        TODO("Not yet implemented")
    }

    override fun onDetached() {
        TODO("Not yet implemented")
    }
}