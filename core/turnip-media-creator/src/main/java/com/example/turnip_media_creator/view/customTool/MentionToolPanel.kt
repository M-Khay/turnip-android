package com.example.turnip_media_creator.view.customTool

import android.animation.Animator
import android.view.View
import com.example.turnip_media_creator.R
import ly.img.android.pesdk.ui.model.data.PanelData
import ly.img.android.pesdk.ui.model.data.TitleData
import ly.img.android.pesdk.ui.model.state.UiState
import ly.img.android.pesdk.ui.panels.AbstractToolPanel

class MentionToolPanel(stateHandler: ly.img.android.pesdk.backend.model.state.manager.StateHandler) : AbstractToolPanel(stateHandler) {

    companion object {
        const val TOOL_ID = "mention"

        // This is needed to load the init block
        fun initAndGetToolId(): String {
            return TOOL_ID
        }

        init {
            // Add Panel to the definition list
            UiState.addPanel(PanelData(TOOL_ID, MentionToolPanel::class.java))
            UiState.addTitle(TitleData(TOOL_ID, "mention"))
        }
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